package Widok;

import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class WebServerTest {
    @Test
    void cartQuantityUsesSubmittedValue() {
        assertEquals(3, WebServer.parseCartQuantity(Map.of("ilosc", "3"), Map.of()));
    }

    @Test
    void cartQuantityFallsBackToQueryThenDefault() {
        assertEquals(2, WebServer.parseCartQuantity(Map.of(), Map.of("ilosc", "2")));
        assertEquals(1, WebServer.parseCartQuantity(Map.of(), Map.of()));
        assertEquals(1, WebServer.parseCartQuantity(Map.of("ilosc", ""), Map.of()));
    }

    @Test
    void cartQuantityRejectsInvalidPositiveQuantity() {
        assertThrows(IllegalArgumentException.class,
                () -> WebServer.parseCartQuantity(Map.of("ilosc", "0"), Map.of()));
        assertThrows(IllegalArgumentException.class,
                () -> WebServer.parseCartQuantity(Map.of("ilosc", "abc"), Map.of()));
    }
}
