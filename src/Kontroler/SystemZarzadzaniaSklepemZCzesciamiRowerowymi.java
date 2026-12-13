package Kontroler;

import Model.*;

public class SystemZarzadzaniaSklepemZCzesciamiRowerowymi {
    public static void main(String[] args) {
        IDAO dao = new DAO();
        IFabrykaEncji fabryka = new FabrykaSklepu();
        EncjaFasada model = new EncjaFasada(dao, fabryka);

        Produkt produkt = fabryka.utworzProdukt("Opona 29x2.25", 120.50);
        produkt.setStanMagazynowy(10);
        dao.zapiszProdukt(produkt);
        ObslugaKonta obslugaKonta = new ObslugaKonta(dao, fabryka);
        obslugaKonta.zarejestruj("jan_kowalski", "haslo123");

        ObslugaZamowien obslugaZamowien = new ObslugaZamowien(model, model, model, fabryka);
        ObslugaProduktow obslugaProduktow = new ObslugaProduktow(model);
        KontrolerKlienta kontroler = new KontrolerKlienta(obslugaZamowien, obslugaProduktow, obslugaKonta);
        kontroler.zaloguj("jan_kowalski", "haslo123");

        kontroler.pobierzOferte();
        kontroler.dodajDoKoszyka(produkt.getIdProduktu(), 2);
        System.out.println("Podsumowanie zamówienia: "
                + kontroler.pobierzPodsumowanieZamowienia() + " zł");
        System.out.println("Czy zamówienie można utworzyć: "
                + kontroler.czyMoznaUtworzycZamowienie());
        kontroler.utworzZamowienie();
        boolean platnoscPowiodlaSie = kontroler.zaplac("klient@example.com");
        System.out.println("Czy płatność się powiodła: " + platnoscPowiodlaSie);
        kontroler.pobierzPotwierdzenie(model.wezId());
    }
}
