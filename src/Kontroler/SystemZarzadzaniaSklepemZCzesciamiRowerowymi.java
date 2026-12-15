package Kontroler;

import Model.*;

public class SystemZarzadzaniaSklepemZCzesciamiRowerowymi {
    public static void main(String[] args) {
        IDAO dao = new DAO();
        int liczbaProduktow = dao.pobierzWszystkieProdukty().length;
        System.out.println("Połączono z bazą sklep_rowerowy. Liczba produktów: " + liczbaProduktow);
    }
}
