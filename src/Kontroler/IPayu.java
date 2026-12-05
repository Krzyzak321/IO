package Kontroler;

/** Port do serwisu płatności. Implementacja produkcyjna musi wywołać API PayU. */
public interface IPayu {
    boolean dokonajPlatnosci(int idZamowienia, double kwota, String email);
}
