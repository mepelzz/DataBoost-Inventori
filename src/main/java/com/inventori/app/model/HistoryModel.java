package com.inventori.app.model;

import java.util.Date;

public class HistoryModel {
    public int id;
    public Date timestamp;
    public String username;
    public String tipeAksi; // [BARU] Tambahan kolom
    public String activity;

    public HistoryModel(int id, Date timestamp, String username, String tipeAksi, String activity) {
        this.id = id;
        this.timestamp = timestamp;
        this.username = username;
        this.tipeAksi = tipeAksi;
        this.activity = activity;
    }
}