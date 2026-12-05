package Model;

public interface IZamowienie {
    int zapiszZamowienie(Zamowienie zamowienie);
    void zmienStatus(int id, String nowyStatus);
    Zamowienie pobierzZamowienie(int id);
    Zamowienie[] pobierzZamowieniaKlienta(int idKlienta);
    int wezId();
    String wezStatus();
    double wezLacznaKwote();
}
