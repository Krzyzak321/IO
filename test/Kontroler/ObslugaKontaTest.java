package Kontroler;

import Model.FabrykaSklepu;
import Model.IDAO;
import Model.Uzytkownik;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ObslugaKontaTest {
    private final List<Uzytkownik> users = new ArrayList<>();
    private ObslugaKonta accounts;

    @BeforeEach
    void setUp() {
        IDAO dao = (IDAO) Proxy.newProxyInstance(IDAO.class.getClassLoader(),
                new Class<?>[]{IDAO.class}, (proxy, method, args) -> {
                    switch (method.getName()) {
                        case "pobierzUzytkownika":
                            return users.stream()
                                    .filter(user -> user.getLogin().equals(args[0]))
                                    .findFirst().orElse(null);
                        case "zapiszUzytkownika":
                        case "zaktualizujUzytkownika":
                            Uzytkownik user = (Uzytkownik) args[0];
                            users.removeIf(existing -> existing.getId() == user.getId());
                            users.add(user);
                            return null;
                        case "pobierzWszystkichUzytkownikow":
                            return users.toArray(new Uzytkownik[0]);
                        default:
                            throw new UnsupportedOperationException(method.getName());
                    }
                });
        accounts = new ObslugaKonta(dao, new FabrykaSklepu());
    }

    @Test
    void registrationStoresHashedPasswordAndAllowsLogin() {
        Uzytkownik user = accounts.zarejestruj("ania", "tajne");

        assertNotEquals("tajne", user.getHaslo());
        assertTrue(PasswordHasher.isHashed(user.getHaslo()));
        assertEquals(user.getId(), accounts.zaloguj("ania", "tajne").getId());
    }

    @Test
    void loginRejectsWrongPasswordAndDuplicateLogin() {
        accounts.zarejestruj("ania", "tajne");

        assertThrows(IllegalArgumentException.class, () -> accounts.zaloguj("ania", "bledne"));
        assertThrows(IllegalArgumentException.class, () -> accounts.zarejestruj("ania", "inne"));
    }

    @Test
    void successfulLoginMigratesLegacyPlaintextPassword() {
        Uzytkownik legacyUser = new Uzytkownik(1, "ania", "tajne");
        users.add(legacyUser);

        accounts.zaloguj("ania", "tajne");

        assertTrue(PasswordHasher.isHashed(legacyUser.getHaslo()));
        assertTrue(PasswordHasher.matches("tajne", legacyUser.getHaslo()));
    }
}
