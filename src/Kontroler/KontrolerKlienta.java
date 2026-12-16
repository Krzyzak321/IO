package Kontroler;

import Model.*;

public class KontrolerKlienta implements IKontrolerKlienta {
    protected final ObslugaZamowien obslugaZamowien;
    private final ObslugaProduktow obslugaProduktow;
    private final ObslugaKonta obslugaKonta;
    protected Uzytkownik klient;

    public KontrolerKlienta(ObslugaZamowien obslugaZamowien, ObslugaProduktow obslugaProduktow) {
        this(obslugaZamowien, obslugaProduktow, null);
    }

    public KontrolerKlienta(ObslugaZamowien obslugaZamowien, ObslugaProduktow obslugaProduktow,
                            ObslugaKonta obslugaKonta) {
        if (obslugaZamowien == null || obslugaProduktow == null) {
            throw new IllegalArgumentException("Obsługa zamówień i produktów jest wymagana");
        }
        this.obslugaZamowien = obslugaZamowien;
        this.obslugaProduktow = obslugaProduktow;
        this.obslugaKonta = obslugaKonta;
    }

    public void ustawKlienta(Uzytkownik klient) {
        this.klient = klient;
        obslugaZamowien.ustawKlienta(klient);
    }

    public void pobierzOferte() { obslugaProduktow.pobierzOferte(); }

    public java.util.List<Produkt> filtrujOferte(IStrategiaFiltrowania strategia, String kryterium) {
        obslugaProduktow.ustawSposobFiltrowania(strategia);
        return obslugaProduktow.pobierzProdukty(kryterium);
    }

    public java.util.List<Produkt> wyszukajProdukty(String fraza) {
        return obslugaProduktow.wyszukajProdukty(fraza);
    }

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

    public void utworzZamowienie(String email, String adres) {
        obslugaZamowien.utworzZamowienie(email, adres);
    }

    public void wyloguj() {
        ustawKlienta(null);
    }

    public void anulujZamowienie(int idZamowienia) {
        obslugaZamowien.anulujZamowienie(idZamowienia);
    }

    public boolean zaplac(String email) { return obslugaZamowien.zaplac(email); }

    public boolean zaplac(int idZamowienia, String email) {
        return obslugaZamowien.zaplac(idZamowienia, email);
    }
    public Zamowienie[] pobierzHistorieZamowien() {
        return obslugaZamowien.pobierzHistorieZamowien();
    }

    public void zglosZwrot(int idZamowienia, int idProduktu) {
        obslugaZamowien.zglosZwrot(idZamowienia, idProduktu);
    }

    public void zglosReklamacje(int idZamowienia, int idProduktu, String powod) {
        obslugaZamowien.zglosReklamacje(idZamowienia, idProduktu, powod);
    }

    public void pobierzPotwierdzenie(int numerZamowienia) {
        obslugaZamowien.pobierzPotwierdzenie(numerZamowienia);
    }

    public Uzytkownik zaloguj(String login, String haslo) {
        Uzytkownik klient = wymaganeObslugaKonta().zaloguj(login, haslo);
        ustawKlienta(klient);
        return klient;
    }

    public Uzytkownik zarejestruj(String login, String haslo) {
        return wymaganeObslugaKonta().zarejestruj(login, haslo);
    }

    private ObslugaKonta wymaganeObslugaKonta() {
        if (obslugaKonta == null) throw new IllegalStateException("Obsługa kont nie została skonfigurowana");
        return obslugaKonta;
    }
}
