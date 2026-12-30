package com.dlz.example;

import com.dlz.boot.base.auth.CurrentUser;
import com.dlz.boot.base.auth.model.TokenUser;
import com.dlz.boot.base.lookup.DeptProvider;
import com.dlz.boot.base.lookup.DictionaryProvider;
import com.dlz.boot.base.lookup.ParameterProvider;
import com.dlz.boot.base.lookup.UserProvider;
import com.dlz.example.app.demo.controller.ProfileController;
import com.dlz.example.config.DemoDatabaseConfiguration;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.zaxxer.hikari.HikariDataSource;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.ConfigDataApplicationContextInitializer;
import org.springframework.boot.test.context.runner.WebApplicationContextRunner;
import org.springframework.context.ApplicationContext;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.servlet.mvc.method.annotation.RequestMappingHandlerMapping;
import org.springframework.web.util.ServletRequestPathUtils;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class DemoApplicationTest {
    private static final String HEADER = "jwt-auth";
    private static final String TASKS = "/demo/tasks";
    private static final String CODES = "/ge/code/list";

    @Test
    void profileWithoutDirectoryUsesSessionNameAndNoDepartments() {
        var principal = new TokenUser();
        principal.setUserId(42L);
        principal.setName("本地用户");
        var current = new CurrentUser(() -> principal, user -> List.of(), (user, permission) -> false);
        var controller = new ProfileController(current, ids -> Map.of(), ids -> Map.of());
        assertThat(controller.me().getData()).isEqualTo(new ProfileController.Profile("本地用户", List.of()));
    }

    @Test
    void defaultDemoRejectsExternalDatabase() {
        new WebApplicationContextRunner().withUserConfiguration(DemoDatabaseConfiguration.class)
                .withPropertyValues("server.address=127.0.0.1", "spring.datasource.url=jdbc:sqlite:forbidden.db")
                .run(context -> {
                    assertThat(context).hasFailed();
                    assertThat(context.getStartupFailure()).hasRootCauseMessage("crud-demo requires loopback and in-memory SQLite");
                });
    }

    @Test
    void dockerProfileUsesEmbeddedSqliteOnly() {
        var docker = new WebApplicationContextRunner()
                .withUserConfiguration(DemoDatabaseConfiguration.class)
                .withInitializer(new ConfigDataApplicationContextInitializer())
                .withPropertyValues("spring.profiles.active=docker");
        docker.run(context -> {
            assertThat(context).hasNotFailed();
            assertThat(context.getEnvironment().getProperty("server.address")).isEqualTo("0.0.0.0");
            assertThat(context.getEnvironment().getProperty("server.port")).isEqualTo("8080");
            var pool = context.getBean(HikariDataSource.class);
            assertThat(pool.getMaximumPoolSize()).isEqualTo(1);
            try (var connection = pool.getConnection()) {
                assertThat(connection.getMetaData().getURL()).isEqualTo("jdbc:sqlite::memory:");
            }
        });
        docker.withPropertyValues("spring.datasource.url=jdbc:sqlite:forbidden.db").run(context -> {
            assertThat(context).hasFailed();
            assertThat(context.getStartupFailure())
                    .hasRootCauseMessage("docker requires container binding and in-memory SQLite");
        });
        docker.withPropertyValues("spring.profiles.active=docker,crud-demo").run(context -> {
            assertThat(context).hasFailed();
            assertThat(context.getStartupFailure()).hasRootCauseMessage("docker and crud-demo cannot be combined");
        });
    }

    @Test
    void demoIncludesSysOpenApiAndTasks() {
        new WebApplicationContextRunner().withUserConfiguration(DemoApplication.class)
                .withInitializer(new ConfigDataApplicationContextInitializer())
                .run(context -> {
                    assertThat(context).hasNotFailed();
                    String major = System.getProperty("dlz.test.boot-major", org.springframework.boot.SpringBootVersion.getVersion().split("[.]")[0]);
                    assertThat(context.getEnvironment().getProperty("spring.application.name")).isEqualTo("dlz-boot" + major + "-demo");
                    assertThat(context.getEnvironment().getProperty("server.port")).isEqualTo("1870" + major);
                    assertThat(org.springframework.boot.SpringBootVersion.getVersion()).startsWith(major + ".");
                    verifyLookups(context);
                    MockMvc mvc = MockMvcBuilders.webAppContextSetup(context).build();
                    mvc.perform(get("/index.html")).andExpect(status().isOk())
                            .andExpect(content().string(org.hamcrest.Matchers.containsString("DLZ Boot " + major)))
                            .andExpect(content().string(org.hamcrest.Matchers.containsString(
                                    "Spring Boot " + org.springframework.boot.SpringBootVersion.getVersion())));
                    mvc.perform(get("/tasks.js")).andExpect(status().isOk());
                    mvc.perform(get("/test/t")).andExpect(status().isOk());
                    mvc.perform(get("/test/page")).andExpect(status().isOk())
                            .andExpect(jsonPath("$.data.records.length()").value(2));
                    mvc.perform(get("/doc.html")).andExpect(status().isOk())
                            .andExpect(content().string(org.hamcrest.Matchers.containsString("webjars/js/")));
                    mvc.perform(get("/v3/api-docs/swagger-config")).andExpect(status().isOk())
                            .andExpect(jsonPath("$.urls[*].name", org.hamcrest.Matchers.containsInAnyOrder(
                                    "系统模块", "业务示例")));
                    mvc.perform(get("/v3/api-docs/{group}", "系统模块")).andExpect(status().isOk())
                            .andExpect(jsonPath("$.paths['/ma-auth/token'].post.summary").value("获取认证令牌"))
                            .andExpect(jsonPath("$.paths['/ma-auth/token'].post.tags[0]").value("授权接口"))
                            .andExpect(jsonPath("$.paths['/ma-auth/token'].post.requestBody.content"
                                    + "['application/x-www-form-urlencoded'].schema.properties.password.format").value("password"))
                            .andExpect(jsonPath("$.paths['/ma-system/menu/routes'].get.summary").value("前端菜单数据"))
                            .andExpect(jsonPath("$.paths['/ma-system/menu/routes'].get.tags[0]").value("菜单"))
                            .andExpect(jsonPath("$.paths['/ma-auth/token'].post.security").doesNotExist())
                            .andExpect(jsonPath("$.paths['/ma-system/menu/routes'].get.security[0]['jwt-auth']").isArray())
                            .andExpect(jsonPath("$.paths['/demo/tasks/list']").doesNotExist());
                    mvc.perform(get("/v3/api-docs/{group}", "业务示例")).andExpect(status().isOk())
                            .andExpect(jsonPath("$.info.title").value("DLZ Boot " + major + " Demo"))
                            .andExpect(jsonPath("$.components.securitySchemes['jwt-auth'].name").value("jwt-auth"))
                            .andExpect(jsonPath("$.components.securitySchemes['jwt-auth'].in").value("header"))
                            .andExpect(jsonPath("$.paths['/demo/tasks/list'].get.summary").value("分页查询待办"))
                            .andExpect(jsonPath("$.paths['/demo/tasks/list'].get.security[0]['jwt-auth']").isArray())
                            .andExpect(jsonPath("$.paths['/demo/me'].get.security[0]['jwt-auth']").isArray())
                            .andExpect(jsonPath("$.paths['/test/t'].get.security").doesNotExist())
                            .andExpect(jsonPath("$.paths['/ma-auth/token']").doesNotExist());
                    mvc.perform(get("/v3/api-docs")).andExpect(status().isOk())
                            .andExpect(jsonPath("$.openapi").exists())
                            .andExpect(jsonPath("$.paths['/ge/code/list']").doesNotExist())
                            .andExpect(jsonPath("$.paths['/demo/tasks/list'].get.security[0]['jwt-auth']").isArray())
                            .andExpect(jsonPath("$.paths['/test/page'].get").exists())
                            .andExpect(jsonPath("$.paths['/demo/tasks/list'].get").exists());
                    for (String path : new String[]{"/test/t2", "/demo/me", TASKS, CODES, "/ma-system/menu/routes"}) {
                        mvc.perform(get(path)).andExpect(status().isUnauthorized());
                    }

                    var mappings = context.getBean("requestMappingHandlerMapping", RequestMappingHandlerMapping.class);
                    var gePaths = mappings.getHandlerMethods().keySet().stream()
                            .flatMap(mapping -> mapping.getPatternValues().stream())
                            .filter(path -> path.startsWith("/ge/")).toList();
                    assertThat(gePaths).containsExactly(CODES);
                    // 直接检查请求映射，确保不存在能处理这些管理请求的通用路由。
                    for (var request : List.of(new MockHttpServletRequest("POST", "/ge/code/gen"),
                            new MockHttpServletRequest("GET", "/ge/code/template/list"))) {
                        ServletRequestPathUtils.parseAndCache(request);
                        assertThat(mappings.getHandler(request)).as(request.getRequestURI()).isNull();
                    }

                    String reader = login(mvc, "devreader", "DemoRead!83");
                    mvc.perform(get("/demo/me").param("userId", "1001").header(HEADER, reader))
                            .andExpect(status().isOk())
                            .andExpect(jsonPath("$.data.name").value("只读成员"))
                            .andExpect(jsonPath("$.data.departments", org.hamcrest.Matchers.contains("运营部")))
                            .andExpect(jsonPath("$.data.password").doesNotExist());
                    mvc.perform(get(TASKS).header(HEADER, reader)).andExpect(status().isOk())
                            .andExpect(jsonPath("$.data.total").value(2));
                    mvc.perform(post(TASKS + "/save").header(HEADER, reader)
                            .contentType(MediaType.APPLICATION_JSON).content("{\"title\":\"禁止写入\"}"))
                            .andExpect(status().isForbidden());
                    mvc.perform(get(CODES).header(HEADER, reader)).andExpect(status().isForbidden());

                    String admin = login(mvc, "devadmin", "DemoOnly!83");
                    mvc.perform(get("/demo/me").header(HEADER, admin)).andExpect(status().isOk())
                            .andExpect(jsonPath("$.data.name").value("演示管理员"))
                            .andExpect(jsonPath("$.data.departments", org.hamcrest.Matchers.contains("研发部", "运营部")));
                    mvc.perform(get("/test/t2").header(HEADER, admin)).andExpect(status().isOk());
                    mvc.perform(get("/ma-system/menu/routes").header(HEADER, admin))
                            .andExpect(status().isOk()).andExpect(jsonPath("$.data[0].children.length()").value(2));
                    mvc.perform(get(CODES).header(HEADER, admin))
                            .andExpect(status().isOk()).andExpect(jsonPath("$.data.records[0].tableName").value("demo_task"));
                    verifyTasks(mvc, admin);
                    mvc.perform(get("/ma-auth/logout").header(HEADER, admin)).andExpect(status().isOk());
                    mvc.perform(get(TASKS).header(HEADER, admin)).andExpect(status().isUnauthorized());
                });
    }

    private static void verifyLookups(ApplicationContext context) {
        var users = context.getBean(UserProvider.class);
        var departments = context.getBean(DeptProvider.class);
        assertThat(users.names(List.of(1001L, 1002L, 1001L, 9999L)))
                .containsExactlyInAnyOrderEntriesOf(Map.of(1001L, "演示管理员", 1002L, "只读成员"));
        assertThat(users.name(1002L)).contains("只读成员");
        assertThat(users.name(9999L)).isEmpty();
        assertThat(departments.names(List.of(102L, 101L, 102L, 9999L)))
                .containsExactlyInAnyOrderEntriesOf(Map.of(101L, "研发部", 102L, "运营部"));
        assertThat(departments.name(101L)).contains("研发部");
        assertThat(departments.name(9999L)).isEmpty();
        var dictionaries = context.getBean(DictionaryProvider.class);
        assertThat(dictionaries.entries("yes_no")).containsExactlyInAnyOrderEntriesOf(Map.of("0", "否", "1", "是"));
        assertThat(dictionaries.find("task_state", "1")).contains("已完成");
        assertThat(dictionaries.entries("missing")).isEmpty();
        assertThat(context.getBean(ParameterProvider.class).find("demo.title")).contains("团队待办");
    }

    private static String login(MockMvc mvc, String account, String password) throws Exception {
        String response = mvc.perform(post("/ma-auth/token").param("grant_type", "password")
                        .param("username", account).param("password", password))
                .andExpect(status().isOk()).andExpect(jsonPath("$.account").value(account))
                .andExpect(jsonPath("$.infos.access_token").isNotEmpty())
                .andReturn().getResponse().getContentAsString();
        return "bearer " + new ObjectMapper().readTree(response).at("/infos/access_token").asText();
    }

    private static void verifyTasks(MockMvc mvc, String token) throws Exception {
        mvc.perform(post(TASKS + "/save").header(HEADER, token)
                        .contentType(MediaType.APPLICATION_JSON).content("{\"title\":\"  \"}"))
                .andExpect(jsonPath("$.success").value(false));
        mvc.perform(post(TASKS + "/save").header(HEADER, token)
                        .contentType(MediaType.APPLICATION_JSON).content("{\"title\":\"审核资料\"}"))
                .andExpect(jsonPath("$.data.id").value(3));
        mvc.perform(post(TASKS + "/update").header(HEADER, token).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"id\":3,\"title\":\"资料已审核\",\"done\":true}"))
                .andExpect(jsonPath("$.success").value(true));
        mvc.perform(get(TASKS + "/detail").param("id", "3").header(HEADER, token))
                .andExpect(jsonPath("$.data.done").value(true));
        mvc.perform(get(TASKS + "/list").param("_like_title", "审核").param("done", "true").header(HEADER, token))
                .andExpect(jsonPath("$.data.total").value(1));
        mvc.perform(post(TASKS + "/remove").param("ids", "3").header(HEADER, token))
                .andExpect(jsonPath("$.success").value(true));
        mvc.perform(get(TASKS + "/detail").param("id", "3").header(HEADER, token))
                .andExpect(jsonPath("$.success").value(false));
    }
}
