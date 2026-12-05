package Kontroler;

import Model.IProdukt;
import Model.Produkt;

public class ObslugaMagazynu {
    public IProdukt _produkt;

    public ObslugaMagazynu(IProdukt produkt) {
        this._produkt = produkt;
    }

    public void KontrolerMagazyniera(IProdukt produkt) {
        this._produkt = produkt;
    }

    public void sprawdzStanMagazynowy() {
        if (_produkt != null) for (Produkt p : _produkt.pobierzWszystkie())
            System.out.println(p.getNazwa() + ": " + p.getStanMagazynowy());
    }

    public void sprawdzDostepnosc(int id) {
        Produkt p = _produkt == null ? null : _produkt.pobierzProdukt(id);
        System.out.println(p != null && p.getStanMagazynowy() > 0 ? "Dostępny" : "Niedostępny");
    }

    public void dodajStan(int id, int ilosc) {
        if (_produkt == null) throw new IllegalStateException("Brak katalogu");
        _produkt.dodajStan(id, ilosc);
    }

    public void usunStan(int id, int ilosc) {
        if (_produkt == null) throw new IllegalStateException("Brak katalogu");
        _produkt.usunStan(id, ilosc);
    }
}
