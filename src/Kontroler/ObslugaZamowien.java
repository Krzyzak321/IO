package Kontroler;

import Model.*;

/** Koordynuje tworzenie zamówienia, płatność i pobranie potwierdzenia. */
public class ObslugaZamowien {
    private final IKoszyk koszyk;
    private final IZamowienie zamowienieFasada;
    private final IProdukt produkty;
    private final IFabrykaEncji fabryka;
    private Uzytkownik klient;
    private int ostatnieIdZamowienia;

    public ObslugaZamowien(IZamowienie zamowienieFasada, IKoszyk koszyk,
                           IProdukt produkty, IFabrykaEncji fabryka) {
        if (zamowienieFasada == null || koszyk == null || produkty == null || fabryka == null) {
            throw new IllegalArgumentException("Wszystkie zależności obsługi zamówień są wymagane");
        }
        this.zamowienieFasada = zamowienieFasada;
        this.koszyk = koszyk;
        this.produkty = produkty;
        this.fabryka = fabryka;
    }

    public void ustawKlienta(Uzytkownik klient) {
        this.klient = klient;
    }

    public void dodajDoKoszyka(int idProduktu, int ilosc) {
        koszyk.dodajProdukt(idProduktu, ilosc);
    }

    public void dodajDoKoszyka(int idProduktu, int ilosc, boolean utworzZamowienieOdRazu) {
        dodajDoKoszyka(idProduktu, ilosc);
        if (utworzZamowienieOdRazu) {
            utworzZamowienie();
        }
    }

    public double pobierzPodsumowanieZamowienia() {
        return koszyk.obliczLacznaCene();
    }

    public boolean czyMoznaUtworzycZamowienie() {
        if (koszyk.czyPusty()) return false;

        Produkt[] zawartosc = koszyk.pobierzZawartosc();
        for (int i = 0; i < zawartosc.length; i++) {
            Produkt produkt = zawartosc[i];
            if (produkt == null) return false;
            if (!wystapilWczesniej(zawartosc, i, produkt.getIdProduktu())
                    && !produkty.czyDostepny(produkt.getIdProduktu(),
                        policzSztuki(zawartosc, produkt.getIdProduktu()))) {
                return false;
            }
        }
        return true;
    }

    public void utworzZamowienie() {
        Produkt[] zawartosc = koszyk.pobierzZawartosc();
        if (zawartosc == null || zawartosc.length == 0 || koszyk.czyPusty()) {
            throw new IllegalStateException("Koszyk jest pusty");
        }

        for (int i = 0; i < zawartosc.length; i++) {
            Produkt produkt = zawartosc[i];
            if (produkt == null) throw new IllegalStateException("Koszyk zawiera pustą pozycję");
            if (!wystapilWczesniej(zawartosc, i, produkt.getIdProduktu())
                    && !produkty.czyDostepny(produkt.getIdProduktu(), policzSztuki(zawartosc, produkt.getIdProduktu()))) {
                throw new IllegalStateException("Brak wymaganej ilości produktu o ID " + produkt.getIdProduktu());
            }
        }

        Zamowienie noweZamowienie = fabryka.utworzZamowienie();
        noweZamowienie.setKlient(klient);
        for (int i = 0; i < zawartosc.length; i++) {
            Produkt produkt = zawartosc[i];
            if (!wystapilWczesniej(zawartosc, i, produkt.getIdProduktu())) {
                noweZamowienie.dodajPozycje(fabryka.utworzPozycjeZamowienia(
                        produkt, policzSztuki(zawartosc, produkt.getIdProduktu())));
            }
        }

        int[] zmienioneIdProduktow = new int[zawartosc.length];
        int[] zmienioneIlosci = new int[zawartosc.length];
        int liczbaZmian = 0;
        try {
            for (int i = 0; i < zawartosc.length; i++) {
                Produkt produkt = zawartosc[i];
                if (wystapilWczesniej(zawartosc, i, produkt.getIdProduktu())) continue;
                int ilosc = policzSztuki(zawartosc, produkt.getIdProduktu());
                produkty.zmniejszStan(produkt.getIdProduktu(), ilosc);
                zmienioneIdProduktow[liczbaZmian] = produkt.getIdProduktu();
                zmienioneIlosci[liczbaZmian] = ilosc;
                liczbaZmian++;
            }
            ostatnieIdZamowienia = zapiszZamowienie(noweZamowienie);
        } catch (RuntimeException e) {
            for (int i = liczbaZmian - 1; i >= 0; i--) {
                produkty.dodajStan(zmienioneIdProduktow[i], zmienioneIlosci[i]);
            }
            throw e;
        }
        koszyk.wyczysc();
    }

