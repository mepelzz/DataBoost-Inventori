CREATE DATABASE InventoriBarang;
USE InventoriBarang;


CREATE TABLE PENGGUNA (
    id_pengguna INT PRIMARY KEY AUTO_INCREMENT,
    username VARCHAR(50) NOT NULL UNIQUE,
    PASSWORD VARCHAR(255) NOT NULL, 
    nama_lengkap VARCHAR(100),
    LEVEL ENUM('Admin', 'Staf') NOT NULL DEFAULT 'Staf', 
    is_active BOOLEAN NOT NULL DEFAULT TRUE
);

CREATE TABLE KATEGORI (
    id_kategori INT PRIMARY KEY AUTO_INCREMENT,
    nama_kategori VARCHAR(100) NOT NULL UNIQUE
);

CREATE TABLE SUPPLIER (
    id_supplier INT PRIMARY KEY AUTO_INCREMENT,
    nama_supplier VARCHAR(100) NOT NULL,
    alamat TEXT,
    telepon VARCHAR(20)
);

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

CREATE TABLE TRANSAKSI_MASUK (
    id_masuk INT PRIMARY KEY AUTO_INCREMENT,
    tgl_masuk DATE NOT NULL,
    id_supplier INT,
    id_pengguna INT, 
    total_item INT NOT NULL,
    FOREIGN KEY (id_supplier) REFERENCES SUPPLIER(id_supplier),
    FOREIGN KEY (id_pengguna) REFERENCES PENGGUNA(id_pengguna)
);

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



INSERT INTO PENGGUNA (username, PASSWORD, nama_lengkap, LEVEL) VALUES
('admin', SHA2('admin123', 256), 'Administrator Sistem', 'Admin'), 
('stafgudang', SHA2('user123', 256), 'Budi Santoso', 'Staf'); 

INSERT INTO PENGGUNA (username, PASSWORD, nama_lengkap, LEVEL) 
VALUES ('justin', SHA2('12345', 256), 'Justin', 'Admin');

INSERT INTO PENGGUNA (username, PASSWORD, nama_lengkap, LEVEL) 
VALUES ('flower', SHA2('12345', 256), 'Flower', 'Staf');

INSERT INTO PENGGUNA (username, PASSWORD, nama_lengkap, LEVEL) 
VALUES ('Raja', SHA2('12345', 256), 'Raja Kiroyan', 'Staf'),
('Manuel', SHA2('12345', 256), 'Manuel Lasut', 'Staf');

UPDATE PENGGUNA
SET nama_lengkap = 'Justin Wenur' -- Ganti dengan nama asli
WHERE username = 'justin';


UPDATE PENGGUNA
SET nama_lengkap = 'Myflower Pangemanan'    -- Ganti dengan nama asli
WHERE username = 'flower';


SELECT SHA2('12345', 256) AS hash_result;

-- Data KATEGORI
INSERT INTO KATEGORI (nama_kategori) VALUES
('Elektronik'),
('Alat Tulis'),
('Perawatan Diri'),
('Perkakas'),
('Makanan & Minuman');

INSERT INTO SUPPLIER (nama_supplier, alamat, telepon) VALUES
('PT. Global Jaya Mandiri', 'Jl. Sudirman Kav. 25, Jakarta', '021-388900'),
('CV. Prima Abadi', 'Jl. Asia Afrika No. 12, Bandung', '022-776543'),
('Toko Elektronik Bintang', 'Jl. Raya Bogor KM 20', '0811-555123');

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


-- ==================================================
-- DATA DUMMY TAMBAHAN (50+ Item) - SAFE MODE
-- ==================================================

