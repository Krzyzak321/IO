package Widok;

import Kontroler.*;
import Model.*;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;

public final class WebServer {
    private static final String COOKIE_NAME = "SKLEP_SESSION";
    private static final int MAX_REQUEST_BYTES = 16_384;
    private static final long SESSION_MAX_IDLE_MILLIS = 12 * 60 * 60 * 1000L;
    private static final IDAO DAO = new DAO();
    private static final IFabrykaEncji FACTORY = new FabrykaSklepu();
    private static final Map<String, AppSession> SESSIONS = new ConcurrentHashMap<>();

    private WebServer() { }

    public static void main(String[] args) throws IOException {
        int port = Integer.parseInt(System.getenv().getOrDefault("WEB_PORT", "8080"));
        int productCount = DAO.pobierzProduktyDoSprzedazy().length;
        HttpServer server = HttpServer.create(
                new InetSocketAddress(InetAddress.getLoopbackAddress(), port), 0);
        server.createContext("/", WebServer::handle);
        server.setExecutor(Executors.newFixedThreadPool(8));
        server.start();
        System.out.println("Sklep działa pod adresem http://localhost:" + port
                + " (dostępne produkty: " + productCount + ")");
    }

    private static final class MethodNotAllowedException extends RuntimeException { }
    private static final class CsrfValidationException extends RuntimeException { }

    private static void handle(HttpExchange exchange) throws IOException {
        exchange.setAttribute("form", null);
        AppSession session = getSession(exchange);
        try {
            String path = exchange.getRequestURI().getPath();
            if (path.equals("/static/style.css") && "GET".equals(exchange.getRequestMethod())) {
                serveCss(exchange);
                return;
            }
            if (path.equals("/") || path.equals("/oferta.html")) {
                requireMethod(exchange, "GET");
                showOffer(exchange, session);
                return;
            }
            if (path.equals("/login")) {
                if ("GET".equals(exchange.getRequestMethod())) showLogin(exchange, session);
                else if ("POST".equals(exchange.getRequestMethod())) login(exchange, session);
                else throw new MethodNotAllowedException();
                return;
            }
            if (path.equals("/rejestracja")) {
                if ("GET".equals(exchange.getRequestMethod())) showRegistration(exchange, session);
                else if ("POST".equals(exchange.getRequestMethod())) register(exchange, session);
                else throw new MethodNotAllowedException();
                return;
            }
            if (path.equals("/wyloguj")) {
                requirePostAndCsrf(exchange, session);
                logout(exchange, session);
                return;
            }
            if (path.equals("/koszyk")) {
                requireMethod(exchange, "GET");
                requireCustomer(session);
                showCart(exchange, session);
                return;
            }
            if (path.equals("/koszyk/dodaj")) {
                requirePostAndCsrf(exchange, session);
                requireCustomer(session);
                addToCart(exchange, session);
                return;
            }
            if (path.equals("/koszyk/usun")) {
                requirePostAndCsrf(exchange, session);
                requireCustomer(session);
                removeFromCart(exchange, session);
                return;
            }
            if (path.equals("/koszyk/wyczysc")) {
                requirePostAndCsrf(exchange, session);
                requireCustomer(session);
                session.model.wyczysc();
                audit(session, "Wyczyszczono koszyk");
                redirect(exchange, "/koszyk");
                return;
            }
            if (path.equals("/zamowienie")) {
                requireMethod(exchange, "GET");
                requireCustomer(session);
                showCheckout(exchange, session);
                return;
            }
            if (path.equals("/zamowienie/utworz")) {
                requirePostAndCsrf(exchange, session);
                requireCustomer(session);
                createOrder(exchange, session);
                return;
            }
            if (path.equals("/platnosc")) {
                requirePostAndCsrf(exchange, session);
                requireCustomer(session);
                pay(exchange, session);
                return;
            }
            if (path.equals("/potwierdzenie")) {
                requireMethod(exchange, "GET");
                requireCustomer(session);
                showConfirmation(exchange, session);
                return;
            }
            if (path.equals("/historia")) {
                requireMethod(exchange, "GET");
                requireCustomer(session);
                showHistory(exchange, session);
                return;
            }
            if (path.equals("/zamowienie/anuluj")) {
                requirePostAndCsrf(exchange, session);
                requireCustomer(session);
                cancelOrder(exchange, session);
                return;
            }
            if (path.equals("/zgloszenie/zwrot")) {
                requirePostAndCsrf(exchange, session);
                requireCustomer(session);
                reportReturn(exchange, session);
                return;
            }
            if (path.equals("/zgloszenie/reklamacja")) {
                requirePostAndCsrf(exchange, session);
                requireCustomer(session);
                reportComplaint(exchange, session);
                return;
            }
            if (path.equals("/admin")) {
                requireMethod(exchange, "GET");
                requireAdministrator(session);
                showAdmin(exchange, session);
                return;
            }
            if (path.equals("/admin/produkty")) {
                requireMethod(exchange, "GET");
                requireAdministrator(session);
                showAdminProducts(exchange, session);
                return;
            }
            if (path.equals("/admin/produkty/zapisz")) {
                requirePostAndCsrf(exchange, session);
                requireAdministrator(session);
                saveProduct(exchange, session);
                return;
            }
            if (path.equals("/admin/produkty/usun")) {
                requirePostAndCsrf(exchange, session);
                requireAdministrator(session);
                deleteProduct(exchange, session);
                return;
            }
            if (path.equals("/admin/uzytkownicy")) {
                requireMethod(exchange, "GET");
                requireAdministrator(session);
                showUsers(exchange, session);
                return;
            }
            if (path.equals("/admin/uzytkownicy/zapisz")) {
                requirePostAndCsrf(exchange, session);
                requireAdministrator(session);
                saveUser(exchange, session);
                return;
            }
            if (path.equals("/admin/uzytkownicy/usun")) {
                requirePostAndCsrf(exchange, session);
                requireAdministrator(session);
                deleteUser(exchange, session);
                return;
            }
            if (path.equals("/admin/reklamacje")) {
                requireMethod(exchange, "GET");
                requireAdministrator(session);
                showComplaints(exchange, session);
                return;
            }
            if (path.equals("/admin/reklamacje/rozpatrz")) {
                requirePostAndCsrf(exchange, session);
                requireAdministrator(session);
                reviewComplaint(exchange, session);
                return;
            }
            if (path.equals("/admin/zamowienia/odbierz")) {
                requirePostAndCsrf(exchange, session);
                requireAdministrator(session);
                recordReceipt(exchange, session);
                return;
            }
            if (path.equals("/magazyn")) {
                requireMethod(exchange, "GET");
                requireWarehouseWorker(session);
                showWarehouse(exchange, session);
                return;
            }
            if (path.equals("/magazyn/stan")) {
                requirePostAndCsrf(exchange, session);
                requireWarehouseWorker(session);
                updateStock(exchange, session);
                return;
            }
            sendPage(exchange, session, 404, "Nie znaleziono strony",
                    "<p>Podana strona nie istnieje.</p>");
        } catch (CsrfValidationException e) {
            session.flash = "Sesja lub formularz wygasł. Strona została odświeżona; spróbuj ponownie.";
            redirect(exchange, "/");
        } catch (IllegalArgumentException | IllegalStateException e) {
            sendPage(exchange, session, 400, "Nie można wykonać operacji", "<p class=\"error\">"
                    + escape(e.getMessage()) + "</p><p><a href=\"/\">Wróć do oferty</a></p>");
        } catch (MethodNotAllowedException e) {
            exchange.getResponseHeaders().set("Allow", "GET, POST");
            send(exchange, 405, "text/plain; charset=utf-8", "Metoda niedozwolona");
        } catch (RuntimeException e) {
            System.err.println("Błąd obsługi żądania " + exchange.getRequestURI());
            e.printStackTrace(System.err);
            sendPage(exchange, session, 500, "Wystąpił błąd",
                    "<p class=\"error\">Operacja nie powiodła się: "
                            + escape(describeFailure(e)) + "</p><p><a href=\"/koszyk\">Wróć do koszyka</a></p>");
        } finally {
            exchange.close();
        }
    }

