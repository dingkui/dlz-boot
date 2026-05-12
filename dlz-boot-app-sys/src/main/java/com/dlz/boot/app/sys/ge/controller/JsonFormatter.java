package com.dlz.boot.app.sys.ge.controller;

import com.dlz.kit.exception.ValidateException;
import com.dlz.kit.json.JSONList;
import com.dlz.kit.json.JSONMap;
import com.dlz.kit.util.JacksonUtil;

import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class JsonFormatter {
    public static String formatJSON(Object data) {
        return formatJSON(data, 220);
    }
    public static String formatJSON(Object value, int maxLine) {
        if (value == null) {
            return "null";
        } else if (value instanceof Boolean || value instanceof Number) {
            return value.toString();
        } else if (value instanceof String) {
            String str = (String) value;
            if(JacksonUtil.isJsonObj(str)){
                value = new JSONMap(str);
            }else if(JacksonUtil.isJsonArray(str)){
                value = new JSONList(str);
            }
        } else if (value instanceof Collection || value instanceof Object[]) {
            value = new JSONList(value);
        } else {
            value = new JSONMap(value);
        }
        return formatValue(value, 0, maxLine);
    }
    public static String formatJSON(String data, int maxLine) {
        return formatValue(new JSONMap(data), 0, maxLine);
    }
    private static String formatValue(Object value, int indent, int maxLine) {
        if (value == null) {
            return "null";
        } else if (value instanceof Boolean || value instanceof Number) {
            return value.toString();
        } else if (value instanceof String) {
            return escapeString((String) value);
        } else if (value instanceof List) {
            return formatArray((List<?>) value, indent, maxLine);
        } else if (value instanceof Map) {
            return formatObject((Map<?, ?>) value, indent, maxLine);
        }
        throw new ValidateException("Unsupported data type: " + value.getClass());
    }

    private static String formatArray(List<?> list, int indent, int maxLine) {
        String compact = list.stream()
                .map(v -> formatValue(v, indent, maxLine))
                .collect(Collectors.joining(",", "[", "]"));

        if (compact.length() <= maxLine) {
            return compact;
        }

        String spaces = createIndent(indent + 1);
        String items = list.stream()
                .map(v -> "\n" + spaces + formatValue(v, indent + 1, maxLine))
                .collect(Collectors.joining(","));

        return "[" + items + "\n" + createIndent(indent) + "]";
    }

    private static String formatObject(Map<?, ?> map, int indent, int maxLine) {
        String compact = map.entrySet().stream()
                .map(e -> e.getKey() + ":" + formatValue(e.getValue(), indent, maxLine))
                .collect(Collectors.joining(",", "{", "}"));

        if (compact.length() <= maxLine) {
            return compact;
        }

        String spaces = createIndent(indent + 1);
        String entries = map.entrySet().stream()
                .map(e -> "\n" + spaces + e.getKey() + ":" + formatValue(e.getValue(), indent + 1, maxLine))
                .collect(Collectors.joining(","));

        return "{" + entries + "\n" + createIndent(indent) + "}";
    }

    private static String createIndent(int indent) {
        return String.join("", Collections.nCopies(indent, " "));
    }

    private static String escapeString(String s) {
        StringBuilder sb = new StringBuilder("\"");
        for (char c : s.toCharArray()) {
            switch (c) {
                case '"':  sb.append("\\\""); break;
                case '\\': sb.append("\\\\"); break;
                case '\b': sb.append("\\b");  break;
                case '\f': sb.append("\\f");  break;
                case '\n': sb.append("\\n");  break;
                case '\r': sb.append("\\r");  break;
                case '\t': sb.append("\\t");  break;
                default:   sb.append(c);      break;
            }
        }
        return sb.append("\"").toString();
    }
}