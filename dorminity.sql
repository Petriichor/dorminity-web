dorminity_db-- ============================================================================
-- DATABASE SCHEMA & SEED DATA: DORMINITY (Sistem Informasi Manajemen Asrama)
-- ============================================================================

CREATE DATABASE IF NOT EXISTS db_dorminity
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE db_dorminity;

SET FOREIGN_KEY_CHECKS = 0;
DROP TABLE IF EXISTS catatan_disiplin;
DROP TABLE IF EXISTS aturan_poin;
DROP TABLE IF EXISTS laporan;
DROP TABLE IF EXISTS perizinan;
DROP TABLE IF EXISTS users;
DROP TABLE IF EXISTS kamar;
DROP TABLE IF EXISTS gedung;
SET FOREIGN_KEY_CHECKS = 1;

-- ============================================================================
-- 1. TABEL GEDUNG (Model: Gedung, GedungPutra, GedungPutri)
-- ============================================================================
CREATE TABLE gedung (
    kode_gedung VARCHAR(10) PRIMARY KEY,
    nama_gedung VARCHAR(100) NOT NULL,
    jenis_gedung ENUM('PUTRA', 'PUTRI') NOT NULL,
    jumlah_lantai INT NOT NULL DEFAULT 4
) ENGINE=InnoDB;

-- ============================================================================
-- 2. TABEL KAMAR (Model: Kamar)
-- ============================================================================
CREATE TABLE kamar (
    nomor_kamar VARCHAR(15) PRIMARY KEY,
    kode_gedung VARCHAR(10) NOT NULL,
    lantai INT NOT NULL DEFAULT 1,
    kapasitas INT NOT NULL DEFAULT 4,
    terisi INT NOT NULL DEFAULT 0,
    status_kamar ENUM('TERSEDIA', 'PENUH', 'PERBAIKAN') NOT NULL DEFAULT 'TERSEDIA',
    CONSTRAINT fk_kamar_gedung
        FOREIGN KEY (kode_gedung) REFERENCES gedung(kode_gedung)
        ON UPDATE CASCADE ON DELETE RESTRICT
) ENGINE=InnoDB;

-- ============================================================================
-- 3. TABEL USERS (Model: User, Mahasiswa, SeniorResident, HelpDesk)
-- ============================================================================
CREATE TABLE users (
    nomor_induk VARCHAR(20) PRIMARY KEY,
    nama VARCHAR(100) NOT NULL,
    password VARCHAR(255) NOT NULL,
    role ENUM('MAHASISWA', 'SENIOR_RESIDENT', 'HELPDESK') NOT NULL,
    jenis_kelamin ENUM('L', 'P') NULL,
    program_studi VARCHAR(100) NULL,
    kode_gedung VARCHAR(10) NULL,
    nomor_kamar VARCHAR(15) NULL,
    blok_tanggung_jawab VARCHAR(50) NULL,
    jumlah_mahasiswa_binaan INT NULL DEFAULT 0,
    shift_kerja VARCHAR(50) NULL,
    CONSTRAINT fk_user_gedung
        FOREIGN KEY (kode_gedung) REFERENCES gedung(kode_gedung)
        ON UPDATE CASCADE ON DELETE SET NULL,
    CONSTRAINT fk_user_kamar
        FOREIGN KEY (nomor_kamar) REFERENCES kamar(nomor_kamar)
        ON UPDATE CASCADE ON DELETE SET NULL
) ENGINE=InnoDB;

-- ============================================================================
-- 4. TABEL PERIZINAN (Model: Izin, IzinKeluarMalam, IzinPulangKampung)
-- ============================================================================
CREATE TABLE perizinan (
    id_izin INT AUTO_INCREMENT PRIMARY KEY,
    nim_mahasiswa VARCHAR(20) NOT NULL,
    jenis_izin ENUM('KELUAR_MALAM', 'PULANG_KAMPUNG') NOT NULL,
    alasan TEXT NOT NULL,
    tujuan VARCHAR(150) NULL,
    tanggal_mulai DATE NOT NULL,
    tanggal_selesai DATE NOT NULL,
    jam_kembali TIME NULL,
    status_izin ENUM('MENUNGGU', 'DISETUJUI', 'DITOLAK') NOT NULL DEFAULT 'MENUNGGU',
    approved_by VARCHAR(20) NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_izin_mahasiswa
        FOREIGN KEY (nim_mahasiswa) REFERENCES users(nomor_induk)
        ON UPDATE CASCADE ON DELETE CASCADE,
    CONSTRAINT fk_izin_approver
        FOREIGN KEY (approved_by) REFERENCES users(nomor_induk)
        ON UPDATE CASCADE ON DELETE SET NULL
) ENGINE=InnoDB;