    private static void showOffer(HttpExchange exchange, AppSession session) throws IOException {
        Map<String, String> query = parseForm(exchange.getRequestURI().getRawQuery());
        String search = query.getOrDefault("szukaj", "").trim();
        String category = query.getOrDefault("kategoria", "").trim();
        String maxPriceText = query.getOrDefault("cenaDo", "").trim();
        Double maxPrice = null;
        if (!maxPriceText.isEmpty()) {
            maxPrice = parseNonNegativeDouble(maxPriceText, "Maksymalna cena");
        }

        List<Produkt> products = new ArrayList<>();
        for (Produkt product : DAO.pobierzProduktyDoSprzedazy()) {
            if (!search.isEmpty()
                    && !contains(product.getNazwa(), search)
                    && !contains(product.getOpis(), search)
                    && !contains(product.getMarka(), search)) continue;
            if (!category.isEmpty() && !product.getKategoria().equalsIgnoreCase(category)) continue;
            if (maxPrice != null && product.getCena() > maxPrice) continue;
            products.add(product);
        }

        StringBuilder content = new StringBuilder();
        content.append("<section class=\"panel\"><h2>Wyszukaj i filtruj</h2>")
                .append("<form method=\"get\" action=\"/\" class=\"filters\">")
                .append("<label>Szukaj <input name=\"szukaj\" value=\"").append(escape(search))
                .append("\" placeholder=\"Nazwa, opis lub marka\"></label>")
                .append("<label>Kategoria <input name=\"kategoria\" value=\"").append(escape(category))
                .append("\" placeholder=\"np. Opony\"></label>")
                .append("<label>Cena do <input name=\"cenaDo\" type=\"number\" min=\"0\" step=\"0.01\" value=\"")
                .append(escape(maxPriceText)).append("\"></label>")
                .append("<button type=\"submit\">Szukaj</button> <a class=\"button secondary\" href=\"/\">Wyczyść</a>")
                .append("</form></section><section class=\"products\">");
        if (products.isEmpty()) {
            content.append("<p>Brak produktów spełniających kryteria.</p>");
        }
        for (Produkt product : products) {
            content.append("<article class=\"product\"><h2>").append(escape(product.getNazwa()))
                    .append("</h2><p>").append(escape(product.getOpis())).append("</p>")
                    .append("<p class=\"muted\">").append(escape(product.getKategoria()))
                    .append(product.getMarka().isBlank() ? "" : " · " + escape(product.getMarka()))
                    .append("</p><p><strong>").append(money(product.getCena())).append(" zł</strong>")
                    .append(" · stan: ").append(product.getStanMagazynowy()).append("</p>");
            if (isCustomer(session)) {
                content.append(formStart(session, "/koszyk/dodaj?idProduktu="
                                + product.getIdProduktu()))
                        .append(hidden("idProduktu", Integer.toString(product.getIdProduktu())))
                        .append("<label>Ilość <input type=\"number\" name=\"ilosc\" value=\"1\" min=\"1\" max=\"")
                        .append(product.getStanMagazynowy()).append("\" required></label>")
                        .append("<button type=\"submit\">Dodaj do koszyka</button></form>");
            } else {
                content.append("<a class=\"button\" href=\"/login\">Zaloguj się, aby kupić</a>");
            }
            content.append("</article>");
        }
        content.append("</section>");
        sendPage(exchange, session, 200, "Oferta sklepu", content.toString());
    }

    private static void showLogin(HttpExchange exchange, AppSession session) throws IOException {
        String content = "<section class=\"panel narrow\"><h2>Logowanie</h2>"
                + formStart(session, "/login")
                + "<label>Login <input name=\"login\" maxlength=\"50\" required autocomplete=\"username\"></label>"
                + "<label>Hasło <input type=\"password\" name=\"haslo\" required autocomplete=\"current-password\"></label>"
                + "<button type=\"submit\">Zaloguj</button></form>"
                + "<p>Nie masz konta? <a href=\"/rejestracja\">Zarejestruj się</a></p></section>";
        sendPage(exchange, session, 200, "Logowanie", content);
    }

    private static void login(HttpExchange exchange, AppSession session) throws IOException {
        requireCsrf(exchange, session);
        Map<String, String> params = readForm(exchange);
        Uzytkownik user = session.accounts.zaloguj(params.get("login"), params.get("haslo"));
        session.setUser(user);
        session.lastAccess = System.currentTimeMillis();
        audit(session, "Logowanie");
        redirect(exchange, "/");
    }

    private static void showRegistration(HttpExchange exchange, AppSession session) throws IOException {
        String content = "<section class=\"panel narrow\"><h2>Rejestracja konta</h2>"
                + formStart(session, "/rejestracja")
                + "<label>Login <input name=\"login\" minlength=\"3\" maxlength=\"50\" required autocomplete=\"username\"></label>"
                + "<label>Hasło <input type=\"password\" name=\"haslo\" minlength=\"8\" required autocomplete=\"new-password\"></label>"
                + "<button type=\"submit\">Utwórz konto</button></form></section>";
        sendPage(exchange, session, 200, "Rejestracja", content);
    }

    private static void register(HttpExchange exchange, AppSession session) throws IOException {
        requireCsrf(exchange, session);
        Map<String, String> params = readForm(exchange);
        Uzytkownik user = session.accounts.zarejestruj(params.get("login"), params.get("haslo"));
        session.setUser(user);
        session.lastAccess = System.currentTimeMillis();
        audit(session, "Rejestracja konta");
        redirect(exchange, "/");
    }

    private static void logout(HttpExchange exchange, AppSession session) throws IOException {
        if (session.user != null) audit(session, "Wylogowanie");
        session.setUser(null);
        session.lastAccess = System.currentTimeMillis();
        redirect(exchange, "/");
    }

