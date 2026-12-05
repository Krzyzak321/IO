package Kontroler;

public class KontrolerAdministratora extends KontrolerKlienta implements IKontrolerAdministratora {
	public KontrolerAdministratora(IProdukt produkt, IZamowanie zamowienie, IKoszyk koszyk) { super(produkt, (IZamowienie) zamowienie, koszyk); }
	public KontrolerAdministratora(IProdukt produkt, Zamowienie zamowienie, IKoszyk koszyk) { super(produkt,zamowienie,koszyk); }
	public KontrolerAdministratora(ObslugaZamowien zamowienia, ObslugaProduktow produkty) { super(zamowienia,produkty); }
	public void zarzadzajUzytkownikami() { throw new UnsupportedOperationException(); }
	public void dodajProdukt() { throw new UnsupportedOperationException(); }
	public void usunProdukt(int id) { throw new UnsupportedOperationException(); }
	public void zmienCeneProduktu(int id, double cena) { throw new UnsupportedOperationException(); }
}
