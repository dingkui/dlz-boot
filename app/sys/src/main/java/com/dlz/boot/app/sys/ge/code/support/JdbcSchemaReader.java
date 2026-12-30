package com.dlz.boot.app.sys.ge.code.support;

import com.dlz.db.util.DbConvertUtil;

import javax.lang.model.SourceVersion;
import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.SQLFeatureNotSupportedException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Set;
import java.util.TreeSet;
import java.util.regex.Pattern;

/** 只读目标连接的元数据，既不注册临时数据源，也不切换宿主的默认连接。 */
public final class JdbcSchemaReader {
    private static final Pattern IDENTIFIER = Pattern.compile("[A-Za-z_][A-Za-z0-9_]*");

    private JdbcSchemaReader() {}

    private record Table(String catalog, String schema, String name, String comment) {}

    public static List<GeneratorTable> read(Connection connection, String[] tablePrefix,
                                            String[] includeTables, String[] excludeTables) throws SQLException {
        DatabaseMetaData meta = connection.getMetaData();
        String catalog = connection.getCatalog();
        String schema = currentSchema(connection);
        boolean sqlite = "SQLite".equalsIgnoreCase(meta.getDatabaseProductName());
        Set<String> include = names(includeTables);
        Set<String> exclude = names(excludeTables);
        Set<String> missing = new TreeSet<>(String.CASE_INSENSITIVE_ORDER);
        missing.addAll(include);
        List<Table> tables = new ArrayList<>();
        try (ResultSet rs = meta.getTables(catalog, schema, "%", new String[]{"TABLE"})) {
            while (rs.next()) {
                String name = rs.getString("TABLE_NAME");
                String tableCatalog = rs.getString("TABLE_CAT");
                String tableSchema = rs.getString("TABLE_SCHEM");
                if (schema == null && tableSchema != null && !tableSchema.isBlank()) {
                    throw new SQLException("连接未提供当前 schema，无法安全区分不同 schema 的表，请指定当前 schema");
                }
                if (!matches(catalog, tableCatalog) || !matches(schema, tableSchema)) continue;
                if (sqlite && name.regionMatches(true, 0, "sqlite_", 0, 7)) continue;
                if (!include.isEmpty() && !include.contains(name)) continue;
                missing.remove(name);
                if (exclude.contains(name)) continue;
                requireName(name, "表名");
                tables.add(new Table(tableCatalog, tableSchema, name, Objects.toString(rs.getString("REMARKS"), "")));
            }
        }
        if (!missing.isEmpty()) throw new IllegalArgumentException("当前数据库或 schema 中找不到表 " + missing);
        if (tables.isEmpty()) throw new IllegalArgumentException("没有符合条件的表，请检查包含和排除的表名");

        Set<String> prefixes = names(tablePrefix);
        Set<String> entities = new TreeSet<>(String.CASE_INSENSITIVE_ORDER);
        List<GeneratorTable> result = new ArrayList<>();
        for (Table table : tables) {
            String name = table.name();
            int skip = prefixes.stream().filter(p -> name.regionMatches(true, 0, p, 0, p.length()))
                    .mapToInt(String::length).max().orElse(0);
            String entity = javaName(name.substring(skip), true, "表 " + name);
            if (!entities.add(entity)) throw new IllegalArgumentException("表 " + name + " 生成了重复的实体名 " + entity);
            result.add(new GeneratorTable(name, table.comment(), entity, columns(connection, table, sqlite)));
        }
        return List.copyOf(result);
    }

    private static List<GeneratorTable.Column> columns(Connection connection, Table table, boolean sqlite)
            throws SQLException {
        DatabaseMetaData meta = connection.getMetaData();
        List<String> keys = new ArrayList<>();
        try (ResultSet rs = meta.getPrimaryKeys(table.catalog(), table.schema(), table.name())) {
            while (rs.next()) keys.add(rs.getString("COLUMN_NAME"));
        }
        if (keys.size() != 1) {
            throw new IllegalArgumentException("表 " + table.name() + (keys.isEmpty() ? " 没有主键" : " 使用复合主键 " + keys)
                    + "，生成 CRUD 需要单列主键");
        }
        List<GeneratorTable.Column> columns = new ArrayList<>();
        Set<String> fields = new TreeSet<>(String.CASE_INSENSITIVE_ORDER);
        try (ResultSet rs = meta.getColumns(table.catalog(), table.schema(), table.name(), "%")) {
            while (rs.next()) {
                // getColumns 将下划线视作通配符，必须再次核对完整的表名和 schema。
                if (!table.name().equals(rs.getString("TABLE_NAME"))
                        || !matches(table.schema(), rs.getString("TABLE_SCHEM"))
                        || !matches(table.catalog(), rs.getString("TABLE_CAT"))) continue;
                String name = rs.getString("COLUMN_NAME");
                String label = "列 " + table.name() + "." + name;
                requireName(name, label);
                String property = javaName(name, false, label);
                if (!fields.add(property)) throw new IllegalArgumentException(label + " 生成了重复的字段名 " + property);
                boolean key = name.equalsIgnoreCase(keys.get(0));
                String type = Objects.toString(rs.getString("TYPE_NAME"), "").toUpperCase(Locale.ROOT);
                boolean auto = "YES".equalsIgnoreCase(rs.getString("IS_AUTOINCREMENT"));
                if (sqlite && key && "INTEGER".equals(type)) auto = sqliteRowId(connection, table.name());
                String javaType = sqlite && key && auto ? "java.lang.Long" : javaType(rs.getInt("DATA_TYPE"), type);
                boolean nullable = !key && rs.getInt("NULLABLE") != DatabaseMetaData.columnNoNulls;
                columns.add(new GeneratorTable.Column(name, property, javaType,
                        Objects.toString(rs.getString("REMARKS"), ""), key, auto, nullable));
            }
        }
        if (columns.stream().noneMatch(GeneratorTable.Column::isPrimaryKey)) {
            throw new IllegalArgumentException("表 " + table.name() + " 的列信息中找不到主键 " + keys.get(0));
        }
        return List.copyOf(columns);
    }

