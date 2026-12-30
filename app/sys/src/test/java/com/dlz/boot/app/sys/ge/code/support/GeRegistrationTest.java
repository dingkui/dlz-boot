package com.dlz.boot.app.sys.ge.code.support;

import com.dlz.boot.app.sys.ge.entity.Code;
import com.dlz.db.DB;
import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.test.context.runner.WebApplicationContextRunner;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.ClassPathResource;
import org.springframework.jdbc.datasource.init.ResourceDatabasePopulator;

import javax.sql.DataSource;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class GeRegistrationTest {
    private static final String QUERY = "SELECT 'owner''s' AS label FROM missing_table WHERE serial = #{serial}";

    @Configuration(proxyBeanMethods = false)
    @EnableAutoConfiguration(exclude = {com.dlz.boot.base.config.SysAutoConfiguration.class,
            com.dlz.boot.app.comm.lookup.SysLookupAutoConfiguration.class,
            com.dlz.boot.app.comm.secure.config.DlzSecureConfiguration.class})
    static class App {}

    @Test
    void registersOnlyMetadataAndKeepsUserChanges() {
        new WebApplicationContextRunner().withUserConfiguration(App.class)
                .withPropertyValues("spring.datasource.url=jdbc:sqlite::memory:", "spring.datasource.hikari.maximum-pool-size=1")
                .run(context -> {
                    assertThat(context).hasNotFailed();
                    new ResourceDatabasePopulator(new ClassPathResource("db/code-sqlite.sql"))
                            .execute(context.getBean(DataSource.class));
                    Code code = createCode(1L, "store");
                    assertThatThrownBy(() -> GeRegistration.register(code, "asset", "{}", "DELETE FROM sys_code", false))
                            .isInstanceOf(IllegalArgumentException.class);
                    assertThatThrownBy(() -> GeRegistration.register(code, "asset", "{}", "select 1; select 2", false))
                            .isInstanceOf(IllegalArgumentException.class);
                    assertThatThrownBy(() -> GeRegistration.register(code, "asset", "{}", "SELECT ${fields} FROM assets", false))
                            .isInstanceOf(IllegalArgumentException.class);

                    // 不存在 sys_menu 和业务表，独立测试 仍然只写配置，不执行查询。
                    GeRegistration.register(code, "asset", "{\"label\":\"owner's\"}", QUERY, false);
                    var config = DB.jdbc.one("SELECT name, options FROM sys_code WHERE id = 1");
                    assertThat(config.getStr("name")).isEqualTo("asset");
                    assertThat(config.getStr("options")).isEqualTo("{\"label\":\"owner's\"}");
                    var query = DB.jdbc.one("SELECT sql_value AS body, sql_role AS roles FROM sys_sql WHERE sql_key = ?",
                            "store.asset.list");
                    assertThat(query.getStr("body")).isEqualTo(QUERY);
                    assertThat(query.getStr("roles")).isEqualTo("administrator");

                    DB.jdbc.execute("UPDATE sys_code SET options = ? WHERE id = 1", "{\"custom\":true}");
                    DB.jdbc.execute("UPDATE sys_sql SET sql_value = ?, sql_role = ? WHERE sql_key = ?",
                            "SELECT 2", "manager", "store.asset.list");
                    DB.jdbc.execute("CREATE TABLE sys_menu (id INTEGER PRIMARY KEY, parent_id INTEGER, code TEXT, "
                            + "name TEXT, alias TEXT, path TEXT, sort INTEGER, category INTEGER, action INTEGER, "
                            + "is_open INTEGER, deleted INTEGER DEFAULT 0)");
                    DB.jdbc.execute("CREATE TABLE sys_role_menu (role_id INTEGER, menu_id INTEGER)");
                    GeRegistration.register(code, "asset", "{}", QUERY, true);
                    long page = DB.jdbc.one("SELECT id FROM sys_menu WHERE code = 'asset_page'").getLong("id");
                    GeRegistration.register(code, "asset", "{}", QUERY, true);
                    assertThat(DB.jdbc.one("SELECT options FROM sys_code WHERE id = 1").getStr("options"))
                            .isEqualTo("{\"custom\":true}");
                    assertThat(DB.jdbc.one("SELECT sql_value AS body, sql_role AS roles FROM sys_sql"))
                            .containsEntry("body", "SELECT 2").containsEntry("roles", "manager");
                    assertThat(DB.jdbc.list("SELECT code FROM sys_menu")).hasSize(6);
                    assertThat(DB.jdbc.selectWrapper("SELECT code FROM sys_menu WHERE parent_id = ? AND path = ? AND category = 2",
                            page, "/ge/store/asset").queryStrList())
                            .containsExactlyInAnyOrder("asset", "asset_view", "asset_add", "asset_edit", "asset_delete");
                    assertThat(DB.jdbc.list("SELECT * FROM sys_role_menu")).isEmpty();

                    Code other = createCode(2L, "another");
                    assertThatThrownBy(() -> GeRegistration.register(other, "asset", "{}", QUERY, true))
                            .hasMessageContaining("资源名");
                    // 最后一个按钮与其他应用冲突，前面写入的页面、SQL 和配置应整体回滚。
                    DB.jdbc.execute("INSERT INTO sys_menu (id, code, path, category) VALUES (7, 'item_delete', '/other', 2)");
                    assertThatThrownBy(() -> GeRegistration.register(other, "item", "{}", QUERY, true))
                            .hasMessageContaining("权限码");
                    assertThat(DB.jdbc.one("SELECT id FROM sys_code WHERE id = 2 AND name IS NULL AND options IS NULL"))
                            .isNotNull();
                    assertThat(DB.jdbc.list("SELECT id FROM sys_sql")).hasSize(1);
                    assertThat(DB.jdbc.list("SELECT id FROM sys_menu")).hasSize(7);
                });
    }

    private static Code createCode(long id, String service) {
        Code code = new Code();
        code.setId(id);
        code.setServiceName(service);
        code.setCodeName("资产");
        code.setTableName("missing_table");
        DB.jdbc.execute("INSERT INTO sys_code(id, service_name, code_name, table_name) VALUES (?, ?, ?, ?)",
                id, service, code.getCodeName(), code.getTableName());
        return code;
    }
}
