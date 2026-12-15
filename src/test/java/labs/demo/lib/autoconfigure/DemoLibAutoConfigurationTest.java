package labs.demo.lib.autoconfigure;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.nimbusds.jose.JWSAlgorithm;
import com.nimbusds.jose.JWSHeader;
import com.nimbusds.jose.crypto.MACSigner;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.SignedJWT;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Date;

import labs.demo.lib.Jwt;
import labs.demo.lib.event.EventReader;
import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.autoconfigure.jackson.JacksonAutoConfiguration;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtValidationException;

class DemoLibAutoConfigurationTest {

    static final String SECRET = "segredo-sintetico-de-teste-com-32-bytes";

    final ApplicationContextRunner runner = new ApplicationContextRunner()
            .withConfiguration(AutoConfigurations.of(JacksonAutoConfiguration.class, DemoLibAutoConfiguration.class));

    @Test
    void identidadeVemDoSubDoJwtHs256() {
        runner.withPropertyValues("demo.jwt.secret=" + SECRET).run(ctx ->
                assertThat(ctx.getBean(JwtDecoder.class).decode(Jwt.sign(SECRET, 60)).getSubject()).isEqualTo("chaos"));
    }

    /** JWT HS256 válido na assinatura, com as claims dadas. */
    static String signed(JWTClaimsSet claims) throws Exception {
        SignedJWT jwt = new SignedJWT(new JWSHeader(JWSAlgorithm.HS256), claims);
        jwt.sign(new MACSigner(SECRET.getBytes(StandardCharsets.UTF_8)));
        return jwt.serialize();
    }

    @Test
    void semExpOuSemSubNaoPassa() throws Exception {
        Date future = Date.from(Instant.now().plusSeconds(60));
        String noExp = signed(new JWTClaimsSet.Builder().subject("acc-1").build());
        String noSub = signed(new JWTClaimsSet.Builder().expirationTime(future).build());
        runner.withPropertyValues("demo.jwt.secret=" + SECRET).run(ctx -> {
            JwtDecoder decoder = ctx.getBean(JwtDecoder.class);
            assertThatThrownBy(() -> decoder.decode(noExp)).isInstanceOf(JwtValidationException.class);
            assertThatThrownBy(() -> decoder.decode(noSub)).isInstanceOf(JwtValidationException.class);
        });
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
