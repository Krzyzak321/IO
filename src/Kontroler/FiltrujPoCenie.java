package Kontroler;

import Model.Produkt;

import java.util.ArrayList;
import java.util.List;

public class FiltrujPoCenie implements IStrategiaFiltrowania {
    public List<Produkt> filtruj(List<Produkt> produkty, String kryterium) {
        List<Produkt> wynik = new ArrayList<Produkt>();
        try {
            double cena = Double.parseDouble(kryterium);
            for (Produkt p : produkty) if (p.getCena() <= cena) wynik.add(p);
        } catch (NumberFormatException e) {
            wynik.addAll(produkty);
        }
        return wynik;
    }
}
