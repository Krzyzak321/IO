package Kontroler;

public interface IKontrolerKlienta extends IKontrolerGoscia {
	void pobierzOferte();
	void dodajDoKoszyka(int idProduktu, int ilosc);
	void utworzZamowienie();
	void anulujZamowienie(int idZamowienia);
	boolean zaplac(String email);
	void pobierzHistorieZamowien();
	void zglosZwrot(int idZamowienia);
	void zglosReklamacje(int idZamowienia);
	void pobierzPotwierdzenie(int numerZamowienia);
}
