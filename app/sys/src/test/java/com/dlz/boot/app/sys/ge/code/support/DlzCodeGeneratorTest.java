package com.dlz.boot.app.sys.ge.code.support;

import org.junit.jupiter.api.Test;
import org.springframework.core.io.ClassPathResource;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.SingleConnectionDataSource;
import org.springframework.jdbc.datasource.init.ResourceDatabasePopulator;

import static org.assertj.core.api.Assertions.*;

class DlzCodeGeneratorTest {
    @Test
    void bootstrapPreservesEditsAndDisabledTemplates() {
        var source = new SingleConnectionDataSource("jdbc:sqlite::memory:", true);
        try {
            var init = new ResourceDatabasePopulator(new ClassPathResource("db/code-templates.sql"));
            init.execute(source);
            var jdbc = new JdbcTemplate(source);
            jdbc.update("UPDATE sys_code_template SET enabled=0, content='custom' WHERE template_key='entity'");
            init.execute(source);
            assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM sys_code_template", Integer.class))
                    .isEqualTo(TemplateRenderer.KEYS.size());
            assertThat(jdbc.queryForObject("SELECT content FROM sys_code_template WHERE template_key='entity' AND enabled=0", String.class))
                    .isEqualTo("custom");
            var generator = new DlzCodeGenerator();
            generator.setTemplateDataSource(source);
            assertThatThrownBy(generator::run).isInstanceOf(IllegalArgumentException.class).hasMessageContaining("entity");
        } finally {
            source.destroy();
        }
    }
}
