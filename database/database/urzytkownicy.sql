use sklep_rowerowy;
-- 1. Utworzenie kont (hasła tylko przykładowe)
CREATE USER 'klient_app'@'localhost' IDENTIFIED BY 'haslo1';
CREATE USER 'magazynier_app'@'localhost' IDENTIFIED BY 'haslo2';
CREATE USER 'admin_app'@'localhost' IDENTIFIED BY 'haslo3';

-- 2. Klient: może tylko czytać produkty i widoki, zarządzać własnym koszykiem
GRANT SELECT ON sklep_rowerowy.v_produkty_do_sprzedazy TO 'klient_app'@'localhost';
GRANT SELECT, INSERT, UPDATE, DELETE ON sklep_rowerowy.KoszykProdukty TO 'klient_app'@'localhost';
GRANT EXECUTE ON PROCEDURE sklep_rowerowy.sp_zloz_zamowienie TO 'klient_app'@'localhost';

-- 3. Magazynier: może czytać produkty i modyfikować stan magazynowy
GRANT SELECT ON sklep_rowerowy.Produkty TO 'magazynier_app'@'localhost';
GRANT UPDATE (stan_magazynowy) ON sklep_rowerowy.Produkty TO 'magazynier_app'@'localhost';
GRANT SELECT ON sklep_rowerowy.v_stan_magazynowy TO 'magazynier_app'@'localhost';

-- 4. Administrator: ma wszystkie uprawnienia do bazy danych sklepu
GRANT ALL PRIVILEGES ON sklep_rowerowy.* TO 'admin_app'@'localhost';