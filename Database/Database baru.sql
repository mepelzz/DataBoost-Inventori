CREATE DATABASE InventoriBarang;
USE InventoriBarang;

-- =============================================
-- 2. SKEMA TABEL
-- =============================================

-- Tabel PENGGUNA (Untuk Login & Autentikasi)
-- Catatan: Password admin (admin123) dan staf (user123) di-hash menggunakan SHA-256.
CREATE TABLE PENGGUNA (
    id_pengguna INT PRIMARY KEY AUTO_INCREMENT,
    username VARCHAR(50) NOT NULL UNIQUE,
    PASSWORD VARCHAR(255) NOT NULL, 
    nama_lengkap VARCHAR(100),
    LEVEL ENUM('Admin', 'Staf') NOT NULL DEFAULT 'Staf', 
    is_active BOOLEAN NOT NULL DEFAULT TRUE
);

-- Tabel KATEGORI 
CREATE TABLE KATEGORI (
    id_kategori INT PRIMARY KEY AUTO_INCREMENT,
    nama_kategori VARCHAR(100) NOT NULL UNIQUE
);

-- Tabel SUPPLIER (Pemasok)
CREATE TABLE SUPPLIER (
    id_supplier INT PRIMARY KEY AUTO_INCREMENT,
    nama_supplier VARCHAR(100) NOT NULL,
    alamat TEXT,
    telepon VARCHAR(20)
);

-- Tabel BARANG (Entitas Utama Inventori)
CREATE TABLE BARANG (
    kode_barang VARCHAR(20) PRIMARY KEY, 
    nama_barang VARCHAR(150) NOT NULL,
    id_kategori INT,
    satuan VARCHAR(50) NOT NULL,
    stok INT NOT NULL DEFAULT 0,
    harga_beli DECIMAL(10, 2) NOT NULL,
    harga_jual DECIMAL(10, 2) NOT NULL,
    FOREIGN KEY (id_kategori) REFERENCES KATEGORI(id_kategori) 
);

-- Tabel TRANSAKSI_MASUK (Header Barang Masuk)
CREATE TABLE TRANSAKSI_MASUK (
    id_masuk INT PRIMARY KEY AUTO_INCREMENT,
    tgl_masuk DATE NOT NULL,
    id_supplier INT,
    id_pengguna INT, 
    total_item INT NOT NULL,
    FOREIGN KEY (id_supplier) REFERENCES SUPPLIER(id_supplier),
    FOREIGN KEY (id_pengguna) REFERENCES PENGGUNA(id_pengguna)
);

-- Tabel DETAIL_MASUK (Detail Barang yang Masuk)
CREATE TABLE DETAIL_MASUK (
    id_detail_masuk INT PRIMARY KEY AUTO_INCREMENT,
    id_masuk INT,
    kode_barang VARCHAR(20),
    qty_masuk INT NOT NULL,
    harga_satuan_beli DECIMAL(10, 2) NOT NULL,
    FOREIGN KEY (id_masuk) REFERENCES TRANSAKSI_MASUK(id_masuk),
    FOREIGN KEY (kode_barang) REFERENCES BARANG(kode_barang)
);

-- Tabel TRANSAKSI_KELUAR (Header Transaksi Penjualan/Keluar)
CREATE TABLE TRANSAKSI_KELUAR (
    id_keluar INT PRIMARY KEY AUTO_INCREMENT,
    tgl_keluar DATE NOT NULL,
    id_pengguna INT, 
    nama_pelanggan VARCHAR(100), 
    total_item INT NOT NULL,
    total_bayar DECIMAL(12, 2) NOT NULL,
    FOREIGN KEY (id_pengguna) REFERENCES PENGGUNA(id_pengguna)
);

-- Tabel DETAIL_KELUAR (Detail Barang yang Keluar)
CREATE TABLE DETAIL_KELUAR (
    id_detail_keluar INT PRIMARY KEY AUTO_INCREMENT,
    id_keluar INT,
    kode_barang VARCHAR(20),
    qty_keluar INT NOT NULL,
    harga_satuan_jual DECIMAL(10, 2) NOT NULL,
    FOREIGN KEY (id_keluar) REFERENCES TRANSAKSI_KELUAR(id_keluar),
    FOREIGN KEY (kode_barang) REFERENCES BARANG(kode_barang)
);

CREATE TABLE LOG_AKTIVITAS (
    id_log INT PRIMARY KEY AUTO_INCREMENT,
    waktu_aksi DATETIME NOT NULL,
    username VARCHAR(50),
    tipe_aksi ENUM('CREATE', 'UPDATE', 'DELETE', 'LOGIN') NOT NULL,
    deskripsi TEXT,
    FOREIGN KEY (username) REFERENCES PENGGUNA(username)
);

