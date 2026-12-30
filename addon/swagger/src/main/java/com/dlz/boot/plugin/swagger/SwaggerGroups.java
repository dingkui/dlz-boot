package com.dlz.boot.plugin.swagger;

import org.springdoc.core.models.GroupedOpenApi;
import org.springframework.beans.factory.support.BeanDefinitionRegistry;
import org.springframework.beans.factory.support.RootBeanDefinition;
import org.springframework.boot.context.properties.bind.Binder;
import org.springframework.context.annotation.ImportBeanDefinitionRegistrar;
import org.springframework.core.env.Environment;
import org.springframework.core.type.AnnotationMetadata;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.Set;

/** 在 springdoc 判断是否启用多分组时，所有分组都必须已注册。 */
final class SwaggerGroups implements ImportBeanDefinitionRegistrar {
    private static final String GROUPS = "META-INF/dlz/swagger-groups";
    private final Environment environment;
    private final ClassLoader classLoader;

    SwaggerGroups(Environment environment, ClassLoader classLoader) {
        this.environment = environment;
        this.classLoader = classLoader;
    }

    @Override
    public void registerBeanDefinitions(AnnotationMetadata metadata, BeanDefinitionRegistry registry) {
        SwaggerProperties config = Binder.get(environment).bind("dlz.boot.swagger", SwaggerProperties.class)
                .orElseGet(SwaggerProperties::new);
        var groups = new LinkedHashMap<String, Set<String>>();
        var contributed = new LinkedHashSet<String>();
        try {
            var resources = classLoader.getResources(GROUPS);
            while (resources.hasMoreElements()) {
                var url = resources.nextElement();
                try (var lines = new BufferedReader(new InputStreamReader(url.openStream(), StandardCharsets.UTF_8))) {
                    String entry;
                    while ((entry = lines.readLine()) != null) {
                        if (!entry.isBlank() && !entry.stripLeading().startsWith("#")) {
                            contributed.add(addGroup(groups, entry, url.toString()));
                        }
                    }
                }
            }
        } catch (IOException failure) {
            throw new UncheckedIOException("无法读取 " + GROUPS, failure);
        }
        for (String entry : config.getDockers()) {
            addGroup(groups, entry, "dlz.boot.swagger.dockers");
        }
        if (config.getDockers().isEmpty()) {
            var business = groups.computeIfAbsent("业务接口", key -> new LinkedHashSet<>());
            contributed.removeAll(business);
            business.addAll(config.getBasePackages());
        }
        groups.forEach((name, packages) -> {
            var builder = GroupedOpenApi.builder().group(name);
            if (!packages.isEmpty()) builder.packagesToScan(packages.toArray(String[]::new));
            if (config.getBasePath().isEmpty()) builder.pathsToMatch("/**");
            else builder.pathsToMatch(config.getBasePath().toArray(String[]::new));
            if (!config.getExcludePath().isEmpty()) builder.pathsToExclude(config.getExcludePath().toArray(String[]::new));
            if (config.getDockers().isEmpty() && "业务接口".equals(name) && !contributed.isEmpty()) {
                builder.packagesToExclude(contributed.toArray(String[]::new));
            }
            registry.registerBeanDefinition("dlzSwaggerGroup." + name,
                    new RootBeanDefinition(GroupedOpenApi.class, builder::build));
        });
    }

    private static String addGroup(LinkedHashMap<String, Set<String>> groups, String entry, String source) {
        String[] parts = entry.strip().split("\\s+", 2);
        if (parts.length != 2 || parts[1].matches(".*[/#?].*")) {
            throw new IllegalArgumentException(source + " 格式应为“包名 分组名”，分组名不能含 / # ?");
        }
        groups.computeIfAbsent(parts[1], key -> new LinkedHashSet<>()).add(parts[0]);
        return parts[0];
    }
}