-- 1. KATEGORI: ELEKTRONIK (Kode EL1xx)
INSERT IGNORE INTO BARANG (kode_barang, nama_barang, id_kategori, satuan, stok, harga_beli, harga_jual) VALUES
('EL100', 'Kabel HDMI 2.0 (1.5 Meter)', (SELECT id_kategori FROM KATEGORI WHERE nama_kategori='Elektronik'), 'Pcs', 50, 25000, 45000),
('EL101', 'Flashdisk SanDisk 32GB', (SELECT id_kategori FROM KATEGORI WHERE nama_kategori='Elektronik'), 'Unit', 8, 55000, 75000), -- Stok Kritis
('EL102', 'Flashdisk SanDisk 64GB', (SELECT id_kategori FROM KATEGORI WHERE nama_kategori='Elektronik'), 'Unit', 25, 85000, 110000),
('EL103', 'Mousepad Gaming XL', (SELECT id_kategori FROM KATEGORI WHERE nama_kategori='Elektronik'), 'Pcs', 40, 30000, 50000),
('EL104', 'Kabel Data Type-C Fast Charging', (SELECT id_kategori FROM KATEGORI WHERE nama_kategori='Elektronik'), 'Pcs', 100, 15000, 35000),
('EL105', 'Adapter Charger iPhone 20W', (SELECT id_kategori FROM KATEGORI WHERE nama_kategori='Elektronik'), 'Unit', 15, 150000, 250000),
('EL106', 'Speaker Bluetooth Mini', (SELECT id_kategori FROM KATEGORI WHERE nama_kategori='Elektronik'), 'Unit', 30, 75000, 120000),
('EL107', 'Tripod HP 1 Meter', (SELECT id_kategori FROM KATEGORI WHERE nama_kategori='Elektronik'), 'Unit', 20, 40000, 65000),
('EL108', 'Ring Light LED 26cm', (SELECT id_kategori FROM KATEGORI WHERE nama_kategori='Elektronik'), 'Set', 10, 80000, 135000),
('EL109', 'Baterai Alkaline AA (Pack 4)', (SELECT id_kategori FROM KATEGORI WHERE nama_kategori='Elektronik'), 'Pack', 200, 18000, 25000),
('EL110', 'Baterai Alkaline AAA (Pack 4)', (SELECT id_kategori FROM KATEGORI WHERE nama_kategori='Elektronik'), 'Pack', 180, 18000, 25000),
('EL111', 'Stop Kontak 4 Lubang + Kabel 3M', (SELECT id_kategori FROM KATEGORI WHERE nama_kategori='Elektronik'), 'Unit', 45, 35000, 55000),
('EL112', 'Earphone Kabel Basic', (SELECT id_kategori FROM KATEGORI WHERE nama_kategori='Elektronik'), 'Unit', 60, 20000, 35000),
('EL113', 'Smart Bulb RGB Wifi', (SELECT id_kategori FROM KATEGORI WHERE nama_kategori='Elektronik'), 'Unit', 12, 65000, 99000);

-- 2. KATEGORI: ALAT TULIS (Kode AT1xx)
INSERT IGNORE INTO BARANG (kode_barang, nama_barang, id_kategori, satuan, stok, harga_beli, harga_jual) VALUES
('AT100', 'Binder Clip No. 260 (Box)', (SELECT id_kategori FROM KATEGORI WHERE nama_kategori='Alat Tulis'), 'Box', 50, 8000, 12000),
('AT101', 'Stapler HD-10 Kecil', (SELECT id_kategori FROM KATEGORI WHERE nama_kategori='Alat Tulis'), 'Pcs', 40, 12000, 18000),
('AT102', 'Isi Staples No. 10 (Box Kecil)', (SELECT id_kategori FROM KATEGORI WHERE nama_kategori='Alat Tulis'), 'Box', 150, 2000, 3500),
('AT103', 'Lakban Bening 2 Inch', (SELECT id_kategori FROM KATEGORI WHERE nama_kategori='Alat Tulis'), 'Roll', 80, 7000, 10000),
('AT104', 'Lakban Coklat 2 Inch', (SELECT id_kategori FROM KATEGORI WHERE nama_kategori='Alat Tulis'), 'Roll', 85, 7000, 10000),
('AT105', 'Gunting Kertas Sedang', (SELECT id_kategori FROM KATEGORI WHERE nama_kategori='Alat Tulis'), 'Pcs', 35, 8000, 15000),
('AT106', 'Cutter Besar L-500', (SELECT id_kategori FROM KATEGORI WHERE nama_kategori='Alat Tulis'), 'Pcs', 40, 10000, 18000),
('AT107', 'Isi Cutter Besar (Tube)', (SELECT id_kategori FROM KATEGORI WHERE nama_kategori='Alat Tulis'), 'Tube', 60, 5000, 8000),
('AT108', 'Map Plastik Clear Holder A4', (SELECT id_kategori FROM KATEGORI WHERE nama_kategori='Alat Tulis'), 'Pcs', 100, 15000, 22000),
('AT109', 'Amplop Putih Panjang (Box)', (SELECT id_kategori FROM KATEGORI WHERE nama_kategori='Alat Tulis'), 'Box', 30, 18000, 25000),
('AT110', 'Sticky Notes 3x3 Kuning', (SELECT id_kategori FROM KATEGORI WHERE nama_kategori='Alat Tulis'), 'Pad', 90, 4000, 7000),
('AT111', 'Lem Stick 15gr', (SELECT id_kategori FROM KATEGORI WHERE nama_kategori='Alat Tulis'), 'Pcs', 5, 6000, 10000), -- Stok Kritis
('AT112', 'Penggaris Besi 30cm', (SELECT id_kategori FROM KATEGORI WHERE nama_kategori='Alat Tulis'), 'Pcs', 75, 5000, 9000);

