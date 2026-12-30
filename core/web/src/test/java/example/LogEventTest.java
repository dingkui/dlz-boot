package example;

import com.dlz.boot.base.log.annotation.ApiLog;
import com.dlz.boot.base.log.event.ApiLogEvent;
import com.dlz.boot.base.log.event.UsualLogEvent;
import com.dlz.boot.base.log.event.UsualLogPublisher;
import com.dlz.boot.base.log.model.LogApi;
import com.dlz.boot.base.constant.Const;
import java.util.Map;
import com.dlz.boot.base.log.config.DlzLogToolAutoConfiguration;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.test.context.runner.WebApplicationContextRunner;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.context.event.EventListener;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class LogEventTest {
    @Configuration(proxyBeanMethods = false)
    // Maven 将 optional 依赖放入本模块的测试类路径，模拟未选择 JDBC 的宿主。
    @EnableAutoConfiguration(excludeName = {
            "org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration",
            "com.dlz.db.spring.config.SpringDlzDbAutoConfiguration"})
    @Import({Operations.class, Recorder.class})
    static class App {}

    static class Operations {
        @ApiLog
        public void fail() {
            throw new IllegalStateException("sensitive details");
        }

        @ApiLog
        public String read() {
            return "ok";
        }
    }

    static class Recorder {
        int events;
        LogApi lastApi;
        UsualLogEvent usual;

        @EventListener
        void record(UsualLogEvent event) {
            usual = event;
        }

        @EventListener
        void count(ApiLogEvent event) {
            lastApi = (LogApi) ((Map<?, ?>) event.getSource()).get(Const.LogEvent.EVENT_LOG);
            events++;
        }
    }

    @Test
    void ordinaryAndFailedOperationEventsDoNotNeedDatabaseListeners() {
        new WebApplicationContextRunner().withUserConfiguration(App.class).run(context -> {
            Recorder recorder = context.getBean(Recorder.class);
            context.getBean(UsualLogPublisher.class).publishEvent("INFO", "job-5", "done");
            assertThat(recorder.usual.getLog().getLogId()).isEqualTo("job-5");
            assertThat(recorder.usual.getLog().getLogData()).isEqualTo("done");
            assertThat(recorder.usual.getLog().getCreateTime()).isNotNull();
            assertThat(context).doesNotHaveBean("usualLogListener");
            org.assertj.core.api.Assertions.assertThatThrownBy(context.getBean(Operations.class)::fail)
                    .isInstanceOf(IllegalStateException.class).hasMessage("sensitive details");
            assertThat(recorder.lastApi.getSuccess()).isFalse();
            assertThat(recorder.lastApi.getErrorMsg()).isEqualTo("IllegalStateException");
        });
    }

    @Test
    void customListenersReceiveApiEventsWithoutDatabase() {
        new WebApplicationContextRunner().withUserConfiguration(App.class).run(context -> {
            assertThat(context).hasSingleBean(DlzLogToolAutoConfiguration.class);
            assertThat(context.getBean(Operations.class).read()).isEqualTo("ok");
            assertThat(context.getBean(Recorder.class).events).isEqualTo(1);
            assertThat(context.getBean(Recorder.class).lastApi.getSuccess()).isTrue();
            assertThat(context).hasBean("tokenInterceptor").doesNotHaveBean("apiLogListener");
        });
    }
}
