package com.dlz.boot.app.sys.ge.code.support;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** 只解析显式提供的文本、布尔条件和单层字段循环。没有脚本、表达式求值和文件访问。 */
public final class TemplateRenderer {
    public static final Set<String> KEYS = Set.of("entity", "controller", "vo", "wrapper", "option", "crud", "sql", "menu");
    private static final Set<String> TEXT = Set.of("packageName", "entity", "entityKey", "view", "apiPath",
            "tableName", "tableComment", "pkProperty", "pkType", "pkSuffix", "validationPackage", "codeName",
            "serviceName", "servicePackage", "titleJson", "columnsJson", "sqlColumns", "pkName", "optionJson",
            "menuId", "queryMenuId", "viewMenuId", "addMenuId", "editMenuId", "removeMenuId", "menuName");
    private static final Set<String> FLAGS = Set.of("hasWrapper", "hasSuperEntity", "generatedKey", "ge", "logicalDelete");
    private static final Set<String> FIELD_TEXT = Set.of("name", "propertyName", "javaType", "comment", "suffix");
    private static final Set<String> FIELD_FLAGS = Set.of("primaryKey", "autoIncrement", "nullable");

    private TemplateRenderer() {}

    public static void validate(String key, String content) {
        parse(key, content);
    }

    // 匹配的结束位置保存在开始标记上。即便条件为假，也先校验整个模板。
    private static final class Token {
        final char type;
        final String value;
        int end;

        Token(char type, String value) {
            this.type = type;
            this.value = value;
        }
    }

    private static List<Token> parse(String key, String content) {
        if (key == null || !KEYS.contains(key)) throw new IllegalArgumentException("未知模板 " + key);
        if (content == null || content.isBlank() || content.length() > 65535) {
            throw new IllegalArgumentException("模板不能为空或超过 65535 个字符");
        }
        List<Token> tokens = new ArrayList<>();
        Deque<Token> stack = new ArrayDeque<>();
        boolean columns = false;
        for (int start = 0; start < content.length();) {
            int open = content.indexOf("{{", start);
            if (open < 0) {
                tokens.add(new Token('=', content.substring(start)));
                break;
            }
            if (open > start) tokens.add(new Token('=', content.substring(start, open)));
            int close = content.indexOf("}}", open + 2);
            if (close < 0) throw new IllegalArgumentException("模板缺少 }}");
            String tag = content.substring(open + 2, close).trim();
            start = close + 2;
            if (tag.isEmpty()) throw new IllegalArgumentException("空模板标记");
            char type = tag.charAt(0);
            if (type == '/') {
                String name = tag.substring(1);
                if (stack.isEmpty() || !stack.peek().value.equals(name)) {
                    throw new IllegalArgumentException("未匹配的结束标记 " + tag);
                }
                stack.pop().end = tokens.size();
                if (name.equals("entityColumns")) columns = false;
                tokens.add(new Token('/', name));
            } else if (type == '#' || type == '^') {
                String name = tag.substring(1);
                if (stack.size() >= 16) throw new IllegalArgumentException("模板嵌套过深");
                if (name.equals("entityColumns") && type == '#' && !columns) {
                    columns = true;
                } else if (!FLAGS.contains(name) && !(columns && FIELD_FLAGS.contains(name))) {
                    throw new IllegalArgumentException("未知模板条件 " + tag);
                }
                Token token = new Token(type, name);
                stack.push(token);
                tokens.add(token);
            } else if (TEXT.contains(tag) || (columns && FIELD_TEXT.contains(tag))) {
                tokens.add(new Token('$', tag));
            } else {
                throw new IllegalArgumentException("未知模板变量 " + tag);
            }
        }
        if (!stack.isEmpty()) throw new IllegalArgumentException("模板缺少结束标记 " + stack.peek().value);
        return tokens;
    }

    static String render(String key, String content, Map<String, Object> data,
                         List<Map<String, Object>> columns) {
        List<Token> tokens = parse(key, content);
        StringBuilder output = new StringBuilder();
        append(tokens, 0, tokens.size(), data, columns, Map.of(), output);
        return output.toString();
    }

    private static void append(List<Token> tokens, int start, int end, Map<String, Object> data,
                               List<Map<String, Object>> columns, Map<String, Object> field, StringBuilder output) {
        for (int i = start; i < end; i++) {
            Token token = tokens.get(i);
            if (token.type == '=') {
                output.append(token.value);
            } else if (token.value.equals("entityColumns")) {
                for (var column : columns) append(tokens, i + 1, token.end, data, columns, column, output);
                i = token.end;
            } else {
                Object value = field.getOrDefault(token.value, data.get(token.value));
                if (value == null) throw new IllegalArgumentException("缺少模板数据 " + token.value);
                if (token.type == '$') {
                    output.append(value);
                } else {
                    if (Boolean.TRUE.equals(value) == (token.type == '#')) {
                        append(tokens, i + 1, token.end, data, columns, field, output);
                    }
                    i = token.end;
                }
            }
            if (output.length() > 4_000_000) throw new IllegalArgumentException("模板输出过大");
        }
    }
}
