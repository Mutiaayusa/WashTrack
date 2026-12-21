-- ============================================================
-- Database : WashTrack (Sistem Informasi Laundry)
-- Target   : MySQL / MariaDB (XAMPP / phpMyAdmin)
-- ============================================================

CREATE DATABASE IF NOT EXISTS `washtrack`
  DEFAULT CHARACTER SET utf8mb4
  DEFAULT COLLATE utf8mb4_unicode_ci;

USE `washtrack`;

-- Hapus view & tabel lama jika mengimpor ulang
DROP VIEW IF EXISTS `v_detail_pesanan`;
DROP TABLE IF EXISTS `riwayat_status`;
DROP TABLE IF EXISTS `pesanan_laundry`;
DROP TABLE IF EXISTS `layanan`;
DROP TABLE IF EXISTS `pelanggan`;

-- ============================================================
-- 1. Tabel pelanggan (sesuai model Pelanggan.java)
-- ============================================================
CREATE TABLE `pelanggan` (
  `id_pelanggan` VARCHAR(20)  NOT NULL,
  `nama`         VARCHAR(100) NOT NULL,
  `no_hp`        VARCHAR(20)  NOT NULL,
  `created_at`   TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id_pelanggan`),
  UNIQUE KEY `uq_pelanggan_nohp` (`no_hp`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================
-- 2. Tabel layanan (sesuai service LayananLaundry.java & subclass)
-- ============================================================
CREATE TABLE `layanan` (
  `id_layanan`          INT           NOT NULL AUTO_INCREMENT,
  `nama_layanan`        VARCHAR(50)   NOT NULL,
  `tarif_per_kg`        DECIMAL(10,2) NOT NULL,
  `prioritas`           INT           NOT NULL DEFAULT 2,
  `durasi_per_tahap_ms` INT           NOT NULL,
  `tahapan`             VARCHAR(100)  NOT NULL,
  PRIMARY KEY (`id_layanan`),
  UNIQUE KEY `uk_nama_layanan` (`nama_layanan`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================
-- 3. Tabel pesanan_laundry (terhubung Admin & Interface Pelanggan)
-- ============================================================
CREATE TABLE `pesanan_laundry` (
  `kode_resi`         VARCHAR(20)   NOT NULL,
  `kode_akses`        VARCHAR(20)   NOT NULL,
  `id_pelanggan`      VARCHAR(20)   NOT NULL,
  `id_layanan`        INT           NOT NULL,
  `berat_kg`          DECIMAL(5,2)  NOT NULL,
  `total_biaya`       DECIMAL(12,2) NOT NULL,
  `status`            ENUM(
                        'MENUNGGU_PEMBAYARAN',
                        'DITERIMA',
                        'DIBATALKAN',
                        'ANTRE_MESIN',
                        'DICUCI',
                        'DIKERINGKAN',
                        'DISETRIKA',
                        'SELESAI',
                        'DIAMBIL'
                      ) NOT NULL DEFAULT 'MENUNGGU_PEMBAYARAN',
  `status_bayar`      ENUM(
                        'MENUNGGU_PEMBAYARAN',
                        'BERHASIL',
                        'GAGAL'
                      ) NOT NULL DEFAULT 'MENUNGGU_PEMBAYARAN',
  `metode_pembayaran` VARCHAR(30)   NULL DEFAULT NULL,
  `progres`           INT           NOT NULL DEFAULT 0,
  `estimasi_detik`    INT           NOT NULL DEFAULT 0,
  `waktu_masuk`       DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `batas_waktu_bayar` DATETIME      NULL DEFAULT NULL,
  `waktu_bayar`       DATETIME      NULL DEFAULT NULL,
  `waktu_selesai`     DATETIME      NULL DEFAULT NULL,
  `waktu_diambil`     DATETIME      NULL DEFAULT NULL,
  PRIMARY KEY (`kode_resi`),
  KEY `idx_pesanan_pelanggan` (`id_pelanggan`),
  KEY `idx_pesanan_layanan` (`id_layanan`),
  KEY `idx_pesanan_status` (`status`),
  KEY `idx_pesanan_kode_akses` (`kode_akses`),
  CONSTRAINT `fk_pesanan_pelanggan`
    FOREIGN KEY (`id_pelanggan`) REFERENCES `pelanggan` (`id_pelanggan`)
    ON UPDATE CASCADE ON DELETE RESTRICT,
  CONSTRAINT `fk_pesanan_layanan`
    FOREIGN KEY (`id_layanan`) REFERENCES `layanan` (`id_layanan`)
    ON UPDATE CASCADE ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================
-- 4. Tabel riwayat_status (log perubahan status & waktu)
-- ============================================================
CREATE TABLE `riwayat_status` (
  `id_riwayat`      INT          NOT NULL AUTO_INCREMENT,
  `kode_resi`       VARCHAR(20)  NOT NULL,
  `status`          VARCHAR(30)  NOT NULL,
  `keterangan`      VARCHAR(200) NOT NULL,
  `waktu_perubahan` DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id_riwayat`),
  KEY `idx_riwayat_resi` (`kode_resi`),
  CONSTRAINT `fk_riwayat_pesanan`
    FOREIGN KEY (`kode_resi`) REFERENCES `pesanan_laundry` (`kode_resi`)
    ON UPDATE CASCADE ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================
