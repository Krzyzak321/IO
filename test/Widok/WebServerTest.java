package Widok;

import org.junit.jupiter.api.Test;

import java.sql.SQLException;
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

    @Test
    void orderFieldsPreferSubmittedBodyAndCanFallBackToQuery() {
        assertEquals("klient@example.com",
                WebServer.formValue(Map.of("email", "klient@example.com"), Map.of(), "email"));
        assertEquals("ul. Rowerowa 1",
                WebServer.formValue(Map.of(), Map.of("adres", "ul. Rowerowa 1"), "adres"));
        assertEquals("ul. Rowerowa 1",
                WebServer.formValue(Map.of("adres", ""), Map.of("adres", "ul. Rowerowa 1"), "adres"));
    }

    @Test
    void urlEncodedCheckoutBodyIsParsedExactly() {
        Map<String, String> values = WebServer.parseForm(
                "_csrf=test-token&email=ania%2Bshop%40example.com&adres=ul.+Rowerowa+15%2C+Warszawa");
        assertEquals("test-token", values.get("_csrf"));
        assertEquals("ania+shop@example.com", values.get("email"));
        assertEquals("ul. Rowerowa 15, Warszawa", values.get("adres"));
    }

    @Test
    void checkoutAliasesAreAcceptedWithoutChangingSubmittedValues() {
        assertEquals("ania@example.com",
                WebServer.formValue(Map.of("emailAddress", " ania@example.com "),
                        Map.of(), "email", "emailAddress"));
        assertEquals("ul. Testowa 2",
                WebServer.formValue(Map.of(), Map.of("address", " ul. Testowa 2 "),
                        "adres", "address"));
    }

    @Test
    void orderIdUsesSubmittedValueOrLatestOrderFallback() {
        assertEquals(17, WebServer.resolveOrderId("17", 4));
        assertEquals(4, WebServer.resolveOrderId(null, 4));
        assertEquals(4, WebServer.resolveOrderId("", 4));
        assertThrows(IllegalArgumentException.class,
                () -> WebServer.resolveOrderId("abc", 4));
    }

    @Test
    void databaseFailuresExposeSqlStateAndCauseMessage() {
        RuntimeException failure = new RuntimeException("DAO failed",
                new SQLException("missing procedure", "42S02"));

        assertEquals("Błąd bazy danych (SQLSTATE 42S02): missing procedure",
                WebServer.describeFailure(failure));
    }
}
