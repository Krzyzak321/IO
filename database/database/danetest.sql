USE sklep_rowerowy;

-- 1. Kategorie
INSERT INTO Kategoria (id, nazwa, opis) VALUES
(1, 'Opony', 'Opony i dętki do rowerów'),
(2, 'Napędy', 'Łańcuchy, kasety, przerzutki'),
(3, 'Hamulce', 'Klocki hamulcowe, tarcze, zaciski');

-- 2. Produkty (specjalnie daję jeden ze stanem 0 i jeden ze stanem 5, żeby widok magazynu pokazał różne poziomy)
INSERT INTO Produkty (id, id_kategorii, nazwa, cena, opis, stan_magazynowy) VALUES
(1, 1, 'Opona Continental Race King 29"', 150.00, 'Opona terenowa 29x2.2', 20),
(2, 1, 'Opona Schwalbe Nobby Nic 27.5"', 120.00, 'Opona uniwersalna', 5),
(3, 2, 'Łańcuch Shimano CN-HG601 11s', 85.50, 'Łańcuch do napędu 11-rzędowego', 50),
(4, 2, 'Kaseta SRAM PG-1130 11s', 200.00, 'Kaseta 11-42T', 0),
(5, 3, 'Hamulce tarczowe Shimano XT M8100', 350.00, 'Zestaw hamulców', 8);

-- 3. Użytkownicy
INSERT INTO Uzytkownicy (id, login, haslo_hash, imie, nazwisko, rola) VALUES
(1, 'jan_kowalski', 'hash123', 'Jan', 'Kowalski', 'klient'),
(2, 'adam_admin', 'hash456', 'Adam', 'Admin', 'administrator'),
(3, 'piotr_magazyn', 'hash789', 'Piotr', 'Magazynier', 'magazynier');

-- 4. Koszyk dla Jana (Klienta)
INSERT INTO Koszyk (id, id_uzytkownika, data_modyfikacji) VALUES (1, 1, NOW());

-- 5. Zawartość koszyka
INSERT INTO KoszykProdukty (id, id_koszyka, id_produktu, ilosc) VALUES
(1, 1, 1, 2), -- 2x Opona Continental
(2, 1, 3, 1); -- 1x Łańcuch Shimano

-- 6. Zamówienia (Jan ma dwa zamówienia z przeszłości)
INSERT INTO Zamowienia (id, UzytkownicyId, data_zamowienia, data_odbioru, status, email, adres) VALUES
(1, 1, '2023-10-01 10:00:00', '2023-10-03', 'zrealizowane', 'jan.kowalski@example.com', 'ul. Rowerowa 1, 00-001 Warszawa'),
(2, 1, '2024-05-15 14:30:00', '2024-05-17', 'zrealizowane', 'jan.kowalski@example.com', 'ul. Rowerowa 1, 00-001 Warszawa');

-- 7. Pozycje zamówień (PAMIĘTAJ O KOLUMNIE CENA!)
INSERT INTO PozycjeZamowienia (id, ProduktyId, ZamowieniaId, ilosc, cena) VALUES
(1, 3, 1, 1, 85.50),  -- Zamówienie 1: Łańcuch Shimano
(2, 4, 1, 1, 200.00), -- Zamówienie 1: Kaseta SRAM
(3, 1, 2, 2, 150.00); -- Zamówienie 2: 2x Opona Continental

-- 8. Reklamacja (do zamówienia 1, pozycji 2)
INSERT INTO Reklamacje (id, PozycjeZamowieniaId, data_zgloszenia, status) VALUES
(1, 2, '2023-10-10', 'oczekuje');

-- 9. Logi Audytu (przykładowe wpisy)
INSERT INTO LogAudytu (UzytkownicyId, operacja) VALUES
(2, 'Dodano nowy produkt: Opona Continental Race King 29"'),
(1, 'Utworzono zamówienie nr 1'),
(3, 'Zaktualizowano stan magazynowy produktu ID 3 (+50)');