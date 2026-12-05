package Model;

public class EncjaFasada implements IProdukt, IZamowienie {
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

    public int zapiszZamowienie(Zamowienie zamowienie) {
        if (zamowienie == null) throw new IllegalArgumentException("Zamówienie nie może być puste");
        if (zamowienie.getId() <= 0) throw new IllegalArgumentException("Zamówienie musi mieć poprawny identyfikator");
        dao.zapiszZamowienie(zamowienie);
        aktywneZamowienie = zamowienie;
        ostatnieIdZamowienia = zamowienie.getId();
        return ostatnieIdZamowienia;
    }

    public void zmienStatus(int id, String status) {
        Zamowienie znalezione = dao.pobierzZamowienie(id);
        if (znalezione == null) throw new IllegalArgumentException("Nie znaleziono zamówienia: " + id);
        znalezione.setStatus(status);
        dao.zaktualizujZamowienie(znalezione);
        aktywneZamowienie = znalezione;
    }

    public Zamowienie pobierzZamowienie(int id) { return dao.pobierzZamowienie(id); }
    public Zamowienie[] pobierzZamowieniaKlienta(int idKlienta) { return dao.pobierzZamowieniaKlienta(idKlienta); }

    public Produkt[] pobierzWszystkie() {
        Produkt[] wszystkie = dao.pobierzWszystkieProdukty();
        return wszystkie == null ? new Produkt[0] : wszystkie;
    }

    public Produkt pobierzProdukt(int id) { return dao.pobierzProdukt(id); }

    public boolean czyDostepny(int id, int ilosc) {
        Produkt p = pobierzProdukt(id);
        return p != null && ilosc > 0 && p.getStanMagazynowy() >= ilosc;
    }

    public void zmniejszStan(int id, int ilosc) {
        Produkt p = pobierzProdukt(id);
        if (p == null || ilosc <= 0 || p.getStanMagazynowy() < ilosc) {
            throw new IllegalArgumentException("Nieprawidłowa ilość lub brak produktu w magazynie: " + id);
        }
        p.setStanMagazynowy(p.getStanMagazynowy() - ilosc);
        dao.zaktualizujProdukt(p);
    }

    public void dodajProdukt(String nazwa, double cena) {
        dao.zapiszProdukt(fabryka.utworzProdukt(nazwa, cena));
    }

    public void usunProdukt(int id) { dao.usunProdukt(id); }

    public void zmienCene(int id, double nowaCena) {
        Produkt p = pobierzProdukt(id);
        if (p == null) throw new IllegalArgumentException("Nie znaleziono produktu: " + id);
        p.setCena(nowaCena);
        dao.zaktualizujProdukt(p);
    }

    public void dodajStan(int id, int ilosc) {
        Produkt p = pobierzProdukt(id);
        if (p == null || ilosc < 0) throw new IllegalArgumentException("Nieprawidłowy produkt lub ilość");
        p.setStanMagazynowy(p.getStanMagazynowy() + ilosc);
        dao.zaktualizujProdukt(p);
    }

    public void usunStan(int id, int ilosc) { zmniejszStan(id, ilosc); }

    public Produkt pobierzProduktZRabatem(int id, double rabat) {
        Produkt p = pobierzProdukt(id);
        if (p == null) return null;
        if (rabat < 0 || rabat > 1) throw new IllegalArgumentException("Rabat musi należeć do zakresu 0..1");
        return new Produkt(p.getIdProduktu(), p.getNazwa(), p.getCena() * (1 - rabat), p.getStanMagazynowy());
    }

    public int wezId() { return ostatnieIdZamowienia; }
    public String wezStatus() { return aktywneZamowienie == null ? "BRAK" : aktywneZamowienie.getStatus(); }
    public double wezLacznaKwote() { return aktywneZamowienie == null ? 0.0 : aktywneZamowienie.obliczLacznaCene(); }

    /** Używane przez kontroler do współdzielenia koszyka z modelem. */
    public Koszyk getKoszyk() { return koszyk; }
}
