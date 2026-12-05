package Kontroler;

import Model.*;
import java.util.LinkedHashMap;
import java.util.Map;

/** Koordynuje tworzenie zamówienia z produktów znajdujących się w koszyku. */
public class ObslugaZamowien {
    private final IKoszyk koszyk;
    private final IZamowienie zamowienie;
    private final IProdukt produkt;
    private Uzytkownik klient;
    private int ostatnieZamowienie;

    public ObslugaZamowien(IZamowienie zamowienie, IKoszyk koszyk) {
        if (zamowienie == null || koszyk == null) {
            throw new IllegalArgumentException("Zamówienie i koszyk są wymagane");
        }
        this.zamowienie = zamowienie;
        this.koszyk = koszyk;
        this.produkt = zamowienie instanceof IProdukt ? (IProdukt) zamowienie : null;
    }

    public void setKlient(Uzytkownik klient) {
        this.klient = klient;
    }

    /**
     * Tworzy zamówienie z całej zawartości koszyka. Ilości weryfikowane są
     * przed zmianą magazynu, a koszyk czyszczony jest dopiero po zapisie.
     */
    public synchronized void utworzZamowienie() {
        Produkt[] zawartosc = koszyk.pobierzZawartosc();
        if (zawartosc == null || zawartosc.length == 0) {
            throw new IllegalStateException("Nie można utworzyć zamówienia z pustego koszyka");
        }
        if (produkt == null) {
            throw new IllegalStateException("Brak dostępu do katalogu i magazynu produktów");
        }

        Map<Integer, Produkt> produkty = new LinkedHashMap<Integer, Produkt>();
        Map<Integer, Integer> ilosci = new LinkedHashMap<Integer, Integer>();
        for (Produkt pozycja : zawartosc) {
            if (pozycja == null) throw new IllegalStateException("Koszyk zawiera pustą pozycję");
            int id = pozycja.getIdProduktu();
            produkty.put(id, pozycja);
            Integer obecnaIlosc = ilosci.get(id);
            ilosci.put(id, obecnaIlosc == null ? 1 : obecnaIlosc + 1);
        }

        for (Map.Entry<Integer, Integer> pozycja : ilosci.entrySet()) {
            if (!produkt.czyDostepny(pozycja.getKey(), pozycja.getValue())) {
                throw new IllegalStateException("Brak wystarczającego stanu produktu o ID " + pozycja.getKey());
            }
        }

        Zamowienie noweZamowienie = new Zamowienie();
        noweZamowienie.setKlient(klient);
        for (Map.Entry<Integer, Integer> pozycja : ilosci.entrySet()) {
            noweZamowienie.dodajPozycje(new PozycjaZamowienia(
                    produkty.get(pozycja.getKey()), pozycja.getValue()));
        }

        Map<Integer, Integer> zmniejszoneStany = new LinkedHashMap<Integer, Integer>();
        try {
            for (Map.Entry<Integer, Integer> pozycja : ilosci.entrySet()) {
                produkt.zmniejszStan(pozycja.getKey(), pozycja.getValue());
                zmniejszoneStany.put(pozycja.getKey(), pozycja.getValue());
            }
            ostatnieZamowienie = zamowienie.zapiszZamowienie(noweZamowienie);
        } catch (RuntimeException e) {
            for (Map.Entry<Integer, Integer> zmiana : zmniejszoneStany.entrySet()) {
                produkt.dodajStan(zmiana.getKey(), zmiana.getValue());
            }
            throw e;
        }

        koszyk.wyczysc();
    }

    public void zlozZamowienie() { utworzZamowienie(); }

    public void anulujZamowienie(int id) {
        zamowienie.zmienStatus(id, "ANULOWANE");
    }

    public void dodajDoKoszyka(int idProduktu, int ilosc) {
        koszyk.dodajProdukt(idProduktu, ilosc);
    }

    public void pobierzPotwierdzenie(int id) {
        Zamowienie znalezione = zamowienie.pobierzZamowienie(id);
        if (znalezione == null) {
            System.out.println("Nie znaleziono zamówienia nr " + id);
        } else {
            System.out.println("Potwierdzenie zamówienia nr " + znalezione.getId()
                    + ", status: " + znalezione.getStatus()
                    + ", kwota: " + znalezione.obliczLacznaCene() + " zł");
        }
    }

    public void wyswietlPotwierdzenie(int id) { pobierzPotwierdzenie(id); }

    public boolean zaplac(String email) {
        if (email == null || !email.matches("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")) return false;
        if (ostatnieZamowienie <= 0) return false;
        zamowienie.zmienStatus(ostatnieZamowienie, "OPŁACONE");
        return true;
    }

    public int getOstatnieZamowienie() { return ostatnieZamowienie; }
}
