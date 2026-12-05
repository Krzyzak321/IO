package Kontroler;

import Model.*;

/** Koordynuje tworzenie zamówienia, płatność i potwierdzenie. */
public class ObslugaZamowien {
    private final IKoszyk koszyk;
    private final IZamowienie zamowienieFasada;
    private final IProdukt produkty;
    private final IFabrykaEncji fabryka;
    private final IPayu payU;
    private Uzytkownik klient;
    private int ostatnieIdZamowienia;

    public ObslugaZamowien(IZamowienie zamowienieFasada, IKoszyk koszyk,
                           IProdukt produkty, IFabrykaEncji fabryka, IPayu payU) {
        if (zamowienieFasada == null || koszyk == null || produkty == null || fabryka == null || payU == null) {
            throw new IllegalArgumentException("Wszystkie zależności obsługi zamówień są wymagane");
        }
        this.zamowienieFasada = zamowienieFasada;
        this.koszyk = koszyk;
        this.produkty = produkty;
        this.fabryka = fabryka;
        this.payU = payU;
    }

    public void ustawKlienta(Uzytkownik klient) { this.klient = klient; }

    public void dodajDoKoszyka(int idProduktu, int ilosc) {
        koszyk.dodajProdukt(idProduktu, ilosc);
    }

    public void utworzZamowienie() {
        Produkt[] zawartosc = koszyk.pobierzZawartosc();
        if (zawartosc.length == 0) throw new IllegalStateException("Koszyk jest pusty");

        // Koszyk zawiera jeden produkt na sztukę. Kontrola stanu przed zmianami.
        for (int i = 0; i < zawartosc.length; i++) {
            Produkt p = zawartosc[i];
            if (p == null) throw new IllegalStateException("Koszyk zawiera pustą pozycję");
            if (!wystapilWczesniej(zawartosc, i, p.getIdProduktu())
                    && !produkty.czyDostepny(p.getIdProduktu(), policzSztuki(zawartosc, p.getIdProduktu()))) {
                throw new IllegalStateException("Brak wymaganej ilości produktu o ID " + p.getIdProduktu());
            }
        }

        Zamowienie noweZamowienie = fabryka.utworzZamowienie();
        noweZamowienie.setKlient(klient);
        for (int i = 0; i < zawartosc.length; i++) {
            Produkt p = zawartosc[i];
            if (!wystapilWczesniej(zawartosc, i, p.getIdProduktu())) {
                noweZamowienie.dodajPozycje(
                        fabryka.utworzPozycjeZamowienia(p, policzSztuki(zawartosc, p.getIdProduktu())));
            }
        }

        int[] zmienioneId = new int[zawartosc.length];
        int[] zmienioneIlosci = new int[zawartosc.length];
        int liczbaZmian = 0;
        try {
            for (int i = 0; i < zawartosc.length; i++) {
                Produkt p = zawartosc[i];
                if (wystapilWczesniej(zawartosc, i, p.getIdProduktu())) continue;
                int ilosc = policzSztuki(zawartosc, p.getIdProduktu());
                produkty.zmniejszStan(p.getIdProduktu(), ilosc);
                zmienioneId[liczbaZmian] = p.getIdProduktu();
                zmienioneIlosci[liczbaZmian] = ilosc;
                liczbaZmian++;
            }
            ostatnieIdZamowienia = zapiszZamowienie(noweZamowienie);
        } catch (RuntimeException e) {
            for (int i = liczbaZmian - 1; i >= 0; i--) {
                produkty.dodajStan(zmienioneId[i], zmienioneIlosci[i]);
            }
            throw e;
        }
        koszyk.wyczysc();
    }

    public int zapiszZamowienie(Zamowienie zamowienie) {
        return zamowienieFasada.zapiszZamowienie(zamowienie);
    }

    private boolean wystapilWczesniej(Produkt[] produktyWKoszyku, int indeks, int idProduktu) {
        for (int i = 0; i < indeks; i++) {
            if (produktyWKoszyku[i].getIdProduktu() == idProduktu) return true;
        }
        return false;
    }

    private int policzSztuki(Produkt[] produktyWKoszyku, int idProduktu) {
        int liczba = 0;
        for (Produkt p : produktyWKoszyku) if (p.getIdProduktu() == idProduktu) liczba++;
        return liczba;
    }

    public void anulujZamowienie(int idZamowienia) {
        zamowienieFasada.zmienStatus(idZamowienia, "ANULOWANE");
    }

    public boolean zaplac(String email) {
        if (ostatnieIdZamowienia <= 0) return false;
        Zamowienie aktualne = zamowienieFasada.pobierzZamowienie(ostatnieIdZamowienia);
        if (aktualne == null || "OPŁACONE".equals(aktualne.getStatus())
                || "ANULOWANE".equals(aktualne.getStatus())) return false;
        if (!payU.dokonajPlatnosci(email)) return false;

        aktualne.setEmail(email);
        zamowienieFasada.zapiszZamowienie(aktualne);
        zamowienieFasada.zmienStatus(ostatnieIdZamowienia, "OPŁACONE");
        return true;
    }

    public void wyswietlPotwierdzenie(int numerZamowienia) {
        Zamowienie znalezione = zamowienieFasada.pobierzZamowienie(numerZamowienia);
        if (znalezione == null) {
            System.out.println("Nie znaleziono zamówienia nr " + numerZamowienia);
        } else {
            System.out.println("Potwierdzenie zamówienia nr " + znalezione.getId()
                    + ", status: " + znalezione.getStatus()
                    + ", kwota: " + znalezione.obliczLacznaCene() + " zł");
        }
    }
}
