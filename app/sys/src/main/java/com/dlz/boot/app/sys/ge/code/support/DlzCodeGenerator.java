package com.dlz.boot.app.sys.ge.code.support;

import com.dlz.db.DB;
import com.dlz.kit.util.JsonUtil;
import org.springframework.jdbc.core.JdbcTemplate;
import lombok.Getter;
import lombok.Setter;
import org.springframework.jdbc.datasource.DriverManagerDataSource;
import org.springframework.util.StringUtils;

import javax.lang.model.SourceVersion;
import javax.sql.DataSource;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/** 读取目标库的表结构，为每张表生成独立的 DLZ-DB 业务代码。 */
@Getter
@Setter
public class DlzCodeGenerator {
    private String codeName;
    private String serviceName = "dlz-service";
    private String packageName = "com.dlz.test";
    private String packageDir;
    private String packageWebDir;
    private String[] tablePrefix = {"sys_"};
    private String[] includeTables = {"sys_test"};
    private String[] excludeTables = {};
    private Boolean hasSuperEntity = true;
    private Boolean hasWrapper = false;
    private boolean ge;
    private String resource;
    private DataSource templateDataSource;
    private boolean generateSysMenu;
    private Boolean hasServiceName = true;
    private String[] superEntityColumns = {"create_time", "create_user", "create_dept", "update_time",
            "update_user", "status", "deleted"};
    private String tenantColumn = "tenant_id";
    private String driverName;
    private String url;
    private String username;
    private String password;

    public String getOutputDir() {
        return project(packageDir).resolve("src/main/java").toString();
    }

    public String getOutputWebDir() {
        return project(packageWebDir).resolve("src").toString();
    }

    private static Path project(String directory) {
        return Path.of(StringUtils.hasText(directory) ? directory : System.getProperty("user.dir"));
    }

    public record Output(String resource, String option, String sql) {}

    public void run() {
        generate(true);
    }

    /** GE 可只生成数据库配置，未指定后端目录时不向运行目录写 Java。 */
    public List<Output> generate(boolean writeJava) {
        if (writeJava && (packageName == null || !SourceVersion.isName(packageName))) {
            throw new IllegalArgumentException("无效的 Java 包名 " + packageName);
        }
        if (serviceName == null || !serviceName.matches("[a-zA-Z0-9_]+(?:-[a-zA-Z0-9_]+)*")) {
            throw new IllegalArgumentException("服务名仅支持字母、数字、下划线及分段连字符");
        }
        if (StringUtils.hasText(resource) && !resource.matches("[a-zA-Z_][a-zA-Z0-9_]*")) {
            throw new IllegalArgumentException("无效的 GE 资源名");
        }
        Map<String, String> templates = loadTemplates();
        boolean web = StringUtils.hasText(packageWebDir);
        boolean wrapper = writeJava && Boolean.TRUE.equals(hasWrapper);
        if (writeJava) {
            require(templates, "entity", "controller");
            if (wrapper) require(templates, "vo", "wrapper");
        }
        if (web) require(templates, "crud");
        if (ge || web) require(templates, "option");
        if (ge) require(templates, "sql");
        if (generateSysMenu && writeJava) require(templates, "menu");
        List<GeneratorTable> tables;
        try (Connection connection = target().getConnection()) {
            tables = JdbcSchemaReader.read(connection, tablePrefix, includeTables, excludeTables);
        } catch (SQLException e) {
            throw new IllegalStateException("无法从目标数据源读取表结构", e);
        }
        if ((ge || StringUtils.hasText(resource)) && tables.size() != 1) {
            throw new IllegalArgumentException("每个 GE 资源必须对应一张表");
        }
        return tables.stream().map(table -> {
            String key = StringUtils.hasText(resource) ? resource : StringUtils.uncapitalize(table.getEntityName());
            var model = new GeneratorModel(table, key, inheritedColumns(table), this, wrapper);
            String option = ge || web ? model.render("option", templates) : "";
            if ((ge || web) && !(JsonUtil.readValue(option).get("column") instanceof List<?> fields && !fields.isEmpty())) {
                throw new IllegalArgumentException("option 模板必须生成带 column 数组的 JSON 对象");
            }
            String sql = ge ? model.render("sql", templates).trim() : "";
            Map<Path, String> files = new LinkedHashMap<>();
            if (writeJava) {
                Path root = Path.of(getOutputDir());
                Path pkg = root.resolve(packageName.replace('.', '/'));
                String entity = table.getEntityName();
                files.put(pkg.resolve("entity/" + entity + ".java"), model.render("entity", templates));
                files.put(pkg.resolve("controller/" + entity + "Controller.java"), model.render("controller", templates));
                if (wrapper) {
                    files.put(pkg.resolve("vo/" + entity + "VO.java"), model.render("vo", templates));
                    files.put(pkg.resolve("wrapper/" + entity + "Wrapper.java"), model.render("wrapper", templates));
                }
                if (generateSysMenu) files.put(root.resolve("sql/" + key + ".menu.sql"), model.render("menu", templates));
                if (ge) files.put(root.resolveSibling("resources").resolve("sql/generated/" + key + ".list.sql"), sql);
            }
            if (web) {
                Path views = Path.of(getOutputWebDir()).resolve("views").resolve(model.module());
                files.put(views.resolve(key + ".option.json"), option);
                files.put(views.resolve(key + ".vue"), model.render("crud", templates));
            }
            files.forEach(DlzCodeGenerator::write);
            return new Output(key, option, sql);
        }).toList();
    }

