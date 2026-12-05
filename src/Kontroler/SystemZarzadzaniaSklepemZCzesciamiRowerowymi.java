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

        // Bramka jest wyłącznie symulatorem testowym, a nie prawdziwym PayU.
        IPayu payU = new TestowaBramkaPayU(true);
        KontrolerKlienta kontroler = new KontrolerKlienta(model, fabryka, payU);
        kontroler.setKlient(klient);
        kontroler.pobierzOferte();
        kontroler.dodajDoKoszyka(produkt.getIdProduktu(), 2);
        System.out.println("Wartość koszyka: " + model.getKoszyk().obliczLacznaCene() + " zł");

        kontroler.utworzZamowienie();
        boolean oplacone = kontroler.zaplac("klient@example.com");
        System.out.println("Płatność zakończona: " + oplacone);
        kontroler.pobierzPotwierdzenie(model.wezId());
        System.out.println("Pozostały stan produktu: "
                + model.pobierzProdukt(produkt.getIdProduktu()).getStanMagazynowy());
    }
}
