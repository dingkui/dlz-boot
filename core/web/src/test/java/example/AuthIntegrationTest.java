package example;

import com.dlz.boot.base.auth.config.AuthAutoConfiguration;
import com.dlz.boot.base.auth.util.AuthUtil;
import com.dlz.boot.base.auth.model.TokenUser;
import com.dlz.boot.base.auth.SessionUserExtractor;
import com.dlz.boot.base.auth.annotation.PreAuth;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.test.context.runner.WebApplicationContextRunner;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class AuthIntegrationTest {
    @Configuration(proxyBeanMethods = false)
    // Maven 将 optional 依赖放入本模块的测试类路径，模拟未选择 JDBC 的宿主。
    @EnableAutoConfiguration(excludeName = {
            "org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration",
            "com.dlz.db.spring.config.SpringDlzDbAutoConfiguration"})
    @Import(Endpoint.class)
    static class App {}

    @RestController
    static class Endpoint {
        @GetMapping("/profile")
        public String profile() {
            return AuthUtil.getAuthedUser().getAccount();
        }

        @PreAuth("hasRole('admin')")
        @GetMapping("/admin")
        public String admin() {
            return "admin";
        }
    }

    @Test
    void deniesMissingAndInsufficientCredentials() {
        new WebApplicationContextRunner().withUserConfiguration(App.class)
                .withPropertyValues("dlz.boot.secure.skip-url[0]=/admin")
                .run(context -> {
                    assertThat(context).hasSingleBean(AuthAutoConfiguration.class);
                    var mvc = MockMvcBuilders.webAppContextSetup(context).build();
                    mvc.perform(get("/profile")).andExpect(status().isUnauthorized());
                    mvc.perform(get("/admin")).andExpect(status().isUnauthorized());
                    mvc.perform(get("/admin").sessionAttr(SessionUserExtractor.SESSION_USER, new TokenUser()))
                            .andExpect(status().isForbidden());
                });
    }
}