    private static void showCart(HttpExchange exchange, AppSession session) throws IOException {
        Map<Integer, CartLine> lines = cartLines(session.model.pobierzZawartosc());
        StringBuilder content = new StringBuilder("<section class=\"panel\"><h2>Twój koszyk</h2>");
        if (lines.isEmpty()) {
            content.append("<p>Koszyk jest pusty.</p>");
        } else {
            content.append("<div class=\"table-wrap\"><table><thead><tr><th>Produkt</th><th>Cena</th>")
                    .append("<th>Ilość</th><th>Wartość</th><th></th></tr></thead><tbody>");
            double total = 0;
            for (CartLine line : lines.values()) {
                double value = line.product.getCena() * line.quantity;
                total += value;
                content.append("<tr><td>").append(escape(line.product.getNazwa())).append("</td><td>")
                        .append(money(line.product.getCena())).append(" zł</td><td>")
                        .append(line.quantity).append("</td><td>").append(money(value)).append(" zł</td><td>")
                        .append(formStart(session, "/koszyk/usun?idProduktu="
                                + line.product.getIdProduktu()))
                        .append(hidden("idProduktu", Integer.toString(line.product.getIdProduktu())))
                        .append("<button class=\"secondary\" type=\"submit\">Usuń 1 szt.</button></form></td></tr>");
            }
            content.append("</tbody></table></div><p class=\"total\">Razem: ")
                    .append(money(total)).append(" zł</p>")
                    .append(formStart(session, "/koszyk/wyczysc"))
                    .append("<button class=\"secondary\" type=\"submit\">Wyczyść koszyk</button></form> ")
                    .append("<a class=\"button\" href=\"/zamowienie\">Przejdź do zamówienia</a>");
        }
        content.append("</section>");
        sendPage(exchange, session, 200, "Koszyk", content.toString());
    }

    private static void addToCart(HttpExchange exchange, AppSession session) throws IOException {
        Map<String, String> params = readForm(exchange);
        String productId = params.get("idProduktu");
        if (productId == null || productId.isBlank()) {
            productId = parseForm(exchange.getRequestURI().getRawQuery()).get("idProduktu");
        }
        int id = parsePositiveInt(productId, "Produkt");
        int quantity = parseCartQuantity(params, parseForm(exchange.getRequestURI().getRawQuery()));
        session.client.dodajDoKoszyka(id, quantity);
        audit(session, "Dodano produkt ID " + id + " do koszyka, ilość " + quantity);
        redirect(exchange, "/koszyk");
    }

    static int parseCartQuantity(Map<String, String> form, Map<String, String> query) {
        String quantity = form.get("ilosc");
        if (quantity == null || quantity.isBlank()) quantity = query.get("ilosc");
        if (quantity == null || quantity.isBlank()) quantity = "1";
        return parsePositiveInt(quantity, "Ilość");
    }

    private static void removeFromCart(HttpExchange exchange, AppSession session) throws IOException {
        Map<String, String> params = readForm(exchange);
        Map<String, String> query = parseForm(exchange.getRequestURI().getRawQuery());
        int id = parsePositiveInt(formValue(params, query, "idProduktu", "id"), "Produkt");
        session.model.usunProduktZKoszyka(id);
        audit(session, "Usunięto jedną sztukę produktu ID " + id + " z koszyka");
        redirect(exchange, "/koszyk");
    }

    private static void showCheckout(HttpExchange exchange, AppSession session) throws IOException {
        if (session.model.czyPusty()) {
            sendPage(exchange, session, 200, "Zamówienie", "<section class=\"panel\"><p>Koszyk jest pusty.</p>"
                    + "<a href=\"/\">Wróć do oferty</a></section>");
            return;
        }
        StringBuilder content = new StringBuilder("<section class=\"panel\"><h2>Podsumowanie</h2>")
                .append(renderCartSummary(session.model.pobierzZawartosc()))
                .append("<h2>Dane zamówienia</h2>").append(formStart(session, "/zamowienie/utworz"))
                .append("<label>E-mail do potwierdzenia <input type=\"email\" name=\"email\" maxlength=\"100\" autocomplete=\"email\" required></label>")
                .append("<label>Adres dostawy <input name=\"adres\" maxlength=\"255\" autocomplete=\"street-address\" required></label>")
                .append("<button type=\"submit\">Utwórz zamówienie</button></form>")
                .append("<p><a href=\"/koszyk\">Wróć do koszyka</a></p></section>");
        sendPage(exchange, session, 200, "Podsumowanie zamówienia", content.toString());
    }

    private static void createOrder(HttpExchange exchange, AppSession session) throws IOException {
        Map<String, String> params = readForm(exchange);
        Map<String, String> query = parseForm(exchange.getRequestURI().getRawQuery());
        String email = required(formValue(params, query, "email", "emailAddress"), "E-mail");
        String address = required(formValue(params, query, "adres", "address"), "Adres dostawy");
        if (!email.matches("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")) {
            throw new IllegalArgumentException("E-mail ma nieprawidłowy format");
        }
        session.client.utworzZamowienie(email, address);
        int orderId = session.model.wezId();
        audit(session, "Utworzono zamówienie nr " + orderId);
        String content = "<section class=\"panel\"><h2>Zamówienie nr " + orderId + " utworzone</h2>"
                + "<p>Stan magazynowy został zaktualizowany. Płatność w tej wersji jest lokalną symulacją.</p>"
                + formStart(session, "/platnosc") + hidden("idZamowienia", Integer.toString(orderId))
                + "<label>E-mail <input type=\"email\" name=\"email\" maxlength=\"100\" value=\""
                + escape(email) + "\" required></label><button type=\"submit\">Potwierdź płatność</button></form>"
                + "<p><a href=\"/historia\">Moje zamówienia</a></p></section>";
        sendPage(exchange, session, 201, "Zamówienie utworzone", content);
    }

    static String formValue(Map<String, String> body, Map<String, String> query, String... names) {
        for (String name : names) {
            String value = body.get(name);
            if (value != null && !value.isBlank()) return value.trim();
        }
        for (String name : names) {
            String value = query.get(name);
            if (value != null && !value.isBlank()) return value.trim();
        }
        return null;
    }

    static int resolveOrderId(String submittedId, int latestOrderId) {
        if (submittedId == null || submittedId.isBlank()) return parsePositiveInt(
                Integer.toString(latestOrderId), "Zamówienie");
        return parsePositiveInt(submittedId, "Zamówienie");
    }

    private static void pay(HttpExchange exchange, AppSession session) throws IOException {
        Map<String, String> params = readForm(exchange);
        Map<String, String> query = parseForm(exchange.getRequestURI().getRawQuery());
        String idValue = formValue(params, query, "idZamowienia", "numerZamowienia");
        int id = resolveOrderId(idValue, session.model.wezId());
        Zamowienie order = session.model.pobierzZamowienie(id);
        requireOrderOwner(order, session);
        String email = formValue(params, query, "email", "emailAddress");
        if (email == null || email.isBlank()) email = order.getEmail();
        email = required(email, "E-mail");
        if (!email.matches("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")) {
            throw new IllegalArgumentException("E-mail ma nieprawidłowy format");
        }
        if (!session.client.zaplac(id, email)) {
            throw new IllegalStateException("Płatność nie powiodła się. Sprawdź e-mail; limit wynosi 3 próby.");
        }
        audit(session, "Opłacono zamówienie nr " + id);
        redirect(exchange, "/potwierdzenie?id=" + id);
    }

