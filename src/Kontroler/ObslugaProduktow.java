package Kontroler;

import Model.IProdukt;
import Model.Produkt;

import java.util.List;

public class ObslugaProduktow {
    private IStrategiaFiltrowania strategiaFiltrowania;
    public IProdukt produkt;

    public ObslugaProduktow(IProdukt produkt) {
        this.produkt = produkt;
    }

    public void dodajProdukt() {
        if (produkt != null) produkt.dodajProdukt("Nowy produkt", 0.0);
    }

    public void usunProdukt(int id) {
        if (produkt != null) produkt.usunProdukt(id);
    }

    public void zmienCeneProduktu(int id, double cena) {
        if (produkt != null) produkt.zmienCene(id, cena);
    }

    public void pobierzOferte() {
        if (produkt != null) for (Produkt p : produkt.pobierzWszystkie())
            System.out.println(p.getIdProduktu() + " - " + p.getNazwa() + " - " + p.getCena() + " zł");
    }

    public void przegladajOferte() {
        pobierzOferte();
    }

    public void ustawSposobFiltrowania(IStrategiaFiltrowania s) {
        strategiaFiltrowania = s;
    }

    public List<Produkt> pobierzProdukty(String kryterium) {
        java.util.List<Produkt> lista = new java.util.ArrayList<Produkt>();
        if (produkt != null) for (Produkt p : produkt.pobierzWszystkie()) lista.add(p);
        return strategiaFiltrowania == null ? lista : strategiaFiltrowania.filtruj(lista, kryterium);
    }
}
