
-- 1. Przeglądanie oferty (PU01, PU01a, PU01b, F02)
CREATE OR REPLACE VIEW v_produkty_do_sprzedazy AS
SELECT
    p.id,
    p.nazwa,
    p.opis,
    p.cena,
    p.stan_magazynowy,
    k.nazwa AS kategoria
FROM Produkty p
LEFT JOIN Kategoria k ON p.id_kategorii = k.id
WHERE p.stan_magazynowy > 0;

-- 2. Zawartość koszyka (PU04, F04)
CREATE OR REPLACE VIEW v_koszyk_szczegoly AS
SELECT
    kp.id_koszyka,
    ko.id_uzytkownika,
    kp.id_produktu,
    p.nazwa AS nazwa_produktu,
    kp.ilosc,
    p.cena AS cena_jednostkowa,
    (kp.ilosc * p.cena) AS wartosc_pozycji
FROM KoszykProdukty kp
JOIN Koszyk ko ON kp.id_koszyka = ko.id
JOIN Produkty p ON kp.id_produktu = p.id;

-- 3. Szczegóły zamówienia (PU05, PU06, F04, F05)
CREATE OR REPLACE VIEW v_zamowienie_szczegoly AS
SELECT
    z.id AS id_zamowienia,
    z.UzytkownicyId AS id_uzytkownika,
    z.data_zamowienia,
    z.status,
    pz.id AS id_pozycji,
    p.nazwa AS nazwa_produktu,
    pz.ilosc,
    pz.cena AS cena_jednostkowa,          -- cena z dnia zakupu (zamrożona)
    (pz.ilosc * pz.cena) AS wartosc_pozycji
FROM Zamowienia z
JOIN PozycjeZamowienia pz ON z.id = pz.ZamowieniaId
JOIN Produkty p ON pz.ProduktyId = p.id;

-- 4. Historia klienta (PU06, F05)
CREATE OR REPLACE VIEW v_historia_klienta AS
SELECT
    z.UzytkownicyId AS id_uzytkownika,
    u.login,
    z.id AS id_zamowienia,
    z.data_zamowienia,
    z.status,
    SUM(pz.ilosc * pz.cena) AS wartosc_zamowienia
FROM Zamowienia z
JOIN Uzytkownicy u ON z.UzytkownicyId = u.id
JOIN PozycjeZamowienia pz ON z.id = pz.ZamowieniaId
GROUP BY z.UzytkownicyId, u.login, z.id, z.data_zamowienia, z.status;

-- 5. Stan magazynowy (PU09, PU10, F08, F09)
CREATE OR REPLACE VIEW v_stan_magazynowy AS
SELECT
    p.id AS id_produktu,
    p.nazwa,
    k.nazwa AS kategoria,
    p.stan_magazynowy,
    p.cena,
    CASE
        WHEN p.stan_magazynowy = 0 THEN 'brak'
        WHEN p.stan_magazynowy < 10 THEN 'niski'
        ELSE 'ok'
    END AS poziom_stanu
FROM Produkty p
LEFT JOIN Kategoria k ON p.id_kategorii = k.id;

-- 6. Reklamacje oczekujące na akceptację (PU06a, F11)
CREATE OR REPLACE VIEW v_zgloszenia_do_akceptacji AS
SELECT
    r.id AS id_reklamacji,
    r.data_zgloszenia,
    r.status,
    z.id AS id_zamowienia,
    u.login AS klient,
    p.nazwa AS produkt,
    pz.ilosc
FROM Reklamacje r
JOIN PozycjeZamowienia pz ON r.PozycjeZamowieniaId = pz.id
JOIN Zamowienia z ON pz.ZamowieniaId = z.id
JOIN Uzytkownicy u ON z.UzytkownicyId = u.id
JOIN Produkty p ON pz.ProduktyId = p.id
WHERE r.status = 'oczekuje';