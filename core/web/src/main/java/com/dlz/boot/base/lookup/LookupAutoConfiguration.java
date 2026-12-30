package com.dlz.boot.base.lookup;

import com.dlz.boot.base.config.BootConfig;
import com.dlz.boot.base.config.DlzProperties;
import org.springframework.core.env.Environment;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import java.util.Collections;

@AutoConfiguration
@EnableConfigurationProperties({LookupAutoConfiguration.Settings.class, LookupAutoConfiguration.Directory.class, DlzProperties.class})
public class LookupAutoConfiguration {
    @Bean
    @ConditionalOnMissingBean
    public BootConfig bootConfig(Environment environment) {
        return new BootConfig(environment);
    }

    @ConfigurationProperties("dlz.boot")
    public record Settings(Map<String, Map<String, String>> dictionaries, Map<String, String> parameters) {
        public Settings {
            dictionaries = dictionaries == null ? Map.of() : dictionaries;
            parameters = parameters == null ? Map.of() : parameters;
        }
    }

    @ConfigurationProperties("dlz.boot.directory")
    public record Directory(Map<Long, String> users, Map<Long, String> departments) {
        public Directory {
            users = users == null ? Map.of() : Map.copyOf(users);
            departments = departments == null ? Map.of() : Map.copyOf(departments);
        }
    }

    @Bean
    @ConditionalOnMissingBean
    public UserProvider configurationUsers(Directory directory) {
        return ids -> selectNames(directory.users(), ids);
    }

    @Bean
    @ConditionalOnMissingBean
    public DeptProvider configurationDepartments(Directory directory) {
        return ids -> selectNames(directory.departments(), ids);
    }

    private static Map<Long, String> selectNames(Map<Long, String> directory, Collection<Long> ids) {
        if (ids == null || ids.isEmpty() || directory.isEmpty()) {
            return Map.of();
        }
        var names = new LinkedHashMap<Long, String>();
        for (Long id : ids) {
            if (id != null && directory.containsKey(id)) {
                names.put(id, directory.get(id));
            }
        }
        return Collections.unmodifiableMap(names);
    }

    @Bean
    @ConditionalOnMissingBean
    public DictionaryProvider configurationDictionaries(Settings settings) {
        return code -> Collections.unmodifiableMap(settings.dictionaries().getOrDefault(code, Map.of()));
    }

    @Bean
    @ConditionalOnMissingBean
    public ParameterProvider configurationParameters(Settings settings) {
        return key -> Optional.ofNullable(settings.parameters().get(key));
    }
}
