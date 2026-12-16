CREATE DATABASE IF NOT EXISTS sklep_rowerowy;
USE sklep_rowerowy;

-- 1. Tabela Kategoria
CREATE TABLE Kategoria (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nazwa VARCHAR(100) NOT NULL,
    opis TEXT
);

-- 2. Tabela Produkty
CREATE TABLE Produkty (
    id INT AUTO_INCREMENT PRIMARY KEY,
    id_kategorii INT,
    nazwa VARCHAR(100) NOT NULL,
    cena DECIMAL(10,2) NOT NULL,
    opis TEXT,
    stan_magazynowy INT NOT NULL,
    FOREIGN KEY (id_kategorii) REFERENCES Kategoria(id)
);

-- 3. Tabela Uzytkownicy (rola jako zwykłe pole, bez osobnej tabeli)
CREATE TABLE Uzytkownicy (
    id INT AUTO_INCREMENT PRIMARY KEY,
    login VARCHAR(50) NOT NULL UNIQUE,
    haslo_hash VARCHAR(255) NOT NULL,
    imie VARCHAR(50),
    nazwisko VARCHAR(50),
    rola VARCHAR(50) NOT NULL
);

-- 4. Tabela Koszyk
CREATE TABLE Koszyk (
    id INT AUTO_INCREMENT PRIMARY KEY,
    id_uzytkownika INT NOT NULL,
    data_modyfikacji DATETIME DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (id_uzytkownika) REFERENCES Uzytkownicy(id)
);

-- 5. Tabela KoszykProdukty
CREATE TABLE KoszykProdukty (
    id INT AUTO_INCREMENT PRIMARY KEY,
    id_koszyka INT NOT NULL,
    id_produktu INT NOT NULL,
    ilosc INT NOT NULL,
    FOREIGN KEY (id_koszyka) REFERENCES Koszyk(id),
    FOREIGN KEY (id_produktu) REFERENCES Produkty(id)
);

-- 6. Tabela Zamowienia
CREATE TABLE Zamowienia (
    id INT AUTO_INCREMENT PRIMARY KEY,
    UzytkownicyId INT NOT NULL,
    data_zamowienia DATETIME DEFAULT CURRENT_TIMESTAMP,
    data_odbioru DATE,
    status VARCHAR(50),
    email VARCHAR(100),
    adres VARCHAR(255),
    FOREIGN KEY (UzytkownicyId) REFERENCES Uzytkownicy(id)
);

-- 7. Tabela PozycjeZamowienia
CREATE TABLE PozycjeZamowienia (
    id INT AUTO_INCREMENT PRIMARY KEY,
    ProduktyId INT NOT NULL,
    ZamowieniaId INT NOT NULL,
    ilosc INT NOT NULL,
    FOREIGN KEY (ProduktyId) REFERENCES Produkty(id),
    FOREIGN KEY (ZamowieniaId) REFERENCES Zamowienia(id)
);
ALTER TABLE PozycjeZamowienia ADD COLUMN cena DECIMAL(10,2) NOT NULL;
-- 8. Tabela Zwroty
CREATE TABLE Zwroty (
    id INT AUTO_INCREMENT PRIMARY KEY,
    PozycjeZamowieniaId INT NOT NULL,
    data_zgloszenia DATE NOT NULL,
    FOREIGN KEY (PozycjeZamowieniaId) REFERENCES PozycjeZamowienia(id)
);

-- 9. Tabela Reklamacje
CREATE TABLE Reklamacje (
    id INT AUTO_INCREMENT PRIMARY KEY,
    PozycjeZamowieniaId INT NOT NULL,
    data_zgloszenia DATE NOT NULL,
    status VARCHAR(50),
    FOREIGN KEY (PozycjeZamowieniaId) REFERENCES PozycjeZamowienia(id)
);

-- 10. Tabela LogAudytu (tylko operacja i data, jak na zdjęciu)
CREATE TABLE LogAudytu (
    id INT AUTO_INCREMENT PRIMARY KEY,
    UzytkownicyId INT,
    operacja VARCHAR(255),
    data DATETIME DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (UzytkownicyId) REFERENCES Uzytkownicy(id)
);