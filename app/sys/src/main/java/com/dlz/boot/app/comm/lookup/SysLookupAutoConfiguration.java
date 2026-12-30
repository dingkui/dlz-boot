package com.dlz.boot.app.comm.lookup;

import com.dlz.boot.app.sys.system.cache.DictCache;
import com.dlz.boot.app.sys.system.cache.ParamCache;
import com.dlz.boot.app.sys.system.cache.SysCacheEnums;
import com.dlz.boot.app.sys.system.entity.Dept;
import com.dlz.boot.app.sys.system.entity.User;
import com.dlz.boot.base.lookup.DeptProvider;
import com.dlz.boot.base.lookup.DictionaryProvider;
import com.dlz.boot.base.lookup.LookupAutoConfiguration;
import com.dlz.boot.base.lookup.ParameterProvider;
import com.dlz.boot.base.lookup.UserProvider;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnWebApplication;
import org.springframework.context.annotation.Bean;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Optional;

/** 宿主可逐项覆盖。SYS 只向业务应用提供只读契约，数据维护仍由 SYS 负责。 */
@AutoConfiguration(before = LookupAutoConfiguration.class)
@ConditionalOnWebApplication(type = ConditionalOnWebApplication.Type.SERVLET)
public class SysLookupAutoConfiguration {
    @Bean
    @ConditionalOnMissingBean
    public UserProvider sysUsers() {
        return new SysNames<>(SysCacheEnums.USER, User.class, User::getId, User::getName, User::getDeleted)::names;
    }

    @Bean
    @ConditionalOnMissingBean
    public DeptProvider sysDepartments() {
        return new SysNames<>(SysCacheEnums.DEPT, Dept.class, Dept::getId, Dept::getDeptName, Dept::getDeleted)::names;
    }

    @Bean
    @ConditionalOnMissingBean
    public DictionaryProvider sysDictionaries() {
        return code -> {
            var entries = new LinkedHashMap<String, String>();
            DictCache.getList(code).forEach(item -> entries.put(item.getDictKey(), item.getDictValue()));
            return Collections.unmodifiableMap(entries);
        };
    }

    @Bean
    @ConditionalOnMissingBean
    public ParameterProvider sysParameters() {
        return key -> Optional.ofNullable(ParamCache.getStr(key, null));
    }
}
