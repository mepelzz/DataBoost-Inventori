CREATE DATABASE InventoriBarang;
USE InventoriBarang;
-- Pastikan Anda sudah terhubung ke database 'InventoriBarang' di SQLyog sebelum menjalankan script ini.

-- 1. Tabel PENGGUNA (Untuk Login & Autentikasi)
-- Password harus disimpan dalam bentuk SHA-256 (hash)
CREATE TABLE PENGGUNA (
    id_pengguna INT PRIMARY KEY AUTO_INCREMENT,
    username VARCHAR(50) NOT NULL UNIQUE,
    PASSWORD VARCHAR(255) NOT NULL, -- Akan menyimpan hash SHA-256
    nama_lengkap VARCHAR(100),
    LEVEL ENUM('Admin', 'Staf') NOT NULL DEFAULT 'Staf', -- Level untuk otorisasi
    is_active BOOLEAN NOT NULL DEFAULT TRUE
);

-- 2. Tabel KATEGORI 
CREATE TABLE KATEGORI (
    id_kategori INT PRIMARY KEY AUTO_INCREMENT,
    nama_kategori VARCHAR(100) NOT NULL UNIQUE
);

-- 3. Tabel SUPPLIER (Pemasok)
CREATE TABLE SUPPLIER (
    id_supplier INT PRIMARY KEY AUTO_INCREMENT,
    nama_supplier VARCHAR(100) NOT NULL,
    alamat TEXT,
    telepon VARCHAR(20)
);

-- 4. Tabel BARANG (Entitas Utama Inventori)
CREATE TABLE BARANG (
    kode_barang VARCHAR(20) PRIMARY KEY, -- Primary Key yang bisa diinput manual/otomatis
    nama_barang VARCHAR(150) NOT NULL,
    id_kategori INT,
    satuan VARCHAR(50) NOT NULL,
    stok INT NOT NULL DEFAULT 0,
    harga_beli DECIMAL(10, 2) NOT NULL,
    harga_jual DECIMAL(10, 2) NOT NULL,
    FOREIGN KEY (id_kategori) REFERENCES KATEGORI(id_kategori) 
);

-- 5. Tabel TRANSAKSI_MASUK (Header Barang Masuk)
CREATE TABLE TRANSAKSI_MASUK (
    id_masuk INT PRIMARY KEY AUTO_INCREMENT,
    tgl_masuk DATE NOT NULL,
    id_supplier INT,
    id_pengguna INT, -- User yang mencatat
    total_item INT NOT NULL,
    FOREIGN KEY (id_supplier) REFERENCES SUPPLIER(id_supplier),
    FOREIGN KEY (id_pengguna) REFERENCES PENGGUNA(id_pengguna)
);

-- 6. Tabel DETAIL_MASUK (Detail Barang yang Masuk)
CREATE TABLE DETAIL_MASUK (
    id_detail_masuk INT PRIMARY KEY AUTO_INCREMENT,
    id_masuk INT,
    kode_barang VARCHAR(20),
    qty_masuk INT NOT NULL,
    harga_satuan_beli DECIMAL(10, 2) NOT NULL,
    FOREIGN KEY (id_masuk) REFERENCES TRANSAKSI_MASUK(id_masuk),
    FOREIGN KEY (kode_barang) REFERENCES BARANG(kode_barang)
);

-- 7. Tabel TRANSAKSI_KELUAR (Header Transaksi Penjualan/Keluar)
CREATE TABLE TRANSAKSI_KELUAR (
    id_keluar INT PRIMARY KEY AUTO_INCREMENT,
    tgl_keluar DATE NOT NULL,
    id_pengguna INT, -- User yang melayani transaksi
    nama_pelanggan VARCHAR(100), -- Opsional, bisa NULL
    total_item INT NOT NULL,
    total_bayar DECIMAL(12, 2) NOT NULL,
    FOREIGN KEY (id_pengguna) REFERENCES PENGGUNA(id_pengguna)
);

-- 8. Tabel DETAIL_KELUAR (Detail Barang yang Keluar)
CREATE TABLE DETAIL_KELUAR (
    id_detail_keluar INT PRIMARY KEY AUTO_INCREMENT,
    id_keluar INT,
    kode_barang VARCHAR(20),
    qty_keluar INT NOT NULL,
    harga_satuan_jual DECIMAL(10, 2) NOT NULL,
    FOREIGN KEY (id_keluar) REFERENCES TRANSAKSI_KELUAR(id_keluar),
    FOREIGN KEY (kode_barang) REFERENCES BARANG(kode_barang)
);

