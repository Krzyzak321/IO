use sklep_rowerowy;
DELIMITER $$

CREATE PROCEDURE sp_zloz_zamowienie(
    IN p_id_uzytkownika INT,
    IN p_email VARCHAR(100),
    IN p_adres VARCHAR(255),
    OUT p_id_zamowienia INT
)
BEGIN
    DECLARE v_id_koszyka INT;
    DECLARE v_liczba_pozycji INT;
    DECLARE v_brak_stanu INT;

    -- Handler: jeśli cokolwiek padnie, wycofaj transakcję i zwróć błąd
    DECLARE EXIT HANDLER FOR SQLEXCEPTION
    BEGIN
        ROLLBACK;
        RESIGNAL;
    END;

    START TRANSACTION;

    -- 1. Znajdź koszyk użytkownika
    SELECT id INTO v_id_koszyka
    FROM Koszyk
    WHERE id_uzytkownika = p_id_uzytkownika
    LIMIT 1;

    IF v_id_koszyka IS NULL THEN
        SIGNAL SQLSTATE '45000'
        SET MESSAGE_TEXT = 'Użytkownik nie ma koszyka.';
    END IF;

    -- 2. Sprawdź, czy koszyk nie jest pusty
    SELECT COUNT(*) INTO v_liczba_pozycji
    FROM KoszykProdukty
    WHERE id_koszyka = v_id_koszyka;

    IF v_liczba_pozycji = 0 THEN
        SIGNAL SQLSTATE '45000'
        SET MESSAGE_TEXT = 'Koszyk jest pusty — nie można złożyć zamówienia.';
    END IF;

    -- 3. Sprawdź, czy wystarczy stanu magazynowego
    SELECT COUNT(*) INTO v_brak_stanu
    FROM KoszykProdukty kp
    JOIN Produkty p ON kp.id_produktu = p.id
    WHERE kp.id_koszyka = v_id_koszyka
      AND p.stan_magazynowy < kp.ilosc;

    IF v_brak_stanu > 0 THEN
        SIGNAL SQLSTATE '45000'
        SET MESSAGE_TEXT = 'Niewystarczający stan magazynowy dla jednego lub więcej produktów.';
    END IF;

    -- 4. Utwórz nagłówek zamówienia
    INSERT INTO Zamowienia (UzytkownicyId, data_zamowienia, status, email, adres)
    VALUES (p_id_uzytkownika, NOW(), 'nowe', p_email, p_adres);

    SET p_id_zamowienia = LAST_INSERT_ID();

    -- 5. Przenieś pozycje z koszyka do zamówienia (z ceną z Produkty)
    INSERT INTO PozycjeZamowienia (ProduktyId, ZamowieniaId, ilosc, cena)
    SELECT kp.id_produktu, p_id_zamowienia, kp.ilosc, p.cena
    FROM KoszykProdukty kp
    JOIN Produkty p ON kp.id_produktu = p.id
    WHERE kp.id_koszyka = v_id_koszyka;

    -- 6. Zmniejsz stan magazynowy
    UPDATE Produkty p
    JOIN KoszykProdukty kp ON p.id = kp.id_produktu
    SET p.stan_magazynowy = p.stan_magazynowy - kp.ilosc
    WHERE kp.id_koszyka = v_id_koszyka;

    -- 7. Wyczyść koszyk
    DELETE FROM KoszykProdukty WHERE id_koszyka = v_id_koszyka;

    COMMIT;
END$$

DELIMITER ;