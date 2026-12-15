# IO - sklep rowerowy

## Konfiguracja bazy

Aplikacja łączy się z lokalną bazą `sklep_rowerowy` przez sterownik MariaDB JDBC
(XAMPP udostępnia serwer MariaDB). Domyślnie używa `admin_app`; hasło nie jest
zapisane w repozytorium i musi być przekazane jako zmienna środowiskowa.

Ustaw zmienne przed uruchomieniem:

```text
DB_URL=jdbc:mariadb://localhost:3306/sklep_rowerowy
DB_USER=admin_app
DB_PASSWORD=<hasło admin_app>
```

W IntelliJ ustaw je w **Run/Debug Configurations → Environment variables**.
Konto `admin_app` ma pełne uprawnienia, więc aplikacja sprawdza role użytkowników
na poziomie Java. Nie używaj kont `klient_app` ani `magazynier_app` jako
`DB_USER` w tym wariancie.

Po utworzeniu tabel, widoków i procedury `sp_zloz_zamowienie` uruchom jednorazowo
`database/migrations/001-add-product-brand-and-complaint-reason.sql`, aby dodać
kolumny wymagane przez model.

Nowe hasła aplikacji są zapisywane jako PBKDF2-HMAC-SHA256. Hasła zapisane
wcześniej jawnie zostaną zahashowane przy pierwszym poprawnym logowaniu. Inny
format istniejących hashy wymaga resetu hasła albo osobnej migracji.

## Budowanie i testy

Projekt wymaga JDK 24 lub nowszego i Maven:

```bash
mvn test
```

Ten branch nie zawiera jeszcze interfejsu Swing; obecna klasa startowa jedynie
sprawdza połączenie z bazą.
