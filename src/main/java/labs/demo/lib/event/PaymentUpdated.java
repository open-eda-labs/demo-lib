package labs.demo.lib.event;

import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Corpo de payment.updated. Dinheiro é inteiro em centavos (int64). Nomes por @JsonProperty: o Jackson 2.13 não
 * aplica @JsonNaming no construtor de record.
 */
public record PaymentUpdated(
        @JsonProperty("payment_id") String paymentId,
        @JsonProperty("account_id") String accountId,
        @JsonProperty("version") long version,
        @JsonProperty("status") String status,
        @JsonProperty("amount_cents") long amountCents,
        @JsonProperty("end_to_end_id") String endToEndId) {}
