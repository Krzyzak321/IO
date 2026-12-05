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
        Uzytkownik klient = fabryka.utworzUzytkownika("jan_kowalski", "haslo123");

        IPayu payU = new PayU();
        ObslugaZamowien obslugaZamowien = new ObslugaZamowien(
                model, model, model, fabryka, payU);
        ObslugaProduktow obslugaProduktow = new ObslugaProduktow(model);
        KontrolerKlienta kontroler = new KontrolerKlienta(obslugaZamowien, obslugaProduktow);
        kontroler.ustawKlienta(klient);

        kontroler.pobierzOferte();
        kontroler.dodajDoKoszyka(produkt.getIdProduktu(), 2);
        System.out.println("Wartość koszyka: " + model.obliczLacznaCene() + " zł");
        kontroler.utworzZamowienie();
        boolean platnoscPowiodlaSie = kontroler.zaplac("klient@example.com");
        System.out.println("Czy płatność się powiodła: " + platnoscPowiodlaSie);
        kontroler.pobierzPotwierdzenie(model.wezId());
    }
}
