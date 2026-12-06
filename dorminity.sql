CREATE DATABASE IF NOT EXISTS db_dorminity
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE db_dorminity;

CREATE USER 'A'@'localhost' IDENTIFIED BY 'passA';
CREATE USER 'B'@'localhost' IDENTIFIED BY 'passB';
CREATE USER 'C'@'localhost' IDENTIFIED BY 'passC';
CREATE USER 'D'@'localhost' IDENTIFIED BY 'passD';


-- Table1: Mahasiswa (Owner: A)
CREATE TABLE Mahasiswa (
    NIM INT PRIMARY KEY,
    Nama VARCHAR(50),
    Jurusan VARCHAR(50),
    TahunMasuk INT
);

-- Table2: Dosen (Owner: C)
CREATE TABLE Dosen (
    ID INT PRIMARY KEY,
    Nama VARCHAR(50),
    Gaji INT,
    Jabatan VARCHAR(50)
);

-- Table3: MataKuliah (Owner: D)
CREATE TABLE MataKuliah (
    KodeMK INT PRIMARY KEY,
    NamaMK VARCHAR(50),
    SKS INT,
    ID_Dosen INT,
    FOREIGN KEY (ID_Dosen) REFERENCES Dosen(ID) ON DELETE SET NULL
);

-- Table4: KRS (Many-to-Many Mahasiswa <-> MataKuliah)
CREATE TABLE KRS (
    NIM INT,
    KodeMK INT,
    Nilai DECIMAL(5,2),
    PRIMARY KEY (NIM, KodeMK),
    FOREIGN KEY (NIM) REFERENCES Mahasiswa(NIM) ON DELETE CASCADE,
    FOREIGN KEY (KodeMK) REFERENCES MataKuliah(KodeMK) ON DELETE CASCADE
);

-- Insert --
INSERT INTO Dosen (ID, Nama, Gaji, Jabatan) VALUES
(1, 'Dr. Ani', 7000000, 'Profesor'),
(2, 'Dr. Budi', 6000000, 'Dosen Senior'),
(3, 'Dr. Citra', 5000000, 'Dosen Muda');


INSERT INTO MataKuliah (KodeMK, NamaMK, SKS, ID_Dosen) VALUES
(101, 'Matematika', 3, 1),
(102, 'Fisika', 2, 2),
(103, 'Kimia', 3, 3),
(104, 'Biologi', 2, 2);


INSERT INTO Mahasiswa (NIM, Nama, Jurusan, TahunMasuk) VALUES
(1001, 'Andi', 'TI', 2023),
(1002, 'Budi', 'SI', 2022),
(1003, 'Citra', 'TI', 2023),
(1004, 'Dedi', 'SI', 2021);


INSERT INTO KRS (NIM, KodeMK, Nilai) VALUES
(1001, 101, 85.5),  -- Andi ambil Matematika
(1001, 102, 78.0),  -- Andi ambil Fisika
(1002, 103, 88.0),  -- Budi ambil Kimia
(1002, 104, 90.0),  -- Budi ambil Biologi
(1003, 101, 92.0),  -- Citra ambil Matematika
(1003, 103, 80.0),  -- Citra ambil Kimia
(1004, 104, 75.0);  -- Dedi ambil Biologi


-- testing awal --
-- Daftar mahasiswa dengan mata kuliah & dosennya
SELECT m.Nama AS Mahasiswa, mk.NamaMK, d.Nama AS Dosen
FROM KRS k
JOIN Mahasiswa m ON k.NIM = m.NIM
JOIN MataKuliah mk ON k.KodeMK = mk.KodeMK
JOIN Dosen d ON mk.ID_Dosen = d.ID;


-- Buat DAC + RBAC --

-- Spesifikasi DAC --

