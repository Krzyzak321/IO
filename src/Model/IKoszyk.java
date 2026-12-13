package Model;

public interface IKoszyk {
    void dodajProdukt(int idProduktu, int ilosc);
    Produkt[] pobierzZawartosc();
    void usunProduktZKoszyka(int idProduktu);
    void wyczysc();
    double obliczLacznaCene();
    boolean czyPusty();
}
