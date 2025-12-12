package com.inventori.app.view;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

/**
 * Tampilan Loading (Splash Screen) Modern
 */
public class SplashScreen extends JWindow {

    private JProgressBar progressBar;
    private JLabel lblStatus;
    private static final Color PRIMARY_BLUE = new Color(21, 34, 56); 
    private static final Color ACCENT_BLUE = new Color(0, 123, 255);

    public SplashScreen() {
        // Setup Container
        JPanel content = (JPanel) getContentPane();
        content.setBackground(Color.WHITE);
        content.setBorder(BorderFactory.createLineBorder(new Color(200, 200, 200), 1));
        setLayout(new BorderLayout());
        setSize(450, 280);
        setLocationRelativeTo(null); // Tengah layar

        // 1. Bagian Logo / Judul
        JPanel centerPanel = new JPanel();
        centerPanel.setLayout(new BoxLayout(centerPanel, BoxLayout.Y_AXIS));
        centerPanel.setBackground(Color.WHITE);
        centerPanel.setBorder(new EmptyBorder(40, 20, 20, 20));

        JLabel lblLogo = new JLabel("DataBoost");
        lblLogo.setFont(new Font("SansSerif", Font.BOLD, 32));
        lblLogo.setForeground(PRIMARY_BLUE);
        lblLogo.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel lblSub = new JLabel("Sistem Manajemen Inventori");
        lblSub.setFont(new Font("SansSerif", Font.PLAIN, 14));
        lblSub.setForeground(Color.GRAY);
        lblSub.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        // Gambar Loading (GIF) - Opsional, kita pakai teks saja biar simpel
        lblStatus = new JLabel("Memuat modul...");
        lblStatus.setFont(new Font("SansSerif", Font.ITALIC, 12));
        lblStatus.setForeground(Color.GRAY);
        lblStatus.setAlignmentX(Component.CENTER_ALIGNMENT);

        centerPanel.add(lblLogo);
        centerPanel.add(Box.createVerticalStrut(10));
        centerPanel.add(lblSub);
        centerPanel.add(Box.createVerticalGlue());
        centerPanel.add(lblStatus);
        centerPanel.add(Box.createVerticalStrut(20));

        // 2. Progress Bar
        progressBar = new JProgressBar(0, 100);
        progressBar.setForeground(ACCENT_BLUE);
        progressBar.setBackground(new Color(240, 240, 240));
        progressBar.setBorderPainted(false);
        progressBar.setPreferredSize(new Dimension(450, 8));

        add(centerPanel, BorderLayout.CENTER);
        add(progressBar, BorderLayout.SOUTH);
    }

    // Logika Menjalankan Loading (Threading)
    public void startLoading(Runnable onFinished) {
        setVisible(true);
        
        // Menggunakan SwingWorker agar UI tidak "Freeze" saat loading
        SwingWorker<Void, String> worker = new SwingWorker<Void, String>() {
            @Override
            protected Void doInBackground() throws Exception {
                // Simulasi proses loading (0% - 100%)
                for (int i = 0; i <= 100; i++) {
                    Thread.sleep(20); // Kecepatan loading (makin kecil makin cepat)
                    setProgress(i);
                    
                    // Simulasi pesan status berubah
                    if (i == 10) publish("Menghubungkan ke database...");
                    if (i == 40) publish("Memuat data master...");
                    if (i == 70) publish("Menyiapkan dashboard...");
                    if (i == 90) publish("Finalisasi...");
                }
                return null;
            }

            @Override
            protected void process(java.util.List<String> chunks) {
                // Update teks status
                lblStatus.setText(chunks.get(chunks.size() - 1));
            }

            @Override
            protected void done() {
                dispose(); // Tutup Splash Screen
                if (onFinished != null) {
                    onFinished.run(); // <--- INI HARUS DIPANGGIL
                }
            }
        };
        
        // Binding property progress worker ke progress bar
        worker.addPropertyChangeListener(evt -> {
            if ("progress".equals(evt.getPropertyName())) {
                progressBar.setValue((Integer) evt.getNewValue());
            }
        });
        
        worker.execute();
    }
}