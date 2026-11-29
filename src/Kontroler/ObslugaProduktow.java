package Kontroler;

import java.util.List;

public class ObslugaProduktow {
	private IStrategiaFiltrowania strategia;
	public IProdukt produkt;
	public ObslugaProduktow(IProdukt produkt) { throw new UnsupportedOperationException(); }
	public void dodajProdukt() { throw new UnsupportedOperationException(); }
	public void usunProdukt(int id) { throw new UnsupportedOperationException(); }
	public void zmienCeneProduktu(int id, double cena) { throw new UnsupportedOperationException(); }
	public void pobierzOferte() { throw new UnsupportedOperationException(); }
	public void przegladajOferte() { throw new UnsupportedOperationException(); }
	public void ustawSposobFiltrowania(IStrategiaFiltrowania strategia) { throw new UnsupportedOperationException(); }
	public List<Produkt> pobierzProdukty(String kryterium) { throw new UnsupportedOperationException(); }
}