ALTER TABLE LOG_AKTIVITAS
ADD COLUMN kode_barang VARCHAR(20),
ADD CONSTRAINT fk_log_barang
FOREIGN KEY (kode_barang) REFERENCES BARANG(kode_barang);

DESC LOG_AKTIVITAS;

-- 1. Hapus Batasan Foreign Key
ALTER TABLE LOG_AKTIVITAS DROP FOREIGN KEY fk_log_barang; 

-- 2. Ubah Kolom kode_barang agar bisa menerima NULL
ALTER TABLE LOG_AKTIVITAS MODIFY COLUMN kode_barang VARCHAR(20) NULL;

-- =============================================
-- 3. DATA DUMMY
-- =============================================

-- Data PENGGUNA (Password: admin123 & user123 di-hash SHA256)
INSERT INTO PENGGUNA (username, PASSWORD, nama_lengkap, LEVEL) VALUES
-- HASH(admin123) = 8c6976e5b5410415bde908bd4dee15dfb167a9c873fc4bb8a81f6f2ab448a918
('admin', SHA2('admin123', 256), 'Administrator Sistem', 'Admin'), 
-- HASH(user123) = a3f5f3e9c52220b3334c44243b7496053805871f301479268f5c3558c440d90d
('stafgudang', SHA2('user123', 256), 'Budi Santoso', 'Staf'); 
INSERT INTO PENGGUNA (username, PASSWORD, nama_lengkap, LEVEL) 
VALUES ('justin', SHA2('12345', 256), 'Justin', 'Admin');

INSERT INTO PENGGUNA (username, PASSWORD, nama_lengkap, LEVEL) 
VALUES ('flower', SHA2('12345', 256), 'Flower', 'Staf');

-- Data KATEGORI
INSERT INTO KATEGORI (nama_kategori) VALUES
('Elektronik'),
('Alat Tulis'),
('Perawatan Diri'),
('Perkakas'),
('Makanan & Minuman');

-- Data SUPPLIER
INSERT INTO SUPPLIER (nama_supplier, alamat, telepon) VALUES
('PT. Global Jaya Mandiri', 'Jl. Sudirman Kav. 25, Jakarta', '021-388900'),
('CV. Prima Abadi', 'Jl. Asia Afrika No. 12, Bandung', '022-776543'),
('Toko Elektronik Bintang', 'Jl. Raya Bogor KM 20', '0811-555123');

-- Data BARANG (Stok Awal)
INSERT INTO BARANG (kode_barang, nama_barang, id_kategori, satuan, stok, harga_beli, harga_jual) VALUES
('EL001', 'Laptop Mini 14"', 1, 'Unit', 50, 3500000.00, 4200000.00),
('AT005', 'Pulpen Gel Hitam', 2, 'Pcs', 500, 3000.00, 5000.00),
('PD010', 'Sabun Mandi Cair 500ml', 3, 'Botol', 200, 18000.00, 25000.00),
('PR022', 'Obeng Set Multifungsi', 4, 'Set', 100, 45000.00, 65000.00),
('EL002', 'Charger Universal', 1, 'Pcs', 120, 25000.00, 35000.00),
('AT006', 'Kertas HVS A4 (Rim)', 2, 'Rim', 75, 40000.00, 55000.00),
('MM003', 'Kopi Instan 10 Sachet', 5, 'Box', 25, 12000.00, 18000.00); -- Stok paling rendah


