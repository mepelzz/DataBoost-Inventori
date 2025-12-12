package com.inventori.app.model;

public class CartItem {
    private String kodeBarang;
    private String namaBarang;
    private double hargaSatuan;
    private int qty;
    private double subtotal;

    public CartItem(String kodeBarang, String namaBarang, double hargaSatuan, int qty) {
        this.kodeBarang = kodeBarang;
        this.namaBarang = namaBarang;
        this.hargaSatuan = hargaSatuan;
        this.qty = qty;
        this.subtotal = hargaSatuan * qty;
    }

    // Getter
    public String getKodeBarang() { return kodeBarang; }
    public String getNamaBarang() { return namaBarang; }
    public double getHargaSatuan() { return hargaSatuan; }
    public int getQty() { return qty; }
    public double getSubtotal() { return subtotal; }
    
    // Setter (misal mau edit qty)
    public void setQty(int qty) {
        this.qty = qty;
        this.subtotal = this.hargaSatuan * qty;
    }
}