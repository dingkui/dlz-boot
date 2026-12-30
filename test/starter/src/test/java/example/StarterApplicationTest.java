package example;

import com.dlz.boot.base.auth.CurrentUser;
import com.dlz.boot.base.auth.SessionUserExtractor;
import com.dlz.boot.base.auth.annotation.PreAuth;
import com.dlz.boot.base.auth.util.ITokenUserExtractor;
import com.dlz.boot.base.lookup.DictionaryProvider;
import com.dlz.boot.base.lookup.UserProvider;
import com.dlz.boot.base.lookup.DeptProvider;
import com.dlz.kit.cache.ICache;
import com.dlz.kit.cache.MemoryCache;
import com.dlz.kit.json.JSONMap;
import org.junit.jupiter.api.Test;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.SpringBootVersion;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.util.ClassUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

/** 在 starter 消费方的类路径上测试，不排除任何自动配置。 */
class StarterApplicationTest {
    @Configuration(proxyBeanMethods = false)
    @EnableAutoConfiguration
    @Import(Endpoint.class)
    static class Application {}

    @RestController
    static class Endpoint {
        @PreAuth("permitAll()")
        @PostMapping("/echo")
        public Map<String, Object> echo(@RequestBody JSONMap data) {
            return Map.of("id", 9007199254740993L, "label", data.getStr("label"),
                    "large", java.math.BigInteger.ONE.shiftLeft(64), "small", 42L);
        }

        @GetMapping("/orders")
        public String orders() {
            return "private";
        }
    }

    @Test
    void starterRunsWithoutSysOrItsDependencies() throws Exception {
        try (var context = SpringApplication.run(Application.class, "--server.port=0",
                "--server.address=127.0.0.1", "--spring.main.banner-mode=off",
                "--dlz.boot.dictionaries.order.paid=paid")) {
            String major = System.getProperty("dlz.test.boot-major", org.springframework.boot.SpringBootVersion.getVersion().split("[.]")[0]);
            assertThat(SpringBootVersion.getVersion()).startsWith(major + ".");
            assertThat(context.getBean(ITokenUserExtractor.class)).isInstanceOf(SessionUserExtractor.class);
            assertThat(context.getBean(ICache.class)).isInstanceOf(MemoryCache.class);
            assertThat(context.getBean(DictionaryProvider.class).find("order", "paid")).contains("paid");
            assertThat(context.getBean(UserProvider.class).name(1L)).isEmpty();
            assertThat(context.getBean(DeptProvider.class).names(java.util.List.of(1L))).isEmpty();
            assertThat(context.getBean(CurrentUser.class).find()).isEmpty();
            assertThat(context.getBean(CurrentUser.class).hasPermission("order:read")).isFalse();
            assertThat(context.getBeansOfType(javax.sql.DataSource.class)).isEmpty();
            assertThat(context.containsBean("apiLogListener")).isFalse();
            assertThat(context.getClassLoader().getResource("sql/sys/menu.sql")).isNull();
            assertThat(context.getClassLoader().getResource("META-INF/dlz/swagger-groups")).isNull();
            for (String name : new String[]{"com.dlz.boot.app.sys.auth.controller.AuthController",
                    "com.dlz.boot.base.config.SysAutoConfiguration",
                    "com.dlz.boot.app.comm.secure.config.DlzSecureConfiguration",
                    "com.dlz.boot.app.comm.lookup.SysLookupAutoConfiguration",
                    "com.dlz.boot.app.sys.system.entity.User",
                    "io.jsonwebtoken.Jwts",
                    "com.dlz.boot.app.sys.ge.code.CodeController",
                    "com.dlz.boot.plugin.swagger.SwaggerConfiguration",
                    "com.dlz.db.DB", "org.springframework.jdbc.core.JdbcTemplate",
                    "com.dlz.kit.redis.JedisExecutor", "redis.clients.jedis.JedisPool"}) {
                assertThat(ClassUtils.isPresent(name, context.getClassLoader())).as(name).isFalse();
            }
            URI root = URI.create("http://127.0.0.1:" + context.getEnvironment().getRequiredProperty("local.server.port"));
            var http = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(5)).build();
            var get = HttpRequest.newBuilder(root.resolve("/orders")).timeout(Duration.ofSeconds(10)).GET().build();
            assertThat(http.send(get, HttpResponse.BodyHandlers.discarding()).statusCode()).isEqualTo(401);
            for (String json : new String[]{"{\"label\":\"demo\"}", "\"{\\\"label\\\":\\\"demo\\\"}\""}) {
                var post = HttpRequest.newBuilder(root.resolve("/echo")).timeout(Duration.ofSeconds(10))
                        .header("Content-Type", "application/json")
                        .POST(HttpRequest.BodyPublishers.ofString(json)).build();
                var response = http.send(post, HttpResponse.BodyHandlers.ofString());
                assertThat(response.statusCode()).as(response.body()).isEqualTo(200);
                assertThat(response.body()).contains("\"id\":\"9007199254740993\"", "\"label\":\"demo\"",
                        "\"large\":\"18446744073709551616\"", "\"small\":42");
            }
        }
    }
}
