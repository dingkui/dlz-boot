package com.dlz.boot.base.lookup;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/** 只读名称查询。列表页一次传入本页 ID，避免逐行调用。 */
@FunctionalInterface
public interface NameProvider {
    /** 返回找到的 ID 和名称。忽略空 ID、未知 ID 和重复项，空输入返回空表。 */
    Map<Long, String> names(Collection<Long> ids);

    default Optional<String> name(Long id) {
        return id == null ? Optional.empty() : Optional.ofNullable(names(List.of(id)).get(id));
    }
}
