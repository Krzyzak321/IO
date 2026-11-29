package Kontroler;

public class ObslugaZamowien {
	private IKoszyk koszyk;
	private IZamowienie zamowienie;

	public ObslugaZamowien(IZamowienie zamowienie, IKoszyk koszyk) {
		this.zamowienie = zamowienie;
		this.koszyk = koszyk;
	}
	public void utworzZamowienie() {
		if (zamowienie == null) throw new IllegalStateException("Brak obsługi zamówień");
		zamowienie.zapiszZamowienie(new Zamowienie());
		if (koszyk != null) koszyk.wyczysc();
	}
	public void anulujZamowienie(int idZamowienia) {
		if (zamowienie != null) zamowienie.zmienStatus(idZamowienia, "ANULOWANE");
	}
	public void dodajDoKoszyka(int idProduktu, int ilosc) {
		if (koszyk == null) throw new IllegalStateException("Brak koszyka");
		koszyk.dodajProdukt(idProduktu, ilosc);
	}
	public void pobierzPotwierdzenie(int numerZamowienia) {
		System.out.println("Potwierdzenie zamówienia nr " + numerZamowienia);
	}
	public boolean zaplac(String email) {
		return email != null && email.matches("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$");
	}
}
