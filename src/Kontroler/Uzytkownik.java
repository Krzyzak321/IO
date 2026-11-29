package Kontroler;

import java.util.Vector;

public class Uzytkownik {
	private int _id;
	private String _login;
	private String _haslo;
	private String _rola;
	private Koszyk _koszyk;
	private Zamowienie[] _historiaZamowien;
	public Vector<Zamowienie> _unnamed_Zamowienie_ = new Vector<Zamowienie>();

	public Uzytkownik(int id, String login, String haslo) { throw new UnsupportedOperationException(); }
	public int getId() { throw new UnsupportedOperationException(); }
	public void setId(int id) { throw new UnsupportedOperationException(); }
	public String getLogin() { throw new UnsupportedOperationException(); }
	public void setLogin(String login) { throw new UnsupportedOperationException(); }
	public String getHaslo() { throw new UnsupportedOperationException(); }
	public void setHaslo(String haslo) { throw new UnsupportedOperationException(); }
	public String getRola() { throw new UnsupportedOperationException(); }
	public void setRola(String rola) { throw new UnsupportedOperationException(); }
	public Koszyk getKoszyk() { throw new UnsupportedOperationException(); }
	public void setKoszyk(Koszyk koszyk) { throw new UnsupportedOperationException(); }
	public Zamowienie[] getHistoriaZamowien() { throw new UnsupportedOperationException(); }
	public void setHistoriaZamowien(Zamowienie[] historia) { throw new UnsupportedOperationException(); }
}
