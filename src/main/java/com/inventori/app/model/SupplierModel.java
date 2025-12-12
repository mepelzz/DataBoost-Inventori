package com.inventori.app.model;

public class SupplierModel {

    private int idSupplier;
    private String namaSupplier;
    private String alamatSupplier;
    private String teleponSupplier;

    // === Constructor Kosong (dibutuhkan DatabaseManager) ===
    public SupplierModel() {}

    // === Constructor lengkap (opsional) ===
    public SupplierModel(int idSupplier, String namaSupplier, String alamatSupplier, String teleponSupplier) {
        this.idSupplier = idSupplier;
        this.namaSupplier = namaSupplier;
        this.alamatSupplier = alamatSupplier;
        this.teleponSupplier = teleponSupplier;
    }

    // === Getter & Setter ===
    public int getIdSupplier() {
        return idSupplier;
    }

    public void setIdSupplier(int idSupplier) {
        this.idSupplier = idSupplier;
    }

    public String getNamaSupplier() {
        return namaSupplier;
    }

    public void setNamaSupplier(String namaSupplier) {
        this.namaSupplier = namaSupplier;
    }

    public String getAlamatSupplier() {
        return alamatSupplier;
    }

    public void setAlamatSupplier(String alamatSupplier) {
        this.alamatSupplier = alamatSupplier;
    }

    public String getTeleponSupplier() {
        return teleponSupplier;
    }

    public void setTeleponSupplier(String teleponSupplier) {
        this.teleponSupplier = teleponSupplier;
    }
    // Alias agar kompatibel dengan ViewMainAndPanels
public String getAlamat() {
    return alamatSupplier;
}

public String getTelepon() {
    return teleponSupplier;
}

}