    private static void showConfirmation(HttpExchange exchange, AppSession session) throws IOException {
        Map<String, String> query = parseForm(exchange.getRequestURI().getRawQuery());
        String idValue = formValue(Map.of(), query, "id", "idZamowienia", "numerZamowienia");
        int id = resolveOrderId(idValue, session.model.wezId());
        Zamowienie order = session.model.pobierzZamowienie(id);
        requireOrderOwner(order, session);
        String content;
        if (!"OPŁACONE".equals(order.getStatus())) {
            content = "<section class=\"panel\"><h2>Zamówienie nr " + id + "</h2><p>Status: "
                    + escape(order.getStatus()) + ". Potwierdzenie płatności nie jest dostępne.</p></section>";
        } else {
            content = "<section class=\"panel\"><h2>Potwierdzenie zamówienia nr " + id + "</h2><p>Status: "
                    + escape(order.getStatus()) + "</p><p>Kwota: "
                    + money(order.obliczLacznaCene()) + " zł</p><p>Wysłano na: "
                    + escape(order.getEmail()) + "</p><p>Adres dostawy: "
                    + escape(order.getAdres()) + "</p></section>";
        }
        sendPage(exchange, session, 200, "Potwierdzenie", content);
    }

    private static void showHistory(HttpExchange exchange, AppSession session) throws IOException {
        Zamowienie[] orders = session.client.pobierzHistorieZamowien();
        StringBuilder content = new StringBuilder("<section class=\"panel\"><h2>Historia zamówień</h2>");
        if (orders.length == 0) content.append("<p>Nie masz jeszcze zamówień.</p>");
        for (Zamowienie order : orders) {
            content.append("<article class=\"order\"><h3>Zamówienie nr ").append(order.getId())
                    .append(" · ").append(escape(order.getStatus())).append("</h3><p>")
                    .append(escape(order.getEmail())).append(" · ")
                    .append(money(order.obliczLacznaCene())).append(" zł</p>")
                    .append(renderOrderItems(order));
            if ("NOWE".equals(order.getStatus())) {
                content.append(formStart(session, "/platnosc"))
                        .append(hidden("idZamowienia", Integer.toString(order.getId())))
                        .append("<label>E-mail <input type=\"email\" name=\"email\" maxlength=\"100\" value=\"")
                        .append(escape(order.getEmail())).append("\" required></label>")
                        .append("<button type=\"submit\">Ponów płatność</button></form> ")
                        .append(formStart(session, "/zamowienie/anuluj"))
                        .append(hidden("idZamowienia", Integer.toString(order.getId())))
                        .append("<button class=\"danger\" type=\"submit\">Anuluj zamówienie</button></form>");
            } else if ("OPŁACONE".equals(order.getStatus())) {
                content.append("<p><a href=\"/potwierdzenie?id=").append(order.getId())
                        .append("\">Pobierz potwierdzenie</a></p>");
            }
            if ("ZREALIZOWANE".equals(order.getStatus()) && order.getDataOtrzymania() != null) {
                content.append("<p>Odebrano: ").append(order.getDataOtrzymania()).append("</p>")
                        .append(renderReportForms(session, order));
            }
            content.append("</article>");
        }
        content.append("</section>");
        sendPage(exchange, session, 200, "Historia zamówień", content.toString());
    }

    private static void cancelOrder(HttpExchange exchange, AppSession session) throws IOException {
        int id = parsePositiveInt(readForm(exchange).get("idZamowienia"), "Zamówienie");
        session.client.anulujZamowienie(id);
        audit(session, "Anulowano zamówienie nr " + id + ", zwrócono stan do magazynu");
        redirect(exchange, "/historia");
    }

    private static void reportReturn(HttpExchange exchange, AppSession session) throws IOException {
        Map<String, String> params = readForm(exchange);
        int orderId = parsePositiveInt(params.get("idZamowienia"), "Zamówienie");
        int productId = parsePositiveInt(params.get("idProduktu"), "Produkt");
        session.client.zglosZwrot(orderId, productId);
        audit(session, "Zarejestrowano zwrot produktu ID " + productId + " z zamówienia nr " + orderId);
        redirect(exchange, "/historia");
    }

    private static void reportComplaint(HttpExchange exchange, AppSession session) throws IOException {
        Map<String, String> params = readForm(exchange);
        int orderId = parsePositiveInt(params.get("idZamowienia"), "Zamówienie");
        int productId = parsePositiveInt(params.get("idProduktu"), "Produkt");
        String reason = required(params.get("powod"), "Powód reklamacji");
        session.client.zglosReklamacje(orderId, productId, reason);
        audit(session, "Zarejestrowano reklamację produktu ID " + productId + " z zamówienia nr " + orderId);
        redirect(exchange, "/historia");
    }

    private static void showAdmin(HttpExchange exchange, AppSession session) throws IOException {
        String content = "<section class=\"panel\"><h2>Panel administratora</h2><div class=\"actions\">"
                + "<a class=\"button\" href=\"/admin/produkty\">Produkty</a>"
                + "<a class=\"button\" href=\"/admin/uzytkownicy\">Użytkownicy</a>"
                + "<a class=\"button\" href=\"/admin/reklamacje\">Reklamacje</a></div>"
                + renderAdminOrders(session) + "</section>";
        sendPage(exchange, session, 200, "Panel administratora", content);
    }

    private static void showAdminProducts(HttpExchange exchange, AppSession session) throws IOException {
        StringBuilder content = new StringBuilder("<section class=\"panel\"><h2>Dodaj produkt</h2>")
                .append(formStart(session, "/admin/produkty/zapisz"))
                .append(productFields(0, "", "", "", "", ""))
                .append("<button type=\"submit\">Dodaj produkt</button></form><h2>Produkty</h2>");
        for (Produkt product : DAO.pobierzWszystkieProdukty()) {
            content.append("<article class=\"admin-item\"><h3>ID ").append(product.getIdProduktu())
                    .append(" · ").append(escape(product.getNazwa())).append("</h3>")
                    .append(formStart(session, "/admin/produkty/zapisz"))
                    .append(productFields(product.getIdProduktu(), product.getNazwa(),
                            Double.toString(product.getCena()), product.getOpis(),
                            product.getKategoria(), product.getMarka()))
                    .append("<button type=\"submit\">Zapisz zmiany</button></form>")
                    .append(formStart(session, "/admin/produkty/usun"))
                    .append(hidden("id", Integer.toString(product.getIdProduktu())))
                    .append("<button class=\"danger\" type=\"submit\">Usuń produkt</button></form></article>");
        }
        content.append("</section>");
        sendPage(exchange, session, 200, "Zarządzanie produktami", content.toString());
    }

