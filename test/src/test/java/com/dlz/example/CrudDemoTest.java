package com.dlz.example;

import com.dlz.example.config.DemoDatabaseConfiguration;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.ConfigDataApplicationContextInitializer;
import org.springframework.boot.test.context.runner.WebApplicationContextRunner;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class CrudDemoTest {
    private final WebApplicationContextRunner application = new WebApplicationContextRunner()
            .withUserConfiguration(DemoApplication.class)
            .withInitializer(new ConfigDataApplicationContextInitializer());

    @Test
    void disabledByDefault() {
        new WebApplicationContextRunner().withUserConfiguration(com.dlz.example.app.demo.crud.CrudDemoController.class)
                .withPropertyValues("spring.datasource.url=jdbc:sqlite::memory:").run(context -> {
            assertThat(context).hasNotFailed();
            assertThat(context).doesNotHaveBean(com.dlz.example.app.demo.crud.CrudDemoController.class);
        });
    }

    @Test
    void refusesExternalDemoOverridesBeforeInitializingSql() {
        WebApplicationContextRunner isolated = new WebApplicationContextRunner()
                .withUserConfiguration(DemoDatabaseConfiguration.class)
                .withPropertyValues("spring.profiles.active=crud-demo");
        for (String[] config : new String[][]{
                {"server.address=127.0.0.1", "spring.datasource.url=jdbc:sqlite:forbidden.db"},
                {"server.address=0.0.0.0", "spring.datasource.url=jdbc:sqlite::memory:"}}) {
            isolated.withPropertyValues(config).run(context -> {
                assertThat(context).hasFailed();
                assertThat(context.getStartupFailure()).hasRootCauseMessage("crud-demo requires loopback and in-memory SQLite");
            });
        }
    }

    @Test
    void linkedAddresses() {
        application.withPropertyValues("spring.profiles.active=crud-demo").run(context -> {
            assertThat(context).hasNotFailed();
            assertThat(context.getEnvironment().getProperty("spring.datasource.url")).isEqualTo("jdbc:sqlite::memory:");
            MockMvc mvc = MockMvcBuilders.webAppContextSetup(context).build();
            String region = "/demo/crud/region/select";
            String api = "/demo/crud/address";
            mvc.perform(get(region)).andExpect(jsonPath("$.data.length()").value(2));
            mvc.perform(get(region).param("code", "33")).andExpect(jsonPath("$.data[0].code").value("3301"))
                    .andExpect(jsonPath("$.data[0].name").value("杭州市"));
            mvc.perform(get(region).param("code", "3301")).andExpect(jsonPath("$.data[0].code").value("330106"));
            mvc.perform(get(region).param("code", "unknown")).andExpect(jsonPath("$.data.length()").value(0));
            mvc.perform(get(api + "/list").param("_like_name", "林").param("cityCode", "3301"))
                    .andExpect(jsonPath("$.data.total").value(1))
                    .andExpect(jsonPath("$.data.records[0].name").value("林子涵"));
            mvc.perform(get(api + "/list").param("size", "1").param("current", "2"))
                    .andExpect(jsonPath("$.data.total").value(6)).andExpect(jsonPath("$.data.records[0].id").value(5));
            mvc.perform(get(api + "/list").param("size", "9999")).andExpect(jsonPath("$.success").value(false));

            String row = "{\"name\":\"测试用户\",\"provinceCode\":\"33\",\"cityCode\":\"3301\","
                    + "\"districtCode\":\"330106\",\"street\":\"文三路\"}";
            mvc.perform(post(api + "/save").contentType(MediaType.APPLICATION_JSON).content(row.replace("330106", "320106")))
                    .andExpect(jsonPath("$.success").value(false));
            mvc.perform(post(api + "/save").contentType(MediaType.APPLICATION_JSON).content(row))
                    .andExpect(jsonPath("$.success").value(true)).andExpect(jsonPath("$.data.id").value(7));
            String edit = "{\"id\":7," + row.substring(1);
            mvc.perform(post(api + "/update").contentType(MediaType.APPLICATION_JSON).content(edit.replace("3301\"", "3201\"")))
                    .andExpect(jsonPath("$.success").value(false));
            mvc.perform(post(api + "/update").contentType(MediaType.APPLICATION_JSON).content(edit.replace("330106", "330108")))
                    .andExpect(jsonPath("$.success").value(true));
            mvc.perform(get(api + "/detail").param("id","7")).andExpect(jsonPath("$.data.districtCode").value("330108"));
            mvc.perform(post(api + "/remove").param("ids", "7")).andExpect(jsonPath("$.success").value(true));
            mvc.perform(get(api + "/detail").param("id", "7")).andExpect(jsonPath("$.success").value(false));
            mvc.perform(get("/test/t2")).andExpect(status().isUnauthorized());
        });
    }
}
