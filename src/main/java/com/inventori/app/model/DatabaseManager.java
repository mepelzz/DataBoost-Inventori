package com.inventori.app.model;

import javax.swing.JOptionPane;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Date; 


public class DatabaseManager {
    // --- KREDENSIAL MYSQL (ROOT TANPA PASSWORD) ---
    private static final String DB_URL = "jdbc:mysql://localhost:3306/inventoribarang";
    private static final String DB_USER = "root"; 
    private static final String DB_PASS = ""; 

    private static final String JDBC_DRIVER = "com.mysql.cj.jdbc.Driver";
    private Connection conn = null;

    public DatabaseManager() {
        try {
            Class.forName(JDBC_DRIVER);
            conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASS);
            System.out.println("Koneksi MySQL Sukses!");
        } catch (ClassNotFoundException e) {
            JOptionPane.showMessageDialog(null, "Driver MySQL tidak ditemukan.", "Error Koneksi", JOptionPane.ERROR_MESSAGE);
            System.exit(1);
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Gagal koneksi ke database MySQL.", "Error Koneksi", JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
            System.exit(1);
        }
    }

    // --- Utility for SHA-256 Hashing ---
    private String hashPasswordSHA256(String password) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] hash = md.digest(password.getBytes());
            StringBuilder hexString = new StringBuilder(2 * hash.length);
            for (byte b : hash) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) hexString.append('0');
                hexString.append(hex);
            }
            return hexString.toString();
        } catch (NoSuchAlgorithmException e) {
            e.printStackTrace();
            return null;
        }
    }
    
    public UserModel authenticate(String username, String password) {
        String hashedPassword = hashPasswordSHA256(password); 
        try {
            String sql = "SELECT username, LEVEL, PASSWORD FROM PENGGUNA WHERE username = ?";
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, username);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                if (rs.getString("PASSWORD").equalsIgnoreCase(hashedPassword)) {
                    return new UserModel(rs.getString("username"), rs.getString("LEVEL"));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    // --- CRUD & Data Access for PENGGUNA ---

    public List<UserModel> getAllUsers() {
        List<UserModel> users = new ArrayList<>();
        try {
            String sql = "SELECT username, LEVEL FROM PENGGUNA ORDER BY username ASC";
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(sql);
            while (rs.next()) {
                users.add(new UserModel(rs.getString("username"), rs.getString("LEVEL")));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return users;
    }

    // --- CRUD & Data Access for BARANG ---
    
    public List<ItemModel> getItems() {
        List<ItemModel> items = new ArrayList<>();
        try {
            String sql = "SELECT kode_barang, nama_barang, B.stok, harga_beli, harga_jual, K.nama_kategori " + 
                         "FROM BARANG B JOIN KATEGORI K ON B.id_kategori = K.id_kategori " +
                         "ORDER BY nama_barang ASC";
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(sql);

            while (rs.next()) {
                items.add(new ItemModel(
                    rs.getString("kode_barang"), 
                    rs.getString("nama_barang"),
                    rs.getString("nama_kategori"), 
                    rs.getInt("stok"),
                    rs.getDouble("harga_beli"),
                    rs.getDouble("harga_jual")
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return items;
    }
    
    public List<String> getAllCategories() {
        List<String> categories = new ArrayList<>();
        try {
            String sql = "SELECT nama_kategori FROM KATEGORI ORDER BY nama_kategori ASC";
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(sql);
            while (rs.next()) {
                categories.add(rs.getString("nama_kategori"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return categories;
    }
    
    private int getKategoriIdByName(String namaKategori) throws SQLException {
        String sql = "SELECT id_kategori FROM KATEGORI WHERE nama_kategori = ?";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, namaKategori);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return rs.getInt("id_kategori");
            }
            throw new SQLException("Kategori '" + namaKategori + "' tidak ditemukan di database.");
        }
    }
    
    public void saveItem(ItemModel item, String loggedInUsername) throws SQLException {
        int idKategori = getKategoriIdByName(item.kategori);
        boolean exists = checkIfItemExists(item.kodeBarang);
        String activity; 
        String tipeAksi; 

        if (!exists) {
            String sql = "INSERT INTO BARANG (kode_barang, nama_barang, id_kategori, satuan, stok, harga_beli, harga_jual) VALUES (?, ?, ?, ?, ?, ?, ?)";
            try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                pstmt.setString(1, item.kodeBarang);
                pstmt.setString(2, item.namaBarang);
                pstmt.setInt(3, idKategori);
                pstmt.setString(4, "Unit"); 
                pstmt.setInt(5, item.stok);
                pstmt.setDouble(6, item.hargaBeli);
                pstmt.setDouble(7, item.hargaJual);
                pstmt.executeUpdate();
            }
            activity = "Menambahkan Barang: " + item.namaBarang + " (Kode: " + item.kodeBarang + ")";
            tipeAksi = "CREATE"; 
        } else {
            String sql = "UPDATE BARANG SET nama_barang=?, id_kategori=?, stok=?, harga_beli=?, harga_jual=? WHERE kode_barang=?";
            try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                pstmt.setString(1, item.namaBarang);
                pstmt.setInt(2, idKategori);
                pstmt.setInt(3, item.stok);
                pstmt.setDouble(4, item.hargaBeli);
                pstmt.setDouble(5, item.hargaJual);
                pstmt.setString(6, item.kodeBarang); 
                pstmt.executeUpdate();
            }
            activity = "Mengubah Barang: " + item.namaBarang + " (Kode: " + item.kodeBarang + ")";
            tipeAksi = "UPDATE"; 
        }
        
        logActivity(loggedInUsername, tipeAksi, activity, item.kodeBarang);
        try {
            logActivity(loggedInUsername, tipeAksi, activity, item.kodeBarang);
        } catch (Exception e) {
            System.err.println("Warning: Data tersimpan tapi gagal mencatat log: " + e.getMessage());
        }
    }
    
    private boolean checkIfItemExists(String kodeBarang) throws SQLException {
        String sql = "SELECT kode_barang FROM BARANG WHERE kode_barang = ?";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, kodeBarang);
            return pstmt.executeQuery().next();
        }
    }

    public void deleteItem(String kodeBarang, String loggedInUsername) throws SQLException {
        String itemName = "";
        
        String sqlSelect = "SELECT nama_barang FROM BARANG WHERE kode_barang = ?";
        try (PreparedStatement pstmt = conn.prepareStatement(sqlSelect)) {
            pstmt.setString(1, kodeBarang);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                itemName = rs.getString("nama_barang");
            }
        }
        
        if (itemName != null && !itemName.isEmpty()) {
            String activity = "Menghapus Barang: " + itemName + " (Kode: " + kodeBarang + ")";
            String tipeAksi = "DELETE";
            logActivity(loggedInUsername, tipeAksi, activity, kodeBarang);
        }
        
        String sqlDelete = "DELETE FROM BARANG WHERE kode_barang = ?";
        try (PreparedStatement pstmt = conn.prepareStatement(sqlDelete)) {
            pstmt.setString(1, kodeBarang);
            pstmt.executeUpdate();
        }
    }
    
    // --- HISTORY / LOGGING METHODS ---
    public void logActivity(String username, String tipeAksi, String activity, String kodeBarang) {
        String sql = "INSERT INTO LOG_AKTIVITAS (waktu_aksi, username, tipe_aksi, deskripsi, kode_barang) VALUES (?, ?, ?, ?, ?)";
        
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setTimestamp(1, new Timestamp(System.currentTimeMillis())); 
            pstmt.setString(2, username);
            pstmt.setString(3, tipeAksi); 
            pstmt.setString(4, activity); 

            if (kodeBarang == null || kodeBarang.isEmpty()) {
                pstmt.setNull(5, java.sql.Types.VARCHAR);
            } else {
                pstmt.setString(5, kodeBarang);
            }
            
            pstmt.executeUpdate(); 
        
        } catch (SQLException e) {
            System.err.println("ERROR LOGGING: " + e.getMessage());
            e.printStackTrace();
        }
    }

    public void clearAllLogs() throws SQLException {
        String sql = "DELETE FROM LOG_AKTIVITAS";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.executeUpdate();
        }
    }

    public void deleteLog(int idLog) throws SQLException {
        String sql = "DELETE FROM LOG_AKTIVITAS WHERE id_log = ?";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, idLog);
            pstmt.executeUpdate();
        }
    }

    public List<HistoryModel> getHistory(String filterUser) {
        List<HistoryModel> history = new ArrayList<>();
        String sql = "SELECT id_log, waktu_aksi, username, tipe_aksi, deskripsi FROM LOG_AKTIVITAS ";
        
        boolean hasFilter = (filterUser != null && !filterUser.trim().isEmpty());
        
        if (hasFilter) {
            sql += "WHERE username = ? "; // Exact match usually better for username, but ensure data clean
        }
        
        sql += "ORDER BY waktu_aksi DESC"; 

        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            if (hasFilter) {
                pstmt.setString(1, filterUser.trim());
            }
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                Date logTime = new Date(rs.getTimestamp("waktu_aksi").getTime());
                history.add(new HistoryModel(
                    rs.getInt("id_log"), 
                    logTime,
                    rs.getString("username"), 
                    rs.getString("tipe_aksi"),
                    rs.getString("deskripsi")
                ));
            }
        } catch (SQLException e) {
            System.err.println("Gagal mengambil riwayat: " + e.getMessage());
            e.printStackTrace();
        }
        return history;
    }

    // ============================================================
    // === CRUD SUPPLIER (BARU DITAMBAHKAN) ========================
    // ============================================================

    public List<SupplierModel> getAllSuppliers() {
        List<SupplierModel> suppliers = new ArrayList<>();
        String sql = "SELECT id_supplier, nama_supplier, alamat, telepon FROM supplier ORDER BY nama_supplier ASC";

        try (PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {

            while (rs.next()) {
                SupplierModel s = new SupplierModel();
                s.setIdSupplier(rs.getInt("id_supplier"));
                s.setNamaSupplier(rs.getString("nama_supplier"));
                s.setAlamatSupplier(rs.getString("alamat"));
                s.setTeleponSupplier(rs.getString("telepon"));
                suppliers.add(s);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return suppliers;
    }

    public void saveSupplier(SupplierModel supplier) throws SQLException {
        String sql;

        if (supplier.getIdSupplier() == 0) {
            sql = "INSERT INTO supplier (nama_supplier, alamat_supplier, telepon_supplier) VALUES (?, ?, ?)";
        } else {
            sql = "UPDATE supplier SET nama_supplier=?, alamat_supplier=?, telepon_supplier=? WHERE id_supplier=?";
        }

        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, supplier.getNamaSupplier());
            pstmt.setString(2, supplier.getAlamatSupplier());
            pstmt.setString(3, supplier.getTeleponSupplier());

            if (supplier.getIdSupplier() != 0) {
                pstmt.setInt(4, supplier.getIdSupplier());
            }

            pstmt.executeUpdate();
        }
    }

    public void deleteSupplier(int idSupplier) throws SQLException {
        String sql = "DELETE FROM supplier WHERE id_supplier=?";

        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, idSupplier);
            pstmt.executeUpdate();
        }
    }

    // ==========================================
    // --- TRANSAKSI & MUTASI STOK (KOMPLEKS) ---
    // ==========================================

    // Import CartItem di bagian atas file: import com.inventori.app.model.CartItem;

    /**
     * Menyimpan Transaksi Penjualan (Barang Keluar).
     * Menggunakan TRANSACTION MANAGEMENT agar data aman.
     */
    public boolean simpanTransaksiKeluar(String username, String namaPelanggan, List<CartItem> keranjang) {
        PreparedStatement pstmtHeader = null;
        PreparedStatement pstmtDetail = null;
        PreparedStatement pstmtUpdateStok = null;
        
        String sqlHeader = "INSERT INTO TRANSAKSI_KELUAR (tgl_keluar, id_pengguna, nama_pelanggan, total_item, total_bayar) VALUES (CURRENT_DATE, (SELECT id_pengguna FROM PENGGUNA WHERE username=?), ?, ?, ?)";
        String sqlDetail = "INSERT INTO DETAIL_KELUAR (id_keluar, kode_barang, qty_keluar, harga_satuan_jual) VALUES (?, ?, ?, ?)";
        String sqlUpdateStok = "UPDATE BARANG SET stok = stok - ? WHERE kode_barang = ?";

        try {
            // 1. Matikan Auto-Commit (Mulai Transaksi Manual)
            conn.setAutoCommit(false);

            // --- A. SIMPAN HEADER TRANSAKSI ---
            // Hitung total
            int totalItem = 0;
            double totalBayar = 0;
            for (CartItem item : keranjang) {
                totalItem += item.getQty();
                totalBayar += item.getSubtotal();
            }

            pstmtHeader = conn.prepareStatement(sqlHeader, Statement.RETURN_GENERATED_KEYS);
            pstmtHeader.setString(1, username);
            pstmtHeader.setString(2, namaPelanggan);
            pstmtHeader.setInt(3, totalItem);
            pstmtHeader.setDouble(4, totalBayar);
            pstmtHeader.executeUpdate();

            // Ambil ID Transaksi yang baru saja dibuat (Auto Increment)
            int idTransaksi = 0;
            ResultSet rs = pstmtHeader.getGeneratedKeys();
            if (rs.next()) {
                idTransaksi = rs.getInt(1);
            } else {
                throw new SQLException("Gagal mengambil ID Transaksi Keluar.");
            }

            // --- B. SIMPAN DETAIL & UPDATE STOK (Looping) ---
            pstmtDetail = conn.prepareStatement(sqlDetail);
            pstmtUpdateStok = conn.prepareStatement(sqlUpdateStok);

            for (CartItem item : keranjang) {
                // 1. Masukkan ke DETAIL_KELUAR
                pstmtDetail.setInt(1, idTransaksi);
                pstmtDetail.setString(2, item.getKodeBarang());
                pstmtDetail.setInt(3, item.getQty());
                pstmtDetail.setDouble(4, item.getHargaSatuan());
                pstmtDetail.addBatch(); // Tumpuk dulu

                // 2. Kurangi Stok di tabel BARANG
                pstmtUpdateStok.setInt(1, item.getQty());
                pstmtUpdateStok.setString(2, item.getKodeBarang());
                pstmtUpdateStok.addBatch(); // Tumpuk dulu
            }

            // Eksekusi Batch
            pstmtDetail.executeBatch();
            pstmtUpdateStok.executeBatch();

            // --- C. KOMIT (Simpan Permanen) ---
            conn.commit();
            
            // Catat Log (Opsional, bisa dilakukan di luar transaksi)
            // logActivity(username, "CREATE", "Transaksi Penjualan ID: " + idTransaksi, null);
            
            return true; // Sukses

        } catch (SQLException e) {
            // --- D. ROLLBACK (Batalkan Semua jika ada error) ---
            try {
                if (conn != null) conn.rollback();
                System.err.println("Transaksi DIBATALKAN (Rollback): " + e.getMessage());
            } catch (SQLException ex) {
                ex.printStackTrace();
            }
            return false; // Gagal
        } finally {
            // Kembalikan mode ke Auto-Commit dan tutup statement
            try {
                if (conn != null) conn.setAutoCommit(true);
                if (pstmtHeader != null) pstmtHeader.close();
                if (pstmtDetail != null) pstmtDetail.close();
                if (pstmtUpdateStok != null) pstmtUpdateStok.close();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }
}