    private static String productFields(int id, String name, String price, String description,
                                        String category, String brand) {
        StringBuilder fields = new StringBuilder();
        if (id > 0) fields.append(hidden("id", Integer.toString(id)));
        fields.append("<div class=\"form-grid\"><label>Nazwa <input name=\"nazwa\" maxlength=\"100\" value=\"")
                .append(escape(name)).append("\" required></label>")
                .append("<label>Cena <input name=\"cena\" type=\"number\" min=\"0\" step=\"0.01\" value=\"")
                .append(escape(price)).append("\" required></label>")
                .append("<label>Kategoria <input name=\"kategoria\" maxlength=\"100\" value=\"")
                .append(escape(category)).append("\"></label>")
                .append("<label>Marka <input name=\"marka\" maxlength=\"100\" value=\"")
                .append(escape(brand)).append("\"></label></div>")
                .append("<label>Opis <textarea name=\"opis\" rows=\"2\">").append(escape(description))
                .append("</textarea></label>");
        return fields.toString();
    }

    private static void saveProduct(HttpExchange exchange, AppSession session) throws IOException {
        Map<String, String> params = readForm(exchange);
        String name = required(params.get("nazwa"), "Nazwa");
        double price = parseNonNegativeDouble(params.get("cena"), "Cena");
        String description = params.getOrDefault("opis", "");
        String category = params.getOrDefault("kategoria", "");
        String brand = params.getOrDefault("marka", "");
        String id = params.getOrDefault("id", "").trim();
        if (id.isEmpty()) {
            session.admin.dodajProdukt(name, price, description, category, brand);
            audit(session, "Dodano produkt: " + name);
        } else {
            int productId = parsePositiveInt(id, "Produkt");
            session.admin.zaktualizujProdukt(productId, name, price, description, category, brand);
            audit(session, "Zaktualizowano produkt ID " + productId);
        }
        redirect(exchange, "/admin/produkty");
    }

    private static void deleteProduct(HttpExchange exchange, AppSession session) throws IOException {
        int id = parsePositiveInt(readForm(exchange).get("id"), "Produkt");
        session.admin.usunProdukt(id);
        audit(session, "Usunięto produkt ID " + id);
        redirect(exchange, "/admin/produkty");
    }

    private static void showUsers(HttpExchange exchange, AppSession session) throws IOException {
        StringBuilder content = new StringBuilder("<section class=\"panel\"><h2>Dodaj użytkownika</h2>")
                .append(formStart(session, "/admin/uzytkownicy/zapisz"))
                .append("<label>Login <input name=\"login\" maxlength=\"50\" required></label>")
                .append("<label>Hasło <input type=\"password\" name=\"haslo\" minlength=\"8\" required></label>")
                .append(roleSelect("KLIENT")).append("<button type=\"submit\">Dodaj użytkownika</button></form>")
                .append("<h2>Użytkownicy</h2>");
        for (Uzytkownik user : session.admin.zarzadzajUzytkownikami()) {
            content.append("<article class=\"admin-item\"><h3>ID ").append(user.getId())
                    .append(" · ").append(escape(user.getLogin())).append("</h3>")
                    .append(formStart(session, "/admin/uzytkownicy/zapisz"))
                    .append(hidden("id", Integer.toString(user.getId())))
                    .append("<label>Login <input name=\"login\" maxlength=\"50\" value=\"")
                    .append(escape(user.getLogin())).append("\" required></label>")
                    .append("<label>Nowe hasło (opcjonalnie) <input type=\"password\" name=\"haslo\" minlength=\"8\"></label>")
                    .append(roleSelect(user.getRola()))
                    .append("<button type=\"submit\">Zapisz</button></form>")
                    .append(formStart(session, "/admin/uzytkownicy/usun"))
                    .append(hidden("id", Integer.toString(user.getId())))
                    .append("<button class=\"danger\" type=\"submit\">Usuń użytkownika</button></form></article>");
        }
        content.append("</section>");
        sendPage(exchange, session, 200, "Zarządzanie użytkownikami", content.toString());
    }

    private static String roleSelect(String selected) {
        StringBuilder html = new StringBuilder("<label>Rola <select name=\"rola\">");
        for (String role : List.of("KLIENT", "ADMINISTRATOR", "MAGAZYNIER")) {
            html.append("<option value=\"").append(role).append("\"")
                    .append(role.equals(selected) ? " selected" : "").append(">")
                    .append(role).append("</option>");
        }
        return html.append("</select></label>").toString();
    }

    private static void saveUser(HttpExchange exchange, AppSession session) throws IOException {
        Map<String, String> params = readForm(exchange);
        String id = params.getOrDefault("id", "").trim();
        String login = required(params.get("login"), "Login");
        String password = params.getOrDefault("haslo", "");
        String role = params.getOrDefault("rola", "KLIENT");
        if (id.isEmpty()) {
            Uzytkownik user = session.admin.dodajUzytkownika(login, required(password, "Hasło"));
            if (!"KLIENT".equals(role)) session.admin.zmienDaneUzytkownika(user.getId(), login, null, role);
            audit(session, "Dodano użytkownika: " + login + " (" + role + ")");
        } else {
            int userId = parsePositiveInt(id, "Użytkownik");
            session.admin.zmienDaneUzytkownika(userId, login, password, role);
            audit(session, "Zmieniono dane użytkownika ID " + userId);
        }
        redirect(exchange, "/admin/uzytkownicy");
    }

    private static void deleteUser(HttpExchange exchange, AppSession session) throws IOException {
        int id = parsePositiveInt(readForm(exchange).get("id"), "Użytkownik");
        if (id == session.user.getId()) throw new IllegalStateException("Nie można usunąć własnego konta administratora");
        session.admin.usunUzytkownika(id);
        audit(session, "Usunięto użytkownika ID " + id);
        redirect(exchange, "/admin/uzytkownicy");
    }

    private static void showComplaints(HttpExchange exchange, AppSession session) throws IOException {
        StringBuilder content = new StringBuilder("<section class=\"panel\"><h2>Reklamacje</h2>");
        Zgloszenie[] reports = session.admin.pobierzReklamacje();
        if (reports.length == 0) content.append("<p>Brak reklamacji.</p>");
        for (Zgloszenie report : reports) {
            content.append("<article class=\"admin-item\"><h3>Reklamacja nr ").append(report.getId())
                    .append(" · ").append(escape(report.getStatus())).append("</h3><p>Zamówienie nr ")
                    .append(report.getIdZamowienia()).append(", produkt ID ").append(report.getIdProduktu())
                    .append("</p><p>").append(escape(report.getPowod())).append(" · ")
                    .append(report.getDataUtworzenia()).append("</p>");
            if ("OCZEKUJE_NA_DECYZJE".equals(report.getStatus())) {
                content.append(formStart(session, "/admin/reklamacje/rozpatrz"))
                        .append(hidden("id", Integer.toString(report.getId())))
                        .append("<button type=\"submit\" name=\"decyzja\" value=\"zaakceptuj\">Akceptuj</button> ")
                        .append("<button class=\"danger\" type=\"submit\" name=\"decyzja\" value=\"odrzuc\">Odrzuć</button></form>");
            }
            content.append("</article>");
        }
        content.append("</section>");
        sendPage(exchange, session, 200, "Reklamacje", content.toString());
    }