-- ============================================================================
-- 5. TABEL LAPORAN KERUSAKAN (Model: Laporan, LaporanKamar, LaporanGedung)
-- ============================================================================
CREATE TABLE laporan (
    id_laporan INT AUTO_INCREMENT PRIMARY KEY,
    nim_pelapor VARCHAR(20) NOT NULL,
    jenis_laporan ENUM('LAPORAN_KAMAR', 'LAPORAN_GEDUNG') NOT NULL,
    kode_gedung VARCHAR(10) NULL,
    nomor_kamar VARCHAR(15) NULL,
    lokasi_detail VARCHAR(100) NOT NULL,
    deskripsi TEXT NOT NULL,
    prioritas ENUM('RENDAH', 'SEDANG', 'TINGGI') NOT NULL DEFAULT 'SEDANG',
    status_laporan ENUM('MENUNGGU', 'DIPROSES', 'SELESAI') NOT NULL DEFAULT 'MENUNGGU',
    ditangani_oleh VARCHAR(20) NULL,
    tanggal_lapor TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_laporan_pelapor
        FOREIGN KEY (nim_pelapor) REFERENCES users(nomor_induk)
        ON UPDATE CASCADE ON DELETE CASCADE,
    CONSTRAINT fk_laporan_gedung
        FOREIGN KEY (kode_gedung) REFERENCES gedung(kode_gedung)
        ON UPDATE CASCADE ON DELETE SET NULL,
    CONSTRAINT fk_laporan_kamar
        FOREIGN KEY (nomor_kamar) REFERENCES kamar(nomor_kamar)
        ON UPDATE CASCADE ON DELETE SET NULL,
    CONSTRAINT fk_laporan_petugas
        FOREIGN KEY (ditangani_oleh) REFERENCES users(nomor_induk)
        ON UPDATE CASCADE ON DELETE SET NULL
) ENGINE=InnoDB;

-- ============================================================================
-- 6. TABEL ATURAN POIN (Model: AturanPoin)
-- ============================================================================
CREATE TABLE aturan_poin (
    kode_aturan VARCHAR(10) PRIMARY KEY,
    nama_pelanggaran VARCHAR(150) NOT NULL,
    kategori ENUM('RINGAN', 'BERAT') NOT NULL,
    poin INT NOT NULL,
    sanksi_default VARCHAR(150) NULL
) ENGINE=InnoDB;

-- ============================================================================
-- 7. TABEL CATATAN DISIPLIN (Model: CatatanDisiplin, PelanggaranRingan/Berat)
-- ============================================================================
CREATE TABLE catatan_disiplin (
    id_catatan INT AUTO_INCREMENT PRIMARY KEY,
    nim_mahasiswa VARCHAR(20) NOT NULL,
    dicatat_oleh VARCHAR(20) NOT NULL,
    kode_aturan VARCHAR(10) NULL,
    nama_pelanggaran VARCHAR(150) NOT NULL,
    tanggal_kejadian DATE NOT NULL,
    kategori ENUM('RINGAN', 'BERAT') NOT NULL,
    poin INT NOT NULL,
    sanksi_sosial VARCHAR(150) NULL,
    wajib_lapor_ortu BOOLEAN NOT NULL DEFAULT FALSE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_disiplin_mahasiswa
        FOREIGN KEY (nim_mahasiswa) REFERENCES users(nomor_induk)
        ON UPDATE CASCADE ON DELETE CASCADE,
    CONSTRAINT fk_disiplin_pencatat
        FOREIGN KEY (dicatat_oleh) REFERENCES users(nomor_induk)
        ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT fk_disiplin_aturan
        FOREIGN KEY (kode_aturan) REFERENCES aturan_poin(kode_aturan)
        ON UPDATE CASCADE ON DELETE SET NULL
) ENGINE=InnoDB;

