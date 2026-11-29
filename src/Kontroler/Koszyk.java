package Kontroler;

public interface Koszyk extends IKoszyk {
	public Produkt[] getProdukty();
	public void setProdukty(Produkt[] produkty);
	public double getWartosc();
	public void setWartosc(double wartosc);
	public boolean czyPusty();
}