    private Map<String, String> loadTemplates() {
        // 模板属于管理库，绝不从待分析的外部业务库隐式加载。
        var db = new JdbcTemplate(templateDataSource != null ? templateDataSource : DB.ds.getDataSource());
        Map<String, String> result = new LinkedHashMap<>();
        db.query("SELECT template_key, content FROM sys_code_template WHERE enabled=1", rs -> {
            result.put(rs.getString(1), rs.getString(2));
        });
        return result;
    }

    private static void require(Map<String, String> templates, String... keys) {
        for (String key : keys) {
            if (!templates.containsKey(key)) throw new IllegalArgumentException("缺少或已停用代码模板 " + key);
        }
    }

    private DataSource target() {
        if (!StringUtils.hasText(url)) return DB.ds.getDataSource();
        var source = new DriverManagerDataSource();
        if (StringUtils.hasText(driverName)) source.setDriverClassName(driverName);
        source.setUrl(url);
        source.setUsername(username);
        source.setPassword(password);
        return source;
    }

    private static void write(Path path, String text) {
        try {
            Files.createDirectories(path.getParent());
            Files.writeString(path, text.stripTrailing() + "\n", StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new UncheckedIOException("无法写入生成文件 " + path, e);
        }
    }

    // BaseEntity 定义了固定的 Long 雪花主键与审计字段，普通表不能强制继承。
    private Set<String> inheritedColumns(GeneratorTable table) {
        var pk = table.getPrimaryKey();
        if (!Boolean.TRUE.equals(hasSuperEntity) || !"id".equals(pk.getName()) || pk.isAutoIncrement()
                || !"java.lang.Long".equals(pk.getJavaType()) || superEntityColumns == null) return Set.of();
        Set<String> required = Set.of("create_time", "create_user", "create_dept", "update_time",
                "update_user", "status", "deleted");
        Set<String> columns = table.getColumns().stream().map(GeneratorTable.Column::getName).collect(Collectors.toSet());
        if (!columns.containsAll(required) || !Arrays.asList(superEntityColumns).containsAll(required)) return Set.of();
        return Set.of("id", "create_time", "create_user", "create_dept", "update_time", "update_user", "status", "deleted");
    }
}
