package Kontroler;

import Model.Produkt;

import java.util.List;

public interface IStrategiaFiltrowania {

	public List<Produkt> filtruj(List<Produkt> aProdukty, String aKryterium);
}