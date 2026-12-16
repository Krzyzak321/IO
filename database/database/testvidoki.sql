use sklep_rowerowy;
-- TEST 1: Sprawdzenie widoku oferty
SELECT * FROM v_produkty_do_sprzedazy;

-- TEST 2: Sprawdzenie widoku koszyka
SELECT * FROM v_koszyk_szczegoly;

-- TEST 3: Sprawdzenie widoku szczegółów zamówienia
SELECT * FROM v_zamowienie_szczegoly;

-- TEST 4: Sprawdzenie widoku historii klienta
SELECT * FROM v_historia_klienta;

-- TEST 5: Sprawdzenie widoku stanu magazynu
SELECT * FROM v_stan_magazynowy;

-- TEST 6: Sprawdzenie widoku reklamacji
SELECT * FROM v_zgloszenia_do_akceptacji;