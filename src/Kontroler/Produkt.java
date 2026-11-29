package Kontroler;

import java.util.Vector;

public class Produkt {
	private int _idProduktu;
	private String _nazwa;
	private double _cena;
	private int _stanMagazynowy;
	public Vector<PozycjaZamowienia> _unnamed_PozycjaZamowienia_ = new Vector<PozycjaZamowienia>();

	public Produkt(int id, String nazwa, double cena, int ilosc) {
		throw new UnsupportedOperationException();
	}
	public int getIdProduktu() { throw new UnsupportedOperationException(); }
	public void setIdProduktu(int id) { throw new UnsupportedOperationException(); }
	public String getNazwa() { throw new UnsupportedOperationException(); }
	public void setNazwa(String nazwa) { throw new UnsupportedOperationException(); }
	public double getCena() { throw new UnsupportedOperationException(); }
	public void setCena(double cena) { throw new UnsupportedOperationException(); }
	public int getStanMagazynowy() { throw new UnsupportedOperationException(); }
	public void setStanMagazynowy(int stan) { throw new UnsupportedOperationException(); }
}
