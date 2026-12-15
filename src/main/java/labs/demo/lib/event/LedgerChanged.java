package labs.demo.lib.event;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.time.OffsetDateTime;

/** Corpo de ledger.changed: estado inteiro da conta, em centavos (int64); entry só quando houve lançamento. */
public record LedgerChanged(
        @JsonProperty("account_id") String accountId,
        long version,
        @JsonProperty("posted_cents") long postedCents,
        @JsonProperty("available_cents") long availableCents,
        Entry entry) {

    public LedgerChanged {
        // events/README.md: o esquema não confere isto; o consumidor confere.
        if (availableCents > postedCents) {
            throw new IllegalArgumentException("available_cents maior que posted_cents");
        }
    }

    public record Entry(
            @JsonProperty("entry_id") String entryId,
            @JsonProperty("payment_id") String paymentId,
            @JsonProperty("amount_cents") long amountCents,
            String kind,
            @JsonProperty("booked_at") OffsetDateTime bookedAt) {}
}