-- ============================================================================
-- SEED DATA: 18 GEDUNG (Putra 1-10, Putri A-F & 10-11)
-- ============================================================================
INSERT INTO gedung (kode_gedung, nama_gedung, jenis_gedung, jumlah_lantai) VALUES
('PUTRA-1',  'Gedung Putra 1',  'PUTRA', 4),
('PUTRA-2',  'Gedung Putra 2',  'PUTRA', 4),
('PUTRA-3',  'Gedung Putra 3',  'PUTRA', 4),
('PUTRA-4',  'Gedung Putra 4',  'PUTRA', 4),
('PUTRA-5',  'Gedung Putra 5',  'PUTRA', 4),
('PUTRA-6',  'Gedung Putra 6',  'PUTRA', 4),
('PUTRA-7',  'Gedung Putra 7',  'PUTRA', 4),
('PUTRA-8',  'Gedung Putra 8',  'PUTRA', 4),
('PUTRA-9',  'Gedung Putra 9',  'PUTRA', 4),
('PUTRA-10', 'Gedung Putra 10', 'PUTRA', 4),
('PUTRI-A',  'Gedung Putri A',  'PUTRI', 4),
('PUTRI-B',  'Gedung Putri B',  'PUTRI', 4),
('PUTRI-C',  'Gedung Putri C',  'PUTRI', 4),
('PUTRI-D',  'Gedung Putri D',  'PUTRI', 4),
('PUTRI-E',  'Gedung Putri E',  'PUTRI', 4),
('PUTRI-F',  'Gedung Putri F',  'PUTRI', 4),
('PUTRI-10', 'Gedung Putri 10', 'PUTRI', 4),
('PUTRI-11', 'Gedung Putri 11', 'PUTRI', 4);

-- ============================================================================
-- SEED DATA: KAMAR OTOMATIS UNTUK 18 GEDUNG (1.386 Kamar)
-- Lantai 1: 101-120 | Lantai 2: 202-220 | Lantai 3: 302-320 | Lantai 4: 402-420
-- ============================================================================
INSERT INTO kamar (nomor_kamar, kode_gedung, lantai, kapasitas, terisi, status_kamar)
WITH RECURSIVE
lantai_seq (lantai) AS (
    SELECT 1
    UNION ALL
    SELECT lantai + 1 FROM lantai_seq WHERE lantai < 4
),
nomor_seq (no_urut) AS (
    SELECT 1
    UNION ALL
    SELECT no_urut + 1 FROM nomor_seq WHERE no_urut < 20
)
SELECT
    CONCAT(g.kode_gedung, '-', (l.lantai * 100 + n.no_urut)) AS nomor_kamar,
    g.kode_gedung,
    l.lantai,
    2 AS kapasitas,
    0 AS terisi,
    'TERSEDIA' AS status_kamar
FROM gedung g
CROSS JOIN lantai_seq l
CROSS JOIN nomor_seq n
WHERE NOT (l.lantai > 1 AND n.no_urut = 1);

-- Set status beberapa kamar untuk skenario demo (PENUH, TERISI SEBAGIAN, PERBAIKAN)
UPDATE kamar SET terisi = 2, status_kamar = 'PENUH'     WHERE nomor_kamar = 'PUTRA-1-101';
UPDATE kamar SET terisi = 1, status_kamar = 'TERSEDIA'  WHERE nomor_kamar = 'PUTRI-A-101';
UPDATE kamar SET terisi = 0, status_kamar = 'PERBAIKAN' WHERE nomor_kamar = 'PUTRI-10-202';

-- ============================================================================
-- SEED DATA: USERS (Semua Role + Kondisi Edge-Case Presentasi)
-- ============================================================================
INSERT INTO users (
    nomor_induk, nama, password, role, jenis_kelamin,
    program_studi, kode_gedung, nomor_kamar,
    blok_tanggung_jawab, jumlah_mahasiswa_binaan, shift_kerja
) VALUES
-- Mahasiswa 1: Penghuni PUTRA-1-101 (bersih 0 poin, punya izin & laporan aktif)
('103052400101', 'Raka Mahendra', 'mhs123', 'MAHASISWA', 'L',
 'S1 Informatika', 'PUTRA-1', 'PUTRA-1-101', NULL, NULL, NULL),

-- Mahasiswa 2: Teman sekamar Raka di PUTRA-1-101 (punya 35 poin / SP 1)
('103052400102', 'Budi Santoso', 'mhs123', 'MAHASISWA', 'L',
 'S1 Teknik Elektro', 'PUTRA-1', 'PUTRA-1-101', NULL, NULL, NULL),

-- Mahasiswa 3: Penghuni Gedung Putri A
('103052400103', 'Nadia Kusuma', 'mhs123', 'MAHASISWA', 'P',
 'S1 Sistem Informasi', 'PUTRI-A', 'PUTRI-A-101', NULL, NULL, NULL),

-- Mahasiswa 4: Mahasiswa baru belum dapat kamar (untuk tes alokasi kamar HelpDesk)
('103052400104', 'Fajar Nugroho', 'mhs123', 'MAHASISWA', 'L',
 'S1 Teknik Industri', NULL, NULL, NULL, NULL, NULL),

