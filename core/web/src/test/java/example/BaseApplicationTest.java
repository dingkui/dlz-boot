package example;

import com.dlz.boot.base.log.annotation.ApiLog;
import com.dlz.boot.base.log.event.ApiLogEvent;
import com.dlz.boot.base.log.event.ErrorLogEvent;
import com.dlz.boot.base.log.model.LogApi;
import com.dlz.boot.base.auth.model.TokenUser;
import com.dlz.boot.base.auth.util.AuthUtil;
import com.dlz.boot.base.auth.util.ITokenUserExtractor;
import com.dlz.boot.base.auth.interceptor.TokenInterceptor;
import com.dlz.boot.base.auth.annotation.PreAuth;
import com.dlz.boot.base.auth.SessionUserExtractor;
import com.dlz.boot.base.auth.PermissionChecker;
import com.dlz.boot.base.constant.Const;
import com.dlz.boot.base.lookup.DictionaryProvider;
import com.dlz.boot.base.lookup.ParameterProvider;
import com.dlz.boot.base.lookup.UserProvider;
import com.dlz.boot.base.lookup.DeptProvider;
import com.dlz.boot.base.auth.CurrentUser;
import java.util.Map;
import java.util.List;
import javax.sql.DataSource;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.event.ApplicationEvents;
import org.springframework.test.context.event.RecordApplicationEvents;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.GetMapping;

import static org.assertj.core.api.Assertions.assertThat;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(classes = BaseApplicationTest.App.class, properties = {
        "dlz.boot.dictionaries.order.paid=已支付", "dlz.boot.parameters.order.limit=10",
        "dlz.boot.directory.users.8=Alice", "dlz.boot.directory.departments.5=研发部"
})
@AutoConfigureMockMvc
@RecordApplicationEvents
class BaseApplicationTest {
    @Configuration(proxyBeanMethods = false)
    // Maven 将 optional 依赖放入本模块的测试类路径，模拟未选择 JDBC 的宿主。
    @EnableAutoConfiguration(excludeName = {
            "org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration",
            "com.dlz.db.spring.config.SpringDlzDbAutoConfiguration"})
    @Import(Orders.class)
    static class App {}

    @RestController
    @PreAuth("hasRole('manager')")
    static class Orders {
        @Autowired CurrentUser current;

        @PreAuth("hasAuth()")
        @GetMapping("/readable")
        public boolean readable() {
            return current.hasRole("reader") && current.hasPermission("order:read");
        }

        @PreAuth("permitAll()")
        @GetMapping("/public")
        public String info() {
            return "public";
        }

        @GetMapping("/admin")
        public String admin() {
            return "admin";
        }

        @ApiLog("查订单")
        @PreAuth("hasPermission('order:read')")
        @GetMapping("/orders")
        public String orders() {
            return AuthUtil.getAuthedUser().getAccount();
        }

        @PreAuth("hasRole('reader')")
        @GetMapping("/reader")
        public String reader() {
            return "reader";
        }

        @PreAuth("permitAll()")
        @GetMapping("/failure")
        public void failure() {
            throw new IllegalStateException("internal details");
        }
    }

    @Autowired MockMvc mvc;
    @Autowired ApplicationContext context;
    @Autowired ApplicationEvents events;

    @Test
    void readsOnlyConfiguredBusinessValues() {
        DictionaryProvider dictionaries = context.getBean(DictionaryProvider.class);
        ParameterProvider parameters = context.getBean(ParameterProvider.class);
        assertThat(dictionaries.find("order", "paid")).contains("已支付");
        assertThat(dictionaries.entries("absent")).isEmpty();
        assertThat(parameters.getInt("order.limit", 0)).isEqualTo(10);
        assertThat(parameters.get("missing", "fallback")).isEqualTo("fallback");
        assertThat(parameters.find("java.home")).isEmpty();
    }

    @Test
    void localDirectoryHasNoDependencyOnSys() {
        UserProvider users = context.getBean(UserProvider.class);
        DeptProvider departments = context.getBean(DeptProvider.class);
        assertThat(users.name(8L)).contains("Alice");
        assertThat(users.name(null)).isEmpty();
        assertThat(users.names(java.util.Arrays.asList(8L, 5L, 8L, null))).isEqualTo(Map.of(8L, "Alice"));
        assertThat(departments.name(5L)).contains("研发部");
        assertThat(departments.names(null)).isEmpty();
        assertThat(departments.name(8L)).isEmpty();
    }

    @Test
    void currentIdentityFollowsEachSession() throws Exception {
        TokenUser user = new TokenUser();
        user.setAccount("reader");
        user.setRoles(List.of("reader"));
        user.setPermission(List.of("order:read"));
        mvc.perform(get("/readable").sessionAttr(SessionUserExtractor.SESSION_USER, user))
                .andExpect(status().isOk()).andExpect(content().string("true"));
        TokenUser other = new TokenUser();
        other.setAccount("other");
        mvc.perform(get("/readable").sessionAttr(SessionUserExtractor.SESSION_USER, other))
                .andExpect(status().isOk()).andExpect(content().string("false"));
        mvc.perform(get("/readable")).andExpect(status().isUnauthorized());
    }

    @Test
    void noSystemOrDatabaseIsRequired() {
        assertThat(context.getBeansOfType(DataSource.class)).isEmpty();
        assertThat(context.getBeansOfType(ITokenUserExtractor.class)).hasSize(1);
        assertThat(context.getBean(ITokenUserExtractor.class)).isInstanceOf(SessionUserExtractor.class);
        assertThat(context.getBeansOfType(PermissionChecker.class)).hasSize(1);
        assertThat(context.getBeansOfType(TokenInterceptor.class)).hasSize(1);
        assertThat(context.containsBean("apiLogListener")).isFalse();
        assertThat(context.containsBean("errorLogListener")).isFalse();
    }

    @Test
    void anonymousRoleAndPermissionDecisions() throws Exception {
        mvc.perform(get("/public")).andExpect(status().isOk());
        mvc.perform(get("/orders").header("roles", "manager")).andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value(401));
        TokenUser user = new TokenUser();
        user.setAccount("alice");
        mvc.perform(get("/reader").sessionAttr(SessionUserExtractor.SESSION_USER, user)).andExpect(status().isForbidden());
        user.setRoles(List.of("reader"));
        mvc.perform(get("/reader").sessionAttr(SessionUserExtractor.SESSION_USER, user)).andExpect(status().isOk());
        mvc.perform(get("/admin").sessionAttr(SessionUserExtractor.SESSION_USER, user)).andExpect(status().isForbidden());
        mvc.perform(get("/orders").sessionAttr(SessionUserExtractor.SESSION_USER, user))
                .andExpect(status().isForbidden()).andExpect(jsonPath("$.code").value(403));
        user.setPermission(List.of("order:read"));
        mvc.perform(get("/orders").param("password", "private").sessionAttr(SessionUserExtractor.SESSION_USER, user))
                .andExpect(status().isOk()).andExpect(content().string("alice"));
        ApiLogEvent event = events.stream(ApiLogEvent.class).findFirst().orElseThrow();
        LogApi log = (LogApi) ((Map<?, ?>) event.getSource()).get(Const.LogEvent.EVENT_LOG);
        assertThat(log.getCreateBy()).isEqualTo("alice");
        assertThat(log.getParams()).doesNotContain("private");
    }

    @Test
    void exceptionStillPublishesAnEvent() throws Exception {
        mvc.perform(get("/failure")).andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.code").value(500))
                .andExpect(jsonPath("$.msg").value("服务器异常"));
        assertThat(events.stream(ErrorLogEvent.class)).hasSize(1);
    }
}
