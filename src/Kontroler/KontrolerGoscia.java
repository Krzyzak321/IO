package Kontroler;

import Model.IProdukt;
import Model.Produkt;
import Model.Uzytkownik;
import java.util.List;

public class KontrolerGoscia implements IKontrolerGoscia {
    private final ObslugaProduktow obslugaProduktow;
    private final ObslugaKonta obslugaKonta;

    public KontrolerGoscia(IProdukt produkt) {
        this(produkt, null);
    }

    public KontrolerGoscia(IProdukt produkt, ObslugaKonta obslugaKonta) {
        this.obslugaProduktow = new ObslugaProduktow(produkt);
        this.obslugaKonta = obslugaKonta;
    }

    public Uzytkownik zarejestruj(String login, String haslo) {
        return wymaganeObslugaKonta().zarejestruj(login, haslo);
    }

    public Uzytkownik zaloguj(String login, String haslo) {
        return wymaganeObslugaKonta().zaloguj(login, haslo);
    }

    public void pobierzOferte() {
        obslugaProduktow.pobierzOferte();
    }

    public List<Produkt> filtrujOferte(IStrategiaFiltrowania strategia, String kryterium) {
        obslugaProduktow.ustawSposobFiltrowania(strategia);
        return obslugaProduktow.pobierzProdukty(kryterium);
    }

    public List<Produkt> wyszukajProdukty(String fraza) {
        return obslugaProduktow.wyszukajProdukty(fraza);
    }

    private ObslugaKonta wymaganeObslugaKonta() {
        if (obslugaKonta == null) throw new IllegalStateException("Obsługa kont nie została skonfigurowana");
        return obslugaKonta;
    }
}
