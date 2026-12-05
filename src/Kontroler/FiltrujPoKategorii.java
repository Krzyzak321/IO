package Kontroler;

import Model.Produkt;

import java.util.ArrayList;
import java.util.List;

public class FiltrujPoKategorii implements IStrategiaFiltrowania {
    public List<Produkt> filtruj(List<Produkt> produkty, String kryterium) {
        List<Produkt> wynik = new ArrayList<Produkt>();
        for (Produkt p : produkty)
            if (kryterium == null || p.getNazwa().toLowerCase().contains(kryterium.toLowerCase())) wynik.add(p);
        return wynik;
    }
}
