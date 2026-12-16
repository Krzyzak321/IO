# Sklep rowerowy

Lokalna aplikacja WWW dla sklepu z częściami rowerowymi. Interfejs działa pod
`http://localhost:8080`; serwer nasłuchuje wyłącznie na komputerze lokalnym.

## Konfiguracja bazy

Uruchom w XAMPP usługę MySQL/MariaDB i utwórz bazę według skryptów w
`database/database` (tabele, widoki, procedurę i trigger). Następnie wykonaj
jednorazowo `database/migrations/001-add-product-brand-and-complaint-reason.sql`,
aby dodać kolumny `Produkty.marka` i `Reklamacje.powod` wymagane przez aplikację.

Aplikacja łączy się przez sterownik MariaDB JDBC. Domyślna konfiguracja:

```text
DB_URL=jdbc:mariadb://localhost:3306/sklep_rowerowy
DB_USER=admin_app
DB_PASSWORD=<hasło konta admin_app>
```

W IntelliJ ustaw te wartości w **Run/Debug Configurations → Environment
variables**. Można je nadpisać zmiennymi środowiskowymi, np. jeśli serwer XAMPP
działa na innym porcie. Konto `admin_app` ma pełne uprawnienia; role
`KLIENT`, `ADMINISTRATOR` i `MAGAZYNIER` są sprawdzane przez aplikację. Nie
uruchamiaj tego wariantu z kontem `klient_app` ani `magazynier_app`.

Jeśli składanie zamówienia zgłosi błąd bazy, uruchom w DataGrip
`database/diagnostyka.sql` na tym samym połączeniu. Skrypt jest tylko do odczytu:
sprawdza wymagane kolumny, widoki, parametry procedury i uprawnienia aktualnego
konta. Komunikat błędu w aplikacji zawiera teraz SQLSTATE i szczegółowy komunikat
serwera, jeśli problem pochodzi z bazy.

## Uruchomienie

W IntelliJ wybierz klasę `Widok.WebServer` i uruchom ją po ustawieniu zmiennych
bazy. Opcjonalnie port można zmienić przez `WEB_PORT` (domyślnie `8080`).
Po komunikacie o liczbie produktów otwórz `http://localhost:8080`.

Rejestracja tworzy konto klienta. Konta administratora i magazyniera należy
utworzyć w bazie lub przez panel administratora. Płatność jest lokalną symulacją;
aplikacja zapisuje jej wynik w bazie, ale nie łączy się z operatorem płatności
ani nie wysyła e-maili.

## Funkcje

- Oferta z wyszukiwaniem i filtrami, trwały koszyk oraz składanie zamówień.
- Historia, płatność symulowana, anulowanie nieopłaconych zamówień i potwierdzenie.
- Zgłoszenie zwrotu lub reklamacji po zarejestrowaniu odbioru zamówienia.
- Panele administratora (produkty, konta, reklamacje, odbiór zamówień) i magazyniera.

## Budowanie i testy

Wymagane JDK 24 lub nowsze oraz Maven:

```bash
mvn test
```

Nowe hasła aplikacji są zapisywane jako PBKDF2-HMAC-SHA256. Hasła zapisane
wcześniej jawnie zostaną zahashowane przy pierwszym poprawnym logowaniu. Inny
format istniejących hashy wymaga resetu hasła albo osobnej migracji.
