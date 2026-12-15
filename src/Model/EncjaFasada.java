package Model;

/** Fasada modelu: katalog produktów, zamówienia i koszyk. */
public class EncjaFasada implements IProdukt, IZamowienie, IKoszyk {
    private final IFabrykaEncji fabryka;
    private final IDAO dao;
    private final Koszyk koszyk;
    private Zamowienie ostatnieZamowienie;

    public EncjaFasada(IDAO dao, IFabrykaEncji fabryka) {
        if (dao == null || fabryka == null) throw new IllegalArgumentException("DAO i fabryka są wymagane");
        this.dao = dao;
        this.fabryka = fabryka;
        this.koszyk = fabryka.utworzKoszyk();
        this.koszyk.setKatalog(this);
    }

    @Override
    public int zapiszZamowienie(Zamowienie zamowienie) {
        if (zamowienie == null) throw new IllegalArgumentException("Zamówienie nie może być puste");
        if (zamowienie.getId() <= 0) throw new IllegalArgumentException("Zamówienie musi mieć poprawny identyfikator");
        dao.zapiszZamowienie(zamowienie);
        ostatnieZamowienie = zamowienie;
        return zamowienie.getId();
    }


    @Override
    public void zmienStatus(int id, String nowyStatus) {
        Zamowienie znalezione = pobierzZamowienie(id);
        if (znalezione == null) throw new IllegalArgumentException("Nie znaleziono zamówienia: " + id);
        znalezione.setStatus(nowyStatus);
        dao.zaktualizujZamowienie(znalezione);
        ostatnieZamowienie = znalezione;
    }

    @Override
    public Zamowienie pobierzZamowienie(int id) { return dao.pobierzZamowienie(id); }

    @Override
    public Zamowienie[] pobierzZamowieniaKlienta(int idKlienta) {
        return dao.pobierzZamowieniaKlienta(idKlienta);
    }

    @Override
    public void zapiszZgloszenie(Zgloszenie zgloszenie) {
        dao.zapiszZgloszenie(zgloszenie);
    }

    @Override
    public Zgloszenie[] pobierzZgloszenia() {
        return dao.pobierzZgloszenia();
    }

    @Override
    public void zaktualizujZgloszenie(Zgloszenie zgloszenie) {
        dao.zaktualizujZgloszenie(zgloszenie);
    }

    @Override
    public int wezId() { return ostatnieZamowienie == null ? 0 : ostatnieZamowienie.getId(); }

    @Override
    public String wezStatus() { return ostatnieZamowienie == null ? "BRAK" : ostatnieZamowienie.getStatus(); }

    @Override
    public double wezLacznaKwote() {
        return ostatnieZamowienie == null ? koszyk.obliczLacznaCene() : ostatnieZamowienie.obliczLacznaCene();
    }

    @Override
    public void dodajProdukt(int idProduktu, int ilosc) { koszyk.dodajProdukt(idProduktu, ilosc); }

    @Override
    public Produkt[] pobierzZawartosc() { return koszyk.pobierzZawartosc(); }

    @Override
    public void usunProduktZKoszyka(int idProduktu) { koszyk.usunProduktZKoszyka(idProduktu); }

    @Override
    public void wyczysc() { koszyk.wyczysc(); }

    @Override
    public double obliczLacznaCene() { return koszyk.obliczLacznaCene(); }

    @Override
    public boolean czyPusty() { return koszyk.czyPusty(); }

    @Override
    public Produkt[] pobierzWszystkie() {
        Produkt[] wszystkie = dao.pobierzWszystkieProdukty();
        return wszystkie == null ? new Produkt[0] : wszystkie;
    }

    @Override
    public Produkt pobierzProdukt(int id) { return dao.pobierzProdukt(id); }

    @Override
    public boolean czyDostepny(int id, int ilosc) {
        Produkt p = pobierzProdukt(id);
        return p != null && ilosc > 0 && p.getStanMagazynowy() >= ilosc;
    }

