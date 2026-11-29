package Kontroler;

public class KontrolerKlienta implements IKontrolerKlienta {
	private IProdukt produkt;
	private Zamowienie zamowienie;
	private IKoszyk koszyk;
	private ObslugaZamowien obslugaZamowien;
	private ObslugaProduktow obslugaProduktow;

	public KontrolerKlienta(IProdukt produkt, IZamowienie zamowienie, IKoszyk koszyk) { throw new UnsupportedOperationException(); }
	public KontrolerKlienta(IProdukt produkt, Zamowienie zamowienie, IKoszyk koszyk) { throw new UnsupportedOperationException(); }
	public KontrolerKlienta(EncjaFasada fasada) { throw new UnsupportedOperationException(); }
	public KontrolerKlienta(ObslugaZamowien zamowienia, ObslugaProduktow produkty) { throw new UnsupportedOperationException(); }
	public void pobierzOferte() { throw new UnsupportedOperationException(); }
	public void dodajDoKoszyka(int id, int ilosc) { throw new UnsupportedOperationException(); }
	public void utworzZamowienie() { throw new UnsupportedOperationException(); }
	public void anulujZamowienie(int id) { throw new UnsupportedOperationException(); }
	public boolean zaplac(String email) { throw new UnsupportedOperationException(); }
	public void pobierzHistorieZamowien() { throw new UnsupportedOperationException(); }
	public void zglosZwrot(int id) { throw new UnsupportedOperationException(); }
	public void zglosReklamacje(int id) { throw new UnsupportedOperationException(); }
	public void pobierzPotwierdzenie(int id) { throw new UnsupportedOperationException(); }
	public void zaloguj(String login, String haslo) { throw new UnsupportedOperationException(); }
	public void zarejestruj() { throw new UnsupportedOperationException(); }
	public void przegladajOferte() { throw new UnsupportedOperationException(); }
	public void zlozZamowienie() { throw new UnsupportedOperationException(); }
	public void wyswietlHistorie() { throw new UnsupportedOperationException(); }
	public void wyswietlPotwierdzenie(int id) { throw new UnsupportedOperationException(); }
}
