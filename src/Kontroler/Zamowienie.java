package Kontroler;

import java.util.ArrayList;
import java.util.List;

public class Zamowienie {
	private int _id;
	private String _status;
	private Uzytkownik _klient;
	private String _email;
	private List<PozycjaZamowienia> _pozycje = new ArrayList<PozycjaZamowienia>();

	public Zamowienie() { throw new UnsupportedOperationException(); }
	public int getId() { throw new UnsupportedOperationException(); }
	public void setId(int id) { throw new UnsupportedOperationException(); }
	public String getStatus() { throw new UnsupportedOperationException(); }
	public void setStatus(String status) { throw new UnsupportedOperationException(); }
	public Uzytkownik getKlient() { throw new UnsupportedOperationException(); }
	public void setKlient(Uzytkownik klient) { throw new UnsupportedOperationException(); }
	public String getEmail() { throw new UnsupportedOperationException(); }
	public void setEmail(String email) { throw new UnsupportedOperationException(); }
	public void dodajPozycje(Produkt produkt) { throw new UnsupportedOperationException(); }
	public void dodajPozycje(PozycjaZamowienia pozycja) { throw new UnsupportedOperationException(); }
	public List<PozycjaZamowienia> getPozycje() { throw new UnsupportedOperationException(); }
	public double obliczLacznaCene() { throw new UnsupportedOperationException(); }
}