    private static void reviewComplaint(HttpExchange exchange, AppSession session) throws IOException {
        Map<String, String> params = readForm(exchange);
        int id = parsePositiveInt(params.get("id"), "Reklamacja");
        String decision = params.get("decyzja");
        if (!"zaakceptuj".equals(decision) && !"odrzuc".equals(decision)) {
            throw new IllegalArgumentException("Nieznana decyzja reklamacyjna");
        }
        session.admin.rozpatrzReklamacje(id, "zaakceptuj".equals(decision));
        audit(session, "Rozpatrzono reklamację nr " + id + ": " + decision);
        redirect(exchange, "/admin/reklamacje");
    }

    private static void recordReceipt(HttpExchange exchange, AppSession session) throws IOException {
        Map<String, String> params = readForm(exchange);
        int orderId = parsePositiveInt(params.get("idZamowienia"), "Zamówienie");
        LocalDate received = LocalDate.parse(required(params.get("dataOdbioru"), "Data odbioru"));
        session.model.ustawDateOtrzymaniaZamowienia(orderId, received);
        audit(session, "Zarejestrowano odbiór zamówienia nr " + orderId + " (" + received + ")");
        redirect(exchange, "/admin");
    }

    private static String renderAdminOrders(AppSession session) {
        StringBuilder html = new StringBuilder("<h2>Ostatnie zamówienia</h2>");
        Zamowienie[] orders = session.model.pobierzWszystkieZamowienia();
        if (orders.length == 0) return html.append("<p>Brak zamówień.</p>").toString();
        html.append("<div class=\"table-wrap\"><table><thead><tr><th>Numer</th><th>Klient</th><th>Status</th>")
                .append("<th>Data odbioru</th><th>Operacja</th></tr></thead><tbody>");
        for (Zamowienie order : orders) {
            html.append("<tr><td>").append(order.getId()).append("</td><td>")
                    .append(escape(order.getKlient() == null ? "" : order.getKlient().getLogin()))
                    .append("</td><td>").append(escape(order.getStatus())).append("</td><td>")
                    .append(order.getDataOtrzymania() == null ? "—" : order.getDataOtrzymania())
                    .append("</td><td>");
            if ("OPŁACONE".equals(order.getStatus()) || "ZREALIZOWANE".equals(order.getStatus())) {
                html.append(formStart(session, "/admin/zamowienia/odbierz"))
                        .append(hidden("idZamowienia", Integer.toString(order.getId())))
                        .append("<input type=\"date\" name=\"dataOdbioru\" value=\"")
                        .append(LocalDate.now()).append("\" max=\"").append(LocalDate.now()).append("\" required>")
                        .append("<button type=\"submit\">Zapisz odbiór</button></form>");
            }
            html.append("</td></tr>");
        }
        return html.append("</tbody></table></div>").toString();
    }

    private static void showWarehouse(HttpExchange exchange, AppSession session) throws IOException {
        StringBuilder content = new StringBuilder("<section class=\"panel\"><h2>Stan magazynowy</h2>")
                .append("<div class=\"table-wrap\"><table><thead><tr><th>ID</th><th>Produkt</th><th>Kategoria</th>")
                .append("<th>Stan</th><th>Aktualizuj</th></tr></thead><tbody>");
        for (Produkt product : DAO.pobierzWszystkieProdukty()) {
            content.append("<tr><td>").append(product.getIdProduktu()).append("</td><td>")
                    .append(escape(product.getNazwa())).append("</td><td>")
                    .append(escape(product.getKategoria())).append("</td><td>")
                    .append(product.getStanMagazynowy()).append("</td><td>")
                    .append(formStart(session, "/magazyn/stan"))
                    .append(hidden("idProduktu", Integer.toString(product.getIdProduktu())))
                    .append("<input type=\"number\" name=\"ilosc\" min=\"1\" value=\"1\" required>")
                    .append("<button name=\"operacja\" value=\"dodaj\">Dodaj</button>")
                    .append("<button class=\"secondary\" name=\"operacja\" value=\"usun\">Usuń</button></form></td></tr>");
        }
        content.append("</tbody></table></div></section>");
        sendPage(exchange, session, 200, "Magazyn", content.toString());
    }

    private static void updateStock(HttpExchange exchange, AppSession session) throws IOException {
        Map<String, String> params = readForm(exchange);
        int productId = parsePositiveInt(params.get("idProduktu"), "Produkt");
        int amount = parsePositiveInt(params.get("ilosc"), "Ilość");
        String operation = params.get("operacja");
        if ("dodaj".equals(operation)) session.warehouse.dodajStan(productId, amount);
        else if ("usun".equals(operation)) session.warehouse.usunStan(productId, amount);
        else throw new IllegalArgumentException("Nieznana operacja magazynowa");
        audit(session, ("dodaj".equals(operation) ? "Zwiększono" : "Zmniejszono")
                + " stan produktu ID " + productId + " o " + amount);
        redirect(exchange, "/magazyn");
    }

    private static String renderReportForms(AppSession session, Zamowienie order) {
        StringBuilder html = new StringBuilder("<h4>Zgłoś zwrot lub reklamację</h4>");
        for (PozycjaZamowienia item : order.getPozycje()) {
            if (item.getProdukt() == null) continue;
            int productId = item.getProdukt().getIdProduktu();
            html.append("<div class=\"report\"><strong>").append(escape(item.getProdukt().getNazwa()))
                    .append("</strong> ");
            html.append(formStart(session, "/zgloszenie/zwrot"))
                    .append(hidden("idZamowienia", Integer.toString(order.getId())))
                    .append(hidden("idProduktu", Integer.toString(productId)))
                    .append("<button class=\"secondary\" type=\"submit\">Zgłoś zwrot</button></form>")
                    .append(formStart(session, "/zgloszenie/reklamacja"))
                    .append(hidden("idZamowienia", Integer.toString(order.getId())))
                    .append(hidden("idProduktu", Integer.toString(productId)))
                    .append("<input name=\"powod\" maxlength=\"500\" placeholder=\"Powód reklamacji\" required>")
                    .append("<button class=\"secondary\" type=\"submit\">Zgłoś reklamację</button></form></div>");
        }
        return html.toString();
    }

