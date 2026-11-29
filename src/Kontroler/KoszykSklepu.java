package Kontroler;

import java.util.ArrayList;

public class KoszykSklepu implements Koszyk {
	private Produkt[] produkty = new Produkt[0];
	private double wartosc;

	public KoszykSklepu() { }

	public void dodajProdukt(int id, int ilosc) {
		throw new UnsupportedOperationException("Dodawanie wymaga połączenia z IProdukt");
	}

	public void dodajProdukt(Produkt produkt, int ilosc) {
		if (produkt == null || ilosc <= 0) throw new IllegalArgumentException("Nieprawidłowy produkt lub ilość");
		ArrayList<Produkt> wynik = new ArrayList<Produkt>();
		for (Produkt p : produkty) wynik.add(p);
		for (int i = 0; i < ilosc; i++) wynik.add(produkt);
		produkty = wynik.toArray(new Produkt[wynik.size()]);
		obliczLacznaCene();
	}

	public Produkt[] pobierzZawartosc() { return produkty.clone(); }
	public Produkt[] getProdukty() { return produkty.clone(); }
	public void setProdukty(Produkt[] noweProdukty) {
		this.produkty = noweProdukty == null ? new Produkt[0] : noweProdukty.clone();
		obliczLacznaCene();
	}
	public void usunProdukt(int id) {
		ArrayList<Produkt> wynik = new ArrayList<Produkt>();
		boolean usunieto = false;
		for (Produkt p : produkty) {
			if (!usunieto && p != null && p.getIdProduktu() == id) usunieto = true;
			else wynik.add(p);
		}
		produkty = wynik.toArray(new Produkt[wynik.size()]);
		obliczLacznaCene();
	}
	public void wyczysc() { produkty = new Produkt[0]; wartosc = 0; }
	public double getWartosc() { return wartosc; }
	public void setWartosc(double wartosc) { this.wartosc = wartosc; }
	public boolean czyPusty() { return produkty.length == 0; }
	public double obliczLacznaCene() {
		wartosc = 0;
		for (Produkt p : produkty) if (p != null) wartosc += p.getCena();
		return wartosc;
	}
}
