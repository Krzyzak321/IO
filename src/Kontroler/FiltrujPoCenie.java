package Kontroler;

import Model.Produkt;

import java.util.ArrayList;
import java.util.List;

public class FiltrujPoCenie implements IStrategiaFiltrowania {
    public List<Produkt> filtruj(List<Produkt> produkty, String kryterium) {
        if (kryterium == null || kryterium.trim().isEmpty()) {
            throw new IllegalArgumentException("Maksymalna cena jest wymagana");
        }
        List<Produkt> wynik = new ArrayList<Produkt>();
        try {
            double cena = Double.parseDouble(kryterium.trim());
            if (cena < 0 || Double.isInfinite(cena) || Double.isNaN(cena)) {
                throw new IllegalArgumentException("Maksymalna cena musi być nieujemna");
            }
            for (Produkt p : produkty) if (p.getCena() <= cena) wynik.add(p);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Nieprawidłowy format ceny", e);
        }
        return wynik;
    }
}
