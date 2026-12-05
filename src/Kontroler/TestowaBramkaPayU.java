package Kontroler;

/**
 * Lokalny adapter demonstracyjny do testów przepływu. Nie wykonuje prawdziwej
 * transakcji PayU; w aplikacji produkcyjnej należy zastąpić go integracją API.
 */
public class TestowaBramkaPayU implements IPayu {
    private final boolean wynikPlatnosci;

    public TestowaBramkaPayU(boolean wynikPlatnosci) {
        this.wynikPlatnosci = wynikPlatnosci;
    }

    @Override
    public boolean dokonajPlatnosci(int idZamowienia, double kwota, String email) {
        if (idZamowienia <= 0 || kwota <= 0 || email == null || email.trim().isEmpty()) return false;
        return wynikPlatnosci;
    }
}
