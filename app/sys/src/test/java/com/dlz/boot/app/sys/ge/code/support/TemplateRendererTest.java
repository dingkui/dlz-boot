package com.dlz.boot.app.sys.ge.code.support;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class TemplateRendererTest {
    @Test
    void expandsOnlyDeclaredDataAndDoesNotEvaluateReplacementText() {
        String text = "{{entity}}:{{#entityColumns}}{{^primaryKey}}{{propertyName}};{{/primaryKey}}{{/entityColumns}}";
        String output = TemplateRenderer.render("entity", text, Map.of("entity", "{{unknown}}"), List.of(
                Map.of("primaryKey", true, "propertyName", "id"),
                Map.of("primaryKey", false, "propertyName", "userName")));
        assertThat(output).isEqualTo("{{unknown}}:userName;");
    }

    @Test
    void rejectsExpressionsUnknownVariablesAndMalformedBlocksEvenInInactiveBranches() {
        for (String invalid : List.of(
                "{{entity.toUpperCase()}}", "{{entity.class}}", "{{unknown}}", "{{propertyName}}",
                "{{#hasWrapper}}{{unknown}}{{/hasWrapper}}", "{{#unknown}}{{/unknown}}",
                "{{entity", "{{}}", "{{/hasWrapper}}", "{{#hasWrapper}}", "{{#ge}}{{/logicalDelete}}",
                "{{#entityColumns}}{{#entityColumns}}{{/entityColumns}}{{/entityColumns}}",
                "{{#ge}}".repeat(17) + "{{entity}}" + "{{/ge}}".repeat(17))) {
            assertThatThrownBy(() -> TemplateRenderer.validate("entity", invalid))
                    .as(invalid).isInstanceOf(IllegalArgumentException.class);
        }
        assertThatThrownBy(() -> TemplateRenderer.validate("../entity", "{{entity}}"))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
