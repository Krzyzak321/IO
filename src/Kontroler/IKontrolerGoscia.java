package Kontroler;

import Model.Produkt;
import Model.Uzytkownik;
import java.util.List;

public interface IKontrolerGoscia {
    void pobierzOferte();
    List<Produkt> filtrujOferte(IStrategiaFiltrowania strategia, String kryterium);
    List<Produkt> wyszukajProdukty(String fraza);

    Uzytkownik zaloguj(String aLogin, String aHaslo);

    Uzytkownik zarejestruj(String aLogin, String aHaslo);
}