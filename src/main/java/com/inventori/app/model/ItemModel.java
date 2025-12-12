package com.inventori.app.model;


public class ItemModel {
    public String kodeBarang; 
    public String namaBarang;
    public String kategori;
    public int stok;
    public double hargaBeli;
    public double hargaJual;

    public ItemModel(String kodeBarang, String namaBarang, String kategori, int stok, double hargaBeli, double hargaJual) {
        this.kodeBarang = kodeBarang;
        this.namaBarang = namaBarang;
        this.kategori = kategori;
        this.stok = stok;
        this.hargaBeli = hargaBeli;
        this.hargaJual = hargaJual;
    }
}