package labs.demo.lib.autoconfigure;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Objects;
import javax.crypto.spec.SecretKeySpec;
import labs.demo.lib.event.EventReader;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.AutoConfigureAfter;
import org.springframework.boot.autoconfigure.AutoConfigureBefore;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnResource;
import org.springframework.boot.autoconfigure.jackson.JacksonAutoConfiguration;
import org.springframework.boot.autoconfigure.security.servlet.UserDetailsServiceAutoConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.oauth2.core.DelegatingOAuth2TokenValidator;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwtClaimNames;
import org.springframework.security.oauth2.jwt.JwtClaimValidator;
import org.springframework.security.oauth2.jwt.JwtValidators;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.util.Assert;

/** Registrada em META-INF/spring.factories, como no Boot 2.7. */
@Configuration(proxyBeanMethods = false)
@AutoConfigureAfter(JacksonAutoConfiguration.class)
// Antes do usuário com senha gerada do Boot, que só sai quando não há JwtDecoder (e iria para o log).
@AutoConfigureBefore(UserDetailsServiceAutoConfiguration.class)
public class DemoLibAutoConfiguration {

    /**
     * Identidade de quem pede: JWT HS256 validado pelo Spring Security (assinatura, exp e nbf); o sub é a conta.
     * exp e sub obrigatórios: o validador padrão aceita token sem exp para sempre.
     */
    @Bean
    @ConditionalOnMissingBean
    JwtDecoder jwtDecoder(@Value("${demo.jwt.secret}") String secret) {
        byte[] key = secret.getBytes(StandardCharsets.UTF_8);
        Assert.isTrue(key.length >= 32, "demo.jwt.secret precisa de 32 bytes ou mais (HS256)");
        NimbusJwtDecoder decoder = NimbusJwtDecoder.withSecretKey(new SecretKeySpec(key, "HmacSHA256"))
                .macAlgorithm(MacAlgorithm.HS256).build();
        decoder.setJwtValidator(new DelegatingOAuth2TokenValidator<>(JwtValidators.createDefault(),
                new JwtClaimValidator<Instant>(JwtClaimNames.EXP, Objects::nonNull),
                new JwtClaimValidator<String>(JwtClaimNames.SUB, Objects::nonNull)));
        return decoder;
    }

    /** Só quando o serviço traz a cópia do contrato (contract/events) no classpath. */
    @Bean
    @ConditionalOnMissingBean
    @ConditionalOnResource(resources = "classpath:events/headers/schema.yaml")
    EventReader eventReader(ObjectMapper json) {
        return new EventReader(json);
    }
}
