package Kontroler;

public interface IKoszyk {
	void dodajProdukt(int idProduktu, int ilosc);
	Produkt[] pobierzZawartosc();
	void usunProdukt(int idProduktu);
	void wyczysc();
	double obliczLacznaCene();
}
