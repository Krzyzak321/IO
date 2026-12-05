package Kontroler;

import Model.*;

public class KontrolerKlienta implements IKontrolerKlienta {
    private final IProdukt produkt;
    private final IZamowienie zamowienie;
    private final IKoszyk koszyk;
    private final ObslugaZamowien obslugaZamowien;
    private final ObslugaProduktow obslugaProduktow;
    private Uzytkownik klient;

    public KontrolerKlienta(IProdukt produkt, IZamowienie zamowienie, IKoszyk koszyk,
                            IFabrykaEncji fabryka, IPayu payU) {
        if (produkt == null || zamowienie == null || koszyk == null || fabryka == null || payU == null) {
            throw new IllegalArgumentException("Zależności kontrolera są wymagane");
        }
        this.produkt = produkt;
        this.zamowienie = zamowienie;
        this.koszyk = koszyk;
        this.obslugaZamowien = new ObslugaZamowien(zamowienie, koszyk, produkt, fabryka, payU);
        this.obslugaProduktow = new ObslugaProduktow(produkt);
    }

    public KontrolerKlienta(EncjaFasada fasada, IFabrykaEncji fabryka, IPayu payU) {
        this(fasada, fasada, fasada.getKoszyk(), fabryka, payU);
    }

    public KontrolerKlienta(ObslugaZamowien obslugaZamowien, ObslugaProduktow obslugaProduktow) {
        if (obslugaZamowien == null || obslugaProduktow == null) {
            throw new IllegalArgumentException("Obsługa zamówień i produktów jest wymagana");
        }
        this.obslugaZamowien = obslugaZamowien;
        this.obslugaProduktow = obslugaProduktow;
        this.produkt = obslugaProduktow.produkt;
        this.zamowienie = null;
        this.koszyk = null;
    }

    public void setKlient(Uzytkownik klient) {
        this.klient = klient;
        obslugaZamowien.setKlient(klient);
    }

    public void pobierzOferte() { obslugaProduktow.pobierzOferte(); }

    public void dodajDoKoszyka(int idProduktu, int ilosc) {
        obslugaZamowien.dodajDoKoszyka(idProduktu, ilosc);
    }

    public void utworzZamowienie() {
        obslugaZamowien.setKlient(klient);
        obslugaZamowien.utworzZamowienie();
    }

    public void anulujZamowienie(int idZamowienia) {
        obslugaZamowien.anulujZamowienie(idZamowienia);
    }

    public boolean zaplac(String email) { return obslugaZamowien.zaplac(email); }

    public void pobierzHistorieZamowien() {
        if (klient == null || zamowienie == null) {
            System.out.println("Zaloguj się, aby zobaczyć historię zamówień.");
            return;
        }
        for (Zamowienie z : zamowienie.pobierzZamowieniaKlienta(klient.getId())) {
            System.out.println(z.getId() + " - " + z.getStatus());
        }
    }

    public void zglosZwrot(int idZamowienia) {
        obslugaZamowien.anulujZamowienie(idZamowienia);
    }

    public void zglosReklamacje(int idZamowienia) {
        // Zgłoszenia reklamacji wymagają osobnego modelu; nie zmieniamy statusu zamówienia na skróty.
        throw new UnsupportedOperationException("Obsługa reklamacji nie należy do PU05");
    }

    public void pobierzPotwierdzenie(int numerZamowienia) {
        obslugaZamowien.wyswietlPotwierdzenie(numerZamowienia);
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
