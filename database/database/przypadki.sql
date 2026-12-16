USE sklep_rowerowy;

-- Test PU01, PU01a, PU01b: Przeglądanie, filtrowanie i wyszukiwanie produktów
SELECT * FROM v_produkty_do_sprzedazy
WHERE kategoria = 'Opony' AND cena < 140.00;

SELECT * FROM v_produkty_do_sprzedazy
WHERE nazwa LIKE '%Shimano%';

-- Test PU02: Logowanie (weryfikacja poprawności danych)
SELECT id, login, rola FROM Uzytkownicy
WHERE login = 'jan_kowalski' AND haslo_hash = 'hash123';

-- Test PU02a: Rejestracja (dodanie nowego użytkownika)
INSERT INTO Uzytkownicy (login, haslo_hash, imie, nazwisko, rola)
VALUES ('kasia_rower', 'nowy_hash', 'Kasia', 'Nowak', 'klient');

-- Test PU04: Dodawanie produktu do koszyka
INSERT INTO KoszykProdukty (id_koszyka, id_produktu, ilosc)
VALUES (1, 2, 1);

SELECT * FROM v_koszyk_szczegoly WHERE id_koszyka = 1;

-- Test PU05: Utworzenie zamówienia (wywołanie procedury)
CALL sp_zloz_zamowienie(1, 'jan.kowalski@example.com', 'ul. Rowerowa 1, Warszawa', @nowe_id);

SELECT @nowe_id AS 'ID_Nowego_Zamowienia';

SELECT * FROM v_zamowienie_szczegoly WHERE id_zamowienia = @nowe_id;

SELECT * FROM v_koszyk_szczegoly WHERE id_koszyka = 1; -- sprawdzenie, czy koszyk jest pusty

-- Test PU05a: Anulowanie zakupu (wyczyszczenie koszyka)
DELETE FROM KoszykProdukty WHERE id_koszyka = 1;

-- Test PU05b: Płatność (zmiana statusu na opłacone)
UPDATE Zamowienia SET status = 'oplacone' WHERE id = @nowe_id;

-- Test PU06: Pobranie historii zamówień
SELECT * FROM v_historia_klienta WHERE id_uzytkownika = 1;

-- Test PU06b: Zwrot (zgłoszenie w terminie)
INSERT INTO Zwroty (PozycjeZamowieniaId, data_zgloszenia)
VALUES (1, CURDATE());

-- Test PU06a: Reklamacja (poprawna - w terminie 2 lat)
INSERT INTO Reklamacje (PozycjeZamowieniaId, data_zgloszenia, status)
VALUES (1, CURDATE(), 'oczekuje');

-- Test PU06a: Reklamacja (błędna - przekroczenie 2 lat, powinien zadziałać trigger)
INSERT INTO Reklamacje (PozycjeZamowieniaId, data_zgloszenia, status)
VALUES (2, DATE_ADD('2023-10-03', INTERVAL 3 YEAR), 'oczekuje');

-- Test PU07: Zarządzanie użytkownikami (zmiana roli)
UPDATE Uzytkownicy SET rola = 'magazynier' WHERE login = 'kasia_rower';

-- Test PU08: Zarządzanie produktami (zmiana ceny i opisu)
UPDATE Produkty
SET cena = 160.00, opis = 'Nowa, lepsza opona terenowa'
WHERE id = 1;

-- Test PU09/PU09a: Zarządzanie stanem magazynu (dodanie sztuk)
UPDATE Produkty SET stan_magazynowy = stan_magazynowy + 15 WHERE id = 2;

-- Test PU09/PU09b: Zarządzanie stanem magazynu (usunięcie sztuk)
UPDATE Produkty SET stan_magazynowy = stan_magazynowy - 5 WHERE id = 3;

-- Test PU10: Sprawdzenie stanu magazynu (raport z widoku)
SELECT * FROM v_stan_magazynowy;