package com.dlz.boot.app.sys.ge.code;

import com.dlz.boot.app.sys.ge.code.support.TemplateRenderer;
import com.dlz.boot.base.auth.SessionUserExtractor;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import com.dlz.boot.base.auth.constant.RoleConstant;
import com.dlz.boot.base.auth.model.TokenUser;
import com.dlz.boot.base.auth.util.ITokenUserExtractor;
import com.dlz.boot.base.config.filter.DlzRequestFilter;
import com.dlz.boot.base.config.filter.RequestProperties;
import com.dlz.boot.base.config.filter.XssProperties;
import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.test.context.runner.WebApplicationContextRunner;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.ClassPathResource;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.init.ResourceDatabasePopulator;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class CodeApplicationTest {
    @Configuration(proxyBeanMethods = false)
    @EnableAutoConfiguration(exclude = {com.dlz.boot.base.config.SysAutoConfiguration.class,
            com.dlz.boot.app.comm.lookup.SysLookupAutoConfiguration.class,
            com.dlz.boot.app.comm.secure.config.DlzSecureConfiguration.class})
    static class App {}

    @Test
    void codeManagementUsesAdminSessionAndOwnTables() {
        new WebApplicationContextRunner().withUserConfiguration(App.class)
                .withPropertyValues("dlz.boot.app.code.enabled=true", "spring.datasource.url=jdbc:sqlite::memory:",
                        "spring.datasource.hikari.maximum-pool-size=1",
                        "dlz.boot.request.enabled=true", "dlz.boot.xss.enabled=true",
                        "dlz.boot.request.skip-url[0]=/existing/skip",
                        "dlz.boot.secure.skip-url[0]=/ge/code/**")
                .run(context -> {
                    assertThat(context).hasNotFailed().hasSingleBean(CodeAutoConfiguration.class)
                            .hasSingleBean(CodeController.class).hasSingleBean(DatasourceController.class)
                            .hasSingleBean(TemplateController.class);
                    assertThat(context.getBean(ITokenUserExtractor.class)).isInstanceOf(SessionUserExtractor.class);
                    var jdbc = context.getBean(JdbcTemplate.class);
                    new ResourceDatabasePopulator(new ClassPathResource("db/code-sqlite.sql"),
                            new ClassPathResource("db/code-templates.sql"))
                            .execute(jdbc.getDataSource());
                    jdbc.update("INSERT INTO sys_code(id, table_name) VALUES (1, 'task')");
                    jdbc.update("INSERT INTO sys_datasource(id, name, password) VALUES (2, 'local', 'private')");

                    var request = context.getBean(RequestProperties.class);
                    assertThat(request.getSkipUrl()).contains("/existing/skip", "/ge/code/template/submit")
                            .doesNotContain("/ge/code/**", "/ge/code/template/**");
                    var mvc = MockMvcBuilders.webAppContextSetup(context)
                            .addFilter(new DlzRequestFilter(request, context.getBean(XssProperties.class)),
                                    "/ge/code/template/submit").build();
                    var reader = new TokenUser();
                    reader.setRoles(List.of("reader"));
                    var admin = new TokenUser();
                    admin.setRoles(List.of(RoleConstant.ADMINISTRATOR));
                    String key = SessionUserExtractor.SESSION_USER;
                    String codes = "/ge/code/list";
                    String sources = "/ge/code/datasource/select";
                    for (String path : List.of(codes, sources, "/ge/code/template/list",
                            "/ge/code/template/detail?templateKey=entity")) {
                        mvc.perform(get(path)).andExpect(status().isUnauthorized());
                        mvc.perform(get(path).sessionAttr(key, reader)).andExpect(status().isForbidden());
                    }
                    mvc.perform(get(codes).sessionAttr(key, admin)).andExpect(status().isOk())
                            .andExpect(jsonPath("$.data.records[0].tableName").value("task"));
                    mvc.perform(get(sources).sessionAttr(key, admin)).andExpect(status().isOk())
                            .andExpect(jsonPath("$.data[0].name").value("local"))
                            .andExpect(jsonPath("$.data[0].password").doesNotExist());
                    jdbc.execute("CREATE TABLE demo_asset(id INTEGER PRIMARY KEY AUTOINCREMENT, asset_name TEXT)");
                    jdbc.update("INSERT INTO sys_code(id, service_name, table_name, code_name) VALUES (7, 'demo', 'demo_asset', '资产')");
                    String generate = "/ge/code/gen";
                    mvc.perform(post(generate).param("ids", "7").param("menu", "false").sessionAttr(key, reader))
                            .andExpect(status().isForbidden());
                    mvc.perform(post(generate).param("ids", "7").param("menu", "false").sessionAttr(key, admin))
                            .andExpect(status().isOk()).andExpect(jsonPath("$.data[0]").value("asset"));
                    assertThat(jdbc.queryForObject("SELECT options FROM sys_code WHERE id=7", String.class))
                            .contains("demo/asset", "assetName");
                    assertThat(jdbc.queryForObject("SELECT sql_role FROM sys_sql WHERE sql_key='demo.asset.list'", String.class))
                            .isEqualTo("administrator");
                    jdbc.execute("CREATE TABLE sys_menu (id INTEGER PRIMARY KEY, parent_id INTEGER, code TEXT UNIQUE,"
                            + " name TEXT, alias TEXT, path TEXT, sort INTEGER, category INTEGER, action INTEGER,"
                            + " is_open INTEGER, deleted INTEGER DEFAULT 0)");
                    mvc.perform(post(generate).param("ids", "7").sessionAttr(key, admin))
                            .andExpect(status().isOk()).andExpect(jsonPath("$.success").value(true));
                    assertThat(jdbc.queryForList("SELECT code FROM sys_menu WHERE path='/ge/demo/asset'", String.class))
                            .containsExactlyInAnyOrder("asset_page", "asset", "asset_view", "asset_add", "asset_edit", "asset_delete");
                    String query = jdbc.queryForObject("SELECT sql_value FROM sys_sql WHERE sql_key='demo.asset.list'", String.class);
                    jdbc.update("INSERT INTO demo_asset(asset_name) VALUES ('desk')");
                    assertThat(jdbc.queryForMap(query)).containsEntry("asset_name", "desk");
                    verifyTemplates(mvc, jdbc, reader, admin);
                });
    }

    private static MockHttpServletRequestBuilder submit(String json) {
        String path = "/ge/code/template/submit";
        return post(path).servletPath(path).contentType(MediaType.APPLICATION_JSON).content(json);
    }

    private static void verifyTemplates(MockMvc mvc, JdbcTemplate jdbc, TokenUser reader, TokenUser admin)
            throws Exception {
        String key = SessionUserExtractor.SESSION_USER;
        String list = "/ge/code/template/list";
        String detail = "/ge/code/template/detail";
        String disable = """
                {"templateKey":"entity","enabled":0}
                """;
        mvc.perform(submit(disable)).andExpect(status().isUnauthorized());
        mvc.perform(submit(disable).sessionAttr(key, reader)).andExpect(status().isForbidden());
        mvc.perform(get(list).sessionAttr(key, admin)).andExpect(status().isOk())
                .andExpect(jsonPath("$.data.records.length()").value(TemplateRenderer.KEYS.size()))
                .andExpect(jsonPath("$.data.records[0].content").doesNotExist());
        mvc.perform(get(detail).param("templateKey", "entity").sessionAttr(key, admin))
                .andExpect(jsonPath("$.data.enabled").value(1))
                .andExpect(jsonPath("$.data.content").isNotEmpty());

        // 模拟管理员给尚未安装 entity 模板的库补齐模板，脚本和操作仅使用内存 SQLite。
        jdbc.update("DELETE FROM sys_code_template WHERE template_key = ?", "entity");
        mvc.perform(submit("""
                {"templateKey":"entity","name":"实体","content":"public class {{entity}}<T> {}"}
                """).sessionAttr(key, admin)).andExpect(jsonPath("$.success").value(true));
        mvc.perform(get(detail).param("templateKey", "entity").sessionAttr(key, admin))
                .andExpect(jsonPath("$.data.content").value("public class {{entity}}<T> {}"))
                .andExpect(jsonPath("$.data.enabled").value(1));

        mvc.perform(submit("""
                {"templateKey":"entity","name":"业务实体","content":"public class {{entity}}<T> { T value; }"}
                """).sessionAttr(key, admin)).andExpect(jsonPath("$.success").value(true));
        mvc.perform(submit(disable).sessionAttr(key, admin)).andExpect(jsonPath("$.success").value(true));
        mvc.perform(get(list).param("name", "业务").param("enabled", "0").param("templateKey", "entity")
                        .sessionAttr(key, admin))
                .andExpect(jsonPath("$.data.records.length()").value(1))
                .andExpect(jsonPath("$.data.records[0].name").value("业务实体"))
                .andExpect(jsonPath("$.data.records[0].enabled").value(0));
        for (String invalid : List.of(
                "{\"templateKey\":\"../entity\",\"name\":\"bad\",\"content\":\"{{entity}}\"}",
                "{\"templateKey\":\"entity\",\"content\":\"{{unknownTemplateField}}\"}",
                "{\"templateKey\":\"entity\",\"enabled\":2}")) {
            mvc.perform(submit(invalid).sessionAttr(key, admin)).andExpect(jsonPath("$.code").value(400));
        }
        mvc.perform(submit("{\"templateKey\":\"entity\",\"enabled\":1}").sessionAttr(key, admin))
                .andExpect(jsonPath("$.success").value(true));
        mvc.perform(get(detail).param("templateKey", "entity").sessionAttr(key, admin))
                .andExpect(jsonPath("$.data.content").value("public class {{entity}}<T> { T value; }"))
                .andExpect(jsonPath("$.data.enabled").value(1));
    }

    @Test
    void noManagementEndpointsWhenBaseAuthIsExcluded() {
        new WebApplicationContextRunner()
                .withConfiguration(AutoConfigurations.of(CodeAutoConfiguration.class))
                .withPropertyValues("dlz.boot.app.code.enabled=true")
                .run(context -> assertThat(context).hasNotFailed()
                        .doesNotHaveBean(CodeController.class).doesNotHaveBean(DatasourceController.class)
                        .doesNotHaveBean(TemplateController.class));
    }
}
