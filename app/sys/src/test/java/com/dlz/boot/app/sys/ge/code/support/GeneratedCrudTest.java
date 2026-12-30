package com.dlz.boot.app.sys.ge.code.support;

import com.dlz.boot.base.auth.SessionUserExtractor;
import com.dlz.boot.base.auth.model.TokenUser;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.test.context.runner.WebApplicationContextRunner;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.ClassPathResource;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DriverManagerDataSource;
import org.springframework.jdbc.datasource.init.ResourceDatabasePopulator;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.util.ClassUtils;

import javax.tools.ToolProvider;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class GeneratedCrudTest {
    private static final String API = "/dlz-device/asset";

    @Configuration(proxyBeanMethods = false)
    @EnableAutoConfiguration(exclude = {com.dlz.boot.base.config.SysAutoConfiguration.class,
            com.dlz.boot.app.comm.lookup.SysLookupAutoConfiguration.class,
            com.dlz.boot.app.comm.secure.config.DlzSecureConfiguration.class})
    static class App {}

    @Test
    void generatedSourcesCompileAndServeCrudWithoutSysOrMappers(@TempDir Path root) throws Exception {
        assertThat(ClassUtils.isPresent("com.baomidou.mybatisplus.generator.FastAutoGenerator", getClass().getClassLoader())).isFalse();
        assertThat(ClassUtils.isPresent("com.baomidou.mybatisplus.core.mapper.BaseMapper", getClass().getClassLoader())).isFalse();
        String url = "jdbc:sqlite:" + root.resolve("assets.db");
        var source = new DriverManagerDataSource(url);
        new ResourceDatabasePopulator(new ClassPathResource("db/code-templates.sql")).execute(source);
        var jdbc = new JdbcTemplate(source);
        jdbc.execute("CREATE TABLE demo_asset (id INTEGER PRIMARY KEY AUTOINCREMENT, asset_name VARCHAR(200), amount INTEGER)");

        var generator = new DlzCodeGenerator();
        generator.setTemplateDataSource(source);
        generator.setGe(true);
        generator.setUrl(url);
        generator.setDriverName("org.sqlite.JDBC");
        generator.setCodeName("资产");
        generator.setServiceName("dlz-device");
        generator.setHasServiceName(true);
        generator.setPackageName("com.example.gen");
        generator.setTablePrefix(new String[]{"demo_"});
        generator.setIncludeTables(new String[]{"demo_asset"});
        generator.setHasSuperEntity(false);

        // 同一个生成器应在每次生成时重新读取当前模板。
        String original = jdbc.queryForObject("SELECT content FROM sys_code_template WHERE template_key = 'entity'", String.class);
        String update = "UPDATE sys_code_template SET content = ? WHERE template_key = 'entity'";
        assertThat(jdbc.update(update, "// custom v1\n" + original)).isOne();
        generateAndCompile(generator, root.resolve("plain"), false, "// custom v1");
        assertThat(jdbc.update(update, "// custom v2\n" + original)).isOne();
        Path classes = generateAndCompile(generator, root.resolve("wrapped"), true, "// custom v2");

        try (var loader = new URLClassLoader(new URL[]{classes.toUri().toURL()}, getClass().getClassLoader())) {
            new WebApplicationContextRunner().withClassLoader(loader)
                    .withUserConfiguration(App.class, loader.loadClass("com.example.gen.controller.AssetController"))
                    .withPropertyValues("spring.datasource.url=" + url, "spring.datasource.hikari.maximum-pool-size=1")
                    .run(context -> {
                        assertThat(context).hasNotFailed();
                        var mvc = MockMvcBuilders.webAppContextSetup(context).build();
                        var user = new TokenUser();
                        user.setUserId(9L);
                        user.setPermission(List.of("asset_view", "asset_add", "asset_edit", "asset_delete"));
                        String key = SessionUserExtractor.SESSION_USER;

                        mvc.perform(get(API + "/list")).andExpect(status().isUnauthorized());
                        mvc.perform(post(API + "/save").sessionAttr(key, user).contentType(MediaType.APPLICATION_JSON)
                                        .content("{\"assetName\":\"desk\",\"amount\":1}"))
                                .andExpect(status().isOk()).andExpect(jsonPath("$.success").value(true));
                        mvc.perform(get(API + "/detail").param("id", "1").sessionAttr(key, user))
                                .andExpect(status().isOk()).andExpect(jsonPath("$.data.assetName").value("desk"));
                        mvc.perform(post(API + "/update").sessionAttr(key, user).contentType(MediaType.APPLICATION_JSON)
                                        .content("{\"id\":1,\"assetName\":\"lamp\",\"amount\":2}"))
                                .andExpect(status().isOk()).andExpect(jsonPath("$.success").value(true));
                        mvc.perform(get(API + "/list").sessionAttr(key, user).param("current", "1").param("size", "10"))
                                .andExpect(status().isOk()).andExpect(jsonPath("$.data.records[0].assetName").value("lamp"))
                                .andExpect(jsonPath("$.data.records[0].amount").value(2));
                        mvc.perform(post(API + "/remove").sessionAttr(key, user).param("ids", "1"))
                                .andExpect(status().isOk()).andExpect(jsonPath("$.success").value(true));
                        assertThat(context.getBean(JdbcTemplate.class)
                                .queryForObject("SELECT COUNT(*) FROM demo_asset", Integer.class)).isZero();
                    });
        }
    }

    private static Path generateAndCompile(DlzCodeGenerator generator, Path project, boolean wrapped,
                                           String templateMarker) throws Exception {
        generator.setPackageDir(project.toString());
        generator.setHasWrapper(wrapped);
        generator.setGenerateSysMenu(wrapped);
        if (wrapped) {
            generator.setPackageWebDir(project.toString());
        }
        generator.run();

        Path sources = project.resolve("src/main/java");
        Path base = sources.resolve("com/example/gen");
        assertThat(Files.readString(base.resolve("entity/Asset.java"))).startsWith(templateMarker).contains("import lombok.");
        assertThat(base.resolve("controller/AssetController.java")).isRegularFile();
        assertThat(base.resolve("service")).doesNotExist();
        assertThat(base.resolve("dto")).doesNotExist();
        assertThat(Files.exists(base.resolve("vo/AssetVO.java"))).isEqualTo(wrapped);
        assertThat(Files.exists(base.resolve("wrapper/AssetWrapper.java"))).isEqualTo(wrapped);
        assertThat(Files.exists(sources.resolve("sql/asset.menu.sql"))).isEqualTo(wrapped);
        assertThat(project.resolve("src/api/device/asset.js")).doesNotExist();
        Path views = project.resolve("src/views/device");
        assertThat(Files.exists(views.resolve("asset.vue"))).isEqualTo(wrapped);
        assertThat(Files.exists(views.resolve("asset.option.json"))).isEqualTo(wrapped);
        if (wrapped) {
            assertThat(Files.readString(views.resolve("asset.vue"))).contains("DlzCrud");
            var option = new ObjectMapper().enable(DeserializationFeature.FAIL_ON_TRAILING_TOKENS)
                    .readTree(Files.readString(views.resolve("asset.option.json")));
            assertThat(option.path("ge").asText()).isEqualTo("dlz-device/asset");
            assertThat(option.path("column").isArray()).isTrue();
            assertThat(option.path("column").findValuesAsText("prop")).contains("assetName");
            assertThat(Files.readString(project.resolve("src/main/resources/sql/generated/asset.list.sql")))
                    .contains("demo_asset");
            assertThat(Files.readString(sources.resolve("sql/asset.menu.sql")))
                    .contains("asset_page", "asset_view", "asset_add", "asset_edit", "asset_delete",
                            "/ge/dlz-device/asset", "资产");
        }

        Path classes = Files.createDirectories(project.resolve("classes"));
        String classpath = System.getProperty("surefire.test.class.path", System.getProperty("java.class.path"));
        var args = new ArrayList<>(List.of("-encoding", "UTF-8", "-parameters",
                "-processor", "lombok.launch.AnnotationProcessorHider$AnnotationProcessor",
                "-classpath", classpath, "-d", classes.toString()));
        try (var files = Files.walk(sources)) {
            for (Path source : files.filter(Files::isRegularFile).toList()) {
                assertThat(source.getFileName().toString()).doesNotEndWith("Mapper.java").doesNotEndWith(".xml");
                if (source.toString().endsWith(".java")) {
                    assertThat(Files.readString(source)).doesNotContain("com.baomidou", "org.apache.ibatis");
                    args.add(source.toString());
                }
            }
        }
        assertThat(ToolProvider.getSystemJavaCompiler().run(null, null, null, args.toArray(String[]::new))).isZero();
        return classes;
    }
}