-- 3. KATEGORI: MAKANAN & MINUMAN (Kode MK1xx)
INSERT IGNORE INTO BARANG (kode_barang, nama_barang, id_kategori, satuan, stok, harga_beli, harga_jual) VALUES
('MK100', 'Minyak Goreng Pouch 2L', (SELECT id_kategori FROM KATEGORI WHERE nama_kategori LIKE '%Makanan%'), 'Pouch', 20, 32000, 38000),
('MK101', 'Gula Pasir Putih 1kg', (SELECT id_kategori FROM KATEGORI WHERE nama_kategori LIKE '%Makanan%'), 'Pack', 40, 13000, 16000),
('MK102', 'Kecap Manis Botol 600ml', (SELECT id_kategori FROM KATEGORI WHERE nama_kategori LIKE '%Makanan%'), 'Botol', 35, 18000, 23000),
('MK103', 'Saus Sambal Pouch 1kg', (SELECT id_kategori FROM KATEGORI WHERE nama_kategori LIKE '%Makanan%'), 'Pouch', 25, 15000, 20000),
('MK104', 'Air Mineral Botol 600ml (Dus)', (SELECT id_kategori FROM KATEGORI WHERE nama_kategori LIKE '%Makanan%'), 'Dus', 15, 40000, 55000),
('MK105', 'Susu UHT Full Cream 1L', (SELECT id_kategori FROM KATEGORI WHERE nama_kategori LIKE '%Makanan%'), 'Kotak', 8, 17000, 21000), -- Stok Kritis
('MK106', 'Wafer Coklat Kaleng', (SELECT id_kategori FROM KATEGORI WHERE nama_kategori LIKE '%Makanan%'), 'Kaleng', 50, 25000, 32000),
('MK107', 'Permen Mint (Toples)', (SELECT id_kategori FROM KATEGORI WHERE nama_kategori LIKE '%Makanan%'), 'Toples', 10, 20000, 35000),
('MK108', 'Keripik Kentang Original', (SELECT id_kategori FROM KATEGORI WHERE nama_kategori LIKE '%Makanan%'), 'Bungkus', 60, 9000, 12000),
('MK109', 'Minuman Isotonik Botol', (SELECT id_kategori FROM KATEGORI WHERE nama_kategori LIKE '%Makanan%'), 'Botol', 100, 5000, 8000);

