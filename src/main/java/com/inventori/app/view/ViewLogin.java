package com.inventori.app.view;

import com.inventori.app.controller.ControllerUtama;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

/**
 * ViewLogin (Modern UI Version) - Fixed Structure
 */
public class ViewLogin {
    private ControllerUtama controller;
    private JPanel mainPanel;
    private JTextField txtUsername;
    private JPasswordField txtPassword;
    private JButton btnLogin;

    // Warna Tema
    private static final Color PRIMARY_COLOR = new Color(21, 34, 56);   
    private static final Color ACCENT_COLOR = new Color(0, 123, 255);   
    private static final Color TEXT_COLOR = new Color(60, 60, 60);      
    private static final Color BG_COLOR = new Color(240, 242, 245);     

    public ViewLogin(ControllerUtama controller) {
        this.controller = controller;
        initModernUI();
    }

    private void initModernUI() {
        // 1. Main Container
        mainPanel = new JPanel(new GridBagLayout());
        mainPanel.setBackground(BG_COLOR);

        // 2. Card Panel
        JPanel cardPanel = new JPanel();
        cardPanel.setLayout(new BoxLayout(cardPanel, BoxLayout.Y_AXIS));
        cardPanel.setBackground(Color.WHITE);
        cardPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(220, 220, 220), 1),
            new EmptyBorder(40, 50, 40, 50)
        ));
        
        // --- ISI CARD ---
        JLabel lblTitle = new JLabel("DataBoost");
        lblTitle.setFont(new Font("SansSerif", Font.BOLD, 28));
        lblTitle.setForeground(PRIMARY_COLOR);
        lblTitle.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel lblSubtitle = new JLabel("Sistem Manajemen Inventori");
        lblSubtitle.setFont(new Font("SansSerif", Font.PLAIN, 14));
        lblSubtitle.setForeground(Color.GRAY);
        lblSubtitle.setAlignmentX(Component.CENTER_ALIGNMENT);

        // Form Inputs
        JLabel lblUser = new JLabel("Username");
        lblUser.setFont(new Font("SansSerif", Font.BOLD, 12));
        lblUser.setForeground(TEXT_COLOR);
        lblUser.setAlignmentX(Component.LEFT_ALIGNMENT);

        txtUsername = createStyledTextField();
        
        JLabel lblPass = new JLabel("Password");
        lblPass.setFont(new Font("SansSerif", Font.BOLD, 12));
        lblPass.setForeground(TEXT_COLOR);
        lblPass.setAlignmentX(Component.LEFT_ALIGNMENT);

        txtPassword = createStyledPasswordField();

        // Tombol Login
        btnLogin = new JButton("MASUK");
        btnLogin.setFont(new Font("SansSerif", Font.BOLD, 14));
        btnLogin.setForeground(Color.WHITE);
        btnLogin.setBackground(ACCENT_COLOR);
        btnLogin.setFocusPainted(false);
        btnLogin.setBorderPainted(false);
        btnLogin.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnLogin.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        Dimension fieldSize = new Dimension(300, 40);
        txtUsername.setMaximumSize(fieldSize);
        txtPassword.setMaximumSize(fieldSize);
        btnLogin.setMaximumSize(new Dimension(300, 45));

        btnLogin.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) { btnLogin.setBackground(ACCENT_COLOR.darker()); }
            public void mouseExited(MouseEvent e) { btnLogin.setBackground(ACCENT_COLOR); }
        });

        btnLogin.addActionListener(e -> performLogin());
        txtPassword.addActionListener(e -> performLogin());

        // Menyusun Komponen
        cardPanel.add(lblTitle);
        cardPanel.add(Box.createVerticalStrut(5));
        cardPanel.add(lblSubtitle);
        cardPanel.add(Box.createVerticalStrut(30));
        
        JPanel pnlUser = new JPanel(new BorderLayout()); pnlUser.setBackground(Color.WHITE);
        pnlUser.add(lblUser, BorderLayout.WEST); pnlUser.setMaximumSize(new Dimension(300, 20));
        cardPanel.add(pnlUser);
        
        cardPanel.add(Box.createVerticalStrut(5));
        cardPanel.add(txtUsername);
        cardPanel.add(Box.createVerticalStrut(15));
        
        JPanel pnlPass = new JPanel(new BorderLayout()); pnlPass.setBackground(Color.WHITE);
        pnlPass.add(lblPass, BorderLayout.WEST); pnlPass.setMaximumSize(new Dimension(300, 20));
        cardPanel.add(pnlPass);
        
        cardPanel.add(Box.createVerticalStrut(5));
        cardPanel.add(txtPassword);
        cardPanel.add(Box.createVerticalStrut(30));
        cardPanel.add(btnLogin);
        
        JLabel lblFooter = new JLabel("© 2025 DataBoost Inc.");
        lblFooter.setFont(new Font("SansSerif", Font.PLAIN, 10));
        lblFooter.setForeground(Color.LIGHT_GRAY);
        lblFooter.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        cardPanel.add(Box.createVerticalStrut(20));
        cardPanel.add(lblFooter);

        mainPanel.add(cardPanel);
    }

    private JTextField createStyledTextField() {
        JTextField field = new JTextField();
        field.setFont(new Font("SansSerif", Font.PLAIN, 14));
        field.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(200, 200, 200)), 
            BorderFactory.createEmptyBorder(5, 10, 5, 10)
        ));
        return field;
    }

    private JPasswordField createStyledPasswordField() {
        JPasswordField field = new JPasswordField();
        field.setFont(new Font("SansSerif", Font.PLAIN, 14));
        field.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(200, 200, 200)), 
            BorderFactory.createEmptyBorder(5, 10, 5, 10)
        ));
        return field;
    }

    // [PERBAIKAN UTAMA ADA DI SINI]
    private void performLogin() {
        String username = txtUsername.getText();
        String password = new String(txtPassword.getPassword());

        // 1. Validasi Input Kosong
        if (username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(mainPanel, "Username dan Password harus diisi!", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }

        // 2. Cek Login
        boolean loginSuccess = controller.checkLogin(username, password); 

        if (loginSuccess) {
            // Tutup Jendela Login
            SwingUtilities.getWindowAncestor(mainPanel).dispose();
            
            // Tampilkan Splash Screen
            SplashScreen splash = new SplashScreen();
            splash.startLoading(() -> {
                // Aksi setelah loading selesai
                controller.loginSuccessSequence(username); 
            });
            
        } else {
             JOptionPane.showMessageDialog(mainPanel, "Username atau Password salah.", "Gagal Login", JOptionPane.ERROR_MESSAGE);
        }
    }

    public JPanel getPanel() {
        return mainPanel;
    }
}