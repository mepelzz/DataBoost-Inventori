package com.inventori.app.model;


public class UserModel {
    private String username;
    private String level; 

    public UserModel(String username, String level) {
        this.username = username;
        this.level = level;
    }
    

    public UserModel(String username, String password, String level) {
        this.username = username;
        this.level = level;
    }

    public String getUsername() { return username; }
    public String getLevel() { return level; }

    public boolean isAdmin() {
        return "Admin".equalsIgnoreCase(level); 
    }
}