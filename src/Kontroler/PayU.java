package Kontroler;

/**
 * Adapter do PayU. Obecna implementacja jest lokalnym symulatorem dla aplikacji
 * offline: poprawny adres e-mail oznacza sukces. Nie wykonuje prawdziwej
 * transakcji; po uzyskaniu dostępu do API należy zastąpić treść tej metody.
 */
public class PayU implements IPayu {
    @Override
    public boolean dokonajPlatnosci(String email) {
        return email != null && email.matches("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$");
    }
}