-- Mahasiswa (Table1)
GRANT SELECT, INSERT ON Mahasiswa TO 'A'@'localhost';        -- A full access except update/delete
GRANT SELECT ON Mahasiswa TO 'B'@'localhost';                -- B cuma bisa baca
GRANT UPDATE (Jurusan) ON Mahasiswa TO 'B'@'localhost';      -- B bisa update kolom Jurusan
GRANT INSERT (NIM, Nama, Jurusan, TahunMasuk) ON Mahasiswa TO 'C'@'localhost'; -- C insert

-- Dosen (Table2)
GRANT SELECT ON Dosen TO 'A'@'localhost';                    -- A bisa baca
GRANT SELECT, INSERT ON Dosen TO 'C'@'localhost';                    -- C bisa insert
GRANT UPDATE (Gaji) ON Dosen TO 'C'@'localhost';             -- C bisa update kolom Gaji
GRANT DELETE ON Dosen TO 'D'@'localhost';                    -- D bisa delete

-- MataKuliah (Table3)
GRANT SELECT, INSERT ON MataKuliah TO 'D'@'localhost';       -- D bisa baca & insert
GRANT SELECT, UPDATE (SKS) ON MataKuliah TO 'A'@'localhost';         -- A bisa update SKS
GRANT DELETE ON MataKuliah TO 'B'@'localhost';               -- B bisa delete

-- KRS (Table4)
GRANT SELECT, INSERT ON KRS TO 'A'@'localhost';              -- A bisa baca & insert
GRANT UPDATE (Nilai) ON KRS TO 'C'@'localhost';             -- C bisa update nilai
GRANT DELETE ON KRS TO 'D'@'localhost';                     -- D bisa delete baris


-- Spesifikasi RBAC --

-- Buat Role
CREATE ROLE 'Dosen';
CREATE ROLE 'Mahasiswa';

-- Assign hak akses ke Role
-- Dosen → A & B
GRANT SELECT, UPDATE ON Mahasiswa TO 'Dosen';
GRANT SELECT, UPDATE ON Dosen TO 'Dosen';

-- Mahasiswa → C & D
GRANT SELECT, INSERT ON MataKuliah TO 'Mahasiswa';
GRANT SELECT, INSERT ON KRS TO 'Mahasiswa';

-- Assign Role ke User
GRANT 'Dosen' TO 'A'@'localhost';
GRANT 'Dosen' TO 'B'@'localhost';
GRANT 'Mahasiswa' TO 'C'@'localhost';
GRANT 'Mahasiswa' TO 'D'@'localhost';

-- Solusi karena Grant tidak bisa untuk RBAC --
SET DEFAULT ROLE 'Dosen' FOR 'A'@'localhost';
SET DEFAULT ROLE 'Dosen' FOR 'B'@'localhost';
SET DEFAULT ROLE 'Mahasiswa' FOR 'C'@'localhost';
SET DEFAULT ROLE 'Mahasiswa' FOR 'D'@'localhost';

-- Contoh Revoke --

-- DAC revoke
REVOKE UPDATE (Jurusan) ON Mahasiswa FROM 'B'@'localhost';

-- RBAC revoke
REVOKE 'Mahasiswa' FROM 'D'@'localhost';


-- Testing DAC --
-- USER A --
INSERT INTO Mahasiswa (NIM, Nama, Jurusan, TahunMasuk) VALUES
(1005, 'Andika', 'IT', 2024);

SELECT * FROM dosen WHERE Gaji > 5000000;

INSERT INTO Dosen (ID, Nama, Gaji, Jabatan) VALUES
(4, 'Dr. Yanto', 7000000, 'Profesor');

UPDATE matakuliah
SET  SKS = 10
WHERE NamaMK = 'Biologi';

-- USER C --
SELECT * from dosen;


-- Testing RBAC --
-- User B --
UPDATE dosen
SET  Nama = 'Mega Knight'
WHERE Nama = 'Dr. Budi';

INSERT INTO Mahasiswa (NIM, Nama, Jurusan, TahunMasuk) VALUES
(1006, 'Rafi', 'DS', 2025);