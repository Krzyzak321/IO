package Kontroler;

import Model.*;

public class KontrolerKlienta implements IKontrolerKlienta {
    private final IZamowienie zamowienieFasada;
    private final ObslugaZamowien obslugaZamowien;
    private final ObslugaProduktow obslugaProduktow;

    public KontrolerKlienta(ObslugaZamowien obslugaZamowien, ObslugaProduktow obslugaProduktow) {
        if (obslugaZamowien == null || obslugaProduktow == null) {
            throw new IllegalArgumentException("Obsługa zamówień i produktów jest wymagana");
        }
        this.obslugaZamowien = obslugaZamowien;
        this.obslugaProduktow = obslugaProduktow;
        this.zamowienieFasada = null;
    }

    public void ustawKlienta(Uzytkownik klient) { obslugaZamowien.ustawKlienta(klient); }

    public void pobierzOferte() { obslugaProduktow.pobierzOferte(); }

    public void dodajDoKoszyka(int idProduktu, int ilosc) {
        obslugaZamowien.dodajDoKoszyka(idProduktu, ilosc);
    }

    public void dodajDoKoszyka(int idProduktu, int ilosc, boolean utworzZamowienieOdRazu) {
        obslugaZamowien.dodajDoKoszyka(idProduktu, ilosc, utworzZamowienieOdRazu);
    }

    public double pobierzPodsumowanieZamowienia() {
        return obslugaZamowien.pobierzPodsumowanieZamowienia();
    }

    public boolean czyMoznaUtworzycZamowienie() {
        return obslugaZamowien.czyMoznaUtworzycZamowienie();
    }

    public void utworzZamowienie() { obslugaZamowien.utworzZamowienie(); }

    public void anulujZamowienie() { obslugaZamowien.anulujZamowienie(); }
    public void anulujZamowienie(int idZamowienia) {
        obslugaZamowien.anulujZamowienie(idZamowienia);
    }

    public boolean zaplac(String email) { return obslugaZamowien.zaplac(email); }

    public void pobierzHistorieZamowien() {
        System.out.println("Pobranie historii wymaga zalogowanego klienta i jest poza PU05.");
    }

    public void zglosZwrot(int idZamowienia) {
        throw new UnsupportedOperationException("Obsługa zwrotów wymaga osobnego przypadku użycia");
    }

    public void zglosReklamacje(int idZamowienia) {
        throw new UnsupportedOperationException("Obsługa reklamacji wymaga osobnego przypadku użycia");
    }

    public void pobierzPotwierdzenie(int numerZamowienia) {
        obslugaZamowien.pobierzPotwierdzenie(numerZamowienia);
    }

    public void zaloguj(String login, String haslo) {
        if (login == null || login.trim().isEmpty() || haslo == null || haslo.isEmpty()) {
            throw new IllegalArgumentException("Podaj login i hasło");
        }
        System.out.println("Zalogowano: " + login);
    }

    public void zarejestruj() {
        System.out.println("Rejestracja wymaga danych użytkownika.");
    }
}
