package Kontroler;

import Model.IProdukt;
import Model.Produkt;

public class KontrolerMagazyniera implements IKontrolerMagazyniera {
    private IProdukt produkt;

    public KontrolerMagazyniera(IProdukt produkt) {
        this.produkt = produkt;
    }

    public void sprawdzStanMagazynowy() {
        if (produkt != null) for (Produkt p : produkt.pobierzWszystkie())
            System.out.println(p.getNazwa() + ": " + p.getStanMagazynowy());
    }

    public void sprawdzDostepnosc(int id) {
        Produkt p = produkt == null ? null : produkt.pobierzProdukt(id);
        System.out.println(p != null && p.getStanMagazynowy() > 0 ? "Dostępny" : "Niedostępny");
    }

    public void dodajStan(int id, int ilosc) {
        if (produkt == null) throw new IllegalStateException("Brak katalogu");
        produkt.dodajStan(id, ilosc);
    }

    public void usunStan(int id, int ilosc) {
        if (produkt == null) throw new IllegalStateException("Brak katalogu");
        produkt.usunStan(id, ilosc);
    }
}
