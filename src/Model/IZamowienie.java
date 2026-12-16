package Model;

public interface IZamowienie {
    int zapiszZamowienie(Zamowienie zamowienie);
    void zmienStatus(int id, String nowyStatus);
    Zamowienie pobierzZamowienie(int id);
    Zamowienie[] pobierzZamowieniaKlienta(int idKlienta);
    Zamowienie[] pobierzWszystkieZamowienia();
    void zapiszZgloszenie(Zgloszenie zgloszenie);
    Zgloszenie[] pobierzZgloszenia();
    void zaktualizujZgloszenie(Zgloszenie zgloszenie);
    void oplacZamowienie(int idZamowienia, int idKlienta, String email);
    void anulujZamowienie(int idZamowienia, int idKlienta);
    void ustawDateOtrzymaniaZamowienia(int idZamowienia, java.time.LocalDate dataOtrzymania);
    int wezId();
    String wezStatus();
    double wezLacznaKwote();
}
