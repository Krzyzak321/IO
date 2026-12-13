package Kontroler;

import Model.Uzytkownik;
import Model.Zgloszenie;

public interface IKontrolerAdministratora extends IKontrolerKlienta {

	public Uzytkownik[] zarzadzajUzytkownikami();

	public Uzytkownik dodajUzytkownika(String login, String haslo);

	public void zmienDaneUzytkownika(int id, String login, String haslo, String rola);

	public void usunUzytkownika(int id);

	public void dodajProdukt(String nazwa, double cena);

	public void dodajProdukt(String nazwa, double cena, String opis, String kategoria, String marka);

	public void usunProdukt(int aIdProduktu);

	public void zmienCeneProduktu(int aIdProduktu, double aNowaCena);

	public void zmienNazweProduktu(int aIdProduktu, String aNowaNazwa);

	public void zmienOpisProduktu(int aIdProduktu, String aNowyOpis);

	public void zmienKategorieProduktu(int aIdProduktu, String aNowaKategoria);

	public void zmienMarkeProduktu(int aIdProduktu, String aNowaMarka);

	public Zgloszenie[] pobierzReklamacje();

	public void rozpatrzReklamacje(int idZgloszenia, boolean zaakceptowana);
}