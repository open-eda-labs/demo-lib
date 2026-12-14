package labs.demo.lib.autoconfigure;

import static org.assertj.core.api.Assertions.assertThat;

import labs.demo.lib.Jwt;
import labs.demo.lib.event.EventReader;
import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.autoconfigure.jackson.JacksonAutoConfiguration;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.security.oauth2.jwt.JwtDecoder;

class DemoLibAutoConfigurationTest {

    static final String SECRET = "segredo-sintetico-de-teste-com-32-bytes";

    final ApplicationContextRunner runner = new ApplicationContextRunner()
            .withConfiguration(AutoConfigurations.of(JacksonAutoConfiguration.class, DemoLibAutoConfiguration.class));

    @Test
    void identidadeVemDoSubDoJwtHs256() {
        runner.withPropertyValues("demo.jwt.secret=" + SECRET).run(ctx ->
                assertThat(ctx.getBean(JwtDecoder.class).decode(Jwt.sign(SECRET, 60)).getSubject()).isEqualTo("chaos"));
    }

    @Test
    void segredoCurtoNaoSobe() {
        runner.withPropertyValues("demo.jwt.secret=curto").run(ctx -> assertThat(ctx).hasFailed());
    }

    @Test
    void semEsquemasNoClasspathNaoHaLeitorDeEventos() {
        runner.withPropertyValues("demo.jwt.secret=" + SECRET).run(ctx -> assertThat(ctx).doesNotHaveBean(EventReader.class));
    }
}
