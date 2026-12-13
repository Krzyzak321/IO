package Kontroler;

import Model.IProdukt;
import Model.Produkt;

public class KontrolerMagazyniera implements IKontrolerMagazyniera {
    private IProdukt produkt;

    public KontrolerMagazyniera(IProdukt produkt) {
        if (produkt == null) throw new IllegalArgumentException("Katalog produktów jest wymagany");
        this.produkt = produkt;
    }

    public void sprawdzStanMagazynowy() {
        Produkt[] produkty = produkt.pobierzWszystkie();
        if (produkty.length == 0) {
            System.out.println("Brak produktów w magazynie.");
            return;
        }
        for (Produkt p : produkty) {
            System.out.println(p.getNazwa() + ": " + p.getStanMagazynowy());
        }
    }

    public void sprawdzDostepnosc(int id) {
        Produkt p = produkt.pobierzProdukt(id);
        if (p == null) {
            System.out.println("Nie znaleziono produktu: " + id);
        } else {
            System.out.println(p.getStanMagazynowy() > 0 ? "Dostępny" : "Niedostępny");
        }
    }

    public void dodajStan(int id, int ilosc) {
        produkt.dodajStan(id, ilosc);
    }

    public void usunStan(int id, int ilosc) {
        produkt.usunStan(id, ilosc);
    }
}
