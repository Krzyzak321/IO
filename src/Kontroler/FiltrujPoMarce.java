package Kontroler;

import Model.Produkt;

public class FiltrujPoMarce implements IStrategiaFiltrowania {
    public java.util.List<Produkt> filtruj(java.util.List<Produkt> produkty, String kryterium) {
        java.util.List<Produkt> wynik = new java.util.ArrayList<Produkt>();
        for (Produkt p : produkty)
            if (kryterium == null || p.getNazwa().toLowerCase().contains(kryterium.toLowerCase())) wynik.add(p);
        return wynik;
    }
}