-- Senior Resident Putra & Putri
('SR001', 'Dimas Pratama', 'sr123', 'SENIOR_RESIDENT', 'L',
 NULL, 'PUTRA-1', NULL, 'Gedung Putra 1 - 5', 45, NULL),

('SR002', 'Clarissa Putri', 'sr123', 'SENIOR_RESIDENT', 'P',
 NULL, 'PUTRI-A', NULL, 'Gedung Putri A - F', 42, NULL),

-- HelpDesk
('HD001', 'Siti Aminah', 'hd123', 'HELPDESK', 'P',
 NULL, NULL, NULL, NULL, NULL, 'Shift Pagi (08.00 - 16.00)');

-- ============================================================================
-- SEED DATA: PERIZINAN
-- ============================================================================
INSERT INTO perizinan (
    nim_mahasiswa, jenis_izin, alasan, tujuan,
    tanggal_mulai, tanggal_selesai, jam_kembali, status_izin, approved_by
) VALUES
('103052400101', 'KELUAR_MALAM', 'Mengerjakan proyek kelompok di coworking space', 'Bojongsoang',
 '2026-12-06', '2026-12-06', '23:30:00', 'DISETUJUI', 'SR001'),

('103052400102', 'PULANG_KAMPUNG', 'Menghadiri acara pernikahan kakak', 'Garut',
 '2026-12-07', '2026-12-09', NULL, 'MENUNGGU', NULL);

-- ============================================================================
-- SEED DATA: LAPORAN KERUSAKAN
-- ============================================================================
INSERT INTO laporan (
    nim_pelapor, jenis_laporan, kode_gedung, nomor_kamar,
    lokasi_detail, deskripsi, prioritas, status_laporan, ditangani_oleh
) VALUES
('103052400101', 'LAPORAN_KAMAR', 'PUTRA-1', 'PUTRA-1-101',
 'Kamar PUTRA-1-101 - Kamar Mandi', 'Keran shower bocor dan air tidak mau berhenti', 'TINGGI', 'MENUNGGU', NULL),

('103052400103', 'LAPORAN_GEDUNG', 'PUTRI-A', NULL,
 'Selasar Lantai 2 Gedung Putri A', 'Lampu koridor dekat tangga darurat mati total', 'SEDANG', 'DIPROSES', 'HD001');

-- ============================================================================
-- SEED DATA: ATURAN POIN & CATATAN KEDISIPLINAN
-- ============================================================================
INSERT INTO aturan_poin (kode_aturan, nama_pelanggaran, kategori, poin, sanksi_default) VALUES
('R-01', 'Terlambat kembali melewati jam malam asrama (22.00 WIB)', 'RINGAN', 10, 'Membersihkan area koridor lantai'),
('R-02', 'Tidak mengikuti jadwal piket kebersihan selasar', 'RINGAN', 10, 'Menyapu dan mengepel ruang bersama'),
('R-03', 'Membuang sampah sembarangan di area gedung', 'RINGAN', 15, 'Membersihkan area taman sekitar gedung'),
('B-01', 'Membawa kompor gas atau alat masak berapi terbuka', 'BERAT', 25, 'Penyitaan alat masak & wajib lapor orang tua'),
('B-02', 'Membawa hewan peliharaan ke dalam area asrama', 'BERAT', 25, 'Mengeluarkan hewan dari asrama & pembinaan SR'),
('B-03', 'Membawa tamu non-penghuni menginap tanpa izin', 'BERAT', 30, 'Surat Peringatan & wajib lapor orang tua'),
('B-04', 'Merokok atau vaping di dalam kamar maupun gedung asrama', 'BERAT', 40, 'Surat Peringatan Keras & wajib lapor orang tua');

INSERT INTO catatan_disiplin (
    nim_mahasiswa, dicatat_oleh, kode_aturan, nama_pelanggaran,
    tanggal_kejadian, kategori, poin, sanksi_sosial, wajib_lapor_ortu
) VALUES
('103052400102', 'SR001', 'R-01', 'Terlambat kembali melewati jam malam asrama (22.00 WIB)',
 '2026-12-01', 'RINGAN', 10, 'Membersihkan area koridor lantai', FALSE),

('103052400102', 'SR001', 'B-01', 'Membawa kompor gas atau alat masak berapi terbuka',
 '2026-12-03', 'BERAT', 25, 'Penyitaan kompor portable & lapor orang tua', TRUE);
 
db_dorminity
