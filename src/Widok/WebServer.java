package Widok;

import Model.*;
import Kontroler.*;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import java.io.*;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

public class WebServer {
    private static final int PORT = 8080;
    private static EncjaFasada model;
    private static Uzytkownik klient; // na razie jeden zalogowany użytkownik (uproszczenie)

    public static void main(String[] args) throws IOException {
        // 1. Inicjalizacja logiki – dokładnie jak wcześniej
        IDAO dao = new DAO();
        IFabrykaEncji fabryka = new FabrykaSklepu();
        model = new EncjaFasada(dao, fabryka);
        klient = dao.pobierzUzytkownika("jan_kowalski"); // lub z formularza logowania

        // 2. Start serwera HTTP
        HttpServer server = HttpServer.create(new InetSocketAddress(PORT), 0);
        server.createContext("/", WebServer::handleStatic);
        server.createContext("/zloz-zamowienie", WebServer::handleZamowienie);
        server.setExecutor(java.util.concurrent.Executors.newCachedThreadPool());
        server.start();
        System.out.println("Serwer działa: http://localhost:" + PORT);
    }

    // Serwowanie plików HTML z resources/static
    private static void handleStatic(HttpExchange exchange) throws IOException {
        String path = exchange.getRequestURI().getPath();
        if (path.equals("/")) path = "/oferta.html";
        String resource = "/static" + path;
        InputStream is = WebServer.class.getResourceAsStream(resource);
        if (is == null) {
            send(exchange, 404, "text/plain", "404 – nie znaleziono");
            return;
        }
        byte[] body = is.readAllBytes();
        send(exchange, 200, "text/html; charset=utf-8", new String(body, StandardCharsets.UTF_8));
    }

    // Obsługa POST z formularza „Złóż zamówienie”
    private static void handleZamowienie(HttpExchange exchange) throws IOException {
        if (!"POST".equalsIgnoreCase(exchange.getRequestMethod())) {
            send(exchange, 405, "text/plain", "Metoda niedozwolona");
            return;
        }
        String body = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
        Map<String, String> params = parseForm(body);
        String email = params.getOrDefault("email", "");

        try {
            // Zakładamy, że koszyk jest już w modelu (np. wcześniej dodany przez /dodaj-do-koszyka)
            Zamowienie z = new Zamowienie();
            z.setKlient(klient);
            z.setEmail(email);
            // Pozycje można przekazać z koszyka modelu:
            // dla uproszczenia – załóżmy, że model.koszyk jest wypełniony
            Produkt[] zawartosc = model.pobierzZawartosc();
            // (grupowanie pozycji – możesz użyć tej samej logiki co w Swing)
            // ... dodaj pozycje do z ...
            int id = model.zapiszZamowienie(z);
            model.wyczysc();
            send(exchange, 200, "text/html; charset=utf-8",
                    "<h1>Zamówienie nr " + id + " złożone</h1><a href='/'>Wróć</a>");
        } catch (RuntimeException e) {
            send(exchange, 500, "text/plain", "Błąd: " + e.getMessage());
        }
    }

    // Prosty parser application/x-www-form-urlencoded
    private static Map<String, String> parseForm(String body) {
        Map<String, String> map = new HashMap<>();
        for (String pair : body.split("&")) {
            String[] kv = pair.split("=", 2);
            if (kv.length == 2) {
                try {
                    map.put(URLDecoder.decode(kv[0], StandardCharsets.UTF_8),
                            URLDecoder.decode(kv[1], StandardCharsets.UTF_8));
                } catch (Exception ignored) {}
            }
        }
        return map;
    }

    private static void send(HttpExchange exchange, int status, String contentType, String body) throws IOException {
        byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", contentType);
        exchange.sendResponseHeaders(status, bytes.length);
        try (OutputStream os = exchange.getResponseBody()) {
            os.write(bytes);
        }
    }
}