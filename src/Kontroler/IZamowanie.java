package Kontroler;

public interface IZamowanie {
	int zapiszZamowienie(Zamowienie zamowienie);
	void zmienStatus(int id, String nowyStatus);
	Zamowienie pobierzZamowienie(int id);
	Zamowienie[] pobierzZamowieniaKlienta(int idKlienta);
	int wezId();
	String wezStatus();
	double wezLacznaKwotee();
}
