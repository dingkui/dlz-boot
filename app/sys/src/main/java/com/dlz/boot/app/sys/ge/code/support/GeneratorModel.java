package com.dlz.boot.app.sys.ge.code.support;

import com.dlz.db.util.SnowFlakeUtil;
import com.dlz.kit.util.JsonUtil;
import org.springframework.util.StringUtils;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/** 模板只可访问下列预先计算好的数据，不能取得宿主对象、数据源或凭据。 */
final class GeneratorModel {
    private final Map<String, Object> values = new LinkedHashMap<>();
    private final List<Map<String, Object>> columns;

    GeneratorModel(GeneratorTable table, String key, Set<String> inherited, DlzCodeGenerator config, boolean wrapper) {
        var pk = table.getPrimaryKey();
        if (config.isGe() && (!"id".equals(pk.getName()) || !pk.isAutoIncrement() ||
                !Set.of("java.lang.Long", "java.lang.Integer").contains(pk.getJavaType()))) {
            throw new IllegalArgumentException("GE 要求自增整数主键 id，其他主键请生成独立的 DLZ-DB 控制器");
        }
        String title = StringUtils.hasText(config.getCodeName()) ? config.getCodeName() :
                (StringUtils.hasText(table.getComment()) ? table.getComment() : table.getEntityName());
        String service = config.getServiceName();
        boolean generated = pk.isAutoIncrement() || !inherited.isEmpty();
        values.put("apiPath", (Boolean.TRUE.equals(config.getHasServiceName()) ? "/" + service : "") + "/" + key);
        values.put("serviceName", service);
        values.put("servicePackage", service.substring(service.indexOf('-') + 1).toLowerCase(Locale.ROOT));
        values.put("tableName", table.getName());
        values.put("tableComment", javaString(table.getComment()));
        values.put("entity", table.getEntityName());
        values.put("entityKey", key);
        values.put("packageName", config.getPackageName());
        values.put("codeName", javaString(title));
        values.put("pkName", pk.getName());
        values.put("pkProperty", pk.getPropertyName());
        values.put("pkSuffix", StringUtils.capitalize(pk.getPropertyName()));
        values.put("pkType", pk.getJavaType());
        values.put("generatedKey", generated);
        values.put("hasSuperEntity", !inherited.isEmpty());
        values.put("hasWrapper", wrapper);
        values.put("view", table.getEntityName() + (wrapper ? "VO" : ""));
        values.put("validationPackage", jakarta.validation.Valid.class.getPackageName().split("\\.")[0]);
        values.put("ge", config.isGe());
        values.put("logicalDelete", table.getColumns().stream().anyMatch(c -> c.getName().equals("deleted")));
        values.put("titleJson", JsonUtil.getJson(title));
        values.put("menuName", title.replace("\\", "\\\\").replace("'", "''"));
        for (String id : List.of("menuId", "queryMenuId", "addMenuId", "editMenuId", "removeMenuId", "viewMenuId")) {
            values.put(id, SnowFlakeUtil.id());
        }
        columns = table.getColumns().stream().filter(c -> !inherited.contains(c.getName()))
                .map(GeneratorModel::column).toList();
        var visible = table.getColumns().stream().filter(c -> c.isPrimaryKey() ||
                (!inherited.contains(c.getName()) && !c.getName().equals(config.getTenantColumn())
                        && !Set.of("deleted", "password", "password_hash", "salt").contains(c.getName().toLowerCase(Locale.ROOT))))
                .toList();
        values.put("sqlColumns", visible.stream().map(GeneratorTable.Column::getName).collect(Collectors.joining(", ")));
        values.put("columnsJson", JsonUtil.getJson(visible.stream().map(c -> option(c, generated)).toList()));
    }

    String module() {
        return (String) values.get("servicePackage");
    }

    String render(String key, Map<String, String> templates) {
        String text = TemplateRenderer.render(key, templates.get(key), values, columns);
        if ("option".equals(key)) values.put("optionJson", text);
        return text;
    }

    private static Map<String, Object> column(GeneratorTable.Column field) {
        return Map.of("name", field.getName(), "propertyName", field.getPropertyName(),
                "javaType", field.getJavaType(), "comment", javaString(field.getComment()),
                "primaryKey", field.isPrimaryKey(), "autoIncrement", field.isAutoIncrement(),
                "nullable", field.isNullable(), "suffix", StringUtils.capitalize(field.getPropertyName()));
    }

    private static Map<String, Object> option(GeneratorTable.Column column, boolean generated) {
        Map<String, Object> field = new LinkedHashMap<>();
        field.put("prop", column.getPropertyName());
        field.put("label", StringUtils.hasText(column.getComment()) ? column.getComment() : column.getPropertyName());
        if (column.isPrimaryKey() && generated) {
            field.put("table", false);
            field.put("form", false);
            field.put("detail", false);
            return field;
        }
        if (!column.isNullable()) field.put("required", true);
        switch (column.getJavaType()) {
            case "java.lang.Integer", "java.lang.Double", "java.math.BigDecimal" -> field.put("type", "number");
            case "java.lang.Boolean" -> field.put("type", "switch");
            case "java.time.LocalDate", "java.time.LocalDateTime" -> {
                boolean date = column.getJavaType().endsWith("Date");
                field.put("type", date ? "date" : "datetime");
                field.put("props", Map.of("valueFormat", date ? "YYYY-MM-DD" : "YYYY-MM-DDTHH:mm:ss"));
            }
        }
        return field;
    }

    private static String javaString(String value) {
        return value.replace("\\", "\\\\").replace("\"", "\\\"").replace("\r", "\\r").replace("\n", "\\n");
    }
}
