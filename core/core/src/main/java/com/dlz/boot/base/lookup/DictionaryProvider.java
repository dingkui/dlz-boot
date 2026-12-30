package com.dlz.boot.base.lookup;

import java.util.Map;
import java.util.Optional;

/** 字典编码对应的键和值。未知字典返回空集合。 */
@FunctionalInterface
public interface DictionaryProvider {
    Map<String, String> entries(String code);

    default Optional<String> find(String code, String key) {
        return Optional.ofNullable(entries(code).get(key));
    }
}
