package Kontroler;

public class ObslugaZamowien {
	private IKoszyk koszyk;
	private IZamowanie zamowienie;
	public ObslugaZamowien(IZamowanie zamowienie, IKoszyk koszyk) { throw new UnsupportedOperationException(); }
	public void utworzZamowienie() { throw new UnsupportedOperationException(); }
	public void zlozZamowienie() { throw new UnsupportedOperationException(); }
	public void anulujZamowienie(int id) { throw new UnsupportedOperationException(); }
	public void dodajDoKoszyka(int id, int ilosc) { throw new UnsupportedOperationException(); }
	public void pobierzPotwierdzenie(int id) { throw new UnsupportedOperationException(); }
	public void wyswietlPotwierdzenie(int id) { throw new UnsupportedOperationException(); }
	public boolean zaplac(String email) { throw new UnsupportedOperationException(); }
}