    private static String renderCartSummary(Produkt[] products) {
        Map<Integer, CartLine> lines = cartLines(products);
        StringBuilder html = new StringBuilder("<div class=\"table-wrap\"><table><thead><tr><th>Produkt</th>")
                .append("<th>Ilość</th><th>Wartość</th></tr></thead><tbody>");
        double total = 0;
        for (CartLine line : lines.values()) {
            double value = line.quantity * line.product.getCena();
            total += value;
            html.append("<tr><td>").append(escape(line.product.getNazwa())).append("</td><td>")
                    .append(line.quantity).append("</td><td>").append(money(value)).append(" zł</td></tr>");
        }
        return html.append("</tbody></table></div><p class=\"total\">Razem: ")
                .append(money(total)).append(" zł</p>").toString();
    }

    private static String renderOrderItems(Zamowienie order) {
        StringBuilder html = new StringBuilder("<ul>");
        for (PozycjaZamowienia item : order.getPozycje()) {
            if (item.getProdukt() == null) continue;
            html.append("<li>").append(escape(item.getProdukt().getNazwa())).append(" × ")
                    .append(item.getIlosc()).append(" · ").append(money(item.getCenaZakupu()))
                    .append(" zł/szt.</li>");
        }
        return html.append("</ul>").toString();
    }

    private static void sendPage(HttpExchange exchange, AppSession session, int status,
                                 String title, String content) throws IOException {
        String template;
        try (InputStream input = WebServer.class.getResourceAsStream("/static/oferta.html")) {
            if (input == null) throw new IllegalStateException("Brak szablonu static/oferta.html");
            template = new String(input.readAllBytes(), StandardCharsets.UTF_8);
        }
        String flash = session.flash == null ? "" : "<p class=\"notice\">" + escape(session.flash) + "</p>";
        session.flash = null;
        String body = template.replace("{{TITLE}}", escape(title))
                .replace("{{NAV}}", renderNavigation(session))
                .replace("{{FLASH}}", flash)
                .replace("{{CONTENT}}", content);
        send(exchange, status, "text/html; charset=utf-8", body);
    }

    private static String renderNavigation(AppSession session) {
        StringBuilder nav = new StringBuilder("<a href=\"/\">Oferta</a>");
        if (isCustomer(session)) {
            nav.append("<a href=\"/koszyk\">Koszyk</a><a href=\"/historia\">Historia</a>");
            if ("ADMINISTRATOR".equals(session.user.getRola())) nav.append("<a href=\"/admin\">Administrator</a>");
            if ("MAGAZYNIER".equals(session.user.getRola())) nav.append("<a href=\"/magazyn\">Magazyn</a>");
            nav.append("<span class=\"nav-user\">").append(escape(session.user.getLogin()))
                    .append(" (").append(escape(session.user.getRola())).append(")</span>")
                    .append(formStart(session, "/wyloguj"))
                    .append("<button class=\"link-button\" type=\"submit\">Wyloguj</button></form>");
        } else if (session.user != null && "MAGAZYNIER".equals(session.user.getRola())) {
            nav.append("<a href=\"/magazyn\">Magazyn</a><span class=\"nav-user\">")
                    .append(escape(session.user.getLogin())).append("</span>")
                    .append(formStart(session, "/wyloguj"))
                    .append("<button class=\"link-button\" type=\"submit\">Wyloguj</button></form>");
        } else {
            nav.append("<a href=\"/login\">Logowanie</a><a href=\"/rejestracja\">Rejestracja</a>");
        }
        return nav.toString();
    }

    private static String formStart(AppSession session, String action) {
        return "<form method=\"post\" enctype=\"application/x-www-form-urlencoded\" action=\""
                + escape(action) + "\">" + hidden("_csrf", session.csrf);
    }

    private static String hidden(String name, String value) {
        return "<input type=\"hidden\" name=\"" + escape(name) + "\" value=\"" + escape(value) + "\">";
    }

    private static void serveCss(HttpExchange exchange) throws IOException {
        try (InputStream input = WebServer.class.getResourceAsStream("/static/style.css")) {
            if (input == null) {
                send(exchange, 404, "text/plain; charset=utf-8", "Brak pliku CSS");
                return;
            }
            send(exchange, 200, "text/css; charset=utf-8",
                    new String(input.readAllBytes(), StandardCharsets.UTF_8));
        }
    }

    private static void send(HttpExchange exchange, int status, String contentType, String body) throws IOException {
        byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", contentType);
        exchange.getResponseHeaders().set("X-Content-Type-Options", "nosniff");
        exchange.getResponseHeaders().set("Referrer-Policy", "same-origin");
        exchange.getResponseHeaders().set("Cache-Control", "no-store, no-cache, must-revalidate");
        exchange.getResponseHeaders().set("Content-Security-Policy",
                "default-src 'self'; style-src 'self'; form-action 'self'; frame-ancestors 'none'");
        exchange.sendResponseHeaders(status, bytes.length);
        try (OutputStream output = exchange.getResponseBody()) {
            output.write(bytes);
        }
    }

    private static void redirect(HttpExchange exchange, String path) throws IOException {
        exchange.getResponseHeaders().set("Location", path);
        exchange.getResponseHeaders().set("Cache-Control", "no-store");
        exchange.sendResponseHeaders(303, -1);
    }

    private static AppSession getSession(HttpExchange exchange) {
        long now = System.currentTimeMillis();
        SESSIONS.entrySet().removeIf(entry -> now - entry.getValue().lastAccess > SESSION_MAX_IDLE_MILLIS);
        String sessionId = cookie(exchange, COOKIE_NAME);
        AppSession session = sessionId == null ? null : SESSIONS.get(sessionId);
        if (session == null) {
            sessionId = UUID.randomUUID().toString();
            session = new AppSession(sessionId);
            SESSIONS.put(sessionId, session);
            exchange.getResponseHeaders().add("Set-Cookie",
                    COOKIE_NAME + "=" + sessionId + "; Path=/; HttpOnly; SameSite=Lax");
        }
        session.lastAccess = now;
        return session;
    }

    private static String cookie(HttpExchange exchange, String name) {
        String cookies = exchange.getRequestHeaders().getFirst("Cookie");
        if (cookies == null) return null;
        for (String item : cookies.split(";")) {
            String[] pair = item.trim().split("=", 2);
            if (pair.length == 2 && name.equals(pair[0])) return pair[1];
        }
        return null;
    }

    private static Map<String, String> readForm(HttpExchange exchange) throws IOException {
        Object existing = exchange.getAttribute("form");
        if (existing instanceof Map<?, ?> map) {
            @SuppressWarnings("unchecked")
            Map<String, String> params = (Map<String, String>) map;
            return params;
        }
        return parseForm(readBody(exchange));
    }

    private static String readBody(HttpExchange exchange) throws IOException {
        try (InputStream input = exchange.getRequestBody();
             ByteArrayOutputStream body = new ByteArrayOutputStream()) {
            byte[] buffer = new byte[2048];
            int read;
            while ((read = input.read(buffer)) != -1) {
                if (body.size() + read > MAX_REQUEST_BYTES) {
                    throw new IllegalArgumentException("Formularz jest za duży");
                }
                body.write(buffer, 0, read);
            }
            return body.toString(StandardCharsets.UTF_8);
        }
    }

