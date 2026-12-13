package Kontroler;

import Model.*;
import java.time.LocalDate;

/** Koordynuje tworzenie zamówienia, płatność i pobranie potwierdzenia. */
public class ObslugaZamowien {
    private final IKoszyk koszyk;
    private final IZamowienie zamowienieFasada;
    private final IProdukt produkty;
    private final IFabrykaEncji fabryka;
    private Uzytkownik klient;
    private int ostatnieIdZamowienia;
    private int liczbaProbPlatnosci;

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
        wymaganyKlient();
        koszyk.dodajProdukt(idProduktu, ilosc);
    }

    public void dodajDoKoszyka(int idProduktu, int ilosc, boolean utworzZamowienieOdRazu) {
        dodajDoKoszyka(idProduktu, ilosc);
        if (utworzZamowienieOdRazu) {
            utworzZamowienie();
        }
    }

    public double pobierzPodsumowanieZamowienia() {
        wymaganyKlient();
        return koszyk.obliczLacznaCene();
    }

    public boolean czyMoznaUtworzycZamowienie() {
        wymaganyKlient();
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
        if (klient == null) throw new IllegalStateException("Złożenie zamówienia wymaga zalogowanego klienta");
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
        liczbaProbPlatnosci = 0;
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

    private void wymaganyKlient() {
        if (klient == null) throw new IllegalStateException("Operacja wymaga zalogowanego klienta");
    }

    public void anulujZamowienie(int idZamowienia) {
        Zamowienie zamowienie = zamowienieFasada.pobierzZamowienie(idZamowienia);
        if (zamowienie == null) {
            throw new IllegalArgumentException("Nie znaleziono zamówienia: " + idZamowienia);
        }
        if (klient == null || zamowienie.getKlient() == null
                || zamowienie.getKlient().getId() != klient.getId()) {
            throw new IllegalStateException("Zamówienie może anulować tylko jego właściciel");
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

    public Zgloszenie[] pobierzZgloszeniaReklamacyjne() {
        java.util.List<Zgloszenie> reklamacje = new java.util.ArrayList<Zgloszenie>();
        for (Zgloszenie zgloszenie : zamowienieFasada.pobierzZgloszenia()) {
            if (zgloszenie.getTyp() == Zgloszenie.Typ.REKLAMACJA) reklamacje.add(zgloszenie);
        }
        return reklamacje.toArray(new Zgloszenie[reklamacje.size()]);
    }


    public boolean zaplac(String email) {
        if (ostatnieIdZamowienia <= 0) return false;

        Zamowienie zamowienie = zamowienieFasada.pobierzZamowienie(ostatnieIdZamowienia);
        if (zamowienie == null || !"NOWE".equals(zamowienie.getStatus())
                || klient == null || zamowienie.getKlient() == null
                || zamowienie.getKlient().getId() != klient.getId()
                || liczbaProbPlatnosci >= 3) return false;

        liczbaProbPlatnosci++;
        if (email == null || !email.matches("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")) return false;
        zamowienie.setEmail(email);
        zamowienieFasada.zmienStatus(ostatnieIdZamowienia, "OPŁACONE");
        return true;
    }

    public Zamowienie[] pobierzHistorieZamowien() {
        if (klient == null) throw new IllegalStateException("Historia wymaga zalogowanego klienta");
        Zamowienie[] historia = zamowienieFasada.pobierzZamowieniaKlienta(klient.getId());
        klient.setHistoriaZamowien(historia);
        return historia.clone();
    }

    public void zglosZwrot(int idZamowienia, int idProduktu) {
        zgloszenieWymaganychWarunkow(idZamowienia, idProduktu, null, Zgloszenie.Typ.ZWROT);
    }

    public void zglosReklamacje(int idZamowienia, int idProduktu, String powod) {
        zgloszenieWymaganychWarunkow(idZamowienia, idProduktu, powod, Zgloszenie.Typ.REKLAMACJA);
    }

    public void rozpatrzReklamacje(int idZgloszenia, boolean zaakceptowana) {
        Zgloszenie zgloszenie = null;
        for (Zgloszenie kandydat : zamowienieFasada.pobierzZgloszenia()) {
            if (kandydat.getId() == idZgloszenia) zgloszenie = kandydat;
        }
        if (zgloszenie == null || zgloszenie.getTyp() != Zgloszenie.Typ.REKLAMACJA) {
            throw new IllegalArgumentException("Nie znaleziono reklamacji: " + idZgloszenia);
        }
        if (!"OCZEKUJE_NA_DECYZJE".equals(zgloszenie.getStatus())) {
            throw new IllegalStateException("Reklamacja została już rozpatrzona");
        }
        zgloszenie.setStatus(zaakceptowana ? "ZAAKCEPTOWANA" : "ODRZUCONA");
        zamowienieFasada.zaktualizujZgloszenie(zgloszenie);
    }

    private void zgloszenieWymaganychWarunkow(int idZamowienia, int idProduktu, String powod,
                                              Zgloszenie.Typ typ) {
        if (klient == null) throw new IllegalStateException("Zgłoszenie wymaga zalogowanego klienta");
        Zamowienie zamowienie = zamowienieFasada.pobierzZamowienie(idZamowienia);
        if (zamowienie == null || zamowienie.getKlient() == null
                || zamowienie.getKlient().getId() != klient.getId()) {
            throw new IllegalArgumentException("Nie znaleziono zamówienia klienta: " + idZamowienia);
        }
        if (!"OPŁACONE".equals(zamowienie.getStatus())) {
            throw new IllegalStateException("Zgłoszenie jest dostępne tylko dla opłaconego zamówienia");
        }
        boolean produktZamowiony = false;
        for (PozycjaZamowienia pozycja : zamowienie.getPozycje()) {
            if (pozycja.getProdukt() != null && pozycja.getProdukt().getIdProduktu() == idProduktu) {
                produktZamowiony = true;
                break;
            }
        }
        if (!produktZamowiony) throw new IllegalArgumentException("Produkt nie należy do zamówienia");
        LocalDate dataOtrzymania = zamowienie.getDataOtrzymania();
        if (dataOtrzymania == null) {
            throw new IllegalStateException("Nie zapisano daty otrzymania zamówienia");
        }
        LocalDate graniczna = typ == Zgloszenie.Typ.ZWROT
                ? dataOtrzymania.plusDays(14) : dataOtrzymania.plusYears(2);
        if (LocalDate.now().isAfter(graniczna)) {
            throw new IllegalStateException(typ == Zgloszenie.Typ.ZWROT
                    ? "Termin na zwrot minął" : "Termin na reklamację minął");
        }
        for (Zgloszenie istniejace : zamowienieFasada.pobierzZgloszenia()) {
            if (istniejace.getIdZamowienia() == idZamowienia
                    && istniejace.getIdProduktu() == idProduktu
                    && istniejace.getTyp() == typ) {
                throw new IllegalStateException("Zgłoszenie tego produktu już istnieje");
            }
        }
        zamowienieFasada.zapiszZgloszenie(new Zgloszenie(typ, idZamowienia, idProduktu, powod));
    }

    public void pobierzPotwierdzenie(int numerZamowienia) {
        Zamowienie zamowienie = zamowienieFasada.pobierzZamowienie(numerZamowienia);
        if (zamowienie == null || klient == null || zamowienie.getKlient() == null
                || zamowienie.getKlient().getId() != klient.getId()) {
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
