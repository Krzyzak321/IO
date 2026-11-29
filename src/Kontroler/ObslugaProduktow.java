package Kontroler;

import java.util.ArrayList;
import java.util.List;

public class ObslugaProduktow {
	private IStrategiaFiltrowania strategiaFiltrowania;
	public IProdukt produkt;

	public ObslugaProduktow(IProdukt produkt) { this.produkt = produkt; }
	public void dodajProdukt() { if (produkt != null) produkt.dodajProdukt("Nowy produkt", 0.0); }
	public void usunProdukt(int id) { if (produkt != null) produkt.usunProdukt(id); }
	public void zmienCeneProduktu(int id, double cena) { if (produkt != null) produkt.zmienCene(id, cena); }
	public void pobierzOferte() {
		if (produkt == null) return;
		for (Produkt p : produkt.pobierzWszystkie()) System.out.println(p.getIdProduktu() + " - " + p.getNazwa() + " - " + p.getCena() + " zł");
	}
	public void ustawSposobFiltrowania(IStrategiaFiltrowania strategia) { strategiaFiltrowania = strategia; }
	public List<Produkt> pobierzProdukty(String kryterium) {
		if (produkt == null) return new ArrayList<Produkt>();
		List<Produkt> wynik = new ArrayList<Produkt>();
		for (Produkt p : produkt.pobierzWszystkie()) wynik.add(p);
		return strategiaFiltrowania == null ? wynik : strategiaFiltrowania.filtruj(wynik, kryterium);
	}

	public void przegladajOferte() { pobierzOferte(); }
}
