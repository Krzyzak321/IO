package Kontroler;

import Model.*;

/** Koordynuje koszyk, magazyn, zamówienie i bramkę płatniczą. */
public class ObslugaZamowien {
    private static final int MAKSYMALNA_LICZBA_PROB_PLATNOSCI = 3;

    private final IKoszyk koszyk;
    private final IZamowienie zamowienie;
    private final IProdukt produkty;
    private final IFabrykaEncji fabryka;
    private final IPayu payU;
    private Uzytkownik klient;
    private int ostatnieIdZamowienia;
    private int liczbaProbPlatnosci;

    public ObslugaZamowien(IZamowienie zamowienie, IKoszyk koszyk,
                           IProdukt produkty, IFabrykaEncji fabryka, IPayu payU) {
        if (zamowienie == null || koszyk == null || produkty == null || fabryka == null || payU == null) {
            throw new IllegalArgumentException("Wszystkie zależności obsługi zamówień są wymagane");
        }
        this.zamowienie = zamowienie;
        this.koszyk = koszyk;
        this.produkty = produkty;
        this.fabryka = fabryka;
        this.payU = payU;
    }

    public void setKlient(Uzytkownik klient) {
        this.klient = klient;
    }

    /** Zapisuje zamówienie, rezerwuje dostępny stan i czyści koszyk po zapisie. */
    public synchronized void utworzZamowienie() {
        Produkt[] zawartosc = koszyk.pobierzZawartosc();
        if (zawartosc == null || zawartosc.length == 0) {
            throw new IllegalStateException("Nie można utworzyć zamówienia z pustego koszyka");
        }

        // Koszyk zawiera jeden obiekt Produkt na sztukę. Zliczamy duplikaty bez map.
        for (int i = 0; i < zawartosc.length; i++) {
            Produkt p = zawartosc[i];
            if (p == null) throw new IllegalStateException("Koszyk zawiera pustą pozycję");
            if (maWczesniejszyProdukt(zawartosc, i, p.getIdProduktu())) continue;
            int ilosc = policzSztuki(zawartosc, p.getIdProduktu());
            if (!produkty.czyDostepny(p.getIdProduktu(), ilosc)) {
                throw new IllegalStateException("Brak wystarczającego stanu produktu o ID " + p.getIdProduktu());
            }
        }

        Zamowienie noweZamowienie = fabryka.utworzZamowienie();
        noweZamowienie.setKlient(klient);
        for (int i = 0; i < zawartosc.length; i++) {
            Produkt p = zawartosc[i];
            if (!maWczesniejszyProdukt(zawartosc, i, p.getIdProduktu())) {
                noweZamowienie.dodajPozycje(
                        fabryka.utworzPozycjeZamowienia(p, policzSztuki(zawartosc, p.getIdProduktu())));
            }
        }

        // Zapamiętujemy zmiany w tablicach równoległych, aby wycofać je,
        // jeśli zapis zamówienia lub aktualizacja magazynu się nie powiedzie.
        int[] idZmniejszonychProduktow = new int[zawartosc.length];
        int[] zmniejszoneIlosci = new int[zawartosc.length];
        int liczbaZmian = 0;
        try {
            for (int i = 0; i < zawartosc.length; i++) {
                Produkt p = zawartosc[i];
                if (maWczesniejszyProdukt(zawartosc, i, p.getIdProduktu())) continue;
                int ilosc = policzSztuki(zawartosc, p.getIdProduktu());
                produkty.zmniejszStan(p.getIdProduktu(), ilosc);
                idZmniejszonychProduktow[liczbaZmian] = p.getIdProduktu();
                zmniejszoneIlosci[liczbaZmian] = ilosc;
                liczbaZmian++;
            }
            ostatnieIdZamowienia = zamowienie.zapiszZamowienie(noweZamowienie);
        } catch (RuntimeException e) {
            for (int i = liczbaZmian - 1; i >= 0; i--) {
                produkty.dodajStan(idZmniejszonychProduktow[i], zmniejszoneIlosci[i]);
            }
            throw e;
        }

        liczbaProbPlatnosci = 0;
        koszyk.wyczysc();
    }

    private boolean maWczesniejszyProdukt(Produkt[] zawartosc, int indeks, int idProduktu) {
        for (int i = 0; i < indeks; i++) {
            if (zawartosc[i] != null && zawartosc[i].getIdProduktu() == idProduktu) return true;
        }
        return false;
    }

    private int policzSztuki(Produkt[] zawartosc, int idProduktu) {
        int licznik = 0;
        for (Produkt p : zawartosc) {
            if (p != null && p.getIdProduktu() == idProduktu) licznik++;
        }
        return licznik;
    }

    public void anulujZamowienie(int id) {
        zamowienie.zmienStatus(id, "ANULOWANE");
    }

    public void dodajDoKoszyka(int idProduktu, int ilosc) {
        koszyk.dodajProdukt(idProduktu, ilosc);
    }

    public void wyswietlPotwierdzenie(int id) {
        Zamowienie znalezione = zamowienie.pobierzZamowienie(id);
        if (znalezione == null) {
            System.out.println("Nie znaleziono zamówienia nr " + id);
        } else {
            System.out.println("Potwierdzenie zamówienia nr " + znalezione.getId()
                    + ", status: " + znalezione.getStatus()
                    + ", kwota: " + znalezione.obliczLacznaCene() + " zł");
        }
    }

    /**
     * Jedna metoda realizuje pojedynczą próbę płatności. UI może pozwolić
     * ponowić ją maksymalnie trzy razy; po trzecim niepowodzeniu zamówienie
     * jest anulowane, stan wraca do magazynu, a pozycje wracają do koszyka.
     */
    public synchronized boolean zaplac(String email) {
        if (ostatnieIdZamowienia <= 0) return false;
        Zamowienie aktualne = zamowienie.pobierzZamowienie(ostatnieIdZamowienia);
        if (aktualne == null || "OPŁACONE".equals(aktualne.getStatus())
                || "ANULOWANE".equals(aktualne.getStatus())) return false;

        liczbaProbPlatnosci++;
        boolean poprawnyEmail = email != null
                && email.matches("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$");
        boolean sukces = false;
        if (poprawnyEmail) {
            try {
                sukces = payU.dokonajPlatnosci(aktualne.getId(), aktualne.obliczLacznaCene(), email);
            } catch (RuntimeException e) {
                sukces = false;
            }
        }

        if (sukces) {
            aktualne.setEmail(email);
            zamowienie.zmienStatus(aktualne.getId(), "OPŁACONE");
            return true;
        }

        if (liczbaProbPlatnosci >= MAKSYMALNA_LICZBA_PROB_PLATNOSCI) {
            for (PozycjaZamowienia pozycja : aktualne.getPozycje()) {
                Produkt p = pozycja.getProdukt();
                produkty.dodajStan(p.getIdProduktu(), pozycja.getIlosc());
                koszyk.dodajProdukt(p.getIdProduktu(), pozycja.getIlosc());
            }
            zamowienie.zmienStatus(aktualne.getId(), "ANULOWANE");
        }
        return false;
    }
}
