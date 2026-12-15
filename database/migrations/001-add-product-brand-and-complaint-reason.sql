USE sklep_rowerowy;

ALTER TABLE Produkty
    ADD COLUMN marka VARCHAR(100) NOT NULL DEFAULT '' AFTER opis;

ALTER TABLE Reklamacje
    ADD COLUMN powod TEXT NULL AFTER status;
