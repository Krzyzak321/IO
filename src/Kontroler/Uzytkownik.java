package Kontroler;

public class Uzytkownik {
    private int _id;
    private String _login;
    private String _haslo;
    private String _rola;
    private Koszyk _koszyk;
    private Zamowienie[] _historiaZamowien;

    public Uzytkownik() {
        this._koszyk = new Koszyk();
        this._historiaZamowien = new Zamowienie[0];
    }

    public Uzytkownik(int id, String login, String haslo) {
        this();
        this._id = id;
        this._login = login;
        this._haslo = haslo;
        this._rola = "KLIENT";
    }

    public int getId() {
        return _id;
    }

    public void setId(int id) {
        _id = id;
    }

    public String getLogin() {
        return _login;
    }

    public void setLogin(String login) {
        _login = login;
    }

    public String getHaslo() {
        return _haslo;
    }

    public void setHaslo(String haslo) {
        _haslo = haslo;
    }

    public String getRola() {
        return _rola;
    }

    public void setRola(String rola) {
        _rola = rola;
    }

    public Koszyk getKoszyk() {
        return _koszyk;
    }

    public void setKoszyk(Koszyk koszyk) {
        _koszyk = koszyk;
    }

    public Zamowienie[] getHistoriaZamowien() {
        return _historiaZamowien;
    }

    public void setHistoriaZamowien(Zamowienie[] historia) {
        _historiaZamowien = historia == null ? new Zamowienie[0] : historia;
    }
}
