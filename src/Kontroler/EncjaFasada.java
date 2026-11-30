package Kontroler;

import java.util.ArrayList;
import java.util.List;

public class EncjaFasada implements IProdukt, IZamowienie, IKoszyk {
    private final IFabrykaEncji fabryka;
    private final IDAO dao;
    private final Koszyk koszyk;
    private Zamowienie aktywneZamowienie;
    private int ostatnieIdZamowienia;

    public EncjaFasada(IDAO dao, IFabrykaEncji fabryka) {
        if (dao == null || fabryka == null) throw new IllegalArgumentException("DAO i fabryka są wymagane");
        this.dao = dao;
        this.fabryka = fabryka;
        this.koszyk = fabryka.utworzKoszyk();
        this.koszyk.setKatalog(this);
    }

    public int zapiszZamowienie(Zamowienie z) {
        if (z == null) throw new IllegalArgumentException("Zamówienie nie może być puste");
        if (z.getId() == 0) z.setId(++ostatnieIdZamowienia);
        dao.zapiszZamowienie(z);
        aktywneZamowienie = z;
        return z.getId();
    }

    public void zmienStatus(int id, String status) {
        Zamowienie z = dao.pobierzZamowienie(id);
        if (z != null) {
            z.setStatus(status);
            dao.zaktualizujZamowienie(z);
        }
    }

    public Zamowienie pobierzZamowienie(int id) {
        return dao.pobierzZamowienie(id);
    }

    public Zamowienie[] pobierzZamowieniaKlienta(int id) {
        return dao.pobierzZamowieniaKlienta(id);
    }

    public void dodajProdukt(int id, int ilosc) {
        koszyk.dodajProdukt(id, ilosc);
    }

    public Produkt[] pobierzZawartosc() {
        return koszyk.pobierzZawartosc();
    }

    public void usunProdukt(int id) {
        koszyk.usunProdukt(id);
        dao.usunProdukt(id);
    }

    public void wyczysc() {
        koszyk.wyczysc();
    }

    public double obliczLacznaCene() {
        return koszyk.obliczLacznaCene();
    }

    public Produkt[] pobierzWszystkie() {
        Produkt[] ps = dao.pobierzWszystkieProdukty();
        return ps == null ? new Produkt[0] : ps;
    }

    public Produkt pobierzProdukt(int id) {
        return dao.pobierzProdukt(id);
    }

    public boolean czyDostepny(int id, int ilosc) {
        Produkt p = pobierzProdukt(id);
        return p != null && ilosc >= 0 && p.getStanMagazynowy() >= ilosc;
    }

    public void zmniejszStan(int id, int ilosc) {
        Produkt p = pobierzProdukt(id);
//        if (p == null || ilosc < 0 || p.getStanMagazynowy() < ilosc)
//            throw new IllegalArgumentException("Nieprawidłowa ilość produktu");
//        p.setStanMagazynowy(p.getStanMagazynowy() - ilosc);
        dao.zaktualizujProdukt(p);
    }

    public void dodajProdukt(String nazwa, double cena) {
        dao.zapiszProdukt(fabryka.utworzProdukt(nazwa, cena));
    }

    public void zmienCene(int id, double cena) {
        Produkt p = pobierzProdukt(id);
        if (p == null) throw new IllegalArgumentException("Nie znaleziono produktu: " + id);
        p.setCena(cena);
        dao.zaktualizujProdukt(p);
    }

    public void dodajStan(int id, int ilosc) {
        Produkt p = pobierzProdukt(id);
        if (p == null || ilosc < 0) throw new IllegalArgumentException("Nieprawidłowy produkt lub ilość");
        p.setStanMagazynowy(p.getStanMagazynowy() + ilosc);
        dao.zaktualizujProdukt(p);
    }

    public void usunStan(int id, int ilosc) {
        zmniejszStan(id, ilosc);
    }

    public Produkt pobierzProduktZRabatem(int id, double rabat) {
        Produkt p = pobierzProdukt(id);
        if (p == null) return null;
        if (rabat < 0 || rabat > 1) throw new IllegalArgumentException("Rabat musi należeć do zakresu 0..1");
        return new Produkt(p.getIdProduktu(), p.getNazwa(), p.getCena() * (1 - rabat), p.getStanMagazynowy());
    }

    public int wezId() {
        return aktywneZamowienie == null ? 0 : aktywneZamowienie.getId();
    }

    public String wezStatus() {
        return aktywneZamowienie == null ? "BRAK" : aktywneZamowienie.getStatus();
    }

    public double wezLacznaKwotee() {
        return aktywneZamowienie == null ? obliczLacznaCene() : aktywneZamowienie.obliczLacznaCene();
    }

    public int wez() {
        return wezId();
    }

    public void operation() {
    }

    public double wezLacznaKwote() {
        return wezLacznaKwotee();
    }

    public void usunProdukt() {
        if (aktywneZamowienie != null) dao.usunZamowienie(aktywneZamowienie.getId());
    }

    public Koszyk getKoszyk() {
        return koszyk;
    }

    public int utworzZamowienie(Uzytkownik klient) {
        if (koszyk.czyPusty()) throw new IllegalStateException("Koszyk jest pusty");
        Zamowienie z = fabryka.utworzZamowienie();
        z.setKlient(klient);
        List<Produkt> lista = new ArrayList<Produkt>();
        for (Produkt p : koszyk.pobierzZawartosc()) lista.add(p);
        for (Produkt p : lista) {
            z.dodajPozycje(new PozycjaZamowienia(p, 1));
            zmniejszStan(p.getIdProduktu(), 1);
        }
        int id = zapiszZamowienie(z);
        koszyk.wyczysc();
        return id;
    }
}