    static Map<String, String> parseForm(String form) {
        Map<String, String> values = new LinkedHashMap<>();
        if (form == null || form.isEmpty()) return values;
        for (String pair : form.split("&")) {
            String[] keyValue = pair.split("=", 2);
            String key = URLDecoder.decode(keyValue[0], StandardCharsets.UTF_8);
            String value = keyValue.length == 2
                    ? URLDecoder.decode(keyValue[1], StandardCharsets.UTF_8) : "";
            values.put(key, value);
        }
        return values;
    }

    private static void requirePostAndCsrf(HttpExchange exchange, AppSession session) throws IOException {
        requireMethod(exchange, "POST");
        requireCsrf(exchange, session);
    }

    private static void requireCsrf(HttpExchange exchange, AppSession session) throws IOException {
        Map<String, String> params = readForm(exchange);
        String token = params.get("_csrf");
        if (token == null || !session.csrf.equals(token)) {
            throw new CsrfValidationException();
        }
        exchange.setAttribute("form", params);
    }

    private static void requireMethod(HttpExchange exchange, String method) throws IOException {
        if (!method.equalsIgnoreCase(exchange.getRequestMethod())) throw new MethodNotAllowedException();
    }

    private static void requireCustomer(AppSession session) {
        refreshUser(session);
        if (!isCustomer(session)) throw new IllegalStateException("Zaloguj się na konto klienta, aby kontynuować");
    }

    private static void refreshUser(AppSession session) {
        if (session.user == null) return;
        Uzytkownik current = DAO.pobierzUzytkownika(session.user.getLogin());
        if (current == null || current.getId() != session.user.getId()) {
            session.setUser(null);
            throw new IllegalStateException("Konto nie jest już dostępne. Zaloguj się ponownie.");
        }
        if (!current.getRola().equals(session.user.getRola())) {
            session.setUser(current);
        } else {
            session.user = current;
            session.client.ustawKlienta(current);
            if (session.admin != null) session.admin.ustawKlienta(current);
        }
    }

    private static boolean isCustomer(AppSession session) {
        return session.user != null && ("KLIENT".equals(session.user.getRola())
                || "ADMINISTRATOR".equals(session.user.getRola()));
    }

    private static void requireAdministrator(AppSession session) {
        refreshUser(session);
        if (session.user == null || !"ADMINISTRATOR".equals(session.user.getRola())) {
            throw new IllegalStateException("Ta strona jest dostępna tylko dla administratora");
        }
    }

    private static void requireWarehouseWorker(AppSession session) {
        refreshUser(session);
        if (session.user == null || !"MAGAZYNIER".equals(session.user.getRola())) {
            throw new IllegalStateException("Ta strona jest dostępna tylko dla magazyniera");
        }
    }

    private static void requireOrderOwner(Zamowienie order, AppSession session) {
        if (order == null || order.getKlient() == null || session.user == null
                || order.getKlient().getId() != session.user.getId()) {
            throw new IllegalArgumentException("Nie znaleziono zamówienia");
        }
    }

    private static void audit(AppSession session, String operation) {
        Integer userId = session.user == null ? null : session.user.getId();
        session.model.zapiszLogAudytu(userId, operation);
    }

    private static Map<Integer, CartLine> cartLines(Produkt[] products) {
        Map<Integer, CartLine> lines = new LinkedHashMap<>();
        for (Produkt product : products) {
            if (product == null) continue;
            CartLine line = lines.get(product.getIdProduktu());
            if (line == null) lines.put(product.getIdProduktu(), new CartLine(product));
            else line.quantity++;
        }
        return lines;
    }

    private static boolean contains(String value, String query) {
        return value != null && value.toLowerCase(Locale.ROOT).contains(query.toLowerCase(Locale.ROOT));
    }

    private static String required(String value, String label) {
        if (value == null || value.trim().isEmpty()) throw new IllegalArgumentException(label + " jest wymagany");
        return value.trim();
    }

    private static int parsePositiveInt(String value, String label) {
        try {
            int parsed = Integer.parseInt(required(value, label));
            if (parsed <= 0) throw new IllegalArgumentException(label + " musi być liczbą dodatnią");
            return parsed;
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(label + " musi być liczbą całkowitą");
        }
    }

    private static double parseNonNegativeDouble(String value, String label) {
        try {
            double parsed = Double.parseDouble(required(value, label));
            if (parsed < 0 || !Double.isFinite(parsed)) {
                throw new IllegalArgumentException(label + " musi być nieujemną liczbą");
            }
            return parsed;
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(label + " ma nieprawidłowy format");
        }
    }

    private static String money(double value) {
        return String.format(Locale.forLanguageTag("pl-PL"), "%.2f", value);
    }

    private static String escape(String value) {
        if (value == null) return "";
        return value.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")
                .replace("\"", "&quot;").replace("'", "&#39;");
    }

    static String describeFailure(Throwable failure) {
        Throwable cause = failure;
        SQLException sqlException = null;
        while (cause != null) {
            if (cause instanceof SQLException sql) sqlException = sql;
            if (cause.getCause() == cause) break;
            cause = cause.getCause();
        }
        if (sqlException != null) {
            String state = sqlException.getSQLState();
            return "Błąd bazy danych"
                    + (state == null ? "" : " (SQLSTATE " + state + ")")
                    + ": " + sqlException.getMessage();
        }
        return cause == null ? failure.getMessage() : cause.getMessage();
    }

    private static final class CartLine {
        private final Produkt product;
        private int quantity = 1;
        private CartLine(Produkt product) { this.product = product; }
    }

    private static final class AppSession {
        private String id;
        private String csrf = UUID.randomUUID().toString();
        private final EncjaFasada model;
        private final ObslugaKonta accounts;
        private final ObslugaZamowien orderService;
        private final KontrolerKlienta client;
        private Uzytkownik user;
        private KontrolerAdministratora admin;
        private KontrolerMagazyniera warehouse;
        private long lastAccess;
        private String flash;

        private AppSession(String id) {
            this.id = id;
            this.model = new EncjaFasada(DAO, FACTORY);
            this.accounts = new ObslugaKonta(DAO, FACTORY);
            this.orderService = new ObslugaZamowien(model, model, model, FACTORY);
            this.client = new KontrolerKlienta(orderService, new ObslugaProduktow(model), accounts);
        }

        private void setUser(Uzytkownik user) {
            this.user = user;
            this.admin = null;
            this.warehouse = null;
            if (user == null) {
                client.ustawKlienta(null);
                return;
            }
            client.ustawKlienta(user);
            model.ustawKoszykUzytkownika(user.getId());
            if ("ADMINISTRATOR".equals(user.getRola())) {
                admin = new KontrolerAdministratora(orderService,
                        new ObslugaProduktow(model), accounts);
                admin.ustawKlienta(user);
            } else if ("MAGAZYNIER".equals(user.getRola())) {
                warehouse = new KontrolerMagazyniera(model);
            }
        }
    }
}
