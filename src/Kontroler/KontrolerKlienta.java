package Kontroler;

import Model.*;

public class KontrolerKlienta implements IKontrolerKlienta {
    private IProdukt produkt;
    private Zamowienie zamowienie;
    private IKoszyk koszyk;
    private IZamowienie uslugaZamowien;
    private ObslugaZamowien obslugaZamowien;
    private ObslugaProduktow obslugaProduktow;
    private Uzytkownik klient;

    public KontrolerKlienta(IProdukt produkt, IZamowienie zamowienie, IKoszyk koszyk) {
        if (produkt == null || zamowienie == null || koszyk == null) throw new IllegalArgumentException("Zależności kontrolera są wymagane");
        this.produkt = produkt;
        this.uslugaZamowien = zamowienie;
        this.koszyk = koszyk;
        this.obslugaZamowien = new ObslugaZamowien(zamowienie, koszyk);
        this.obslugaProduktow = new ObslugaProduktow(produkt);
    }

    public KontrolerKlienta(IProdukt produkt, Zamowienie zamowienie, IKoszyk koszyk) {
        if (produkt == null || koszyk == null) throw new IllegalArgumentException("Zależności kontrolera są wymagane");
        this.produkt = produkt;
        this.zamowienie = zamowienie;
        this.koszyk = koszyk;
        if (produkt instanceof IZamowienie) {
            this.uslugaZamowien = (IZamowienie) produkt;
            this.obslugaZamowien = new ObslugaZamowien(this.uslugaZamowien, koszyk);
        }
        this.obslugaProduktow = new ObslugaProduktow(produkt);
    }

    public KontrolerKlienta(EncjaFasada fasada) {
        this((IProdukt) fasada, (IZamowienie) fasada, (IKoszyk) fasada);
    }

    public KontrolerKlienta(ObslugaZamowien obsluga, ObslugaProduktow produkty) {
        if (obsluga == null || produkty == null) throw new IllegalArgumentException("Obsługa zamówień i produktów jest wymagana");
        this.obslugaZamowien = obsluga;
        this.obslugaProduktow = produkty;
        this.produkt = produkty.produkt;
    }

    public void setKlient(Uzytkownik klient) {
        this.klient = klient;
        if (obslugaZamowien != null) obslugaZamowien.setKlient(klient);
    }

    public void pobierzOferte() {
        if (obslugaProduktow != null) obslugaProduktow.pobierzOferte();
    }

    public void dodajDoKoszyka(int id, int ilosc) {
        if (obslugaZamowien == null) throw new IllegalStateException("Brak obsługi koszyka");
        obslugaZamowien.dodajDoKoszyka(id, ilosc);
    }

    public void utworzZamowienie() {
        if (obslugaZamowien == null) throw new IllegalStateException("Brak obsługi zamówień");
        obslugaZamowien.setKlient(klient);
        obslugaZamowien.utworzZamowienie();
    }

    public void anulujZamowienie(int id) {
        if (uslugaZamowien == null) throw new IllegalStateException("Brak obsługi zamówień");
        uslugaZamowien.zmienStatus(id, "ANULOWANE");
    }

    public boolean zaplac(String email) {
        return obslugaZamowien != null && obslugaZamowien.zaplac(email);
    }

    public void pobierzHistorieZamowien() {
        if (klient == null || uslugaZamowien == null) {
            System.out.println("Zaloguj się, aby zobaczyć historię.");
            return;
        }
        for (Zamowienie z : uslugaZamowien.pobierzZamowieniaKlienta(klient.getId())) {
            System.out.println(z.getId() + " - " + z.getStatus());
        }
    }

    public void zglosZwrot(int id) {
        if (uslugaZamowien != null) uslugaZamowien.zmienStatus(id, "ZWROT");
    }

    public void zglosReklamacje(int id) {
        if (uslugaZamowien != null) uslugaZamowien.zmienStatus(id, "REKLAMACJA");
    }

    public void pobierzPotwierdzenie(int id) {
        if (obslugaZamowien == null) throw new IllegalStateException("Brak obsługi zamówień");
        obslugaZamowien.pobierzPotwierdzenie(id);
    }

    public void zaloguj(String login, String haslo) {
        if (login == null || login.trim().isEmpty() || haslo == null || haslo.isEmpty()) {
            throw new IllegalArgumentException("Podaj login i hasło");
        }
        System.out.println("Zalogowano: " + login);
    }

    public void zarejestruj() {
        System.out.println("Rejestracja wymaga podania danych użytkownika.");
    }

    // Aliasów używa starszy kod; właściwe operacje mają nazwy z diagramu.
    public void przegladajOferte() { pobierzOferte(); }
    public void zlozZamowienie() { utworzZamowienie(); }
    public void wyswietlHistorie() { pobierzHistorieZamowien(); }
    public void wyswietlPotwierdzenie(int id) { pobierzPotwierdzenie(id); }
}
