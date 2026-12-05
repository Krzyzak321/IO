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
        this.produkt = produkt;
        this.uslugaZamowien = zamowienie;
        this.koszyk = koszyk;
    }

    public KontrolerKlienta(IProdukt produkt, Zamowienie zamowienie, IKoszyk koszyk) {
        this.produkt = produkt;
        this.zamowienie = zamowienie;
        this.koszyk = koszyk;
    }

    public KontrolerKlienta(EncjaFasada fasada) {
        this(fasada, (IZamowienie) fasada, (IKoszyk) fasada);
    }

    public KontrolerKlienta(ObslugaZamowien obsluga, ObslugaProduktow produkty) {
        this.obslugaZamowien = obsluga;
        this.obslugaProduktow = produkty;
        this.produkt = produkty == null ? null : produkty.produkt;
    }

    public void pobierzOferte() {
        if (obslugaProduktow != null) {
            obslugaProduktow.pobierzOferte();
            return;
        }
        if (produkt != null) for (Produkt p : produkt.pobierzWszystkie())
            System.out.println(p.getIdProduktu() + " - " + p.getNazwa() + " - " + p.getCena() + " zł");
    }

    public void dodajDoKoszyka(int id, int ilosc) {
        if (obslugaZamowien != null) obslugaZamowien.dodajDoKoszyka(id, ilosc);
        else if (koszyk != null) koszyk.dodajProdukt(id, ilosc);
        else throw new IllegalStateException("Koszyk nie został skonfigurowany");
    }

    public void utworzZamowienie() {
        if (obslugaZamowien != null) {
            obslugaZamowien.utworzZamowienie();
            return;
        }
        if (produkt instanceof EncjaFasada) {
            ((EncjaFasada) produkt).utworzZamowienie(klient);
            return;
        }
        if (uslugaZamowien == null) throw new IllegalStateException("Brak obsługi zamówień");
        Zamowienie z = new Zamowienie();
        z.setKlient(klient);
        uslugaZamowien.zapiszZamowienie(z);
        if (koszyk != null) koszyk.wyczysc();
    }

    public void anulujZamowienie(int id) {
        if (uslugaZamowien != null) uslugaZamowien.zmienStatus(id, "ANULOWANE");
    }

    public boolean zaplac(String email) {
        if (email == null || !email.matches("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")) return false;
        if (obslugaZamowien != null) return obslugaZamowien.zaplac(email);
        if (zamowienie != null) {
            zamowienie.setEmail(email);
            zamowienie.setStatus("OPŁACONE");
            return true;
        }
        return uslugaZamowien != null;
    }

    public void pobierzHistorieZamowien() {
        if (klient == null) {
            System.out.println("Zaloguj się, aby zobaczyć historię.");
            return;
        }
        if (uslugaZamowien != null) for (Zamowienie z : uslugaZamowien.pobierzZamowieniaKlienta(klient.getId()))
            System.out.println(z.getId() + " - " + z.getStatus());
    }

    public void zglosZwrot(int id) {
        if (uslugaZamowien != null) uslugaZamowien.zmienStatus(id, "ZWROT");
    }

    public void zglosReklamacje(int id) {
        if (uslugaZamowien != null) uslugaZamowien.zmienStatus(id, "REKLAMACJA");
    }

    public void pobierzPotwierdzenie(int id) {
        Zamowienie z = uslugaZamowien == null ? null : uslugaZamowien.pobierzZamowienie(id);
        if (z == null) System.out.println("Nie znaleziono zamówienia nr " + id);
        else
            System.out.println("Zamówienie nr " + z.getId() + ", status: " + z.getStatus() + ", kwota: " + z.obliczLacznaCene() + " zł");
    }

    public void zaloguj(String login, String haslo) {
        if (login == null || login.trim().isEmpty() || haslo == null || haslo.isEmpty())
            throw new IllegalArgumentException("Podaj login i hasło");
        if (produkt instanceof EncjaFasada) {
            DAO d = null;
        }
        System.out.println("Zalogowano: " + login);
    }

    public void zarejestruj() {
        System.out.println("Rejestracja wymaga podania danych użytkownika.");
    }


    public void przegladajOferte() {
        pobierzOferte();
    }

    public void zlozZamowienie() {
        utworzZamowienie();
    }

    public void wyswietlHistorie() {
        pobierzHistorieZamowien();
    }

    public void wyswietlPotwierdzenie(int id) {
        pobierzPotwierdzenie(id);
    }
}
