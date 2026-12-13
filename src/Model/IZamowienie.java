package Model;

public interface IZamowienie {
    int zapiszZamowienie(Zamowienie zamowienie);
    void zmienStatus(int id, String nowyStatus);
    Zamowienie pobierzZamowienie(int id);
    Zamowienie[] pobierzZamowieniaKlienta(int idKlienta);
    void zapiszZgloszenie(Zgloszenie zgloszenie);
    Zgloszenie[] pobierzZgloszenia();
    void zaktualizujZgloszenie(Zgloszenie zgloszenie);
    int wezId();
    String wezStatus();
    double wezLacznaKwote();
}