-- 4. KATEGORI: PERAWATAN DIRI & PERKAKAS (Kode PR1xx & PK1xx)
INSERT IGNORE INTO BARANG (kode_barang, nama_barang, id_kategori, satuan, stok, harga_beli, harga_jual) VALUES
('PR100', 'Sabun Cuci Piring Jeruk Nipis 780ml', (SELECT id_kategori FROM KATEGORI WHERE nama_kategori LIKE '%Perawatan%'), 'Pouch', 60, 12000, 16000),
('PR101', 'Deterjen Bubuk 800gr', (SELECT id_kategori FROM KATEGORI WHERE nama_kategori LIKE '%Perawatan%'), 'Pack', 45, 18000, 24000),
('PR102', 'Pewangi Pakaian Sachet (Renceng)', (SELECT id_kategori FROM KATEGORI WHERE nama_kategori LIKE '%Perawatan%'), 'Renceng', 80, 5000, 8000),
('PR103', 'Tisu Wajah 250 Sheets', (SELECT id_kategori FROM KATEGORI WHERE nama_kategori LIKE '%Perawatan%'), 'Pack', 90, 8000, 12000),
('PR104', 'Hand Sanitizer 500ml Pump', (SELECT id_kategori FROM KATEGORI WHERE nama_kategori LIKE '%Perawatan%'), 'Botol', 100, 15000, 25000),
('PR105', 'Masker Medis 3 Ply (Box)', (SELECT id_kategori FROM KATEGORI WHERE nama_kategori LIKE '%Perawatan%'), 'Box', 200, 15000, 25000),

-- Asumsi Kategori Perkakas ada (jika tidak, akan masuk error atau skip tergantung DB, tapi biasanya aman)
('PK100', 'Palu Kambing Gagang Karet', (SELECT id_kategori FROM KATEGORI WHERE nama_kategori LIKE '%Perkakas%'), 'Pcs', 15, 35000, 55000),
('PK101', 'Tang Kombinasi 8 Inch', (SELECT id_kategori FROM KATEGORI WHERE nama_kategori LIKE '%Perkakas%'), 'Pcs', 20, 40000, 60000),
('PK102', 'Meteran 5 Meter', (SELECT id_kategori FROM KATEGORI WHERE nama_kategori LIKE '%Perkakas%'), 'Pcs', 25, 15000, 25000),
('PK103', 'Tespen Listrik DC', (SELECT id_kategori FROM KATEGORI WHERE nama_kategori LIKE '%Perkakas%'), 'Pcs', 50, 10000, 18000),
('PK104', 'Gembok Leher Panjang 50mm', (SELECT id_kategori FROM KATEGORI WHERE nama_kategori LIKE '%Perkakas%'), 'Unit', 30, 45000, 70000),
('PK105', 'Lakban Kain Hitam', (SELECT id_kategori FROM KATEGORI WHERE nama_kategori LIKE '%Perkakas%'), 'Roll', 60, 12000, 18000);


INSERT IGNORE INTO SUPPLIER (nama_supplier, alamat, telepon) VALUES 
('CV. Bangun Perkasa', 'Jl. Industri Raya Blok A, Tangerang', '021-5901234'), -- Supplier Perkakas
('PT. Unilever Indonesia Dist', 'Jl. Gatot Subroto, Jakarta Selatan', '021-5262112'), -- Supplier Perawatan
('Agen Sembako Murah Rejeki', 'Pasar Induk Kramat Jati Los C', '0813-4567-8910'), -- Supplier Sembako
('Toko Listrik Terang Abadi', 'Kenari Mas Lt. Dasar, Jakarta Pusat', '021-3145678');

INSERT INTO SUPPLIER (nama_supplier, alamat, telepon) VALUES 
('PT. Galaxy Komputer', 'Mangga Dua Mall Lt. 3, Jakarta Pusat', '021-6001234'),
('CV. Techno Parts', 'Ruko Glodok Plaza Blok F, Jakarta Barat', '021-6229988'),

('CV. Media Pustaka Utama', 'Jl. Raya Bogor KM 25, Jakarta Timur', '021-8776543'),
('Toko Grosir Alat Tulis', 'Pasar Pagi Asemka, Jakarta Barat', '021-6901122'),

('UD. Sumber Pangan Jaya', 'Kawasan Industri MM2100, Cikarang', '021-8990111'),
('PT. Mayora Indah Tbk', 'Gedung Mayora, Jl. Tomang Raya 21', '021-5655309'),

('PT. Sejahtera Bersama', 'Jl. Jend. Sudirman No. 88, Bandung', '022-4556789'),
('Toko Besi & Bangunan', 'Jl. Gajah Mada No. 12, Semarang', '024-3558899');

