package example;

import com.dlz.boot.base.log.event.ApiLogListener;
import com.dlz.boot.base.log.event.UsualLogListener;
import com.dlz.boot.base.log.event.UsualLogEvent;
import com.dlz.boot.base.log.model.LogUsual;
import com.dlz.boot.base.log.event.ErrorLogListener;
import com.dlz.boot.base.log.event.ApiLogEvent;
import com.dlz.boot.base.log.event.ErrorLogEvent;
import com.dlz.boot.base.log.model.LogApi;
import com.dlz.boot.base.log.model.LogError;
import com.dlz.boot.base.log.db.DlzLogDbAutoConfiguration;
import com.dlz.boot.base.constant.Const;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.core.JdbcTemplate;

import static org.assertj.core.api.Assertions.assertThat;

class LogDatabaseTest {
    @Configuration(proxyBeanMethods = false)
    @EnableAutoConfiguration
    static class App {}

    @Test
    void databaseListenersAreOptIn() {
        var context = new ApplicationContextRunner()
                .withConfiguration(AutoConfigurations.of(DlzLogDbAutoConfiguration.class));
        for (String value : new String[] {"", "false", "true"}) {
            var runner = value.isEmpty() ? context : context.withPropertyValues("dlz.boot.log.db-enabled=" + value);
            runner.run(ctx -> {
                int count = Boolean.parseBoolean(value) ? 1 : 0;
                assertThat(ctx.getBeansOfType(UsualLogListener.class)).hasSize(count);
                assertThat(ctx.getBeansOfType(ApiLogListener.class)).hasSize(count);
                assertThat(ctx.getBeansOfType(ErrorLogListener.class)).hasSize(count);
            });
        }
    }

    @Test
    void enabledListenersWriteAllThreeTables() {
        new ApplicationContextRunner().withUserConfiguration(App.class)
                .withPropertyValues("spring.datasource.url=jdbc:sqlite::memory:",
                        "spring.datasource.hikari.maximum-pool-size=1", "dlz.boot.log.db-enabled=true")
                .run(context -> {
                    assertThat(context).hasNotFailed();
                    JdbcTemplate jdbc = context.getBean(JdbcTemplate.class);
                    jdbc.execute("create table sys_log_api (id bigint not null primary key, title text)");
                    jdbc.execute("create table sys_log_error (id bigint not null primary key, message text)");
                    jdbc.execute("create table sys_log_usual (id bigint not null primary key, log_id text, log_data text, log_level text)");
                    LogUsual usual = new LogUsual();
                    usual.setLogId("order-42");
                    usual.setLogData("shipped");
                    usual.setLogLevel("INFO");
                    context.publishEvent(new UsualLogEvent(usual));
                    assertThat(jdbc.queryForObject("select log_data from sys_log_usual where log_id='order-42' and log_level='INFO'",
                            String.class)).isEqualTo("shipped");
                    LogApi api = new LogApi();
                    api.setSuccess(true); // 旧表没有 success 列也应可以写入
                    api.setTitle("orders");
                    LogError error = new LogError();
                    error.setMessage("test");
                    context.publishEvent(new ApiLogEvent(Map.of(Const.LogEvent.EVENT_LOG, api)));
                    context.publishEvent(new ErrorLogEvent(Map.of(Const.LogEvent.EVENT_LOG, error)));
                    assertThat(jdbc.queryForObject("select title from sys_log_api", String.class)).isEqualTo("orders");
                    assertThat(jdbc.queryForObject("select message from sys_log_error", String.class)).isEqualTo("test");
                });
    }
}
