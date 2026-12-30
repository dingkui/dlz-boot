package com.dlz.boot.base.config;

import com.dlz.kit.json.IUniversalVals;
import com.dlz.kit.json.JSONMap;
import com.dlz.kit.util.StringUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.core.env.Environment;

/** Application environment view. Use ParameterProvider for business parameters. */
@RequiredArgsConstructor
public class BootConfig implements IUniversalVals {
    private final Environment environment;
    private final JSONMap overrides = new JSONMap();

    public String getName() {
        return environment.getProperty("spring.application.name", "dlz");
    }

    public String getEnv() {
        return String.join(",", environment.getActiveProfiles());
    }

    @Override
    public Object getInfoObject() {
        return overrides;
    }

    @Override
    public Object getKeyVal(String key) {
        return StringUtils.getReplaceStr(key, name -> {
            Object value = overrides.getKeyVal(name);
            return value == null ? environment.getProperty(name) : value;
        }, 0);
    }
}
