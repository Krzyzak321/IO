package Model;

import java.util.ArrayList;
import java.util.List;

/** Koszyk przechowuje jedną referencję Produkt na każdą sztukę. */
public class Koszyk implements IKoszyk {
    private Produkt[] produkty = new Produkt[0];
    private double wartosc;
    private IProdukt katalog;

    public Koszyk() { }
    public Koszyk(IProdukt katalog) { this.katalog = katalog; }
    public void setKatalog(IProdukt katalog) { this.katalog = katalog; }
    public Produkt[] getProdukty() { return produkty.clone(); }

    public void setProdukty(Produkt[] produkty) {
        this.produkty = produkty == null ? new Produkt[0] : produkty.clone();
        obliczLacznaCene();
    }

    public double getWartosc() { return obliczLacznaCene(); }
    public void setWartosc(double wartosc) {
        if (wartosc < 0) throw new IllegalArgumentException("Wartość koszyka nie może być ujemna");
        this.wartosc = wartosc;
    }
    public boolean czyPusty() { return produkty.length == 0; }

    @Override
    public void dodajProdukt(int idProduktu, int ilosc) {
        if (katalog == null) throw new IllegalStateException("Koszyk nie ma połączenia z katalogiem produktów");
        if (ilosc <= 0) throw new IllegalArgumentException("Ilość musi być większa od zera");
        Produkt produkt = katalog.pobierzProdukt(idProduktu);
        if (produkt == null) throw new IllegalArgumentException("Nie znaleziono produktu: " + idProduktu);
        int juzWKoszyku = policzIlosc(idProduktu);
        if (!katalog.czyDostepny(idProduktu, juzWKoszyku + ilosc)) {
            throw new IllegalArgumentException("Brak wymaganej ilości produktu w magazynie");
        }
        dodajProdukt(produkt, ilosc);
    }

    public void dodajProdukt(Produkt produkt) { dodajProdukt(produkt, 1); }

    public void dodajProdukt(Produkt produkt, int ilosc) {
        if (produkt == null || ilosc <= 0) throw new IllegalArgumentException("Produkt musi istnieć, a ilość być dodatnia");
        List<Produkt> lista = new ArrayList<Produkt>();
        for (Produkt p : produkty) lista.add(p);
        for (int i = 0; i < ilosc; i++) lista.add(produkt);
        this.produkty = lista.toArray(new Produkt[lista.size()]);
        obliczLacznaCene();
    }

    public Produkt[] pobierzZawartosc() { return getProdukty(); }

    @Override
    public void usunProdukt(int idProduktu) {
        List<Produkt> lista = new ArrayList<Produkt>();
        boolean usunieto = false;
        for (Produkt p : produkty) {
            if (!usunieto && p != null && p.getIdProduktu() == idProduktu) usunieto = true;
            else lista.add(p);
        }
        produkty = lista.toArray(new Produkt[lista.size()]);
        obliczLacznaCene();
    }

    public void usunProdukt(Produkt produkt) {
        if (produkt != null) usunProdukt(produkt.getIdProduktu());
    }

    public void wyczysc() { produkty = new Produkt[0]; wartosc = 0.0; }

    public double obliczLacznaCene() {
        wartosc = 0.0;
        for (Produkt p : produkty) if (p != null) wartosc += p.getCena();
        return wartosc;
    }

    private int policzIlosc(int idProduktu) {
        int ilosc = 0;
        for (Produkt p : produkty) if (p != null && p.getIdProduktu() == idProduktu) ilosc++;
        return ilosc;
    }
}
