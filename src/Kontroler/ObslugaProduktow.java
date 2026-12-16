package Kontroler;

import Model.IProdukt;
import Model.Produkt;

import java.util.List;

public class ObslugaProduktow {
    private IStrategiaFiltrowania strategiaFiltrowania;
    public final IProdukt produkt;

    public ObslugaProduktow(IProdukt produkt) {
        if (produkt == null) throw new IllegalArgumentException("Katalog produktów jest wymagany");
        this.produkt = produkt;
    }

    public void dodajProdukt(String nazwa, double cena) {
        dodajProdukt(nazwa, cena, "", "", "");
    }

    public void dodajProdukt(String nazwa, double cena, String opis, String kategoria, String marka) {
        if (nazwa == null || nazwa.trim().isEmpty()) {
            throw new IllegalArgumentException("Nazwa produktu jest wymagana");
        }
        produkt.dodajProdukt(nazwa.trim(), cena, opis, kategoria, marka);
    }

    public void usunProdukt(int id) {
        if (produkt.pobierzProdukt(id) == null) {
            throw new IllegalArgumentException("Nie znaleziono produktu: " + id);
        }
        produkt.usunProdukt(id);
    }

    public void zmienCeneProduktu(int id, double cena) {
        produkt.zmienCene(id, cena);
    }

    public void zmienNazweProduktu(int id, String nazwa) {
        if (nazwa == null || nazwa.trim().isEmpty()) {
            throw new IllegalArgumentException("Nazwa produktu jest wymagana");
        }
        wymaganyProdukt(id);
        produkt.zmienNazwe(id, nazwa.trim());
    }

    public void zmienOpisProduktu(int id, String opis) {
        if (opis == null) throw new IllegalArgumentException("Opis produktu jest wymagany");
        wymaganyProdukt(id);
        produkt.zmienOpis(id, opis.trim());
    }

    public void zmienKategorieProduktu(int id, String kategoria) {
        wymaganyProdukt(id);
        produkt.zmienKategorie(id, kategoria);
    }

    public void zmienMarkeProduktu(int id, String marka) {
        wymaganyProdukt(id);
        produkt.zmienMarke(id, marka);
    }

    public void zaktualizujProdukt(int id, String nazwa, double cena, String opis,
                                   String kategoria, String marka) {
        Produkt znaleziony = wymaganyProdukt(id);
        znaleziony.setNazwa(nazwa);
        znaleziony.setCena(cena);
        znaleziony.setOpis(opis == null ? "" : opis);
        znaleziony.setKategoria(kategoria == null ? "" : kategoria);
        znaleziony.setMarka(marka == null ? "" : marka);
        produkt.zaktualizujProdukt(znaleziony);
    }

    public void pobierzOferte() {
        Produkt[] produkty = produkt.pobierzWszystkie();
        if (produkty.length == 0) {
            System.out.println("Brak dostępnych produktów.");
            return;
        }
        for (Produkt p : produkty) {
            System.out.println(p.getIdProduktu() + " - " + p.getNazwa() + " - " + p.getCena() + " zł");
        }
    }

    public void ustawSposobFiltrowania(IStrategiaFiltrowania s) {
        if (s == null) throw new IllegalArgumentException("Strategia filtrowania jest wymagana");
        strategiaFiltrowania = s;
    }

    public List<Produkt> pobierzProdukty(String kryterium) {
        java.util.List<Produkt> lista = new java.util.ArrayList<Produkt>();
        for (Produkt p : produkt.pobierzWszystkie()) lista.add(p);
        return strategiaFiltrowania == null ? lista : strategiaFiltrowania.filtruj(lista, kryterium);
    }

    public List<Produkt> wyszukajProdukty(String fraza) {
        if (fraza == null || fraza.trim().isEmpty()) {
            throw new IllegalArgumentException("Fraza wyszukiwania jest wymagana");
        }
        String szukana = fraza.trim().toLowerCase(java.util.Locale.ROOT);
        List<Produkt> wynik = new java.util.ArrayList<Produkt>();
        for (Produkt p : produkt.pobierzWszystkie()) {
            if (p.getNazwa().toLowerCase(java.util.Locale.ROOT).contains(szukana)
                    || p.getOpis().toLowerCase(java.util.Locale.ROOT).contains(szukana)) {
                wynik.add(p);
            }
        }
        return wynik;
    }

    private Produkt wymaganyProdukt(int id) {
        Produkt znaleziony = produkt.pobierzProdukt(id);
        if (znaleziony == null) throw new IllegalArgumentException("Nie znaleziono produktu: " + id);
        return znaleziony;
    }
}
