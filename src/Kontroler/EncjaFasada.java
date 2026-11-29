package Kontroler;

public class EncjaFasada implements IProdukt, IZamowienie, IKoszyk {
	private IFabrykaEncji fabryka;
	private IDAO dao;

	public EncjaFasada(IDAO dao, IFabrykaEncji fabryka) { throw new UnsupportedOperationException(); }
	public int zapiszZamowienie(Zamowienie z) { throw new UnsupportedOperationException(); }
	public void zmienStatus(int id, String status) { throw new UnsupportedOperationException(); }
	public Zamowienie pobierzZamowienie(int id) { throw new UnsupportedOperationException(); }
	public Zamowienie[] pobierzZamowieniaKlienta(int id) { throw new UnsupportedOperationException(); }
	public int wezId() { throw new UnsupportedOperationException(); }
	public String wezStatus() { throw new UnsupportedOperationException(); }
	public double wezLacznaKwotee() { throw new UnsupportedOperationException(); }
	public void dodajProdukt(int id, int ilosc) { throw new UnsupportedOperationException(); }
	public Produkt[] pobierzZawartosc() { throw new UnsupportedOperationException(); }
	public void usunProdukt(int id) { throw new UnsupportedOperationException(); }
	public void wyczysc() { throw new UnsupportedOperationException(); }
	public double obliczLacznaCene() { throw new UnsupportedOperationException(); }
	public Produkt[] pobierzWszystkie() { throw new UnsupportedOperationException(); }
	public Produkt pobierzProdukt(int id) { throw new UnsupportedOperationException(); }
	public boolean czyDostepny(int id, int ilosc) { throw new UnsupportedOperationException(); }
	public void zmniejszStan(int id, int ilosc) { throw new UnsupportedOperationException(); }
	public void dodajProdukt(String nazwa, double cena) { throw new UnsupportedOperationException(); }
	public void zmienCene(int id, double cena) { throw new UnsupportedOperationException(); }
	public void dodajStan(int id, int ilosc) { throw new UnsupportedOperationException(); }
	public void usunStan(int id, int ilosc) { throw new UnsupportedOperationException(); }
	public Produkt pobierzProduktZRabatem(int id, double rabat) { throw new UnsupportedOperationException(); }
	public void usunProdukt() { throw new UnsupportedOperationException(); }
	public int wez() { throw new UnsupportedOperationException(); }
	public void operation() { throw new UnsupportedOperationException(); }
	public double wezLacznaKwote() { throw new UnsupportedOperationException(); }
}
