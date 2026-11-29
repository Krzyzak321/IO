package Kontroler;

public class KontrolerMagazyniera implements IKontrolerMagazyniera {
	private IProdukt produkt;
	public KontrolerMagazyniera(IProdukt produkt) { throw new UnsupportedOperationException(); }
	public void sprawdzStanMagazynowy() { throw new UnsupportedOperationException(); }
	public void sprawdzDostepnosc(int id) { throw new UnsupportedOperationException(); }
	public void dodajStan(int id, int ilosc) { throw new UnsupportedOperationException(); }
	public void usunStan(int id, int ilosc) { throw new UnsupportedOperationException(); }
}
