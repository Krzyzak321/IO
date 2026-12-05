package Kontroler;

import Model.*;

public class ObslugaZamowien {
    private IKoszyk koszyk;
    private IZamowienie zamowienie;
    private IProdukt produkt;
    private int ostatnieZamowienie;

    public ObslugaZamowien(IZamowienie zamowienie, IKoszyk koszyk) {
        this.zamowienie = zamowienie;
        this.koszyk = koszyk;
        if (zamowienie instanceof IProdukt) this.produkt = (IProdukt) zamowienie;
    }

    public void utworzZamowienie() {
        Zamowienie z = new Zamowienie();
        if (koszyk != null) for (Produkt p : koszyk.pobierzZawartosc()) {
            z.dodajPozycje(new PozycjaZamowienia(p, 1));
            if (produkt != null) produkt.zmniejszStan(p.getIdProduktu(), 1);
        }
        ostatnieZamowienie = zamowienie.zapiszZamowienie(z);
        if (koszyk != null) koszyk.wyczysc();
    }

    public void zlozZamowienie() {
        utworzZamowienie();
    }

    public void anulujZamowienie(int id) {
        if (zamowienie != null) zamowienie.zmienStatus(id, "ANULOWANE");
    }

    public void dodajDoKoszyka(int id, int ilosc) {
        if (koszyk == null) throw new IllegalStateException("Brak koszyka");
        koszyk.dodajProdukt(id, ilosc);
    }

    public void pobierzPotwierdzenie(int id) {
        Zamowienie z = zamowienie == null ? null : zamowienie.pobierzZamowienie(id);
        System.out.println(z == null ? "Nie znaleziono zamówienia nr " + id : "Potwierdzenie zamówienia nr " + z.getId() + ", status: " + z.getStatus());
    }

    public void wyswietlPotwierdzenie(int id) {
        pobierzPotwierdzenie(id);
    }

    public boolean zaplac(String email) {
        if (email == null || !email.matches("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")) return false;
        if (ostatnieZamowienie > 0 && zamowienie != null) zamowienie.zmienStatus(ostatnieZamowienie, "OPŁACONE");
        return true;
    }
}
