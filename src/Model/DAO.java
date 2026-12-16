package Model;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class DAO implements IDAO {

    private static final int OFFSET_ZWROT = 1_000_000;

    // ===================== POŁĄCZENIE =====================

    private static Connection getConnection() throws SQLException {
        String url  = System.getenv("DB_URL");
        String user = System.getenv("DB_USER");
        String pass = System.getenv("DB_PASSWORD");
        if (url == null || url.isBlank()) url = "jdbc:mariadb://localhost:3306/sklep_rowerowy";
        if (user == null || user.isBlank()) user = "admin_app";
        if (pass == null || pass.isBlank()) {
            throw new IllegalStateException(
                    "Ustaw DB_PASSWORD (Environment variables w Run Configuration).");
        }
        return DriverManager.getConnection(url, user, pass);
    }

    // ===================== PRODUKTY =====================

    @Override
    public void zapiszProdukt(Produkt p) {
        if (p == null) throw new IllegalArgumentException("Produkt nie może być pusty");
        try (Connection c = getConnection()) {
            int kategoriaId = pobierzLubUtworzKategorie(c, p.getKategoria());
            String sql = "INSERT INTO Produkty (id_kategorii, nazwa, cena, opis, stan_magazynowy, marka) " +
                    "VALUES (?, ?, ?, ?, ?, ?)";
            try (PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                if (kategoriaId > 0) ps.setInt(1, kategoriaId); else ps.setNull(1, Types.INTEGER);
                ps.setString(2, p.getNazwa());
                ps.setDouble(3, p.getCena());
                ps.setString(4, p.getOpis());
                ps.setInt(5, p.getStanMagazynowy());
                ps.setString(6, p.getMarka());
                ps.executeUpdate();
                try (ResultSet k = ps.getGeneratedKeys()) {
                    if (!k.next()) throw new SQLException("Baza nie zwróciła ID produktu");
                    p.setIdProduktu(k.getInt(1));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Błąd zapisu produktu: " + e.getMessage(), e);
        }
    }

    @Override
    public Produkt pobierzProdukt(int id) {
        String sql = "SELECT p.id, p.nazwa, p.cena, p.opis, p.stan_magazynowy, p.marka, k.nazwa AS kategoria " +
                "FROM Produkty p LEFT JOIN Kategoria k ON p.id_kategorii = k.id WHERE p.id = ?";
        try (Connection c = getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapProdukt(rs) : null;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Błąd odczytu produktu: " + e.getMessage(), e);
        }
    }

    @Override
    public Produkt[] pobierzWszystkieProdukty() {
        String sql = "SELECT p.id, p.nazwa, p.cena, p.opis, p.stan_magazynowy, p.marka, k.nazwa AS kategoria " +
                "FROM Produkty p LEFT JOIN Kategoria k ON p.id_kategorii = k.id ORDER BY p.id";
        List<Produkt> out = new ArrayList<>();
        try (Connection c = getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) out.add(mapProdukt(rs));
        } catch (SQLException e) {
            throw new RuntimeException("Błąd odczytu produktów: " + e.getMessage(), e);
        }
        return out.toArray(new Produkt[0]);
    }

    @Override
    public Produkt[] pobierzProduktyDoSprzedazy() {
        String sql = "SELECT p.id, p.nazwa, p.cena, p.opis, p.stan_magazynowy, p.marka, " +
                "k.nazwa AS kategoria FROM Produkty p " +
                "LEFT JOIN Kategoria k ON p.id_kategorii = k.id " +
                "WHERE p.stan_magazynowy > 0 ORDER BY p.id";
        List<Produkt> out = new ArrayList<>();
        try (Connection c = getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) out.add(mapProdukt(rs));
        } catch (SQLException e) {
            throw new RuntimeException("Błąd odczytu oferty: " + e.getMessage(), e);
        }
        return out.toArray(new Produkt[0]);
    }

    @Override
    public void zaktualizujProdukt(Produkt p) {
        if (p == null) throw new IllegalArgumentException("Produkt nie może być pusty");
        try (Connection c = getConnection()) {
            int kategoriaId = pobierzLubUtworzKategorie(c, p.getKategoria());
            try (PreparedStatement ps = c.prepareStatement(
                    "UPDATE Produkty SET id_kategorii=?, nazwa=?, cena=?, opis=?, stan_magazynowy=?, marka=? WHERE id=?")) {
                ustawPolaProduktu(ps, p, kategoriaId);
                ps.setString(6, p.getMarka());
                ps.setInt(7, p.getIdProduktu());
                if (ps.executeUpdate() != 1) throw new IllegalArgumentException("Nie znaleziono produktu: " + p.getIdProduktu());
            }
        } catch (SQLException e) {
            throw new RuntimeException("Błąd aktualizacji produktu: " + e.getMessage(), e);
        }
    }

    @Override
    public void usunProdukt(int id) {
        try (Connection c = getConnection();
             PreparedStatement ps = c.prepareStatement("DELETE FROM Produkty WHERE id = ?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Nie można usunąć produktu (może być w zamówieniu): " + e.getMessage(), e);
        }
    }

    // ===================== UZYTKOWNICY =====================

    @Override
    public void zapiszUzytkownika(Uzytkownik u) {
        if (u == null) throw new IllegalArgumentException("Użytkownik nie może być pusty");
        try (Connection c = getConnection()) {
            try (PreparedStatement ps = c.prepareStatement(
                    "INSERT INTO Uzytkownicy (login, haslo_hash, rola) VALUES (?, ?, ?)",
                    Statement.RETURN_GENERATED_KEYS)) {
                ps.setString(1, u.getLogin());
                ps.setString(2, u.getHaslo());
                ps.setString(3, mapRolaToDb(u.getRola()));
                ps.executeUpdate();
                try (ResultSet k = ps.getGeneratedKeys()) {
                    if (!k.next()) throw new SQLException("Baza nie zwróciła ID użytkownika");
                    u.setId(k.getInt(1));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Błąd zapisu użytkownika: " + e.getMessage(), e);
        }
    }

    @Override
    public Uzytkownik pobierzUzytkownika(String login) {
        String sql = "SELECT id, login, haslo_hash, rola FROM Uzytkownicy WHERE login = ?";
        try (Connection c = getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, login);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapUzytkownik(rs) : null;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Błąd odczytu użytkownika: " + e.getMessage(), e);
        }
    }

    @Override
    public Uzytkownik[] pobierzWszystkichUzytkownikow() {
        String sql = "SELECT id, login, haslo_hash, rola FROM Uzytkownicy ORDER BY id";
        List<Uzytkownik> out = new ArrayList<>();
        try (Connection c = getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) out.add(mapUzytkownik(rs));
        } catch (SQLException e) {
            throw new RuntimeException("Błąd odczytu użytkowników: " + e.getMessage(), e);
        }
        return out.toArray(new Uzytkownik[0]);
    }

    @Override
    public void zaktualizujUzytkownika(Uzytkownik u) {
        if (u == null || u.getId() <= 0) throw new IllegalArgumentException("Użytkownik musi mieć poprawne ID");
        try (Connection c = getConnection();
             PreparedStatement ps = c.prepareStatement(
                     "UPDATE Uzytkownicy SET login=?, haslo_hash=?, rola=? WHERE id=?")) {
            ps.setString(1, u.getLogin());
            ps.setString(2, u.getHaslo());
            ps.setString(3, mapRolaToDb(u.getRola()));
            ps.setInt(4, u.getId());
            if (ps.executeUpdate() != 1) throw new IllegalArgumentException("Nie znaleziono użytkownika: " + u.getId());
        } catch (SQLException e) {
            throw new RuntimeException("Błąd aktualizacji użytkownika: " + e.getMessage(), e);
        }
    }

    @Override
    public void usunUzytkownika(int id) {
        try (Connection c = getConnection();
             PreparedStatement ps = c.prepareStatement("DELETE FROM Uzytkownicy WHERE id = ?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Nie można usunąć użytkownika (może mieć zamówienia): " + e.getMessage(), e);
        }
    }

    // ===================== ZAMOWIENIA =====================

    @Override
    public void zapiszZamowienie(Zamowienie z) {
        if (z == null) throw new IllegalArgumentException("Zamówienie nie może być puste");
        if (z.getKlient() == null || z.getKlient().getId() <= 0) {
            throw new IllegalArgumentException("Zamówienie musi mieć klienta z poprawnym ID");
        }
        Koszyk koszyk = new Koszyk();
        koszyk.setIdUzytkownika(z.getKlient().getId());
        List<Produkt> produktyKoszyka = new ArrayList<>();
        for (PozycjaZamowienia pz : z.getPozycje()) {
            if (pz == null || pz.getProdukt() == null || pz.getIlosc() <= 0) {
                throw new IllegalArgumentException("Zamówienie zawiera nieprawidłową pozycję");
            }
            for (int i = 0; i < pz.getIlosc(); i++) produktyKoszyka.add(pz.getProdukt());
        }
        koszyk.setProdukty(produktyKoszyka.toArray(new Produkt[0]));
        zapiszKoszyk(koszyk);

        try (Connection c = getConnection()) {
            try (CallableStatement cs = c.prepareCall("{CALL sp_zloz_zamowienie(?, ?, ?, ?)}")) {
                cs.setInt(1, z.getKlient().getId());
                cs.setString(2, z.getEmail() == null ? "" : z.getEmail());
                cs.setString(3, z.getAdres() == null ? "" : z.getAdres());
                cs.registerOutParameter(4, Types.INTEGER);
                cs.execute();
                int id = cs.getInt(4);
                if (cs.wasNull() || id <= 0) throw new SQLException("Procedura nie zwróciła ID zamówienia");
                z.setId(id);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Błąd zapisu zamówienia: " + e.getMessage(), e);
        }
    }

    @Override
    public Zamowienie pobierzZamowienie(int id) {
        try (Connection c = getConnection();
             PreparedStatement ps = c.prepareStatement("SELECT * FROM Zamowienia WHERE id = ?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapZamowienie(c, rs) : null;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Błąd odczytu zamówienia: " + e.getMessage(), e);
        }
    }

    @Override
    public Zamowienie[] pobierzZamowieniaKlienta(int idKlienta) {
        List<Zamowienie> out = new ArrayList<>();
        try (Connection c = getConnection();
             PreparedStatement ps = c.prepareStatement(
                     "SELECT * FROM Zamowienia WHERE UzytkownicyId = ? ORDER BY id")) {
            ps.setInt(1, idKlienta);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) out.add(mapZamowienie(c, rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Błąd odczytu zamówień klienta: " + e.getMessage(), e);
        }
        return out.toArray(new Zamowienie[0]);
    }

    @Override
    public Zamowienie[] pobierzWszystkieZamowienia() {
        List<Zamowienie> out = new ArrayList<>();
        try (Connection c = getConnection();
             PreparedStatement ps = c.prepareStatement("SELECT * FROM Zamowienia ORDER BY id DESC");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) out.add(mapZamowienie(c, rs));
        } catch (SQLException e) {
            throw new RuntimeException("Błąd odczytu zamówień: " + e.getMessage(), e);
        }
        return out.toArray(new Zamowienie[0]);
    }

    @Override
    public void zaktualizujZamowienie(Zamowienie z) {
        if (z == null) throw new IllegalArgumentException("Zamówienie nie może być puste");
        try (Connection c = getConnection()) {
            if (z.getDataOtrzymania() != null) {
                try (PreparedStatement ps = c.prepareStatement(
                        "UPDATE Zamowienia SET status=?, email=?, data_odbioru=? WHERE id=?")) {
                    ps.setString(1, mapStatusToDb(z.getStatus()));
                    ps.setString(2, z.getEmail() == null ? "" : z.getEmail());
                    ps.setDate(3, Date.valueOf(z.getDataOtrzymania()));
                    ps.setInt(4, z.getId());
                    if (ps.executeUpdate() != 1) throw new IllegalArgumentException("Nie znaleziono zamówienia: " + z.getId());
                }
            } else {
                try (PreparedStatement ps = c.prepareStatement(
                        "UPDATE Zamowienia SET status=?, email=? WHERE id=?")) {
                    ps.setString(1, mapStatusToDb(z.getStatus()));
                    ps.setString(2, z.getEmail() == null ? "" : z.getEmail());
                    ps.setInt(3, z.getId());
                    if (ps.executeUpdate() != 1) throw new IllegalArgumentException("Nie znaleziono zamówienia: " + z.getId());
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Błąd aktualizacji zamówienia: " + e.getMessage(), e);
        }
    }

    @Override
    public void oplacZamowienie(int idZamowienia, int idKlienta, String email) {
        try (Connection c = getConnection();
             PreparedStatement ps = c.prepareStatement(
                     "UPDATE Zamowienia SET status='oplacone', email=? " +
                             "WHERE id=? AND UzytkownicyId=? AND status='nowe'")) {
            ps.setString(1, email);
            ps.setInt(2, idZamowienia);
            ps.setInt(3, idKlienta);
            if (ps.executeUpdate() != 1) {
                throw new IllegalStateException("Zamówienia nie można opłacić (nie istnieje, jest cudze lub nie jest nowe)");
            }
        } catch (SQLException e) {
            throw new RuntimeException("Błąd aktualizacji płatności: " + e.getMessage(), e);
        }
    }

    @Override
    public void anulujZamowienie(int idZamowienia, int idKlienta) {
        try (Connection c = getConnection()) {
            c.setAutoCommit(false);
            try {
                String status;
                try (PreparedStatement ps = c.prepareStatement(
                        "SELECT status FROM Zamowienia WHERE id=? AND UzytkownicyId=? FOR UPDATE")) {
                    ps.setInt(1, idZamowienia);
                    ps.setInt(2, idKlienta);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) throw new IllegalArgumentException("Nie znaleziono zamówienia klienta");
                        status = rs.getString("status");
                    }
                }
                if (!"nowe".equalsIgnoreCase(status)) {
                    throw new IllegalStateException("Można anulować tylko nieopłacone zamówienie");
                }
                try (PreparedStatement ps = c.prepareStatement(
                        "UPDATE Produkty p JOIN PozycjeZamowienia pz ON p.id=pz.ProduktyId " +
                                "SET p.stan_magazynowy=p.stan_magazynowy+pz.ilosc WHERE pz.ZamowieniaId=?")) {
                    ps.setInt(1, idZamowienia);
                    ps.executeUpdate();
                }
                try (PreparedStatement ps = c.prepareStatement(
                        "UPDATE Zamowienia SET status='anulowane' WHERE id=? AND UzytkownicyId=? AND status='nowe'")) {
                    ps.setInt(1, idZamowienia);
                    ps.setInt(2, idKlienta);
                    if (ps.executeUpdate() != 1) throw new SQLException("Nie udało się zmienić statusu zamówienia");
                }
                c.commit();
            } catch (SQLException | RuntimeException e) {
                c.rollback();
                throw e;
            } finally {
                c.setAutoCommit(true);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Błąd anulowania zamówienia: " + e.getMessage(), e);
        }
    }

    @Override
    public void ustawDateOtrzymaniaZamowienia(int idZamowienia, LocalDate dataOtrzymania) {
        if (dataOtrzymania == null || dataOtrzymania.isAfter(LocalDate.now())) {
            throw new IllegalArgumentException("Data odbioru musi być dzisiejsza lub wcześniejsza");
        }
        try (Connection c = getConnection();
             PreparedStatement ps = c.prepareStatement(
                     "UPDATE Zamowienia SET data_odbioru=?, status='zrealizowane' " +
                             "WHERE id=? AND status IN ('oplacone','zrealizowane')")) {
            ps.setDate(1, Date.valueOf(dataOtrzymania));
            ps.setInt(2, idZamowienia);
            if (ps.executeUpdate() != 1) {
                throw new IllegalStateException("Odbiór można zarejestrować tylko dla opłaconego zamówienia");
            }
        } catch (SQLException e) {
            throw new RuntimeException("Błąd rejestracji odbioru zamówienia: " + e.getMessage(), e);
        }
    }

    @Override
    public void zapiszLogAudytu(Integer idUzytkownika, String operacja) {
        if (operacja == null || operacja.isBlank()) throw new IllegalArgumentException("Opis operacji jest wymagany");
        try (Connection c = getConnection();
             PreparedStatement ps = c.prepareStatement(
                     "INSERT INTO LogAudytu (UzytkownicyId, operacja) VALUES (?, ?)")) {
            if (idUzytkownika == null) ps.setNull(1, Types.INTEGER);
            else ps.setInt(1, idUzytkownika);
            ps.setString(2, operacja.length() <= 255 ? operacja : operacja.substring(0, 255));
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Błąd zapisu logu audytu: " + e.getMessage(), e);
        }
    }

    @Override
    public void usunZamowienie(int id) {
        try (Connection c = getConnection()) {
            c.setAutoCommit(false);
            try {
                try (PreparedStatement ps = c.prepareStatement("DELETE FROM PozycjeZamowienia WHERE ZamowieniaId = ?")) {
                    ps.setInt(1, id); ps.executeUpdate();
                }
                try (PreparedStatement ps = c.prepareStatement("DELETE FROM Zamowienia WHERE id = ?")) {
                    ps.setInt(1, id); ps.executeUpdate();
                }
                c.commit();
            } catch (SQLException e) {
                c.rollback();
                throw e;
            } finally {
                c.setAutoCommit(true);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Nie można usunąć zamówienia (może mieć zgłoszenia): " + e.getMessage(), e);
        }
    }

    // ===================== KOSZYK =====================

    @Override
    public void zapiszKoszyk(Koszyk k) {
        if (k == null) throw new IllegalArgumentException("Koszyk nie może być pusty");
        int idUzytkownika = k.getIdUzytkownika();
        if (idUzytkownika <= 0) {
            throw new IllegalStateException(
                    "Koszyk nie ma ustawionego idUzytkownika - wywołaj setIdUzytkownika() po zalogowaniu.");
        }
        try (Connection c = getConnection()) {
            c.setAutoCommit(false);
            try {
                int idKoszyka = znajdzLubUtworzKoszyk(c, idUzytkownika);
                try (PreparedStatement ps = c.prepareStatement(
                        "DELETE FROM KoszykProdukty WHERE id_koszyka = ?")) {
                    ps.setInt(1, idKoszyka);
                    ps.executeUpdate();
                }
                Produkt[] produkty = k.getProdukty();
                if (produkty != null && produkty.length > 0) {
                    Map<Integer, Integer> grouped = new LinkedHashMap<>();
                    for (Produkt p : produkty) {
                        if (p == null) continue;
                        grouped.merge(p.getIdProduktu(), 1, Integer::sum);
                    }
                    try (PreparedStatement ps = c.prepareStatement(
                            "INSERT INTO KoszykProdukty (id_koszyka, id_produktu, ilosc) VALUES (?, ?, ?)")) {
                        for (Map.Entry<Integer, Integer> e : grouped.entrySet()) {
                            ps.setInt(1, idKoszyka);
                            ps.setInt(2, e.getKey());
                            ps.setInt(3, e.getValue());
                            ps.addBatch();
                        }
                        ps.executeBatch();
                    }
                }
                try (PreparedStatement ps = c.prepareStatement(
                        "UPDATE Koszyk SET data_modyfikacji = NOW() WHERE id = ?")) {
                    ps.setInt(1, idKoszyka);
                    ps.executeUpdate();
                }
                c.commit();
            } catch (SQLException e) {
                c.rollback();
                throw e;
            } finally {
                c.setAutoCommit(true);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Błąd zapisu koszyka: " + e.getMessage(), e);
        }
    }

    @Override
    public Koszyk pobierzKoszyk(int idUzytkownika) {
        Koszyk k = new Koszyk();
        k.setIdUzytkownika(idUzytkownika);
        String sql = "SELECT kp.ilosc, p.id, p.nazwa, p.cena, p.opis, p.stan_magazynowy, p.marka, k.nazwa AS kategoria " +
                "FROM KoszykProdukty kp " +
                "JOIN Koszyk ko ON kp.id_koszyka = ko.id " +
                "JOIN Produkty p ON kp.id_produktu = p.id " +
                "LEFT JOIN Kategoria k ON p.id_kategorii = k.id " +
                "WHERE ko.id_uzytkownika = ?";
        List<Produkt> produkty = new ArrayList<>();
        try (Connection c = getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, idUzytkownika);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Produkt p = mapProdukt(rs);
                    int ilosc = rs.getInt("ilosc");
                    for (int i = 0; i < ilosc; i++) produkty.add(p);
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Błąd odczytu koszyka: " + e.getMessage(), e);
        }
        k.setProdukty(produkty.toArray(new Produkt[0]));
        return k;
    }

    @Override
    public void zaktualizujKoszyk(Koszyk k) {
        zapiszKoszyk(k);
    }

    @Override
    public void usunKoszyk(int idUzytkownika) {
        try (Connection c = getConnection()) {
            c.setAutoCommit(false);
            try {
                try (PreparedStatement ps = c.prepareStatement(
                        "DELETE kp FROM KoszykProdukty kp JOIN Koszyk ko ON kp.id_koszyka = ko.id " +
                                "WHERE ko.id_uzytkownika = ?")) {
                    ps.setInt(1, idUzytkownika); ps.executeUpdate();
                }
                try (PreparedStatement ps = c.prepareStatement(
                        "DELETE FROM Koszyk WHERE id_uzytkownika = ?")) {
                    ps.setInt(1, idUzytkownika); ps.executeUpdate();
                }
                c.commit();
            } catch (SQLException e) {
                c.rollback();
                throw e;
            } finally {
                c.setAutoCommit(true);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Błąd usuwania koszyka: " + e.getMessage(), e);
        }
    }

    // ===================== ZGLOSZENIA =====================

    @Override
    public void zapiszZgloszenie(Zgloszenie z) {
        if (z == null) throw new IllegalArgumentException("Zgłoszenie nie może być puste");
        try (Connection c = getConnection()) {
            int pzId = znajdzPozycjeZamowieniaId(c, z.getIdZamowienia(), z.getIdProduktu());
            if (z.getTyp() == Zgloszenie.Typ.ZWROT) {
                try (PreparedStatement ps = c.prepareStatement(
                        "INSERT INTO Zwroty (PozycjeZamowieniaId, data_zgloszenia) VALUES (?, ?)",
                        Statement.RETURN_GENERATED_KEYS)) {
                    ps.setInt(1, pzId);
                    ps.setDate(2, Date.valueOf(z.getDataUtworzenia()));
                    ps.executeUpdate();
                    try (ResultSet rs = ps.getGeneratedKeys()) {
                        if (rs.next()) z.setId(OFFSET_ZWROT + rs.getInt(1));
                    }
                }
            } else {
                try (PreparedStatement ps = c.prepareStatement(
                        "INSERT INTO Reklamacje (PozycjeZamowieniaId, data_zgloszenia, status, powod) VALUES (?, ?, ?, ?)",
                        Statement.RETURN_GENERATED_KEYS)) {
                    ps.setInt(1, pzId);
                    ps.setDate(2, Date.valueOf(z.getDataUtworzenia()));
                    ps.setString(3, mapStatusZgloszeniaToDb(z.getStatus()));
                    ps.setString(4, z.getPowod());
                    ps.executeUpdate();
                    try (ResultSet rs = ps.getGeneratedKeys()) {
                        if (rs.next()) z.setId(rs.getInt(1));
                    }
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Błąd zapisu zgłoszenia: " + e.getMessage(), e);
        }
    }

    @Override
    public Zgloszenie pobierzZgloszenie(int id) {
        if (id >= OFFSET_ZWROT) return pobierzZwrot(id - OFFSET_ZWROT);
        return pobierzReklamacje(id);
    }

    @Override
    public Zgloszenie[] pobierzZgloszenia() {
        List<Zgloszenie> out = new ArrayList<>();
        out.addAll(pobierzWszystkieReklamacje());
        out.addAll(pobierzWszystkieZwroty());
        return out.toArray(new Zgloszenie[0]);
    }

    @Override
    public void zaktualizujZgloszenie(Zgloszenie z) {
        if (z == null) throw new IllegalArgumentException("Zgłoszenie nie może być puste");
        if (z.getId() >= OFFSET_ZWROT) {
            throw new IllegalArgumentException("Zwroty nie mają statusu – nie można ich aktualizować.");
        }
        try (Connection c = getConnection();
             PreparedStatement ps = c.prepareStatement(
                     "UPDATE Reklamacje SET status=? WHERE id=?")) {
            ps.setString(1, mapStatusZgloszeniaToDb(z.getStatus()));
            ps.setInt(2, z.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Błąd aktualizacji zgłoszenia: " + e.getMessage(), e);
        }
    }

    // ===================== MAPOWANIA / POMOCNICZE =====================

    private Produkt mapProdukt(ResultSet rs) throws SQLException {
        Produkt p = new Produkt();
        p.setIdProduktu(rs.getInt("id"));
        p.setNazwa(rs.getString("nazwa"));
        p.setCena(rs.getDouble("cena"));
        String opis = rs.getString("opis");
        p.setOpis(opis == null ? "" : opis);
        p.setStanMagazynowy(rs.getInt("stan_magazynowy"));
        String kat = rs.getString("kategoria");
        p.setKategoria(kat == null ? "" : kat);
        String marka = rs.getString("marka");
        p.setMarka(marka == null ? "" : marka);
        return p;
    }

    private Uzytkownik mapUzytkownik(ResultSet rs) throws SQLException {
        Uzytkownik u = new Uzytkownik();
        u.setId(rs.getInt("id"));
        u.setLogin(rs.getString("login"));
        u.setHaslo(rs.getString("haslo_hash"));
        u.setRola(mapRolaFromDb(rs.getString("rola")));
        return u;
    }

    private Zamowienie mapZamowienie(Connection c, ResultSet rs) throws SQLException {
        Zamowienie z = new Zamowienie();
        z.setId(rs.getInt("id"));
        z.setStatus(mapStatusFromDb(rs.getString("status")));
        z.setEmail(rs.getString("email"));
        z.setAdres(rs.getString("adres"));
        Date dataOdb = rs.getDate("data_odbioru");
        if (dataOdb != null) {
            LocalDate d = dataOdb.toLocalDate();
            if (!d.isAfter(LocalDate.now())) z.setDataOtrzymania(d);
        }
        int userId = rs.getInt("UzytkownicyId");
        try (PreparedStatement ps = c.prepareStatement(
                "SELECT id, login, haslo_hash, rola FROM Uzytkownicy WHERE id = ?")) {
            ps.setInt(1, userId);
            try (ResultSet r = ps.executeQuery()) {
                if (r.next()) z.setKlient(mapUzytkownik(r));
            }
        }
        String sqlItems = "SELECT pz.ilosc, pz.cena AS cena_zakupu, p.id, p.nazwa, p.cena, p.opis, " +
                "p.stan_magazynowy, p.marka, k.nazwa AS kategoria " +
                "FROM PozycjeZamowienia pz JOIN Produkty p ON pz.ProduktyId = p.id " +
                "LEFT JOIN Kategoria k ON p.id_kategorii = k.id WHERE pz.ZamowieniaId = ?";
        try (PreparedStatement ps = c.prepareStatement(sqlItems)) {
            ps.setInt(1, z.getId());
            try (ResultSet r = ps.executeQuery()) {
                while (r.next()) {
                    Produkt p = mapProdukt(r);
                    PozycjaZamowienia pz = new PozycjaZamowienia(p, r.getInt("ilosc"));
                    pz.setCenaZakupu(r.getDouble("cena_zakupu"));
                    z.dodajPozycje(pz);
                }
            }
        }
        return z;
    }

    private Zgloszenie pobierzReklamacje(int id) {
        String sql = "SELECT r.id, r.status, r.data_zgloszenia, r.powod, pz.ZamowieniaId, pz.ProduktyId " +
                "FROM Reklamacje r JOIN PozycjeZamowienia pz ON r.PozycjeZamowieniaId = pz.id WHERE r.id = ?";
        try (Connection c = getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) return null;
                Zgloszenie z = new Zgloszenie(Zgloszenie.Typ.REKLAMACJA,
                        rs.getInt("ZamowieniaId"), rs.getInt("ProduktyId"), rs.getString("powod"),
                        rs.getDate("data_zgloszenia").toLocalDate());
                z.setId(rs.getInt("id"));
                z.setStatus(mapStatusZgloszeniaFromDb(rs.getString("status")));
                return z;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Błąd odczytu reklamacji: " + e.getMessage(), e);
        }
    }

    private Zgloszenie pobierzZwrot(int id) {
        String sql = "SELECT z.id, z.data_zgloszenia, pz.ZamowieniaId, pz.ProduktyId " +
                "FROM Zwroty z JOIN PozycjeZamowienia pz ON z.PozycjeZamowieniaId = pz.id WHERE z.id = ?";
        try (Connection c = getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) return null;
                Zgloszenie z = new Zgloszenie(Zgloszenie.Typ.ZWROT,
                        rs.getInt("ZamowieniaId"), rs.getInt("ProduktyId"), "",
                        rs.getDate("data_zgloszenia").toLocalDate());
                z.setId(OFFSET_ZWROT + rs.getInt("id"));
                return z;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Błąd odczytu zwrotu: " + e.getMessage(), e);
        }
    }

    private List<Zgloszenie> pobierzWszystkieReklamacje() {
        String sql = "SELECT r.id, r.status, r.data_zgloszenia, r.powod, pz.ZamowieniaId, pz.ProduktyId " +
                "FROM Reklamacje r JOIN PozycjeZamowienia pz ON r.PozycjeZamowieniaId = pz.id";
        List<Zgloszenie> out = new ArrayList<>();
        try (Connection c = getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Zgloszenie z = new Zgloszenie(Zgloszenie.Typ.REKLAMACJA,
                        rs.getInt("ZamowieniaId"), rs.getInt("ProduktyId"), rs.getString("powod"),
                        rs.getDate("data_zgloszenia").toLocalDate());
                z.setId(rs.getInt("id"));
                z.setStatus(mapStatusZgloszeniaFromDb(rs.getString("status")));
                out.add(z);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Błąd odczytu reklamacji: " + e.getMessage(), e);
        }
        return out;
    }

    private List<Zgloszenie> pobierzWszystkieZwroty() {
        String sql = "SELECT z.id, z.data_zgloszenia, pz.ZamowieniaId, pz.ProduktyId " +
                "FROM Zwroty z JOIN PozycjeZamowienia pz ON z.PozycjeZamowieniaId = pz.id";
        List<Zgloszenie> out = new ArrayList<>();
        try (Connection c = getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Zgloszenie z = new Zgloszenie(Zgloszenie.Typ.ZWROT,
                        rs.getInt("ZamowieniaId"), rs.getInt("ProduktyId"), "",
                        rs.getDate("data_zgloszenia").toLocalDate());
                z.setId(OFFSET_ZWROT + rs.getInt("id"));
                out.add(z);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Błąd odczytu zwrotów: " + e.getMessage(), e);
        }
        return out;
    }

    // --- drobne pomocnicze ---

    private void ustawPolaProduktu(PreparedStatement ps, Produkt p, int kategoriaId) throws SQLException {
        if (kategoriaId > 0) ps.setInt(1, kategoriaId); else ps.setNull(1, Types.INTEGER);
        ps.setString(2, p.getNazwa());
        ps.setDouble(3, p.getCena());
        ps.setString(4, p.getOpis());
        ps.setInt(5, p.getStanMagazynowy());
    }

    private int znajdzLubUtworzKoszyk(Connection c, int idUzytkownika) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(
                "SELECT id FROM Koszyk WHERE id_uzytkownika = ? LIMIT 1")) {
            ps.setInt(1, idUzytkownika);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt(1);
            }
        }
        try (PreparedStatement ps = c.prepareStatement(
                "INSERT INTO Koszyk (id_uzytkownika, data_modyfikacji) VALUES (?, NOW())",
                Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, idUzytkownika);
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) return rs.getInt(1);
            }
        }
        throw new SQLException("Nie udało się utworzyć koszyka dla użytkownika " + idUzytkownika);
    }

    private int pobierzLubUtworzKategorie(Connection c, String nazwa) throws SQLException {
        if (nazwa == null || nazwa.trim().isEmpty()) return 0;
        try (PreparedStatement ps = c.prepareStatement("SELECT id FROM Kategoria WHERE nazwa = ?")) {
            ps.setString(1, nazwa.trim());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt(1);
            }
        }
        try (PreparedStatement ps = c.prepareStatement(
                "INSERT INTO Kategoria (nazwa) VALUES (?)", Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, nazwa.trim());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) return rs.getInt(1);
            }
        }
        return 0;
    }

    private int znajdzPozycjeZamowieniaId(Connection c, int idZamowienia, int idProduktu) throws SQLException {
        String sql = "SELECT id FROM PozycjeZamowienia WHERE ZamowieniaId = ? AND ProduktyId = ? LIMIT 1";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, idZamowienia);
            ps.setInt(2, idProduktu);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt(1);
            }
        }
        throw new SQLException("Nie znaleziono pozycji zamówienia (zamówienie=" + idZamowienia +
                ", produkt=" + idProduktu + ")");
    }

    private String mapRolaFromDb(String rola) {
        return rola == null ? "KLIENT" : rola.trim().toUpperCase(Locale.ROOT);
    }
    private String mapRolaToDb(String rola) {
        return rola == null ? "klient" : rola.trim().toLowerCase(Locale.ROOT);
    }

    private String mapStatusFromDb(String s) {
        if (s == null) return "NOWE";
        switch (s.toLowerCase(Locale.ROOT)) {
            case "nowe": return "NOWE";
            case "oplacone":
            case "opłacone": return "OPŁACONE";
            case "zrealizowane": return "ZREALIZOWANE";
            case "anulowane": return "ANULOWANE";
            default: return s.toUpperCase();
        }
    }
    private String mapStatusToDb(String s) {
        if (s == null) return "nowe";
        switch (s.toUpperCase(Locale.ROOT)) {
            case "NOWE": return "nowe";
            case "OPLACONE":
            case "OPŁACONE": return "oplacone";
            case "ZREALIZOWANE": return "zrealizowane";
            case "ANULOWANE": return "anulowane";
            default: return s.toLowerCase(Locale.ROOT);
        }
    }

    private String mapStatusZgloszeniaFromDb(String s) {
        if (s == null) return "OCZEKUJE_NA_DECYZJE";
        switch (s.toLowerCase(Locale.ROOT)) {
            case "oczekuje": return "OCZEKUJE_NA_DECYZJE";
            case "zaakceptowana": return "ZAAKCEPTOWANA";
            case "odrzucona": return "ODRZUCONA";
            default: return s.toUpperCase();
        }
    }
    private String mapStatusZgloszeniaToDb(String s) {
        if (s == null) return "oczekuje";
        switch (s.toUpperCase(Locale.ROOT)) {
            case "OCZEKUJE_NA_DECYZJE": return "oczekuje";
            case "ZAAKCEPTOWANA": return "zaakceptowana";
            case "ODRZUCONA": return "odrzucona";
            default: return s.toLowerCase(Locale.ROOT);
        }
    }
}