    // SQLite 的 INTEGER PRIMARY KEY 即使省略 AUTOINCREMENT 也可自动取号。
    // WITHOUT ROWID 与列级 PRIMARY KEY DESC 有独立主键索引，不是 rowid 别名。
    private static boolean sqliteRowId(Connection connection, String table) throws SQLException {
        try (var stmt = connection.prepareStatement("SELECT 1 FROM pragma_index_list(?) WHERE origin = 'pk'")) {
            stmt.setString(1, table);
            try (ResultSet rs = stmt.executeQuery()) {
                return !rs.next();
            }
        }
    }

    private static String currentSchema(Connection connection) throws SQLException {
        try {
            String schema = connection.getSchema();
            return schema == null || schema.isBlank() ? null : schema;
        } catch (SQLFeatureNotSupportedException | AbstractMethodError unsupported) {
            return null;
        }
    }

    private static boolean matches(String expected, String actual) {
        return expected == null || actual == null || expected.equals(actual);
    }

    private static Set<String> names(String[] input) {
        Set<String> result = new TreeSet<>(String.CASE_INSENSITIVE_ORDER);
        if (input != null) {
            for (String value : input) if (value != null && !value.isBlank()) result.add(value.trim());
        }
        return result;
    }

    private static void requireName(String name, String label) {
        if (name == null || !IDENTIFIER.matcher(name).matches()) {
            throw new IllegalArgumentException(label + " 不是可用于生成代码的数据库标识符 " + name);
        }
    }

    private static String javaName(String raw, boolean entity, String label) {
        String value = DbConvertUtil.toFieldName(raw);
        requireName(value, label);
        char first = entity ? Character.toUpperCase(value.charAt(0)) : Character.toLowerCase(value.charAt(0));
        String name = first + value.substring(1);
        if (SourceVersion.isKeyword(name) || "serialVersionUID".equals(name)) {
            throw new IllegalArgumentException(label + " 无法生成合法的 Java 名称 " + name);
        }
        return name;
    }

    private static String javaType(int jdbcType, String type) {
        // SQLite 驱动按存储类型报告部分列，优先保留声明的日期、布尔和精确数值语义。
        return switch (type) {
            case "DATETIME", "TIMESTAMP" -> "java.time.LocalDateTime";
            case "DATE" -> "java.time.LocalDate";
            case "TIME" -> "java.time.LocalTime";
            case "BOOL", "BOOLEAN" -> "java.lang.Boolean";
            case "DECIMAL", "NUMERIC", "BIGINT UNSIGNED" -> "java.math.BigDecimal";
            case "BIGINT", "INT UNSIGNED", "INTEGER UNSIGNED" -> "java.lang.Long";
            default -> switch (jdbcType) {
                case Types.TINYINT, Types.SMALLINT, Types.INTEGER -> "java.lang.Integer";
                case Types.BIGINT -> "java.lang.Long";
                case Types.REAL, Types.FLOAT, Types.DOUBLE -> "java.lang.Double";
                case Types.NUMERIC, Types.DECIMAL -> "java.math.BigDecimal";
                case Types.BOOLEAN, Types.BIT -> "java.lang.Boolean";
                case Types.DATE -> "java.time.LocalDate";
                case Types.TIME -> "java.time.LocalTime";
                case Types.TIMESTAMP -> "java.time.LocalDateTime";
                case Types.TIME_WITH_TIMEZONE -> "java.time.OffsetTime";
                case Types.TIMESTAMP_WITH_TIMEZONE -> "java.time.OffsetDateTime";
                case Types.BINARY, Types.VARBINARY, Types.LONGVARBINARY, Types.BLOB -> "byte[]";
                default -> "java.lang.String";
            };
        };
    }
}