    public int zapiszZamowienie(Zamowienie zamowienie) {
        return zamowienieFasada.zapiszZamowienie(zamowienie);
    }

    private boolean wystapilWczesniej(Produkt[] zawartosc, int indeks, int idProduktu) {
        for (int i = 0; i < indeks; i++) {
            if (zawartosc[i] != null && zawartosc[i].getIdProduktu() == idProduktu) return true;
        }
        return false;
    }

    private int policzSztuki(Produkt[] zawartosc, int idProduktu) {
        int liczba = 0;
        for (Produkt produkt : zawartosc) {
            if (produkt != null && produkt.getIdProduktu() == idProduktu) liczba++;
        }
        return liczba;
    }

    public void anulujZamowienie(int idZamowienia) {
        Zamowienie zamowienie = zamowienieFasada.pobierzZamowienie(idZamowienia);
        if (zamowienie == null) {
            throw new IllegalArgumentException("Nie znaleziono zamówienia: " + idZamowienia);
        }
        if (!"NOWE".equals(zamowienie.getStatus())) {
            throw new IllegalStateException("Można anulować tylko nieopłacone, aktywne zamówienie");
        }

        for (PozycjaZamowienia pozycja : zamowienie.getPozycje()) {
            if (pozycja == null || pozycja.getProdukt() == null || pozycja.getIlosc() <= 0) {
                throw new IllegalStateException("Zamówienie zawiera nieprawidłową pozycję");
            }
        }
        for (PozycjaZamowienia pozycja : zamowienie.getPozycje()) {
            produkty.dodajStan(pozycja.getProdukt().getIdProduktu(), pozycja.getIlosc());
        }
        zamowienieFasada.zmienStatus(idZamowienia, "ANULOWANE");
    }


    public boolean zaplac(String email) {
        if (email == null || !email.matches("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")) return false;
        if (ostatnieIdZamowienia <= 0) return false;

        Zamowienie zamowienie = zamowienieFasada.pobierzZamowienie(ostatnieIdZamowienia);
        if (zamowienie == null || "OPŁACONE".equals(zamowienie.getStatus())
                || "ANULOWANE".equals(zamowienie.getStatus())) return false;

        zamowienie.setEmail(email);
        zamowienieFasada.zmienStatus(ostatnieIdZamowienia, "OPŁACONE");
        return true;
    }

    public void pobierzPotwierdzenie(int numerZamowienia) {
        Zamowienie zamowienie = zamowienieFasada.pobierzZamowienie(numerZamowienia);
        if (zamowienie == null) {
            System.out.println("Nie znaleziono zamówienia nr " + numerZamowienia);
        } else if (!"OPŁACONE".equals(zamowienie.getStatus())) {
            System.out.println("Potwierdzenie jest dostępne tylko dla opłaconego zamówienia nr "
                    + numerZamowienia);
        } else {
            System.out.println("Potwierdzenie zamówienia nr " + zamowienie.getId()
                    + ", status: " + zamowienie.getStatus()
                    + ", kwota: " + zamowienie.obliczLacznaCene() + " zł");
        }
    }
}
