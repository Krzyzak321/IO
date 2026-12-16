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

    private static KontrolerKlienta kontroler;
    private static EncjaFasada model;
    private static Uzytkownik klient;

    public static void main(String[] args) throws IOException {
        // 1. Zbuduj warstwy: DAO → fasada → obsługa → kontroler
        IDAO dao = new DAO();
        IFabrykaEncji fabryka = new FabrykaSklepu();

        model = new EncjaFasada(dao, fabryka);
        ObslugaKonta obslugaKonta = new ObslugaKonta(dao, fabryka);
        ObslugaZamowien obslugaZamowien = new ObslugaZamowien(model, model, model, fabryka);
        ObslugaProduktow obslugaProduktow = new ObslugaProduktow(model);

        kontroler = new KontrolerKlienta(obslugaZamowien, obslugaProduktow, obslugaKonta);

        // 2. Zaloguj testowego klienta (na razie na sztywno)
        klient = dao.pobierzUzytkownika("jan_kowalski");
        if (klient == null) {
            System.err.println("BŁĄD: brak użytkownika jan_kowalski w bazie. " +
                    "Uruchom danetest.sql.");
            return;
        }
        kontroler.ustawKlienta(klient);
        System.out.println("Zalogowano: " + klient.getLogin() + " (id=" + klient.getId() + ")");

        // 3. Start serwera HTTP
        HttpServer server = HttpServer.create(new InetSocketAddress(PORT), 0);
        server.createContext("/", WebServer::handleStatic);
        server.createContext("/dodaj-do-koszyka", WebServer::handleDodajDoKoszyka);
        server.createContext("/zloz-zamowienie", WebServer::handleZamowienie);
        server.setExecutor(java.util.concurrent.Executors.newCachedThreadPool());
        server.start();
        System.out.println("Serwer działa: http://localhost:" + PORT);
    }

    // --- Serwowanie plików HTML ---
    private static void handleStatic(HttpExchange exchange) throws IOException {
        String path = exchange.getRequestURI().getPath();
        if (path.equals("/")) path = "/oferta.html";
        String resource = "/static" + path;
        InputStream is = WebServer.class.getResourceAsStream(resource);
        if (is == null) {
            send(exchange, 404, "text/plain", "404 – nie znaleziono: " + resource);
            return;
        }
        byte[] body = is.readAllBytes();
        send(exchange, 200, "text/html; charset=utf-8", new String(body, StandardCharsets.UTF_8));
    }

    // --- Dodawanie do koszyka przez KONTROLER ---
    private static void handleDodajDoKoszyka(HttpExchange exchange) throws IOException {
        if (!"POST".equalsIgnoreCase(exchange.getRequestMethod())) {
            send(exchange, 405, "text/plain", "Metoda niedozwolona");
            return;
        }
        Map<String, String> params = parseForm(readBody(exchange));
        try {
            int id = Integer.parseInt(params.getOrDefault("idProduktu", "0"));
            int ilosc = Integer.parseInt(params.getOrDefault("ilosc", "1"));
            kontroler.dodajDoKoszyka(id, ilosc);
            send(exchange, 200, "text/html; charset=utf-8",
                    "<h1>Dodano do koszyka</h1><a href='/'>Wróć</a>");
        } catch (RuntimeException e) {
            send(exchange, 400, "text/plain", "Błąd: " + e.getMessage());
        }
    }

    // --- Składanie zamówienia przez KONTROLER ---
    private static void handleZamowienie(HttpExchange exchange) throws IOException {
        if (!"POST".equalsIgnoreCase(exchange.getRequestMethod())) {
            send(exchange, 405, "text/plain", "Metoda niedozwolona");
            return;
        }
        Map<String, String> params = parseForm(readBody(exchange));
        String email = params.getOrDefault("email", "");

        try {
            // Kontroler buduje zamówienie z koszyka i zapisuje je przez DAO
            kontroler.utworzZamowienie();
            boolean oplacone = kontroler.zaplac(email);

            int id = model.wezId();
            String status = oplacone ? "OPŁACONE" : "NOWE";
            send(exchange, 200, "text/html; charset=utf-8",
                    "<h1>Zamówienie nr " + id + " złożone (" + status + ")</h1>" +
                            "<a href='/'>Wróć</a>");
        } catch (RuntimeException e) {
            send(exchange, 500, "text/plain", "Błąd: " + e.getMessage());
        }
    }

    private static String readBody(HttpExchange exchange) throws IOException {
        return new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
    }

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

    private static void send(HttpExchange exchange, int status,
                             String contentType, String body) throws IOException {
        byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", contentType);
        exchange.sendResponseHeaders(status, bytes.length);
        try (OutputStream os = exchange.getResponseBody()) {
            os.write(bytes);
        }
    }
}