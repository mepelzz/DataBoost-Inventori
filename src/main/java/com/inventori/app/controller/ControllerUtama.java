package com.inventori.app.controller;

import com.inventori.app.model.DatabaseManager;
import com.inventori.app.model.ItemModel;
import com.inventori.app.model.UserModel;
import com.inventori.app.model.HistoryModel;
import com.inventori.app.model.SupplierModel; // [BARU] Import SupplierModel
import com.inventori.app.view.ViewLogin;
import com.inventori.app.view.ViewMainAndPanels;
import com.inventori.app.model.CartItem;
import javax.swing.*;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;
import java.util.ArrayList; // Pastikan ArrayList diimport


public class ControllerUtama {
    private DatabaseManager db;
    private JFrame mainFrame;
    private UserModel loggedInUser; 

    public ControllerUtama(JFrame frame) {
        this.mainFrame = frame;
        this.db = new DatabaseManager();
    }

    public void startApp() {
        showLogin();
    }

    public void showLogin() {
        mainFrame.setContentPane(new ViewLogin(this).getPanel()); 
        mainFrame.setTitle("Sistem Informasi Inventori - Login");
        mainFrame.pack();
        mainFrame.setLocationRelativeTo(null); 
        mainFrame.setVisible(true);
    }

    public void handleLogin(String username, String password) {
        UserModel user = db.authenticate(username, password);
        if (user != null) {
            this.loggedInUser = user;
            showMainView();
        } else {
            JOptionPane.showMessageDialog(mainFrame, "Username atau Password salah.", "Gagal Login", JOptionPane.ERROR_MESSAGE);
        }
    }

    public void showMainView() {
        
        ViewMainAndPanels mainView = new ViewMainAndPanels(this, loggedInUser); 
        mainFrame.setContentPane(mainView.getPanel());
        mainFrame.setTitle("Sistem Informasi Inventori - " + loggedInUser.getUsername() + " (" + loggedInUser.getLevel() + ")");
        mainFrame.setMinimumSize(new Dimension(1000, 700)); 
        mainFrame.pack();
        mainFrame.setLocationRelativeTo(null);
        mainFrame.setVisible(true);
    }

    public void handleLogout() {
        loggedInUser = null;
        showLogin();
    }
    
    // --- ITEM / BARANG METHODS ---
    
    public List<ItemModel> getAllItems() { 
        return db.getItems();
    }

    public UserModel getLoggedInUser() { 
        return loggedInUser;
    }
    
    public List<String> getAllCategories() {
        return db.getAllCategories();
    }

    public List<UserModel> getAllUsers() {
        try {
            return db.getAllUsers();
        } catch (UnsupportedOperationException e) {
            return List.of(
                new UserModel("admin", "admin", "Admin"),
                new UserModel("operator", "pass", "Operator")
            );
        }
    }

    public void saveItem(ItemModel item) throws SQLException { 
        db.saveItem(item, loggedInUser.getUsername());        
    }

    public void deleteItem(String kodeBarang) throws SQLException {
        if (!loggedInUser.isAdmin()) throw new SQLException("Akses Ditolak. Hanya Admin yang dapat menghapus data.");
        db.deleteItem(kodeBarang, loggedInUser.getUsername());       
    }

    // --- SUPPLIER METHODS (BARU) ---

    public List<SupplierModel> getAllSuppliers() {
        // Memanggil metode di DatabaseManager (Pastikan metode ini ada di DatabaseManager)
        return db.getAllSuppliers();
    }

    public void saveSupplier(SupplierModel supplier) throws SQLException {        
        db.saveSupplier(supplier);
        
        // Catat Log Aktivitas manual karena di DatabaseManager.saveSupplier mungkin belum ada log otomatis
        String actionType = (supplier.getIdSupplier() == 0) ? "CREATE" : "UPDATE";
        String desc = (supplier.getIdSupplier() == 0) ? "Menambah Supplier: " : "Mengubah Supplier: ";
        logActivity(actionType, desc + supplier.getNamaSupplier(), null);
    }

    public void deleteSupplier(int idSupplier) throws SQLException {
        if (!loggedInUser.isAdmin()) throw new SQLException("Akses Ditolak. Hanya Admin yang dapat menghapus supplier.");
        
        db.deleteSupplier(idSupplier);
        
        // Catat Log Aktivitas
        logActivity("DELETE", "Menghapus Supplier ID: " + idSupplier, null);
    }

