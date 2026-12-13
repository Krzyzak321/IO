package Model;

import java.time.LocalDate;

public class Zgloszenie {
    public enum Typ {
        ZWROT,
        REKLAMACJA
    }

    private int id;
    private final Typ typ;
    private final int idZamowienia;
    private final int idProduktu;
    private final String powod;
    private final LocalDate dataUtworzenia;
    private String status;

    public Zgloszenie(Typ typ, int idZamowienia, int idProduktu, String powod) {
        if (typ == null || idZamowienia <= 0 || idProduktu <= 0) {
            throw new IllegalArgumentException("Typ oraz identyfikatory zamówienia i produktu są wymagane");
        }
        if (typ == Typ.REKLAMACJA && (powod == null || powod.trim().isEmpty())) {
            throw new IllegalArgumentException("Powód reklamacji jest wymagany");
        }
        this.typ = typ;
        this.idZamowienia = idZamowienia;
        this.idProduktu = idProduktu;
        this.powod = powod == null ? "" : powod.trim();
        this.dataUtworzenia = LocalDate.now();
        this.status = typ == Typ.REKLAMACJA ? "OCZEKUJE_NA_DECYZJE" : "ZAREJESTROWANE";
    }

    public int getId() { return id; }
    public void setId(int id) {
        if (id <= 0) throw new IllegalArgumentException("Identyfikator zgłoszenia musi być dodatni");
        this.id = id;
    }
    public Typ getTyp() { return typ; }
    public int getIdZamowienia() { return idZamowienia; }
    public int getIdProduktu() { return idProduktu; }
    public String getPowod() { return powod; }
    public LocalDate getDataUtworzenia() { return dataUtworzenia; }
    public String getStatus() { return status; }
    public void setStatus(String status) {
        if (status == null || status.trim().isEmpty()) throw new IllegalArgumentException("Status jest wymagany");
        this.status = status;
    }
}
