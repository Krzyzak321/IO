package Kontroler;

import Model.Zamowienie;

public interface IKontrolerKlienta extends IKontrolerGoscia {
	void pobierzOferte();
	void dodajDoKoszyka(int idProduktu, int ilosc);
	void dodajDoKoszyka(int idProduktu, int ilosc, boolean utworzZamowienieOdRazu);
	double pobierzPodsumowanieZamowienia();
	boolean czyMoznaUtworzycZamowienie();
	void utworzZamowienie();
	void wyloguj();
	void anulujZamowienie(int idZamowienia);
	boolean zaplac(String email);
	Zamowienie[] pobierzHistorieZamowien();
	void zglosZwrot(int idZamowienia, int idProduktu);
	void zglosReklamacje(int idZamowienia, int idProduktu, String powod);
	void pobierzPotwierdzenie(int numerZamowienia);
}
