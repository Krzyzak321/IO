package Model;

public interface IProdukt {

	public Produkt[] pobierzWszystkie();

	public Produkt pobierzProdukt(int aId);

	public boolean czyDostepny(int aId, int aIlosc);

	public void zmniejszStan(int aId, int aIlosc);

	public void dodajProdukt(String aNazwa, double aCena);

	public void dodajProdukt(String aNazwa, double aCena, String aOpis,
	                         String aKategoria, String aMarka);

	public void usunProdukt(int aId);

	public void zmienCene(int aId, double aNowaCena);

	public void zmienNazwe(int aId, String aNowaNazwa);

	public void zmienOpis(int aId, String aNowyOpis);

	public void zmienKategorie(int aId, String aNowaKategoria);

	public void zmienMarke(int aId, String aNowaMarka);

	public void zaktualizujProdukt(Produkt produkt);

	public void dodajStan(int aId, int aIlosc);

	public void usunStan(int aId, int aIlosc);
}