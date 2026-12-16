USE sklep_rowerowy;

SELECT DATABASE() AS aktywna_baza, VERSION() AS wersja_serwera, CURRENT_USER() AS konto_polaczenia;

SELECT
    expected.table_name AS wymagana_tabela,
    expected.column_name AS wymagana_kolumna,
    IF(actual.column_name IS NULL, 'BRAK', 'OK') AS status
FROM (
    SELECT 'Koszyk' AS table_name, 'id_uzytkownika' AS column_name
    UNION ALL SELECT 'KoszykProdukty', 'id_koszyka'
    UNION ALL SELECT 'KoszykProdukty', 'id_produktu'
    UNION ALL SELECT 'KoszykProdukty', 'ilosc'
    UNION ALL SELECT 'Zamowienia', 'UzytkownicyId'
    UNION ALL SELECT 'Zamowienia', 'email'
    UNION ALL SELECT 'Zamowienia', 'adres'
    UNION ALL SELECT 'Zamowienia', 'status'
    UNION ALL SELECT 'PozycjeZamowienia', 'ProduktyId'
    UNION ALL SELECT 'PozycjeZamowienia', 'ZamowieniaId'
    UNION ALL SELECT 'PozycjeZamowienia', 'ilosc'
    UNION ALL SELECT 'PozycjeZamowienia', 'cena'
    UNION ALL SELECT 'Produkty', 'marka'
    UNION ALL SELECT 'Reklamacje', 'powod'
) AS expected
LEFT JOIN information_schema.columns AS actual
    ON actual.table_schema = DATABASE()
   AND actual.table_name = expected.table_name
   AND actual.column_name = expected.column_name
ORDER BY expected.table_name, expected.column_name;

SELECT
    expected.object_name AS wymagany_obiekt,
    IF(actual.routine_name IS NULL, 'BRAK', 'OK') AS status
FROM (
    SELECT 'sp_zloz_zamowienie' AS object_name
) AS expected
LEFT JOIN information_schema.routines AS actual
    ON actual.routine_schema = DATABASE()
   AND actual.routine_name = expected.object_name
   AND actual.routine_type = 'PROCEDURE'
UNION ALL
SELECT
    expected.object_name,
    IF(actual.table_name IS NULL, 'BRAK', 'OK')
FROM (
    SELECT 'v_produkty_do_sprzedazy' AS object_name
    UNION ALL SELECT 'v_stan_magazynowy'
) AS expected
LEFT JOIN information_schema.views AS actual
    ON actual.table_schema = DATABASE()
   AND actual.table_name = expected.object_name;

SELECT
    specific_name AS routine_name,
    ordinal_position,
    parameter_mode,
    parameter_name,
    dtd_identifier
FROM information_schema.parameters
WHERE specific_schema = DATABASE()
  AND specific_name = 'sp_zloz_zamowienie'
ORDER BY ordinal_position;

SELECT
    privilege_type AS uprawnienie_konta_do_bazy
FROM information_schema.schema_privileges
WHERE table_schema = DATABASE()
  AND grantee = CONCAT(
      CHAR(39), SUBSTRING_INDEX(CURRENT_USER(), '@', 1),
      CHAR(39), '@', CHAR(39), SUBSTRING_INDEX(CURRENT_USER(), '@', -1), CHAR(39)
  )
ORDER BY privilege_type;
