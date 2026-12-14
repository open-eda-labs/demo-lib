package labs.demo.lib.event;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.dataformat.yaml.YAMLMapper;
import com.networknt.schema.JsonSchema;
import com.networknt.schema.JsonSchemaFactory;
import com.networknt.schema.SpecVersion;
import com.networknt.schema.ValidationMessage;
import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import org.springframework.core.io.ClassPathResource;

/**
 * Lê um evento do stream PAY: cabeçalhos e corpo validados pelo JSON Schema do contrato (classpath events/),
 * depois o record tipado. Evento inválido vira IllegalArgumentException com o motivo, nunca com o texto do evento.
 */
public final class EventReader {

    static final Map<String, Class<?>> TYPES = Map.of("payment.updated", PaymentUpdated.class, "ledger.changed", LedgerChanged.class);

    private final ObjectMapper json;
    private final Map<String, JsonSchema> schemas = new HashMap<>();

    public EventReader(ObjectMapper json) {
        this.json = json;
        JsonSchemaFactory factory = JsonSchemaFactory.getInstance(SpecVersion.VersionFlag.V202012);
        YAMLMapper yaml = new YAMLMapper();
        for (String name : new String[] {"headers", "payment.updated", "ledger.changed"}) {
            try (InputStream in = new ClassPathResource("events/" + name + "/schema.yaml").getInputStream()) {
                schemas.put(name, factory.getSchema(yaml.readTree(in)));
            } catch (IOException e) {
                throw new UncheckedIOException(e);
            }
        }
    }

    public Event read(String subject, Map<String, String> headers, byte[] body) {
        check("headers", json.valueToTree(headers));
        Class<?> type = TYPES.get(subject);
        if (type == null || !subject.equals(headers.get("ce-type"))) {
            throw new IllegalArgumentException("assunto fora de " + TYPES.keySet() + " ou diferente de ce-type");
        }
        JsonNode tree;
        try {
            tree = json.readTree(body);
        } catch (IOException e) {
            throw new IllegalArgumentException("corpo não é JSON");
        }
        check(subject, tree);
        try {
            return new Event(headers.get("ce-source"), headers.get("ce-id"), json.treeToValue(tree, type));
        } catch (JsonProcessingException e) {
            // A mensagem do Jackson cita trechos do corpo; só a regra do record (causa) é segura.
            throw new IllegalArgumentException(e.getCause() instanceof IllegalArgumentException cause
                    ? cause.getMessage() : "corpo fora do formato: " + e.getClass().getSimpleName());
        }
    }

    private void check(String schema, JsonNode node) {
        Set<ValidationMessage> errors = schemas.get(schema).validate(node);
        if (!errors.isEmpty()) {
            throw new IllegalArgumentException(schema + ": " + errors.stream().map(ValidationMessage::getMessage)
                    .sorted().collect(Collectors.joining("; ")));
        }
    }
}
