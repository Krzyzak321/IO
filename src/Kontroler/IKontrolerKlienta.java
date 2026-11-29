package Kontroler;

public interface IKontrolerKlienta extends IKontrolerGoscia {
	public void pobierzOferte();
	public void dodajDoKoszyka(int idProduktu, int ilosc);
	public void utworzZamowienie();
	public void anulujZamowienie(int idZamowienia);
	public boolean zaplac(String email);
	public void pobierzHistorieZamowien();
	public void zglosZwrot(int idZamowienia);
	public void zglosReklamacje(int idZamowienia);
	public void pobierzPotwierdzenie(int numerZamowienia);
}
