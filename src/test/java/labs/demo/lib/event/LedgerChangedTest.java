package labs.demo.lib.event;

import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

class LedgerChangedTest {

    @Test
    void disponivelMaiorQueLancadoEhInvalido() {
        // events/README.md: o esquema não confere available_cents <= posted_cents; o consumidor confere.
        assertThrows(IllegalArgumentException.class, () -> new LedgerChanged("acc-1", 1, 100, 101, null));
    }
}
