package com.dlz.boot.app.comm.lookup;

import com.dlz.boot.app.sys.system.cache.SysCacheEnums;
import com.dlz.db.DB;
import com.dlz.kit.fn.DlzFn;

import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/** 单查按 ID 缓存名称。列表按批查询两列，避免逐行访问 Redis 或缓存任意 ID 组合。 */
record SysNames<T>(SysCacheEnums cache, Class<T> type, DlzFn<T, Long> id,
                   DlzFn<T, String> name, DlzFn<T, Integer> deleted) {
    private static final int BATCH_SIZE = 500;

    Map<Long, String> names(Collection<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return Map.of();
        }
        List<Long> keys = ids.stream().filter(Objects::nonNull).distinct().toList();
        if (keys.size() == 1) {
            Long key = keys.get(0);
            String value = cache.get("displayName:" + key, String.class, () -> load(keys).get(key));
            return value == null ? Map.of() : Map.of(key, value);
        }
        return Map.copyOf(load(keys));
    }

    private Map<Long, String> load(List<Long> keys) {
        Map<Long, String> result = new HashMap<>();
        for (int start = 0; start < keys.size(); start += BATCH_SIZE) {
            List<Long> batch = keys.subList(start, Math.min(start + BATCH_SIZE, keys.size()));
            List<T> rows = DB.pojo.selectWrapper(type, id, name)
                    .in(id, batch).eq(deleted, 0).queryBeanList();
            for (T row : rows) {
                String value = name.apply(row);
                if (value != null && !value.isBlank()) {
                    result.put(id.apply(row), value);
                }
            }
        }
        return result;
    }
}
