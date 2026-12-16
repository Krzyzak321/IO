use sklep_rowerowy;
DELIMITER $$

CREATE TRIGGER trg_reklamacja_2_lata
BEFORE INSERT ON Reklamacje
FOR EACH ROW
BEGIN
    DECLARE v_data_odbioru DATE;

    SELECT z.data_odbioru INTO v_data_odbioru
    FROM PozycjeZamowienia pz
    JOIN Zamowienia z ON pz.ZamowieniaId = z.id
    WHERE pz.id = NEW.PozycjeZamowieniaId;

    IF v_data_odbioru IS NULL THEN
        SIGNAL SQLSTATE '45000'
        SET MESSAGE_TEXT = 'Nie można zgłosić reklamacji: zamówienie nie zostało jeszcze odebrane.';
    END IF;

    IF NEW.data_zgloszenia > DATE_ADD(v_data_odbioru, INTERVAL 2 YEAR) THEN
        SIGNAL SQLSTATE '45000'
        SET MESSAGE_TEXT = 'Nie można zgłosić reklamacji: minęły więcej niż 2 lata od odbioru.';
    END IF;
END$$

DELIMITER ;