package example;

import com.dlz.boot.app.sys.ge.code.CodeController;
import com.dlz.boot.app.sys.ge.code.DatasourceController;
import com.dlz.boot.base.auth.aspect.AuthAspect;
import com.dlz.boot.base.auth.config.AuthAutoConfiguration;
import com.dlz.boot.base.auth.util.ITokenUserExtractor;
import com.dlz.boot.app.sys.ge.code.CodeAutoConfiguration;
import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.test.context.runner.WebApplicationContextRunner;
import org.springframework.core.io.ClassPathResource;

import javax.servlet.http.HttpServletRequest;
import java.io.IOException;
import java.nio.charset.StandardCharsets;

import static org.assertj.core.api.Assertions.assertThat;

class Boot2AllInOneTest {
    @Test
    void generatedClassesAndTemplatesUseBoot2Apis() throws Exception {
        assertThat(ITokenUserExtractor.class.getMethod("getUser", HttpServletRequest.class)).isNotNull();
        assertThat(resource("db/code-templates.sql")).contains("import {{validationPackage}}.validation.Valid;");
        assertThat(new ClassPathResource("templates/java/mapper.xml.vm").exists()).isFalse();
        assertThat(resource("META-INF/spring/org.springframework.boot.autoconfigure.AutoConfiguration.imports")
                .lines().filter(line -> !line.isBlank()).toList())
                .doesNotHaveDuplicates()
                .contains(AuthAutoConfiguration.class.getName(),
                        "com.dlz.boot.app.comm.lookup.SysLookupAutoConfiguration",
                        "com.dlz.boot.base.config.SysAutoConfiguration",
                        CodeAutoConfiguration.class.getName(),
                        "com.dlz.boot.plugin.swagger.SwaggerConfiguration");
    }

    @Test
    void codeEndpointsAreOptInEvenWhenAuthIsPresent() {
        var app = new WebApplicationContextRunner()
                .withConfiguration(AutoConfigurations.of(AuthAutoConfiguration.class, CodeAutoConfiguration.class));
        app.run(context -> assertThat(context).hasNotFailed().hasSingleBean(AuthAspect.class)
                .doesNotHaveBean(CodeController.class).doesNotHaveBean(DatasourceController.class));
        app.withPropertyValues("dlz.boot.app.code.enabled=true")
                .run(context -> assertThat(context).hasNotFailed().hasSingleBean(CodeController.class)
                        .hasSingleBean(DatasourceController.class));
    }

    private static String resource(String path) throws IOException {
        try (var input = new ClassPathResource(path).getInputStream()) {
            return new String(input.readAllBytes(), StandardCharsets.UTF_8);
        }
    }
}
