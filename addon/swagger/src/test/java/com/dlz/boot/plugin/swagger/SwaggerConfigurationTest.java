package com.dlz.boot.plugin.swagger;

import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.test.context.runner.WebApplicationContextRunner;
import org.springframework.context.annotation.Configuration;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/** 不引入 DLZ Base 或 SYS，直接使用文档插件。 */
class SwaggerConfigurationTest {
    @Configuration(proxyBeanMethods = false)
    @EnableAutoConfiguration
    @RestController
    static class App {
        @GetMapping({"/hello", "/visible"})
        public String hello() {
            return "hello";
        }
    }

    private final WebApplicationContextRunner app = new WebApplicationContextRunner()
            .withUserConfiguration(App.class);

    @Test
    void standaloneGroupAndDocumentAuthentication() {
        app.withPropertyValues("dlz.boot.swagger.enable=true", "dlz.boot.swagger.basic.enable=true",
                "dlz.boot.swagger.basic.username=docs", "dlz.boot.swagger.basic.password=demo")
                .run(context -> {
                    assertThat(context).hasNotFailed();
                    var mvc = MockMvcBuilders.webAppContextSetup(context).build();
                    mvc.perform(get("/hello")).andExpect(status().isOk());
                    for (String path : new String[]{"/doc.html", "/swagger-ui/index.html", "/v3/api-docs",
                            "/v3/api-docs/swagger-config", "/v3/api-docs/业务接口", "/v3/api-docs.yaml"}) {
                        mvc.perform(get(path)).andExpect(status().isUnauthorized())
                                .andExpect(header().exists("WWW-Authenticate"));
                    }
                    mvc.perform(get("/v3/api-docs").header("Authorization", "Basic invalid"))
                            .andExpect(status().isUnauthorized());
                    String login = "Basic ZG9jczpkZW1v";
                    mvc.perform(get("/v3/api-docs/swagger-config").header("Authorization", login))
                            .andExpect(status().isOk()).andExpect(jsonPath("$.urls.length()").value(1))
                            .andExpect(jsonPath("$.urls[0].name").value("业务接口"));
                    mvc.perform(get("/v3/api-docs/{group}", "业务接口").header("Authorization", login))
                            .andExpect(status().isOk()).andExpect(jsonPath("$.paths['/hello'].get").exists())
                            .andExpect(jsonPath("$.paths['/hello'].get.security").doesNotExist());
                });
    }

    @Test
    void disabledDocsDoNotDisableTheApplication() {
        app.withPropertyValues("dlz.boot.swagger.enable=false").run(context -> {
            assertThat(context).hasNotFailed();
            var mvc = MockMvcBuilders.webAppContextSetup(context).build();
            mvc.perform(get("/hello")).andExpect(status().isOk());
            for (String path : new String[]{"/doc.html", "/swagger-ui/index.html", "/v3/api-docs",
                    "/v3/api-docs/swagger-config", "/v3/api-docs.yaml"}) {
                mvc.perform(get(path)).andExpect(status().isNotFound());
            }
        });
    }

    @Test
    void sameGroupCombinesPackagesAndHonoursExclusions() {
        app.withPropertyValues("dlz.boot.swagger.dockers[0]=example.api    公共接口",
                "dlz.boot.swagger.dockers[1]=com.dlz.boot.plugin.swagger 公共接口",
                "dlz.boot.swagger.exclude-path[0]=/hello")
                .run(context -> {
                    assertThat(context).hasNotFailed();
                    var mvc = MockMvcBuilders.webAppContextSetup(context).build();
                    mvc.perform(get("/v3/api-docs/swagger-config")).andExpect(status().isOk())
                            .andExpect(jsonPath("$.urls.length()").value(1))
                            .andExpect(jsonPath("$.urls[0].name").value("公共接口"));
                    mvc.perform(get("/v3/api-docs/{group}", "公共接口")).andExpect(status().isOk())
                            .andExpect(jsonPath("$.paths['/hello']").doesNotExist())
                            .andExpect(jsonPath("$.paths['/visible'].get").exists());
                });
    }
}
