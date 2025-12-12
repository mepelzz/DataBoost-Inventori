package com.inventori.app;

import com.inventori.app.controller.ControllerUtama;
import com.formdev.flatlaf.FlatIntelliJLaf; 

import javax.swing.*;


public class MainClass {
    public static void main(String[] args) {
        try {
            FlatIntelliJLaf.setup(); 
        } catch (Exception ex) {
            System.err.println("Gagal menginisialisasi FlatLaf: " + ex);
        }
        
        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame();
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            
            ControllerUtama controller = new ControllerUtama(frame);
            controller.startApp();
        });
    }
}