SELECT * FROM supplier
DESCRIBE SUPPLIER;

-- Menggunakan INSERT IGNORE agar tidak error jika dijalankan berulang kali
INSERT IGNORE INTO SUPPLIER (nama_supplier, alamat, telepon) VALUES 

-- 1. SUPPLIER ELEKTRONIK & GADGET
('PT. Metro Data Electronics', 'Wisma Madya Lt. 5, Jl. Panjang, Jakarta Barat', '021-5367888'),
('CV. Glodok Makmur Jaya', 'Lindeteves Trade Center Lt. GF, Jakarta', '021-6220123'),
('Toko Komputer Phoenix', 'Mall Ambassador Lt. 4 No. 12, Jakarta Selatan', '021-5760999'),
('Mitra Gadget Solusindo', 'Roxy Mas Blok D5, Jakarta Pusat', '021-6385777'),
('PT. Erajaya Swasembada (Distributor)', 'Jl. Bandengan Selatan No. 19, Jakarta', '021-6905555'),
('Sentra Kamera Digital', 'Jl. Kramat Gantung No. 45, Surabaya', '031-5341111'),

-- 2. SUPPLIER ALAT TULIS KANTOR (ATK)
('UD. Pena Emas', 'Jl. Diponegoro No. 88, Semarang', '024-8312222'),
('Grosir Kertas Merdeka', 'Jl. Kebon Sirih No. 15, Jakarta Pusat', '021-3456111'),
('CV. Tinta & Toner Abadi', 'Komplek Ruko Roxy, Jember', '0331-484848'),
('PT. Faberindo Nusantara', 'Kawasan Industri Pulogadung, Jakarta Timur', '021-4609999'),
('Toko Buku & ATK Bintang Ilmu', 'Jl. Margonda Raya No. 200, Depok', '021-7775432'),
('Agen Kertas Foto Pro', 'Jl. Kalimalang Raya No. 5, Bekasi', '021-8899000'),

-- 3. SUPPLIER MAKANAN & MINUMAN (FMCG)
('PT. Indofood Sukses Makmur (Cab. Bogor)', 'Jl. Raya Bogor KM 50, Cibinong', '021-8751234'),
('Agen Sembako Berkah Jaya', 'Pasar Induk Kramat Jati, Los D-15, Jakarta', '0812-9988-7766'),
('CV. Distribusi Snack Nusantara', 'Jl. Soekarno Hatta No. 10, Bandung', '022-7564444'),
('UD. Aneka Minuman Segar', 'Jl. Ringroad Utara, Yogyakarta', '0274-445566'),
('Distributor Susu Sehat', 'Jl. Raya Darmo No. 30, Surabaya', '031-5678901'),
('PT. Mayora Indah (Gudang Tangerang)', 'Jl. Yos Sudarso No. 1, Tangerang', '021-5523333'),

-- 4. SUPPLIER PERAWATAN DIRI & KEBERSIHAN
('CV. Bersih Mengkilap', 'Jl. Daan Mogot KM 12, Jakarta Barat', '021-5443322'),
('PT. Unilever Indonesia (Dist. Bekasi)', 'Kawasan Industri Jababeka, Cikarang', '021-8934444'),
('Toko Kosmetik Cantik Alami', 'Pasar Baru Lantai 2, Jakarta Pusat', '021-3506666'),
('Agen Sabun Curah Wangi', 'Jl. Raya Parung No. 45, Bogor', '0251-8612222'),

-- 5. SUPPLIER PERKAKAS & MATERIAL
('Depo Bangunan Perkasa', 'Jl. Raya Serpong KM 8, Tangerang Selatan', '021-5315555'),
('Toko Besi Baja Mandiri', 'Jl. Raden Intan No. 99, Bandar Lampung', '0721-701234'),
('CV. Tools Master Indonesia', 'Glodok Jaya Building Lt. 1, Jakarta', '021-6298888'),
('Supplier Cat Warna Warni', 'Jl. Gatot Subroto No. 202, Medan', '061-4567777');