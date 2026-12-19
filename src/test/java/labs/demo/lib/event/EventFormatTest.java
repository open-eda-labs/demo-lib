package labs.demo.lib.event;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.OffsetDateTime;
import org.junit.jupiter.api.Test;

/** Formato dos corpos, com os exemplos válidos do contrato (pay-platform, events/<tipo>/valid.yaml). */
class EventFormatTest {

    final ObjectMapper json = new ObjectMapper().findAndRegisterModules();

    @Test
    void paymentUpdatedEmCentavos() throws Exception {
        assertEquals(new PaymentUpdated("pay-0001", "acc-0001", 3, "SENT", 1050, "E1234ABCD202612141530abcDEF12345"),
                json.readValue("""
                        {"payment_id": "pay-0001", "account_id": "acc-0001", "version": 3, "status": "SENT",
                         "amount_cents": 1050, "end_to_end_id": "E1234ABCD202612141530abcDEF12345"}""", PaymentUpdated.class));
    }

    @Test
    void ledgerChangedComLancamento() throws Exception {
        LedgerChanged l = json.readValue("""
                {"account_id": "acc-0001", "version": 7, "posted_cents": 98950, "available_cents": 97900,
                 "entry": {"entry_id": "ent-0001", "payment_id": "pay-0001", "amount_cents": 1050, "kind": "DEBIT",
                           "booked_at": "2026-12-14T15:30:02Z"}}""", LedgerChanged.class);
        assertEquals(new LedgerChanged("acc-0001", 7, 98950, 97900, new LedgerChanged.Entry("ent-0001", "pay-0001", 1050,
                "DEBIT", OffsetDateTime.parse("2026-12-14T15:30:02Z"))), l);
    }

    @Test
    void disponivelMaiorQueLancadoEhInvalido() {
        // events/README.md: o esquema não confere available_cents <= posted_cents; o consumidor confere.
        assertThrows(IllegalArgumentException.class, () -> new LedgerChanged("acc-1", 1, 100, 101, null));
    }
}
