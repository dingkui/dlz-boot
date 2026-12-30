package example;

import com.dlz.boot.base.auth.SessionUserExtractor;
import com.dlz.boot.base.auth.model.TokenUser;
import com.dlz.boot.base.lookup.UserProvider;
import com.dlz.example.app.demo.controller.TaskController;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/** 同一个业务包，仅换宿主。用户来自宿主，部门来自 Base 配置，权限来自 Session。 */
@SpringBootTest(classes = StandaloneAppTest.Host.class, properties = {
        "spring.datasource.url=jdbc:sqlite::memory:", "spring.datasource.hikari.maximum-pool-size=1",
        "spring.sql.init.mode=always", "spring.sql.init.schema-locations=classpath:db/demo.sql",
        "dlz.boot.directory.users.9=unused", "dlz.boot.directory.departments.3=Operations"
})
@AutoConfigureMockMvc
class StandaloneAppTest {
    @Configuration(proxyBeanMethods = false)
    @EnableAutoConfiguration
    @ComponentScan(basePackageClasses = TaskController.class)
    static class Host {
        @Bean
        UserProvider users() {
            return ids -> ids != null && ids.contains(9L) ? Map.of(9L, "Alice") : Map.of();
        }
    }

    @Test
    void businessWorksWithOnlyItsOwnTables(@Autowired MockMvc mvc, @Autowired JdbcTemplate db) throws Exception {
        var loader = TaskController.class.getClassLoader();
        assertThat(loader.getResource("com/dlz/example/DemoApplication.class")).isNull();
        assertThat(loader.getResource("com/dlz/boot/base/config/SysAutoConfiguration.class")).isNull();
        assertThat(loader.getResource("db/sys.sql")).isNull();
        assertThat(db.queryForList("select name from sqlite_master where type = 'table'", String.class))
                .contains("demo_task").noneMatch(name -> name.startsWith("sys_"));
        mvc.perform(get("/demo/me")).andExpect(status().isUnauthorized());
        TokenUser user = new TokenUser();
        user.setUserId(9L);
        user.setAccount("alice");
        user.setDeptId("3");
        user.setPermission(List.of("task_view"));
        mvc.perform(get("/demo/me").sessionAttr(SessionUserExtractor.SESSION_USER, user))
                .andExpect(status().isOk()).andExpect(jsonPath("$.data.name").value("Alice"))
                .andExpect(jsonPath("$.data.departments[0]").value("Operations"));
        mvc.perform(get("/demo/tasks/list").sessionAttr(SessionUserExtractor.SESSION_USER, user))
                .andExpect(status().isOk()).andExpect(jsonPath("$.data.records.length()").value(2));
        mvc.perform(post("/demo/tasks/remove").param("ids", "1").sessionAttr(SessionUserExtractor.SESSION_USER, user))
                .andExpect(status().isForbidden());
        assertThat(db.queryForObject("select count(*) from demo_task", Integer.class)).isEqualTo(2);
    }
}