INSERT INTO BARANG (kode_barang, nama_barang, id_kategori, satuan, stok, harga_beli, harga_jual) VALUES
('EL003', 'Laptop Gaming X1', (SELECT id_kategori FROM KATEGORI WHERE nama_kategori='Elektronik'), 'Unit', 5, 8000000.0, 10500000.0),
('AT001', 'Pulpen Gel Hitam', (SELECT id_kategori FROM KATEGORI WHERE nama_kategori='Alat Tulis'), 'Unit', 450, 2500.0, 4500.0),
('MK001', 'Kopi Instan 10 Sachet', (SELECT id_kategori FROM KATEGORI WHERE nama_kategori='Makanan & Minuman'), 'Unit', 120, 15000.0, 18000.0),
('PR001', 'Sabun Mandi Cair 500ml', (SELECT id_kategori FROM KATEGORI WHERE nama_kategori='Perawatan Diri'), 'Unit', 80, 18000.0, 25000.0),
('AT002', 'Kertas HVS A4 (Rim)', (SELECT id_kategori FROM KATEGORI WHERE nama_kategori='Alat Tulis'), 'Unit', 50, 30000.0, 35000.0),
('EL010', 'Charger Universal 65W', (SELECT id_kategori FROM KATEGORI WHERE nama_kategori='Elektronik'), 'Unit', 15, 60000.0, 95000.0),
('AT003', 'Pensil Mekanik 0.5', (SELECT id_kategori FROM KATEGORI WHERE nama_kategori='Alat Tulis'), 'Unit', 300, 3000.0, 5000.0),
('MK002', 'Mie Instan Goreng (Karton)', (SELECT id_kategori FROM KATEGORI WHERE nama_kategori='Makanan & Minuman'), 'Unit', 20, 100000.0, 125000.0),
('PR002', 'Shampo Anti Ketombe 250ml', (SELECT id_kategori FROM KATEGORI WHERE nama_kategori='Perawatan Diri'), 'Unit', 70, 22000.0, 32000.0),
('AT004', 'Spidol Whiteboard (Set 4)', (SELECT id_kategori FROM KATEGORI WHERE nama_kategori='Alat Tulis'), 'Unit', 90, 28000.0, 40000.0),
('EL004', 'Mouse Wireless Gaming', (SELECT id_kategori FROM KATEGORI WHERE nama_kategori='Elektronik'), 'Unit', 35, 45000.0, 75000.0),
('EL005', 'Keyboard Mechanical RGB', (SELECT id_kategori FROM KATEGORI WHERE nama_kategori='Elektronik'), 'Unit', 10, 250000.0, 399000.0),
('MK003', 'Teh Celup Kotak (Isi 50)', (SELECT id_kategori FROM KATEGORI WHERE nama_kategori='Makanan & Minuman'), 'Unit', 150, 12000.0, 15000.0),
('PR003', 'Pasta Gigi Herbal 150gr', (SELECT id_kategori FROM KATEGORI WHERE nama_kategori='Perawatan Diri'), 'Unit', 210, 9000.0, 14000.0),
('AT009', 'Buku Tulis Hardcover (Lusin)', (SELECT id_kategori FROM KATEGORI WHERE nama_kategori='Alat Tulis'), 'Unit', 60, 45000.0, 65000.0),
('EL006', 'Headset Bluetooth 5.0', (SELECT id_kategori FROM KATEGORI WHERE nama_kategori='Elektronik'), 'Unit', 55, 90000.0, 130000.0),
('PR004', 'Pembersih Lantai (Galon)', (SELECT id_kategori FROM KATEGORI WHERE nama_kategori='Perawatan Diri'), 'Unit', 15, 55000.0, 75000.0),
('AT012', 'Penghapus Karet (Box 12)', (SELECT id_kategori FROM KATEGORI WHERE nama_kategori='Alat Tulis'), 'Unit', 180, 8000.0, 12000.0),
('MK004', 'Biskuit Kaleng Besar', (SELECT id_kategori FROM KATEGORI WHERE nama_kategori='Makanan & Minuman'), 'Unit', 40, 35000.0, 48000.0),
('EL07', 'Webcam Full HD 1080p', (SELECT id_kategori FROM KATEGORI WHERE nama_kategori='Elektronik'), 'Unit', 25, 75000.0, 110000.0);

-- =============================================
-- 4. DATA TRANSAKSI TAMBAHAN UNTUK DASHBOARD/LAPORAN
-- =============================================

INSERT INTO TRANSAKSI_MASUK (tgl_masuk, id_supplier, id_pengguna, total_item) VALUES
('2025-10-25', 1, 2, 2), -- ID Masuk 1 (Staf)
('2025-11-01', 3, 2, 1); -- ID Masuk 2 (Staf)

-- DETAIL_MASUK
INSERT INTO DETAIL_MASUK (id_masuk, kode_barang, qty_masuk, harga_satuan_beli) VALUES
(1, 'EL001', 10, 3450000.00), 
(1, 'PR022', 20, 44000.00); 

-- Detail untuk Transaksi Masuk 2
INSERT INTO DETAIL_MASUK (id_masuk, kode_barang, qty_masuk, harga_satuan_beli) VALUES
(2, 'EL002', 30, 24000.00); 

-- TRANSAKSI_KELUAR (Contoh Penjualan/Pengurangan Stok)
INSERT INTO TRANSAKSI_KELUAR (tgl_keluar, id_pengguna, nama_pelanggan, total_item, total_bayar) VALUES
('2025-11-05', 2, 'Agus Setiawan', 3, 115000.00), -- ID Keluar 1 (Staf)
('2025-11-06', 1, 'Dina Amelia', 1, 4200000.00); -- ID Keluar 2 (Admin)

-- DETAIL_KELUAR
-- Detail untuk Transaksi Keluar 1
INSERT INTO DETAIL_KELUAR (id_keluar, kode_barang, qty_keluar, harga_satuan_jual) VALUES
(1, 'AT005', 10, 5000.00), -- Pulpen
(1, 'PD010', 1, 25000.00), -- Sabun
(1, 'PR022', 1, 65000.00); -- Obeng Set

-- Detail untuk Transaksi Keluar 2
INSERT INTO DETAIL_KELUAR (id_keluar, kode_barang, qty_keluar, harga_satuan_jual) VALUES
(2, 'EL001', 1, 4200000.00); -- Laptop Mini