-- 1. KATEGORI
INSERT INTO KATEGORI (nama_kategori) VALUES
('Elektronik'),
('Alat Tulis'),
('Perawatan Diri'),
('Perkakas');

-- 2. SUPPLIER
INSERT INTO SUPPLIER (nama_supplier, alamat, telepon) VALUES
('PT. Global Jaya Mandiri', 'Jl. Sudirman Kav. 25, Jakarta', '021-388900'),
('CV. Prima Abadi', 'Jl. Asia Afrika No. 12, Bandung', '022-776543'),
('Toko Elektronik Bintang', 'Jl. Raya Bogor KM 20', '0811-555123');

-- 3. PENGGUNA
INSERT INTO PENGGUNA (username, PASSWORD, nama_lengkap, LEVEL) VALUES
('admin', '8c6976e5b5410415bde908bd4dee15dfb167a9c873fc4bb8a81f6f2ab448a918', 'Administrator Sistem', 'Admin'),
('stafgudang', 'a3f5f3e9c52220b3334c44243b7496053805871f301479268f5c3558c440d90d', 'Budi Santoso', 'Staf');

-- 4. BARANG
INSERT INTO BARANG (kode_barang, nama_barang, id_kategori, satuan, stok, harga_beli, harga_jual) VALUES
('EL001', 'Laptop Mini 14"', 1, 'Unit', 50, 3500000.00, 4200000.00),
('AT005', 'Pulpen Gel Hitam', 2, 'Pcs', 500, 3000.00, 5000.00),
('PD010', 'Sabun Mandi Cair 500ml', 3, 'Botol', 200, 18000.00, 25000.00),
('PR022', 'Obeng Set Multifungsi', 4, 'Set', 100, 45000.00, 65000.00),
('EL002', 'Charger Universal', 1, 'Pcs', 120, 25000.00, 35000.00),
('AT006', 'Kertas HVS A4 (Rim)', 2, 'Rim', 75, 40000.00, 55000.00);

-- 5. TRANSAKSI_MASUK
-- Transaksi 1: Barang masuk dari PT. Global Jaya Mandiri (id_supplier 1)
INSERT INTO TRANSAKSI_MASUK (tgl_masuk, id_supplier, id_pengguna, total_item) VALUES
('2025-10-25', 1, 2, 2); -- Dicatat oleh stafgudang (id_pengguna 2)

-- Transaksi 2: Barang masuk dari Toko Elektronik Bintang (id_supplier 3)
INSERT INTO TRANSAKSI_MASUK (tgl_masuk, id_supplier, id_pengguna, total_item) VALUES
('2025-11-01', 3, 2, 1);

-- 6. DETAIL_MASUK
-- Detail untuk Transaksi Masuk 1
INSERT INTO DETAIL_MASUK (id_masuk, kode_barang, qty_masuk, harga_satuan_beli) VALUES
(1, 'EL001', 5, 3450000.00), -- Tambahan 5 Laptop
(1, 'PR022', 10, 44000.00); -- Tambahan 10 Obeng Set

-- Detail untuk Transaksi Masuk 2
INSERT INTO DETAIL_MASUK (id_masuk, kode_barang, qty_masuk, harga_satuan_beli) VALUES
(2, 'EL002', 20, 24000.00); -- Tambahan 20 Charger

UPDATE PENGGUNA 
SET PASSWORD = 'HASH_ADMIN_YANG_BENAR' -- Paste hash SHA-256 di sini
WHERE username = 'admin';

UPDATE PENGGUNA 
SET PASSWORD = 'HASH_ADMIN_YANG_BENAR' -- Paste hash SHA-256 di sini
WHERE username = 'admin';

-- 1. Update Password untuk User 'admin'
UPDATE PENGGUNA 
SET PASSWORD = '240be518fabd2724ddb6f04eeb1da5967448d7e831c08c8fa822809f74c720a9' -- Tempel hash SHA-256 di sini
WHERE username = 'admin';

-- 2. Update Password untuk User 'stafgudang'
UPDATE PENGGUNA 
SET PASSWORD = '1a62eac618f519df0f710271f67285afe8bab689f9c7d902157c50a9c90f4f9e' -- Tempel hash SHA-256 di sini
WHERE username = 'stafgudang';

-- Tambahan: Verifikasi Data (Optional)
SELECT username, PASSWORD FROM PENGGUNA WHERE username IN ('admin', 'stafgudang');