    @Override
    public void zmniejszStan(int id, int ilosc) {
        Produkt p = pobierzProdukt(id);
        if (p == null || ilosc <= 0 || p.getStanMagazynowy() < ilosc) {
            throw new IllegalArgumentException("Nieprawidłowa ilość lub brak produktu w magazynie: " + id);
        }
        p.setStanMagazynowy(p.getStanMagazynowy() - ilosc);
        dao.zaktualizujProdukt(p);
    }

    @Override
    public void dodajProdukt(String nazwa, double cena) {
        dodajProdukt(nazwa, cena, "", "", "");
    }

    @Override
    public void dodajProdukt(String nazwa, double cena, String opis, String kategoria, String marka) {
        Produkt produkt = fabryka.utworzProdukt(nazwa, cena);
        produkt.setOpis(opis);
        produkt.setKategoria(kategoria);
        produkt.setMarka(marka);
        dao.zapiszProdukt(produkt);
    }

    /** Usuwa produkt z katalogu, nie z koszyka. */
    @Override
    public void usunProdukt(int id) { dao.usunProdukt(id); }

    @Override
    public void zmienCene(int id, double nowaCena) {
        Produkt p = pobierzProdukt(id);
        if (p == null) throw new IllegalArgumentException("Nie znaleziono produktu: " + id);
        p.setCena(nowaCena);
        dao.zaktualizujProdukt(p);
    }

    @Override
    public void zmienNazwe(int id, String nowaNazwa) {
        Produkt p = pobierzProdukt(id);
        if (p == null) throw new IllegalArgumentException("Nie znaleziono produktu: " + id);
        p.setNazwa(nowaNazwa);
        dao.zaktualizujProdukt(p);
    }

    @Override
    public void zmienOpis(int id, String nowyOpis) {
        Produkt p = pobierzProdukt(id);
        if (p == null) throw new IllegalArgumentException("Nie znaleziono produktu: " + id);
        p.setOpis(nowyOpis);
        dao.zaktualizujProdukt(p);
    }

    @Override
    public void zmienKategorie(int id, String nowaKategoria) {
        Produkt p = pobierzProdukt(id);
        if (p == null) throw new IllegalArgumentException("Nie znaleziono produktu: " + id);
        p.setKategoria(nowaKategoria);
        dao.zaktualizujProdukt(p);
    }
    public void ustawKoszykUzytkownika(int idUzytkownika) {
        if (idUzytkownika <= 0) throw new IllegalArgumentException("Nieprawidłowe ID użytkownika");
        koszyk.setIdUzytkownika(idUzytkownika);
    }
    @Override
    public void zmienMarke(int id, String nowaMarka) {
        Produkt p = pobierzProdukt(id);
        if (p == null) throw new IllegalArgumentException("Nie znaleziono produktu: " + id);
        p.setMarka(nowaMarka);
        dao.zaktualizujProdukt(p);
    }

    @Override
    public void dodajStan(int id, int ilosc) {
        Produkt p = pobierzProdukt(id);
        if (p == null || ilosc < 0) throw new IllegalArgumentException("Nieprawidłowy produkt lub ilość");
        p.setStanMagazynowy(p.getStanMagazynowy() + ilosc);
        dao.zaktualizujProdukt(p);
    }

    @Override
    public void usunStan(int id, int ilosc) {
        Produkt p = pobierzProdukt(id);
        if (p == null || ilosc < 0 || p.getStanMagazynowy() < ilosc) {
            throw new IllegalArgumentException("Nieprawidłowy produkt lub ilość do usunięcia");
        }
        if (ilosc == 0) return;
        p.setStanMagazynowy(p.getStanMagazynowy() - ilosc);
        dao.zaktualizujProdukt(p);
    }

    public Produkt pobierzProduktZRabatem(int id, double rabat) {
        Produkt p = pobierzProdukt(id);
        if (p == null) return null;
        if (rabat < 0 || rabat > 1) throw new IllegalArgumentException("Rabat musi należeć do zakresu 0..1");
        return new Produkt(p.getIdProduktu(), p.getNazwa(), p.getCena() * (1 - rabat), p.getStanMagazynowy());
    }
}
