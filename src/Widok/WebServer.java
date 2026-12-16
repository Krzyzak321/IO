package Widok;

import Model.*;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import java.io.*;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;

public class WebServer {
    private static final int PORT = 8080;
    private static EncjaFasada model;
    private static Uzytkownik klient;

    public static void main(String[] args) throws IOException {
        IDAO dao = new DAO();
        IFabrykaEncji fabryka = new FabrykaSklepu();
        model = new EncjaFasada(dao, fabryka);
        klient = dao.pobierzUzytkownika("jan_kowalski"); // uproszczenie – jeden użytkownik

        HttpServer server = HttpServer.create(new InetSocketAddress(PORT), 0);
        server.createContext("/", WebServer::handleStatic);
        server.createContext("/dodaj-do-koszyka", WebServer::handleDodajDoKoszyka);
        server.createContext("/zloz-zamowienie", WebServer::handleZamowienie);
        server.setExecutor(java.util.concurrent.Executors.newCachedThreadPool());
        server.start();
        System.out.println("Serwer działa: http://localhost:" + PORT);
    }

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

    private static void handleDodajDoKoszyka(HttpExchange exchange) throws IOException {
        if (!"POST".equalsIgnoreCase(exchange.getRequestMethod())) {
            send(exchange, 405, "text/plain", "Metoda niedozwolona");
            return;
        }
        String body = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
        Map<String, String> params = parseForm(body);
        try {
            int id = Integer.parseInt(params.getOrDefault("idProduktu", "0"));
            int ilosc = Integer.parseInt(params.getOrDefault("ilosc", "1"));
            model.dodajProdukt(id, ilosc);
            send(exchange, 200, "text/html; charset=utf-8",
                    "<h1>Dodano do koszyka</h1><a href='/'>Wróć</a>");
        } catch (RuntimeException e) {
            send(exchange, 400, "text/plain", "Błąd: " + e.getMessage());
        }
    }

    private static void handleZamowienie(HttpExchange exchange) throws IOException {
        if (!"POST".equalsIgnoreCase(exchange.getRequestMethod())) {
            send(exchange, 405, "text/plain", "Metoda niedozwolona");
            return;
        }
        String body = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
        Map<String, String> params = parseForm(body);
        String email = params.getOrDefault("email", "");

        try {
            Zamowienie z = new Zamowienie();
            z.setKlient(klient);
            z.setEmail(email);

            // === TO BYŁO BRAKUJĄCE: przenieś pozycje z koszyka do zamówienia ===
            Produkt[] zawartosc = model.pobierzZawartosc();
            Map<Integer, Integer> ilosci = new LinkedHashMap<>();
            Map<Integer, Produkt> lookup = new LinkedHashMap<>();
            for (Produkt p : zawartosc) {
                if (p == null) continue;
                ilosci.merge(p.getIdProduktu(), 1, Integer::sum);
                lookup.putIfAbsent(p.getIdProduktu(), p);
            }
            for (Map.Entry<Integer, Integer> e : ilosci.entrySet()) {
                Produkt p = lookup.get(e.getKey());
                z.dodajPozycje(new PozycjaZamowienia(p, e.getValue()));
            }
            // ================================================================

            int id = model.zapiszZamowienie(z);
            model.wyczysc();
            send(exchange, 200, "text/html; charset=utf-8",
                    "<h1>Zamówienie nr " + id + " złożone</h1><a href='/'>Wróć</a>");
        } catch (RuntimeException e) {
            send(exchange, 500, "text/plain", "Błąd: " + e.getMessage());
        }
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