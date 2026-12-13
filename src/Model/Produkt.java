package Model;

import java.util.Vector;

public class Produkt {
    private int _idProduktu;
    private String _nazwa;
    private String _opis = "";
    private String _kategoria = "";
    private String _marka = "";
    private double _cena;
    private int _stanMagazynowy;
    public Koszyk _unnamed_Koszyk_;
    public Vector<PozycjaZamowienia> _unnamed_PozycjaZamowienia_ = new Vector<PozycjaZamowienia>();

    public Produkt() {
    }

    public Produkt(int aId, String aNazwa, double aCena, int aIlosc) {
        if (aCena < 0 || Double.isNaN(aCena) || Double.isInfinite(aCena) || aIlosc < 0) {
            throw new IllegalArgumentException("Cena i stan muszą być poprawnymi wartościami nieujemnymi");
        }
        if (aNazwa == null || aNazwa.trim().isEmpty()) {
            throw new IllegalArgumentException("Nazwa produktu jest wymagana");
        }
        this._idProduktu = aId;
        this._nazwa = aNazwa.trim();
        this._cena = aCena;
        this._stanMagazynowy = aIlosc;
    }

    public int getIdProduktu() {
        return this._idProduktu;
    }

    public void setIdProduktu(int aIdProduktu) {
        this._idProduktu = aIdProduktu;
    }

    public String getNazwa() {
        return this._nazwa;
    }

    public void setNazwa(String aNazwa) {
        if (aNazwa == null || aNazwa.trim().isEmpty()) {
            throw new IllegalArgumentException("Nazwa produktu jest wymagana");
        }
        this._nazwa = aNazwa.trim();
    }

    public String getOpis() {
        return _opis;
    }

    public void setOpis(String opis) {
        if (opis == null) throw new IllegalArgumentException("Opis nie może być pusty");
        _opis = opis.trim();
    }

    public String getKategoria() {
        return _kategoria;
    }

    public void setKategoria(String kategoria) {
        if (kategoria == null) throw new IllegalArgumentException("Kategoria nie może być pusta");
        _kategoria = kategoria.trim();
    }

    public String getMarka() {
        return _marka;
    }

    public void setMarka(String marka) {
        if (marka == null) throw new IllegalArgumentException("Marka nie może być pusta");
        _marka = marka.trim();
    }

    public double getCena() {
        return this._cena;
    }

    public void setCena(double aCena) {
        if (aCena < 0 || Double.isNaN(aCena) || Double.isInfinite(aCena)) {
            throw new IllegalArgumentException("Cena musi być poprawną wartością nieujemną");
        }
        this._cena = aCena;
    }

    public int getStanMagazynowy() {
        return this._stanMagazynowy;
    }

    public void setStanMagazynowy(int aStanMagazynowy) {
        if (aStanMagazynowy < 0) throw new IllegalArgumentException("Stan nie może być ujemny");
        this._stanMagazynowy = aStanMagazynowy;
    }
}