-- 5. View bantu detail pesanan lengkap
-- ============================================================
CREATE VIEW `v_detail_pesanan` AS
SELECT
  p.kode_resi,
  p.kode_akses,
  pl.id_pelanggan,
  pl.nama           AS nama_pelanggan,
  pl.no_hp,
  l.nama_layanan,
  l.prioritas,
  l.tarif_per_kg,
  p.berat_kg,
  p.total_biaya,
  p.status_bayar,
  p.metode_pembayaran,
  p.status,
  p.progres,
  p.estimasi_detik,
  p.waktu_masuk,
  p.batas_waktu_bayar,
  p.waktu_bayar,
  p.waktu_selesai,
  p.waktu_diambil
FROM `pesanan_laundry` p
JOIN `pelanggan` pl ON p.id_pelanggan = pl.id_pelanggan
JOIN `layanan` l    ON p.id_layanan = l.id_layanan;

-- ============================================================
-- 6. Data master layanan
-- ============================================================
INSERT INTO `layanan` (`id_layanan`, `nama_layanan`, `tarif_per_kg`, `prioritas`, `durasi_per_tahap_ms`, `tahapan`) VALUES
(1, 'Reguler',           7000.00, 2,  7000, 'DICUCI,DIKERINGKAN,DISETRIKA'),
(2, 'Express',          12000.00, 1,  4500, 'DICUCI,DIKERINGKAN,DISETRIKA'),
(3, 'Cuci Kering Hemat', 5000.00, 2, 10000, 'DICUCI,DIKERINGKAN'),
(4, 'Setrika Saja',      4000.00, 2,  6000, 'DISETRIKA');

-- ============================================================
-- 7. Contoh data awal untuk demo
--    - Cek Nota & Bayar : WT-003 (Menunggu Pembayaran)
--    - Pengambilan      : WT-001 (Selesai, siap diambil)
--    - Riwayat Pelanggan: No. HP 081234567890 | Kode Akses WT7890
-- ============================================================
INSERT INTO `pelanggan` (`id_pelanggan`, `nama`, `no_hp`) VALUES
('PLG-001', 'Budi Santoso', '081234567890'),
('PLG-002', 'Siti Aminah',  '082345678901');

INSERT INTO `pesanan_laundry`
  (`kode_resi`, `kode_akses`, `id_pelanggan`, `id_layanan`, `berat_kg`, `total_biaya`, `status`, `status_bayar`, `metode_pembayaran`, `progres`, `estimasi_detik`, `batas_waktu_bayar`, `waktu_bayar`, `waktu_selesai`, `waktu_diambil`)
VALUES
('WT-001', 'WT7890', 'PLG-001', 1, 3.00, 21000.00, 'SELESAI',             'BERHASIL',            'QRIS',  100,  0, NULL, NOW(), NOW(), NULL),
('WT-002', 'WT8901', 'PLG-002', 2, 2.50, 35000.00, 'DIAMBIL',             'BERHASIL',            'Tunai', 100,  0, NULL, NOW(), NOW(), NOW()),
('WT-003', 'WT7890', 'PLG-001', 2, 2.00, 29000.00, 'MENUNGGU_PEMBAYARAN', 'MENUNGGU_PEMBAYARAN', NULL,      0, 18, DATE_ADD(NOW(), INTERVAL 15 MINUTE), NULL, NULL, NULL);

INSERT INTO `riwayat_status` (`kode_resi`, `status`, `keterangan`) VALUES
('WT-001', 'MENUNGGU_PEMBAYARAN', 'Transaksi dibuat oleh Admin'),
('WT-001', 'DITERIMA',            'Pembayaran berhasil via QRIS'),
('WT-001', 'ANTRE_MESIN',         'Masuk antrean mesin laundry'),
('WT-001', 'DICUCI',              'Cucian sedang dicuci di mesin cuci'),
('WT-001', 'DIKERINGKAN',         'Cucian sedang dikeringkan'),
('WT-001', 'DISETRIKA',           'Cucian sedang disetrika & dirapikan'),
('WT-001', 'SELESAI',             'Cucian selesai dan siap diambil'),
('WT-002', 'MENUNGGU_PEMBAYARAN', 'Transaksi dibuat oleh Admin'),
('WT-002', 'DITERIMA',            'Pembayaran berhasil via Tunai'),
('WT-002', 'SELESAI',             'Cucian selesai dan siap diambil'),
('WT-002', 'DIAMBIL',             'Admin mengonfirmasi cucian telah diambil pelanggan'),
('WT-003', 'MENUNGGU_PEMBAYARAN', 'Transaksi dibuat oleh Admin, menunggu pembayaran');
