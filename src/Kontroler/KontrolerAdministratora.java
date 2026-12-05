package Kontroler;

import Model.IKoszyk;
import Model.IProdukt;
import Model.IZamowienie;
import Model.Zamowienie;

public class KontrolerAdministratora extends KontrolerKlienta implements IKontrolerAdministratora {
    private IProdukt produktAdmin;
    private ObslugaProduktow obslugaProduktowAdmin;

    public KontrolerAdministratora(IProdukt produkt, IZamowienie zamowienie, IKoszyk koszyk) {
        super(produkt, zamowienie, koszyk);
        this.produktAdmin = produkt;
    }

    public KontrolerAdministratora(IProdukt produkt, Zamowienie zamowienie, IKoszyk koszyk) {
        super(produkt, zamowienie, koszyk);
        this.produktAdmin = produkt;
    }

    public KontrolerAdministratora(ObslugaZamowien zamowienia, ObslugaProduktow produkty) {
        super(zamowienia, produkty);
        this.obslugaProduktowAdmin = produkty;
        this.produktAdmin = produkty == null ? null : produkty.produkt;
    }

    public void zarzadzajUzytkownikami() {
        System.out.println("Zarządzanie użytkownikami.");
    }

    public void dodajProdukt() {
        if (produktAdmin == null) throw new IllegalStateException("Brak katalogu produktów");
        produktAdmin.dodajProdukt("Nowy produkt", 0.0);
    }

    public void usunProdukt(int id) {
        if (produktAdmin != null) produktAdmin.usunProdukt(id);
    }

    public void zmienCeneProduktu(int id, double cena) {
        if (produktAdmin != null) produktAdmin.zmienCene(id, cena);
    }
}
