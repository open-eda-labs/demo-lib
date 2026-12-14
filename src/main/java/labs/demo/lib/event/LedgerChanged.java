package labs.demo.lib.event;

import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.databind.annotation.JsonNaming;
import java.time.OffsetDateTime;

/** Corpo de ledger.changed: estado inteiro da conta, em centavos (int64); entry só quando houve lançamento. */
@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
public record LedgerChanged(String accountId, long version, long postedCents, long availableCents, Entry entry) {

    public LedgerChanged {
        // events/README.md: o esquema não confere isto; o consumidor confere.
        if (availableCents > postedCents) {
            throw new IllegalArgumentException("available_cents maior que posted_cents");
        }
    }

    @JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
    public record Entry(String entryId, String paymentId, long amountCents, String kind, OffsetDateTime bookedAt) {}
}