    // --- LOGGING & HISTORY ---

    public void logActivity(String tipeAksi, String activity, String kodeBarang) {
        if (loggedInUser == null) return;
        
        try {
            db.logActivity(loggedInUser.getUsername(), tipeAksi, activity, kodeBarang);
            System.out.println("[LOG: " + loggedInUser.getUsername() + "] " + activity);
        } catch (Exception e) {
            System.err.println("Gagal mencatat log aktivitas: " + e.getMessage());
        }
    }

    public void clearAllHistory() {
        // 1. Cek Keamanan: Hanya Admin yang boleh
        if (!loggedInUser.isAdmin()) {
            JOptionPane.showMessageDialog(mainFrame, "Akses Ditolak. Hanya Admin yang dapat menghapus riwayat.", "Akses Ditolak", JOptionPane.WARNING_MESSAGE);
            return;
        }

        // 2. Eksekusi
        try {
            db.clearAllLogs();
            
            // 3. Catat Log Baru (Jejak bahwa log baru saja dihapus)
            // Ini penting agar tindakan penghapusan tidak anonim.
            logActivity("DELETE", "MEMBERSIHKAN SELURUH RIWAYAT AKTIVITAS", null);
            
        } catch (SQLException e) {
            System.err.println("Gagal menghapus riwayat: " + e.getMessage());
            JOptionPane.showMessageDialog(mainFrame, "Gagal menghapus riwayat: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    public List<HistoryModel> getAllHistory(String filterUser) {
        try {
            return db.getHistory(filterUser); 
        } catch (Exception e) {
            System.err.println("Gagal mengambil data riwayat dari database: " + e.getMessage());
            e.printStackTrace();
            return new ArrayList<>(); 
        }
    }

    public void deleteSingleLog(int idLog) {
        // 1. Cek Validasi
        if (!loggedInUser.isAdmin()) {
            JOptionPane.showMessageDialog(mainFrame, "Akses Ditolak.", "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }

        // 2. Eksekusi Hapus
        try {
            db.deleteLog(idLog);
            // Opsi: Anda bisa mencatat log bahwa admin menghapus log tertentu, 
            // tapi itu bisa jadi rekursif (log menghapus log). Jadi kita skip saja.
        } catch (SQLException e) {
            System.err.println("Gagal menghapus log ID " + idLog + ": " + e.getMessage());
            JOptionPane.showMessageDialog(mainFrame, "Gagal hapus: " + e.getMessage());
        }
    }

    // --- TRANSAKSI METHODS ---
    
    public boolean prosesTransaksiKeluar(String namaPelanggan, List<CartItem> keranjang) {
        if (keranjang.isEmpty()) {
            JOptionPane.showMessageDialog(mainFrame, "Keranjang belanja masih kosong!", "Error", JOptionPane.ERROR_MESSAGE);
            return false;
        }
        
        // Panggil DatabaseManager
        boolean sukses = db.simpanTransaksiKeluar(loggedInUser.getUsername(), namaPelanggan, keranjang);
        
        if (sukses) {
            // Log manual di sini (karena di DB manager kita matikan auto-commit, lebih aman log di luar)
            logActivity("CREATE", "Transaksi Penjualan untuk: " + namaPelanggan, null);
            return true;
        } else {
            JOptionPane.showMessageDialog(mainFrame, "Gagal memproses transaksi. Stok mungkin tidak cukup atau error database.", "Gagal", JOptionPane.ERROR_MESSAGE);
            return false;
        }
    }    

    // [METODE BARU] Cek Login saja tanpa pindah halaman
    public boolean checkLogin(String username, String password) {
        UserModel user = db.authenticate(username, password);
        if (user != null) {
            this.loggedInUser = user; // Simpan user di memori
            return true;
        }
        return false;
    }

    // [METODE BARU] Dipanggil setelah Splash Screen selesai
    // Di ControllerUtama.java

    public void loginSuccessSequence(String username) {
        // Pastikan ini ada dan dijalankan di Event Dispatch Thread (EDT)
        SwingUtilities.invokeLater(() -> {
            logActivity("LOGIN", "Pengguna Login ke Sistem", null);
            showMainView(); // <--- INI KUNCI UTAMANYA
        });
    }
}