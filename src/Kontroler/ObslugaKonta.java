package Kontroler;

import Model.IDAO;
import Model.IFabrykaEncji;
import Model.Uzytkownik;

public class ObslugaKonta {
    private final IDAO dao;
    private final IFabrykaEncji fabryka;

    public ObslugaKonta(IDAO dao, IFabrykaEncji fabryka) {
        if (dao == null || fabryka == null) {
            throw new IllegalArgumentException("DAO i fabryka są wymagane");
        }
        this.dao = dao;
        this.fabryka = fabryka;
    }

    public Uzytkownik zarejestruj(String login, String haslo) {
        String poprawnyLogin = wymagany(login, "Login");
        String poprawneHaslo = wymaganeHaslo(haslo);
        if (dao.pobierzUzytkownika(poprawnyLogin) != null) {
            throw new IllegalArgumentException("Podany login jest już zajęty");
        }
        Uzytkownik uzytkownik = fabryka.utworzUzytkownika(
                poprawnyLogin, PasswordHasher.hash(poprawneHaslo));
        dao.zapiszUzytkownika(uzytkownik);
        return uzytkownik;
    }

    public Uzytkownik zaloguj(String login, String haslo) {
        String poprawnyLogin = wymagany(login, "Login");
        String poprawneHaslo = wymaganeHaslo(haslo);
        Uzytkownik uzytkownik = dao.pobierzUzytkownika(poprawnyLogin);
        if (uzytkownik == null || !PasswordHasher.matches(poprawneHaslo, uzytkownik.getHaslo())) {
            throw new IllegalArgumentException("Nieprawidłowy login lub hasło");
        }
        if (!PasswordHasher.isHashed(uzytkownik.getHaslo())) {
            uzytkownik.setHaslo(PasswordHasher.hash(poprawneHaslo));
            dao.zaktualizujUzytkownika(uzytkownik);
        }
        return uzytkownik;
    }

    public Uzytkownik[] pobierzUzytkownikow() {
        return dao.pobierzWszystkichUzytkownikow();
    }

    public void zmienDane(int id, String login, String haslo, String rola) {
        Uzytkownik uzytkownik = wymaganyUzytkownik(id);
        String poprawnyLogin = wymagany(login, "Login");
        Uzytkownik oTakimLoginie = dao.pobierzUzytkownika(poprawnyLogin);
        if (oTakimLoginie != null && oTakimLoginie.getId() != id) {
            throw new IllegalArgumentException("Podany login jest już zajęty");
        }
        String nowaRola = rola;
        if (rola != null) {
            if (!"KLIENT".equals(rola) && !"ADMINISTRATOR".equals(rola) && !"MAGAZYNIER".equals(rola)) {
                throw new IllegalArgumentException("Nieznana rola użytkownika");
            }
            nowaRola = rola;
        }
        uzytkownik.setLogin(poprawnyLogin);
        if (haslo != null && !haslo.isEmpty()) uzytkownik.setHaslo(PasswordHasher.hash(haslo));
        if (nowaRola != null) uzytkownik.setRola(nowaRola);
        dao.zaktualizujUzytkownika(uzytkownik);
    }

    public void usunUzytkownika(int id) {
        wymaganyUzytkownik(id);
        dao.usunUzytkownika(id);
    }

    private Uzytkownik wymaganyUzytkownik(int id) {
        for (Uzytkownik uzytkownik : dao.pobierzWszystkichUzytkownikow()) {
            if (uzytkownik.getId() == id) return uzytkownik;
        }
        throw new IllegalArgumentException("Nie znaleziono użytkownika: " + id);
    }

    private String wymagany(String wartosc, String pole) {
        if (wartosc == null || wartosc.trim().isEmpty()) {
            throw new IllegalArgumentException(pole + " jest wymagany");
        }
        return wartosc.trim();
    }

    private String wymaganeHaslo(String haslo) {
        if (haslo == null || haslo.isEmpty()) throw new IllegalArgumentException("Hasło jest wymagane");
        return haslo;
    }
}
