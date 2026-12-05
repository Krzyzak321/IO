package Kontroler;

import Model.*;

public class SystemZarzadzaniaSklepemZCzesciamiRowerowymi {
    public static void main(String[] args) {
        System.out.println("=== Test przypadku użycia: utworzenie zamówienia ===");

        IDAO dao = new DAO();
        IFabrykaEncji fabryka = new FabrykaSklepu();
        EncjaFasada model = new EncjaFasada(dao, fabryka);

        Produkt produkt = fabryka.utworzProdukt("Opona 29x2.25", 120.50);
        produkt.setStanMagazynowy(10);
        dao.zapiszProdukt(produkt);
        Uzytkownik klient = fabryka.utworzUzytkownika("jan_kowalski", "haslo123");

        KontrolerKlienta kontroler = new KontrolerKlienta(model);
        kontroler.setKlient(klient);
        kontroler.pobierzOferte();
        kontroler.dodajDoKoszyka(produkt.getIdProduktu(), 2);
        System.out.println("Wartość koszyka: " + model.obliczLacznaCene() + " zł");

        kontroler.utworzZamowienie();
        kontroler.pobierzPotwierdzenie(model.wezId());
        System.out.println("Pozostały stan produktu: " + model.pobierzProdukt(produkt.getIdProduktu()).getStanMagazynowy());
        System.out.println("=== Koniec przypadku użycia ===");
    }
}
