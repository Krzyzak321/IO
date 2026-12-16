package Kontroler;

import Model.Uzytkownik;
import Model.Zgloszenie;

public class KontrolerAdministratora extends KontrolerKlienta implements IKontrolerAdministratora {
    private final ObslugaProduktow obslugaProduktowAdmin;
    private final ObslugaKonta obslugaKontaAdmin;

    public KontrolerAdministratora(ObslugaZamowien zamowienia, ObslugaProduktow produkty) {
        this(zamowienia, produkty, null);
    }

    public KontrolerAdministratora(ObslugaZamowien zamowienia, ObslugaProduktow produkty,
                                   ObslugaKonta obslugaKonta) {
        super(zamowienia, produkty, obslugaKonta);
        this.obslugaProduktowAdmin = produkty;
        this.obslugaKontaAdmin = obslugaKonta;
    }

    public Uzytkownik[] zarzadzajUzytkownikami() {
        wymaganyAdministrator();
        return wymaganeObslugaKonta().pobierzUzytkownikow();
    }

    public Uzytkownik dodajUzytkownika(String login, String haslo) {
        wymaganyAdministrator();
        return wymaganeObslugaKonta().zarejestruj(login, haslo);
    }

    public void zmienDaneUzytkownika(int id, String login, String haslo, String rola) {
        wymaganyAdministrator();
        wymaganeObslugaKonta().zmienDane(id, login, haslo, rola);
    }

    public void usunUzytkownika(int id) {
        wymaganyAdministrator();
        wymaganeObslugaKonta().usunUzytkownika(id);
    }

    public void dodajProdukt(String nazwa, double cena) {
        wymaganyAdministrator();
        wymaganeObslugaProduktow().dodajProdukt(nazwa, cena);
    }

    public void dodajProdukt(String nazwa, double cena, String opis, String kategoria, String marka) {
        wymaganyAdministrator();
        wymaganeObslugaProduktow().dodajProdukt(nazwa, cena, opis, kategoria, marka);
    }

    public void usunProdukt(int id) {
        wymaganyAdministrator();
        wymaganeObslugaProduktow().usunProdukt(id);
    }

    public void zmienCeneProduktu(int id, double cena) {
        wymaganyAdministrator();
        wymaganeObslugaProduktow().zmienCeneProduktu(id, cena);
    }

    public void zmienNazweProduktu(int id, String nazwa) {
        wymaganyAdministrator();
        wymaganeObslugaProduktow().zmienNazweProduktu(id, nazwa);
    }

    public void zmienOpisProduktu(int id, String opis) {
        wymaganyAdministrator();
        wymaganeObslugaProduktow().zmienOpisProduktu(id, opis);
    }

    public void zmienKategorieProduktu(int id, String kategoria) {
        wymaganyAdministrator();
        wymaganeObslugaProduktow().zmienKategorieProduktu(id, kategoria);
    }

    public void zmienMarkeProduktu(int id, String marka) {
        wymaganyAdministrator();
        wymaganeObslugaProduktow().zmienMarkeProduktu(id, marka);
    }

    public void zaktualizujProdukt(int id, String nazwa, double cena, String opis,
                                   String kategoria, String marka) {
        wymaganyAdministrator();
        wymaganeObslugaProduktow().zaktualizujProdukt(id, nazwa, cena, opis, kategoria, marka);
    }

    public void rozpatrzReklamacje(int idZgloszenia, boolean zaakceptowana) {
        wymaganyAdministrator();
        super.obslugaZamowien.rozpatrzReklamacje(idZgloszenia, zaakceptowana);
    }

    public Zgloszenie[] pobierzReklamacje() {
        wymaganyAdministrator();
        return super.obslugaZamowien.pobierzZgloszeniaReklamacyjne();
    }

    private void wymaganyAdministrator() {
        if (klient == null || !"ADMINISTRATOR".equals(klient.getRola())) {
            throw new IllegalStateException("Operacja wymaga zalogowanego administratora");
        }
    }

    private ObslugaKonta wymaganeObslugaKonta() {
        if (obslugaKontaAdmin == null) throw new IllegalStateException("Obsługa kont nie została skonfigurowana");
        return obslugaKontaAdmin;
    }

    private ObslugaProduktow wymaganeObslugaProduktow() {
        if (obslugaProduktowAdmin == null) throw new IllegalStateException("Obsługa produktów nie została skonfigurowana");
        return obslugaProduktowAdmin;
    }
}
