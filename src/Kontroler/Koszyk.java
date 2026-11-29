package Kontroler;

public class Koszyk implements IKoszyk {
	private Produkt[] produkty;
	private double wartosc;

	public Koszyk() { throw new UnsupportedOperationException(); }
	public Produkt[] getProdukty() { throw new UnsupportedOperationException(); }
	public void setProdukty(Produkt[] produkty) { throw new UnsupportedOperationException(); }
	public double getWartosc() { throw new UnsupportedOperationException(); }
	public void setWartosc(double wartosc) { throw new UnsupportedOperationException(); }
	public boolean czyPusty() { throw new UnsupportedOperationException(); }
	public void dodajProdukt(int idProduktu, int ilosc) { throw new UnsupportedOperationException(); }
	public void dodajProdukt(Produkt produkt, int ilosc) { throw new UnsupportedOperationException(); }
	public Produkt[] pobierzZawartosc() { throw new UnsupportedOperationException(); }
	public void usunProdukt(int idProduktu) { throw new UnsupportedOperationException(); }
	public void wyczysc() { throw new UnsupportedOperationException(); }
	public double obliczLacznaCene() { throw new UnsupportedOperationException(); }
}
