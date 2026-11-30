package Kontroler;

public interface IDAO {
    void zapiszProdukt(Produkt produkt);

    Produkt pobierzProdukt(int id);

    Produkt[] pobierzWszystkieProdukty();

    void zaktualizujProdukt(Produkt produkt);

    void usunProdukt(int id);

    void zapiszZamowienie(Zamowienie zamowienie);

    Zamowienie pobierzZamowienie(int id);

    Zamowienie[] pobierzZamowieniaKlienta(int idKlienta);

    void zaktualizujZamowienie(Zamowienie zamowienie);

    void usunZamowienie(int idZamowienia);

    void zapiszKoszyk(Koszyk koszyk);

    Koszyk pobierzKoszyk(int id);

    void zaktualizujKoszyk(Koszyk koszyk);

    void usunKoszyk(int id);

    void zapiszUzytkownika(Uzytkownik uzytkownik);

    Uzytkownik pobierzUzytkownika(String login);

    void zaktualizujUzytkownika(Uzytkownik uzytkownik);
}
