package Model;

import java.util.ArrayList;
import java.util.List;
import java.time.LocalDate;

public class Zamowienie {
    private int _id;
    private String _status;
    private Uzytkownik _klient;
    private String _email;
    private String _adres;
    private List<PozycjaZamowienia> _pozycje;
    private LocalDate _dataOtrzymania;

    public Zamowienie() {
        _status = "NOWE";
        _pozycje = new ArrayList<PozycjaZamowienia>();
    }

    public int getId() {
        return _id;
    }

    public void setId(int id) {
        _id = id;
    }

    public String getStatus() {
        return _status;
    }

    public void setStatus(String status) {
        _status = status;
    }

    public Uzytkownik getKlient() {
        return _klient;
    }

    public void setKlient(Uzytkownik klient) {
        _klient = klient;
    }

    public String getEmail() {
        return _email;
    }

    public void setEmail(String email) {
        _email = email;
    }

    public String getAdres() {
        return _adres;
    }

    public void setAdres(String adres) {
        _adres = adres;
    }

    public LocalDate getDataOtrzymania() {
        return _dataOtrzymania;
    }

    public void setDataOtrzymania(LocalDate dataOtrzymania) {
        if (dataOtrzymania == null) throw new IllegalArgumentException("Data otrzymania jest wymagana");
        if (dataOtrzymania.isAfter(LocalDate.now())) {
            throw new IllegalArgumentException("Data otrzymania nie może być z przyszłości");
        }
        _dataOtrzymania = dataOtrzymania;
    }

    public void dodajPozycje(Produkt produkt) {
        if (produkt == null) throw new IllegalArgumentException("Produkt nie może być pusty");
        _pozycje.add(new PozycjaZamowienia(produkt, 1));
    }

    public void dodajPozycje(PozycjaZamowienia pozycja) {
        if (pozycja == null) throw new IllegalArgumentException("Pozycja nie może być pusta");
        _pozycje.add(pozycja);
    }

    public List<PozycjaZamowienia> getPozycje() {
        return _pozycje;
    }

    public double obliczLacznaCene() {
        double suma = 0;
        for (PozycjaZamowienia p : _pozycje) suma += p.getCenaZakupu() * p.getIlosc();
        return suma;
    }
}
