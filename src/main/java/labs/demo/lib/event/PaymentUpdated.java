package labs.demo.lib.event;

import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.databind.annotation.JsonNaming;

/** Corpo de payment.updated. Dinheiro é inteiro em centavos (int64). */
@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
public record PaymentUpdated(String paymentId, String accountId, long version, String status, long amountCents,
        String endToEndId) {}
