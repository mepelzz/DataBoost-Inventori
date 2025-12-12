package com.inventori.app.view;

import com.inventori.app.controller.ControllerUtama;
import com.inventori.app.model.CartItem;
import com.inventori.app.model.HistoryModel;
import com.inventori.app.model.ItemModel;
import com.inventori.app.model.SupplierModel;
import com.inventori.app.model.UserModel;

// Import JFreeChart
import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.labels.StandardPieSectionLabelGenerator;
import org.jfree.chart.plot.PlotOrientation;
import org.jfree.chart.plot.RingPlot;
import org.jfree.data.category.DefaultCategoryDataset;
import org.jfree.data.general.DefaultPieDataset;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.TitledBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.FileWriter;
import java.io.IOException;
import java.sql.SQLException;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;

public class ViewMainAndPanels {
    private JPanel mainPanel;
    private JPanel contentPanel;
    private CardLayout cardLayout;
    private ControllerUtama controller;
    private UserModel user;

    // --- Components untuk Theme Access ---
    private JPanel sidebarPanel;
    private JPanel headerPanel;
    private JLabel lblTitle;
    private JButton btnDarkMode;
    private boolean isDarkMode = false;

    private static final String CARD_DASHBOARD = "Dashboard";
    private static final String CARD_MASTER_DATA = "MasterData";
    private static final String CARD_HISTORY = "History";
    private static final String CARD_SUPPLIER = "Supplier";
    private static final String CARD_TRANSACTION = "Transaksi";

    // Warna Default (Light)
    private static final Color PRIMARY_BLUE = new Color(21, 34, 56);
    private static final Color ACCENT_BLUE = new Color(0, 123, 255);
    private static final Color LIGHT_BG = new Color(245, 245, 250);
    private static final Color WHITE = Color.WHITE;

    // Warna Dark Mode
    private static final Color DARK_BG_MAIN = new Color(30, 30, 30);
    private static final Color DARK_BG_PANEL = new Color(45, 45, 45);
    private static final Color DARK_TEXT = new Color(220, 220, 220);

    public ViewMainAndPanels(ControllerUtama controller, UserModel user) {
        this.controller = controller;
        this.user = user;
        initComponents();
        setupLayout();
    }

    // ==========================================
    // UTILITIES: ANIMATION & STYLING
    // ==========================================

    private void showToast(String message, JPanel parentPanel) {
        JWindow window = new JWindow();
        window.setBackground(new Color(0, 0, 0, 0));

        JPanel panel = new JPanel();
        panel.setBackground(new Color(50, 50, 50, 220));
        panel.setBorder(new EmptyBorder(10, 20, 10, 20));

        JLabel label = new JLabel(message);
        label.setForeground(Color.WHITE);
        label.setFont(new Font("SansSerif", Font.BOLD, 14));
        panel.add(label);

        window.add(panel);
        window.pack();

        if (parentPanel.isShowing()) {
            Point loc = parentPanel.getLocationOnScreen();
            int x = loc.x + (parentPanel.getWidth() - window.getWidth()) / 2;
            int y = loc.y + parentPanel.getHeight() - 100;
            window.setLocation(x, y);

            window.setVisible(true);

            Timer timer = new Timer(2000, e -> {
                window.setVisible(false);
                window.dispose();
            });
            timer.setRepeats(false);
            timer.start();
        }
    }

    private void styleButton(JButton btn, Color bgColor) {
        btn.setBackground(bgColor);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setFont(new Font("SansSerif", Font.BOLD, 12));
        btn.setBorder(new EmptyBorder(10, 20, 10, 20));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        AnimationUtil.addSmoothHover(btn, bgColor, bgColor.brighter());
    }

    private void styleTable(JTable table) {
        table.setRowHeight(30);
        table.setShowVerticalLines(false);
        table.setIntercellSpacing(new Dimension(0, 0));
        table.setSelectionBackground(new Color(232, 242, 255));
        table.setSelectionForeground(Color.BLACK);
        table.setFont(new Font("SansSerif", Font.PLAIN, 14));
        table.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 13));
        table.getTableHeader().setBackground(new Color(240, 240, 240));
        table.getTableHeader().setForeground(Color.DARK_GRAY);
        table.getTableHeader().setPreferredSize(new Dimension(0, 40));
    }

    // ==========================================
    // MAIN INITIALIZATION
    // ==========================================

    private void initComponents() {
        mainPanel = new JPanel(new BorderLayout());
        cardLayout = new CardLayout();
        contentPanel = new JPanel(cardLayout);

        List<String> categoriesList = controller.getAllCategories();
        String[] categoriesArray = categoriesList.toArray(new String[0]);

        DashboardPanel dashboardPanel = new DashboardPanel(controller);
        HistoryPanel historyPanel = new HistoryPanel(controller);
        DataManagementPanel dataPanel = new DataManagementPanel(controller, categoriesArray, historyPanel);
        SupplierManagementPanel supplierPanel = new SupplierManagementPanel(controller);
        TransactionPanel transactionPanel = new TransactionPanel(controller, dataPanel, dashboardPanel);

        contentPanel.add(dashboardPanel, CARD_DASHBOARD);
        contentPanel.add(transactionPanel, CARD_TRANSACTION);
        contentPanel.add(dataPanel, CARD_MASTER_DATA);
        contentPanel.add(historyPanel, CARD_HISTORY);
        contentPanel.add(supplierPanel, CARD_SUPPLIER);

        headerPanel = createHeader();
        sidebarPanel = createSidebar(dashboardPanel, dataPanel, historyPanel, supplierPanel, transactionPanel);

        mainPanel.add(headerPanel, BorderLayout.NORTH);
        mainPanel.add(sidebarPanel, BorderLayout.WEST);
        mainPanel.add(contentPanel, BorderLayout.CENTER);

        cardLayout.show(contentPanel, CARD_DASHBOARD);

        SwingUtilities.invokeLater(dashboardPanel::refreshData);
    }

    private JPanel createHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBorder(new EmptyBorder(10, 20, 10, 20));
        header.setBackground(Color.WHITE);

        lblTitle = new JLabel("DataBoost Inventori", SwingConstants.LEFT);
        lblTitle.setFont(new Font("SansSerif", Font.BOLD, 18));
        lblTitle.setForeground(Color.BLACK);

        btnDarkMode = new JButton("🌙 Dark Mode");
        btnDarkMode.setFocusPainted(false);
        btnDarkMode.setBackground(new Color(240, 240, 240));
        btnDarkMode.setForeground(Color.BLACK);
        btnDarkMode.setBorder(new EmptyBorder(8, 15, 8, 15));
        btnDarkMode.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        btnDarkMode.addActionListener(e -> toggleDarkMode());

        header.add(lblTitle, BorderLayout.WEST);
        header.add(btnDarkMode, BorderLayout.EAST);
        return header;
    }

    private JPanel createSidebar(DashboardPanel dashboardPanel, DataManagementPanel dataPanel, HistoryPanel historyPanel, SupplierManagementPanel supplierPanel, TransactionPanel transactionPanel) {
        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setPreferredSize(new Dimension(220, 700));
        sidebar.setBackground(PRIMARY_BLUE);
        sidebar.setBorder(BorderFactory.createMatteBorder(0, 0, 0, 1, PRIMARY_BLUE.darker()));

        JLabel lblLogo = new JLabel("INVENTORI APP", SwingConstants.CENTER);
        lblLogo.setFont(new Font("SansSerif", Font.BOLD, 20));
        lblLogo.setForeground(Color.WHITE);
        lblLogo.setBorder(new EmptyBorder(30, 10, 30, 10));
        lblLogo.setAlignmentX(Component.CENTER_ALIGNMENT);

        JButton btnDashboard = createSidebarButton("Dashboard", "/icons/dashboard.png");
        JButton btnTransaction = createSidebarButton("Transaksi", "/icons/transaksi.png");
        JButton btnMasterData = createSidebarButton("Data Inventori", "/icons/box.png");
        JButton btnSupplier = createSidebarButton("Supplier", "/icons/truck.png");
        JButton btnHistory = createSidebarButton("History Aktivitas", "/icons/history.png");

        btnDashboard.addActionListener(e -> { cardLayout.show(contentPanel, CARD_DASHBOARD); dashboardPanel.refreshData(); });
        btnTransaction.addActionListener(e -> { cardLayout.show(contentPanel, CARD_TRANSACTION); transactionPanel.refreshData(); });
        btnMasterData.addActionListener(e -> { cardLayout.show(contentPanel, CARD_MASTER_DATA); dataPanel.refreshData(); });
        btnSupplier.addActionListener(e -> { cardLayout.show(contentPanel, CARD_SUPPLIER); supplierPanel.refreshData(); });
        btnHistory.addActionListener(e -> { cardLayout.show(contentPanel, CARD_HISTORY); historyPanel.refreshData(); });

        sidebar.add(lblLogo);
        sidebar.add(Box.createVerticalStrut(10));
        sidebar.add(btnDashboard);
        sidebar.add(btnTransaction);
        sidebar.add(btnMasterData);
        sidebar.add(btnSupplier);
        sidebar.add(btnHistory);

        sidebar.add(Box.createVerticalGlue());

        JButton btnLogout = new JButton(" Logout");
        btnLogout.setIcon(loadResizedIcon("/icons/logout.png"));
        btnLogout.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnLogout.setMaximumSize(new Dimension(Integer.MAX_VALUE, 45));
        btnLogout.setFocusPainted(false);
        btnLogout.setForeground(Color.WHITE);
        btnLogout.setBackground(new Color(220, 53, 69));
        btnLogout.setFont(new Font("SansSerif", Font.BOLD, 14));
        btnLogout.setBorder(new EmptyBorder(10, 20, 10, 10));
        btnLogout.setCursor(new Cursor(Cursor.HAND_CURSOR));
        AnimationUtil.addSmoothHover(btnLogout, new Color(220, 53, 69), new Color(200, 40, 50));
        
        btnLogout.addActionListener(e -> controller.handleLogout());
        sidebar.add(btnLogout);

        JLabel lblUserStatus = new JLabel("User: " + user.getUsername(), SwingConstants.CENTER);
        lblUserStatus.setFont(new Font("SansSerif", Font.PLAIN, 12));
        lblUserStatus.setForeground(Color.LIGHT_GRAY);
        lblUserStatus.setBorder(new EmptyBorder(10, 10, 10, 10));
        lblUserStatus.setAlignmentX(Component.CENTER_ALIGNMENT);
        sidebar.add(lblUserStatus);

        return sidebar;
    }

    private void toggleDarkMode() {
        isDarkMode = !isDarkMode;
        
        if (isDarkMode) {
            btnDarkMode.setText("☀️ Light Mode");
            btnDarkMode.setBackground(new Color(60, 60, 60));
            btnDarkMode.setForeground(Color.WHITE);
            headerPanel.setBackground(DARK_BG_MAIN);
            lblTitle.setForeground(Color.WHITE);
            contentPanel.setBackground(DARK_BG_MAIN);
        } else {
            btnDarkMode.setText("🌙 Dark Mode");
            btnDarkMode.setBackground(new Color(240, 240, 240));
            btnDarkMode.setForeground(Color.BLACK);
            headerPanel.setBackground(Color.WHITE);
            lblTitle.setForeground(Color.BLACK);
            contentPanel.setBackground(LIGHT_BG);
        }
        
        SwingUtilities.updateComponentTreeUI(headerPanel);
    }

    private ImageIcon loadResizedIcon(String path) {
        try {
            java.net.URL imgURL = getClass().getResource(path);
            if (imgURL != null) {
                ImageIcon icon = new ImageIcon(imgURL);
                Image img = icon.getImage();
                Image newImg = img.getScaledInstance(20, 20, Image.SCALE_SMOOTH);
                return new ImageIcon(newImg);
            }
            return null;
        } catch (Exception e) {
            return null;
        }
    }

    private JButton createSidebarButton(String text, String iconPath) {
        JButton button = new JButton(text);
        if (iconPath != null) {
            button.setIcon(loadResizedIcon(iconPath));
        }
        button.setAlignmentX(Component.LEFT_ALIGNMENT);
        button.setMaximumSize(new Dimension(Integer.MAX_VALUE, 45));
        button.setMinimumSize(new Dimension(180, 45));
        button.setFocusPainted(false);
        button.setHorizontalAlignment(SwingConstants.LEFT);
        button.setIconTextGap(15);
        button.setBorder(new EmptyBorder(10, 20, 10, 10));
        button.setForeground(Color.WHITE);
        button.setBackground(PRIMARY_BLUE);
        button.setFont(new Font("SansSerif", Font.PLAIN, 14));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        AnimationUtil.addSmoothHover(button, PRIMARY_BLUE, ACCENT_BLUE.darker());
        
        return button;
    }

    private void setupLayout() {
        mainPanel.setPreferredSize(new Dimension(1000, 700));
    }

    public JPanel getPanel() {
        return mainPanel;
    }

// ==========================================
    // --- DASHBOARD PANEL (ALL-IN-ONE SLIDER) ---
    // ==========================================
    class DashboardPanel extends JPanel {
        private ControllerUtama controller;
        private JLabel lblTotalItemVal, lblTotalStokVal, lblTotalAsetVal, lblCriticalVal;
        
        // --- COMPONENTS SLIDER ---
        private CardLayout mainCardLayout;
        private JPanel mainSliderPanel;
        private JButton btnShowBar, btnShowPie, btnShowTables; // 3 Tombol Navigasi

        // --- COMPONENTS CONTENT ---
        private ChartPanel chartPanel, pieChartPanel;
        private DefaultTableModel modelCritical, modelTopStock;
        private JTable tableCritical, tableTopStock;
        private List<JComponent> dashboardCards = new ArrayList<>();

        private final Color COL_INFO = new Color(23, 162, 184);
        private final Color COL_SUCCESS = new Color(40, 167, 69);
        private final Color COL_WARN = new Color(255, 193, 7);
        private final Color COL_DANGER = new Color(220, 53, 69);

        public DashboardPanel(ControllerUtama controller) {
            this.controller = controller;
            setLayout(new BorderLayout(20, 20));
            setBorder(new EmptyBorder(20, 20, 20, 20));
            setBackground(new Color(245, 245, 250));
            initComponents();
        }

        private void initComponents() {
            // 1. KARTU STATISTIK (HEADER)
            JPanel cardsPanel = new JPanel(new GridLayout(1, 4, 15, 0));
            cardsPanel.setBackground(new Color(245, 245, 250));
            cardsPanel.setPreferredSize(new Dimension(0, 120));

            lblTotalItemVal = new JLabel("...", SwingConstants.RIGHT);
            lblTotalStokVal = new JLabel("...", SwingConstants.RIGHT);
            lblTotalAsetVal = new JLabel("...", SwingConstants.RIGHT);
            lblCriticalVal = new JLabel("...", SwingConstants.RIGHT);

            JPanel card1 = createCard("Total Produk", lblTotalItemVal, COL_INFO);
            JPanel card2 = createCard("Total Stok Fisik", lblTotalStokVal, COL_SUCCESS);
            JPanel card3 = createCard("Estimasi Aset", lblTotalAsetVal, COL_WARN);
            JPanel card4 = createCard("Stok Kritis", lblCriticalVal, COL_DANGER);

            cardsPanel.add(card1); cardsPanel.add(card2); cardsPanel.add(card3); cardsPanel.add(card4);
            dashboardCards.add(card1); dashboardCards.add(card2); dashboardCards.add(card3); dashboardCards.add(card4);

            add(cardsPanel, BorderLayout.NORTH);

            // 2. CENTER CONTENT (FULL WIDTH SLIDER)
            JPanel centerContainer = new JPanel(new BorderLayout(0, 10));
            centerContainer.setBackground(new Color(245, 245, 250));

            // --- NAVIGASI SLIDER ---
            JPanel navPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
            navPanel.setBackground(new Color(245, 245, 250));
            
            btnShowBar = new JButton("📊 Stok Terendah");
            btnShowPie = new JButton("🍩 Komposisi Kategori");
            btnShowTables = new JButton("📋 Tabel Analisa Stok"); // Tombol Baru

            // Set Style Awal (Bar Aktif)
            styleNavButton(btnShowBar, true);
            styleNavButton(btnShowPie, false);
            styleNavButton(btnShowTables, false);

            // Logic Navigasi
            btnShowBar.addActionListener(e -> {
                mainCardLayout.show(mainSliderPanel, "BAR");
                setActiveButton(btnShowBar);
            });
            btnShowPie.addActionListener(e -> {
                mainCardLayout.show(mainSliderPanel, "PIE");
                setActiveButton(btnShowPie);
            });
            btnShowTables.addActionListener(e -> {
                mainCardLayout.show(mainSliderPanel, "TABLES");
                setActiveButton(btnShowTables);
            });

            navPanel.add(new JLabel("Visualisasi Data:  "));
            navPanel.add(btnShowBar); 
            navPanel.add(Box.createHorizontalStrut(10));
            navPanel.add(btnShowPie);
            navPanel.add(Box.createHorizontalStrut(10));
            navPanel.add(btnShowTables);

            // --- CONTAINER SLIDER ---
            mainCardLayout = new CardLayout();
            mainSliderPanel = new JPanel(mainCardLayout);
            mainSliderPanel.setBorder(createChartBorder());
            mainSliderPanel.setBackground(Color.WHITE);

            // A. SLIDE 1: BAR CHART
            chartPanel = new ChartPanel(createEmptyBarChart());
            chartPanel.setBackground(Color.WHITE);
            
            // B. SLIDE 2: PIE CHART
            pieChartPanel = new ChartPanel(createEmptyPieChart());
            pieChartPanel.setBackground(Color.WHITE);

            // C. SLIDE 3: TABLES (SIDE-BY-SIDE)
            JPanel tablesSlide = new JPanel(new GridLayout(1, 2, 20, 0)); // Kiri-Kanan
            tablesSlide.setBackground(Color.WHITE);
            tablesSlide.setBorder(new EmptyBorder(10, 10, 10, 10));

            // Tabel Kiri: Restock
            JPanel pnlCritical = new JPanel(new BorderLayout());
            pnlCritical.setBorder(BorderFactory.createTitledBorder(
                    BorderFactory.createLineBorder(COL_DANGER), "⚠️ Perlu Restock (Stok < 10)"));
            pnlCritical.setBackground(Color.WHITE);
            
            modelCritical = new DefaultTableModel(new Object[]{"Kode", "Nama", "Sisa", "Harga Beli"}, 0) {
                @Override public boolean isCellEditable(int row, int col) { return false; }
            };
            tableCritical = new JTable(modelCritical);
            styleTable(tableCritical);
            JScrollPane scrollCritical = new JScrollPane(tableCritical);
            scrollCritical.setBorder(BorderFactory.createEmptyBorder());
            pnlCritical.add(scrollCritical);

            // Tabel Kanan: Stok Melimpah
            JPanel pnlOverstock = new JPanel(new BorderLayout());
            pnlOverstock.setBorder(BorderFactory.createTitledBorder(
                    BorderFactory.createLineBorder(COL_INFO), "📦 Stok Melimpah (Top 10)"));
            pnlOverstock.setBackground(Color.WHITE);

            modelTopStock = new DefaultTableModel(new Object[]{"Kode", "Nama", "Total Stok", "Estimasi Aset"}, 0) {
                @Override public boolean isCellEditable(int row, int col) { return false; }
            };
            tableTopStock = new JTable(modelTopStock);
            styleTable(tableTopStock);
            JScrollPane scrollOverstock = new JScrollPane(tableTopStock);
            scrollOverstock.setBorder(BorderFactory.createEmptyBorder());
            pnlOverstock.add(scrollOverstock);

            // Masukkan tabel ke panel slide
            tablesSlide.add(pnlCritical);
            tablesSlide.add(pnlOverstock);

            // Masukkan semua slide ke Main Container
            mainSliderPanel.add(chartPanel, "BAR");
            mainSliderPanel.add(pieChartPanel, "PIE");
            mainSliderPanel.add(tablesSlide, "TABLES");

            // RAKIT UTAMA
            centerContainer.add(navPanel, BorderLayout.NORTH);
            centerContainer.add(mainSliderPanel, BorderLayout.CENTER);

            add(centerContainer, BorderLayout.CENTER);
        }

        // Helper untuk Mengatur Tombol Aktif
        private void setActiveButton(JButton activeBtn) {
            styleNavButton(btnShowBar, false);
            styleNavButton(btnShowPie, false);
            styleNavButton(btnShowTables, false);
            styleNavButton(activeBtn, true);
        }

        private void styleNavButton(JButton btn, boolean isActive) {
            btn.setFocusPainted(false);
            btn.setFont(new Font("SansSerif", isActive ? Font.BOLD : Font.PLAIN, 12));
            btn.setBackground(isActive ? ACCENT_BLUE : Color.WHITE);
            btn.setForeground(isActive ? Color.WHITE : Color.BLACK);
            btn.setBorder(BorderFactory.createLineBorder(ACCENT_BLUE, 1));
            btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
            btn.setPreferredSize(new Dimension(160, 35));
        }

        // ... (Method Helper Lain: createChart, createCard TETAP SAMA) ...
        
        private JFreeChart createEmptyBarChart() {
            return ChartFactory.createBarChart("", "", "", null, PlotOrientation.VERTICAL, false, false, false);
        }

        private JFreeChart createEmptyPieChart() {
            DefaultPieDataset<String> dataset = new DefaultPieDataset<>();
            return ChartFactory.createRingChart("", dataset, false, false, false);
        }

        private javax.swing.border.Border createChartBorder() {
            return BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(new Color(220, 220, 220), 1),
                    new EmptyBorder(10, 10, 10, 10)
            );
        }

        private JPanel createCard(String title, JLabel valueLabel, Color accentColor) {
            JPanel card = new JPanel(new BorderLayout());
            card.setBackground(Color.WHITE);
            card.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(0, 5, 0, 0, accentColor),
                    new EmptyBorder(15, 15, 15, 15)
            ));
            JLabel lblTitle = new JLabel(title.toUpperCase());
            lblTitle.setFont(new Font("SansSerif", Font.BOLD, 11));
            lblTitle.setForeground(Color.GRAY);
            valueLabel.setFont(new Font("SansSerif", Font.BOLD, 24));
            valueLabel.setForeground(Color.DARK_GRAY);
            card.add(lblTitle, BorderLayout.NORTH);
            card.add(valueLabel, BorderLayout.CENTER);
            return card;
        }

        private void updateChart(List<ItemModel> allItems) {
            try {
                DefaultCategoryDataset finalDataset = new DefaultCategoryDataset();
                List<ItemModel> sorted = new ArrayList<>(allItems);
                sorted.sort((a, b) -> Integer.compare(a.stok, b.stok));
                for (int i = 0; i < Math.min(5, sorted.size()); i++) {
                    ItemModel item = sorted.get(i);
                    finalDataset.addValue(item.stok, "Stok", item.namaBarang);
                }
                JFreeChart chart = ChartFactory.createBarChart("Monitoring 5 Stok Terendah", "", "Jumlah Unit", null, PlotOrientation.VERTICAL, false, true, false);
                chart.setBackgroundPaint(Color.WHITE);
                chart.getTitle().setFont(new Font("SansSerif", Font.BOLD, 14));
                org.jfree.chart.plot.CategoryPlot plot = chart.getCategoryPlot();
                plot.setOutlineVisible(false);
                plot.setBackgroundPaint(Color.WHITE);
                plot.setRangeGridlinePaint(new Color(220, 220, 220));
                org.jfree.chart.renderer.category.BarRenderer renderer = (org.jfree.chart.renderer.category.BarRenderer) plot.getRenderer();
                renderer.setSeriesPaint(0, ACCENT_BLUE);
                renderer.setBarPainter(new org.jfree.chart.renderer.category.StandardBarPainter());
                chartPanel.setChart(chart);
                chartPanel.validate();
                AnimationUtil.animateBarChart(chart, finalDataset);
            } catch (Exception e) { System.out.println("Gagal Load Bar Chart"); }
        }

        private void updateRingChart(List<ItemModel> allItems) {
            try {
                DefaultPieDataset<String> dataset = new DefaultPieDataset<>();
                Map<String, Integer> categoryCount = new HashMap<>();
                for (ItemModel item : allItems) categoryCount.put(item.kategori, categoryCount.getOrDefault(item.kategori, 0) + 1);
                for (String cat : categoryCount.keySet()) dataset.setValue(cat, categoryCount.get(cat));
                
                JFreeChart chart = ChartFactory.createRingChart("Komposisi Kategori", dataset, true, true, false);
                chart.setBackgroundPaint(Color.WHITE);
                chart.getTitle().setFont(new Font("SansSerif", Font.BOLD, 14));
                RingPlot plot = (RingPlot) chart.getPlot();
                plot.setSectionDepth(0.30);
                plot.setOutlineVisible(false);
                plot.setShadowPaint(null);
                plot.setSimpleLabels(true);
                plot.setLabelGenerator(new org.jfree.chart.labels.StandardPieSectionLabelGenerator("{0}: {1}", NumberFormat.getNumberInstance(), NumberFormat.getPercentInstance()));
                plot.setLabelFont(new Font("SansSerif", Font.BOLD, 11));
                plot.setLabelBackgroundPaint(new Color(255, 255, 255, 220));
                plot.setLabelOutlinePaint(null);
                plot.setLabelShadowPaint(null);
                pieChartPanel.setChart(chart);
                pieChartPanel.validate();
            } catch (Exception e) { e.printStackTrace(); }
        }

        public void refreshData() {
            setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
            new SwingWorker<List<ItemModel>, Void>() {
                @Override
                protected List<ItemModel> doInBackground() throws Exception {
                    return controller.getAllItems();
                }

                @Override
                protected void done() {
                    try {
                        List<ItemModel> allItems = get();
                        if (allItems == null) allItems = new ArrayList<>();

                        int totalItems = allItems.size();
                        int totalStok = 0;
                        double totalAset = 0;
                        List<ItemModel> criticalItems = new ArrayList<>();
                        for (ItemModel item : allItems) {
                            totalStok += item.stok;
                            totalAset += (item.stok * item.hargaBeli);
                            if (item.stok < 10) criticalItems.add(item);
                        }
                        NumberFormat fmt = NumberFormat.getInstance(new Locale("id", "ID"));
                        NumberFormat currFmt = NumberFormat.getCurrencyInstance(new Locale("id", "ID"));
                        lblTotalItemVal.setText(fmt.format(totalItems));
                        lblTotalStokVal.setText(fmt.format(totalStok) + " Unit");
                        lblTotalAsetVal.setText(currFmt.format(totalAset));
                        lblCriticalVal.setText(fmt.format(criticalItems.size()) + " Item");

                        // Update Table Stok Kritis
                        modelCritical.setRowCount(0);
                        criticalItems.sort((a, b) -> Integer.compare(a.stok, b.stok));
                        for (ItemModel item : criticalItems) {
                            modelCritical.addRow(new Object[]{
                                item.kodeBarang, item.namaBarang, item.stok, currFmt.format(item.hargaBeli)
                            });
                        }

                        // Update Table Stok Melimpah
                        modelTopStock.setRowCount(0);
                        List<ItemModel> topStockItems = new ArrayList<>(allItems);
                        topStockItems.sort((a, b) -> Integer.compare(b.stok, a.stok)); 
                        for (int i = 0; i < Math.min(10, topStockItems.size()); i++) {
                            ItemModel item = topStockItems.get(i);
                            double estimasi = item.stok * item.hargaBeli;
                            modelTopStock.addRow(new Object[]{
                                item.kodeBarang, item.namaBarang, item.stok, currFmt.format(estimasi)
                            });
                        }

                        updateChart(allItems);
                        updateRingChart(allItems);

                        if (isShowing()) AnimationUtil.staggeredShow(dashboardCards, 150);

                    } catch (Exception e) { e.printStackTrace(); } 
                    finally { setCursor(Cursor.getDefaultCursor()); }
                }
            }.execute();
        }
    }

    // ==========================================
    // --- DATA MANAGEMENT PANEL ---
    // ==========================================
    class DataManagementPanel extends JPanel {
        private ControllerUtama controller;
        private JTable itemTable;
        private DefaultTableModel tableModel;
        private JTextField txtKodeBarang, txtNamaBarang, txtStok, txtHargaBeli, txtHargaJual, txtSearch;
        private JComboBox<String> cmbKategori, cmbFilterKategori;
        private JButton btnSave, btnDelete, btnCancel, btnExport, btnSearch;
        private String selectedItemKode = null;
        private String[] categories;
        private HistoryPanel historyPanel;

        public DataManagementPanel(ControllerUtama controller, String[] categories, HistoryPanel historyPanel) {
            this.controller = controller;
            this.categories = categories;
            this.historyPanel = historyPanel;
            setLayout(new BorderLayout(10, 10));
            setBorder(new EmptyBorder(20, 20, 20, 20));
            initComponents();
            refreshData();
            setAccess();
        }

        private void initComponents() {
            tableModel = new DefaultTableModel(new Object[]{"Kode Barang", "Nama Barang", "Kategori", "Stok", "Harga Jual"}, 0) {
                @Override public boolean isCellEditable(int row, int column) { return false; }
            };
            itemTable = new JTable(tableModel);
            styleTable(itemTable);
            itemTable.setAutoCreateRowSorter(true);
            itemTable.getSelectionModel().addListSelectionListener(e -> {
                if (!e.getValueIsAdjusting() && itemTable.getSelectedRow() != -1) loadSelectedItem();
            });

            TitledBorder formTitle = BorderFactory.createTitledBorder("Detail & Aksi Data Barang");
            formTitle.setTitleFont(new Font("SansSerif", Font.BOLD, 14));
            JPanel formPanel = new JPanel(new GridLayout(3, 4, 15, 10));
            formPanel.setBorder(BorderFactory.createCompoundBorder(formTitle, new EmptyBorder(10, 10, 10, 10)));

            txtKodeBarang = new JTextField(15); txtNamaBarang = new JTextField(15);
            txtStok = new JTextField(15); txtHargaBeli = new JTextField(15); txtHargaJual = new JTextField(15);
            cmbKategori = new JComboBox<>(categories);

            formPanel.add(new JLabel("Kode Barang:")); formPanel.add(txtKodeBarang);
            formPanel.add(new JLabel("Nama Barang:")); formPanel.add(txtNamaBarang);
            formPanel.add(new JLabel("Kategori:")); formPanel.add(cmbKategori);
            formPanel.add(new JLabel("Stok:")); formPanel.add(txtStok);
            formPanel.add(new JLabel("Harga Beli:")); formPanel.add(txtHargaBeli);
            formPanel.add(new JLabel("Harga Jual:")); formPanel.add(txtHargaJual);

            JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
            btnSave = new JButton("Simpan"); styleButton(btnSave, new Color(40, 167, 69));
            btnDelete = new JButton("Hapus"); styleButton(btnDelete, new Color(220, 53, 69));
            btnCancel = new JButton("Batal"); styleButton(btnCancel, new Color(108, 117, 125));
            btnExport = new JButton("Ekspor CSV"); styleButton(btnExport, ACCENT_BLUE.darker());

            actionPanel.add(btnExport); actionPanel.add(btnSave); actionPanel.add(btnDelete); actionPanel.add(btnCancel);

            JPanel bottomPanel = new JPanel(new BorderLayout());
            bottomPanel.add(formPanel, BorderLayout.CENTER);
            bottomPanel.add(actionPanel, BorderLayout.SOUTH);

            JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
            searchPanel.setBorder(BorderFactory.createTitledBorder("Pencarian & Filter"));

            List<String> filterList = new ArrayList<>();
            filterList.add("Semua Kategori");
            for (String cat : categories) filterList.add(cat);
            cmbFilterKategori = new JComboBox<>(filterList.toArray(new String[0]));
            cmbFilterKategori.addActionListener(e -> refreshData());

            txtSearch = new JTextField(20);
            txtSearch.getDocument().addDocumentListener(new DocumentListener() {
                public void insertUpdate(DocumentEvent e) { refreshData(); }
                public void removeUpdate(DocumentEvent e) { refreshData(); }
                public void changedUpdate(DocumentEvent e) { refreshData(); }
            });

            btnSearch = new JButton("Refresh");
            styleButton(btnSearch, ACCENT_BLUE);
            btnSearch.addActionListener(e -> refreshData());

            searchPanel.add(new JLabel("Filter Kategori:")); searchPanel.add(cmbFilterKategori);
            searchPanel.add(Box.createHorizontalStrut(15));
            searchPanel.add(new JLabel("Cari Barang:")); searchPanel.add(txtSearch);
            searchPanel.add(btnSearch);

            add(searchPanel, BorderLayout.NORTH);
            add(new JScrollPane(itemTable), BorderLayout.CENTER);
            add(bottomPanel, BorderLayout.SOUTH);

            btnSave.addActionListener(e -> saveItem());
            btnDelete.addActionListener(e -> deleteItem());
            btnCancel.addActionListener(e -> clearForm());
            btnExport.addActionListener(e -> exportToCSV());
        }

        private void setAccess() {
            boolean isAdmin = controller.getLoggedInUser().isAdmin();
            btnSave.setEnabled(true);
            btnDelete.setEnabled(isAdmin);
            txtKodeBarang.setEditable(true);
        }

        public void refreshData() {
            setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
            btnSearch.setEnabled(false);

            new SwingWorker<List<ItemModel>, Void>() {
                @Override
                protected List<ItemModel> doInBackground() throws Exception {
                    return controller.getAllItems();
                }

                @Override
                protected void done() {
                    try {
                        List<ItemModel> allItems = get();
                        String searchText = txtSearch.getText().toLowerCase();
                        String selectedCategory = (String) cmbFilterKategori.getSelectedItem();

                        allItems.sort((a, b) -> a.namaBarang.compareToIgnoreCase(b.namaBarang));

                        List<ItemModel> filteredItems = allItems.stream()
                                .filter(item -> {
                                    boolean categoryMatch = (selectedCategory == null || selectedCategory.equals("Semua Kategori")) || item.kategori.equals(selectedCategory);
                                    boolean textMatch = searchText.isEmpty() ||
                                            item.kodeBarang.toLowerCase().contains(searchText) ||
                                            item.namaBarang.toLowerCase().contains(searchText) ||
                                            item.kategori.toLowerCase().contains(searchText);
                                    return categoryMatch && textMatch;
                                })
                                .collect(Collectors.toList());

                        tableModel.setRowCount(0);
                        NumberFormat currencyFormat = NumberFormat.getCurrencyInstance(new Locale("id", "ID"));
                        for (ItemModel item : filteredItems) {
                            tableModel.addRow(new Object[]{item.kodeBarang, item.namaBarang, item.kategori, item.stok, currencyFormat.format(item.hargaJual)});
                        }
                        if(selectedItemKode == null) clearForm();

                    } catch (Exception e) {
                        e.printStackTrace();
                    } finally {
                        setCursor(Cursor.getDefaultCursor());
                        btnSearch.setEnabled(true);
                    }
                }
            }.execute();
        }

        private void loadSelectedItem() {
            int row = itemTable.getSelectedRow();
            if (row != -1) {
                selectedItemKode = (String) tableModel.getValueAt(row, 0);
                txtKodeBarang.setText((String) tableModel.getValueAt(row, 0));
                txtNamaBarang.setText((String) tableModel.getValueAt(row, 1));
                cmbKategori.setSelectedItem((String) tableModel.getValueAt(row, 2));
                txtStok.setText(tableModel.getValueAt(row, 3).toString());

                new Thread(() -> {
                     ItemModel fullItem = controller.getAllItems().stream().filter(i -> i.kodeBarang.equals(selectedItemKode)).findFirst().orElse(null);
                     if(fullItem != null) {
                         SwingUtilities.invokeLater(() -> {
                             txtHargaBeli.setText(String.valueOf(fullItem.hargaBeli));
                             txtHargaJual.setText(String.valueOf(fullItem.hargaJual));
                         });
                     }
                }).start();

                txtKodeBarang.setEditable(false);
                btnSave.setText("Ubah");
                btnDelete.setVisible(true);
            }
        }

        private void clearForm() {
            selectedItemKode = null;
            txtKodeBarang.setText(""); txtNamaBarang.setText("");
            if (cmbKategori.getItemCount() > 0) cmbKategori.setSelectedIndex(0);
            txtStok.setText(""); txtHargaBeli.setText(""); txtHargaJual.setText("");
            txtKodeBarang.setEditable(true);
            btnSave.setText("Simpan");
            btnDelete.setVisible(false);
            itemTable.clearSelection();
        }

        private void saveItem() {
            try {
                String kodeBarang = (selectedItemKode != null) ? selectedItemKode : txtKodeBarang.getText().trim();
                if (kodeBarang.isEmpty()) return;

                ItemModel item = new ItemModel(
                        kodeBarang, txtNamaBarang.getText().trim(),
                        (String) cmbKategori.getSelectedItem(),
                        Integer.parseInt(txtStok.getText()),
                        Double.parseDouble(txtHargaBeli.getText()),
                        Double.parseDouble(txtHargaJual.getText())
                );

                controller.saveItem(item);
                showToast("Data Berhasil Disimpan!", DataManagementPanel.this);
                
                refreshData();
                historyPanel.refreshData();
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, "Error: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }

        private void deleteItem() {
            if (!controller.getLoggedInUser().isAdmin()) return;
            if (selectedItemKode != null && JOptionPane.showConfirmDialog(this, "Hapus Item " + selectedItemKode + "?", "Konfirmasi", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
                try {
                    controller.deleteItem(selectedItemKode);
                    showToast("Data Dihapus", DataManagementPanel.this);
                    refreshData();
                    historyPanel.refreshData();
                } catch (SQLException e) {
                    JOptionPane.showMessageDialog(this, "Gagal hapus: " + e.getMessage());
                }
            }
        }

        private void exportToCSV() {
            JFileChooser fileChooser = new JFileChooser();
            fileChooser.setSelectedFile(new java.io.File("Laporan_Inventori.csv"));
            if (fileChooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
                try (FileWriter writer = new FileWriter(fileChooser.getSelectedFile())) {
                    writer.append("Kode,Nama,Kategori,Stok,Beli,Jual\n");
                    for (ItemModel item : controller.getAllItems()) {
                        writer.append(String.join(",", item.kodeBarang, item.namaBarang, item.kategori,
                                String.valueOf(item.stok), String.valueOf(item.hargaBeli), String.valueOf(item.hargaJual))).append("\n");
                    }
                    controller.logActivity("EXPORT", "Ekspor CSV", null);
                    showToast("Ekspor Berhasil!", DataManagementPanel.this);
                    historyPanel.refreshData();
                } catch (IOException e) {
                    JOptionPane.showMessageDialog(this, "Gagal ekspor: " + e.getMessage());
                }
            }
        }

        public JPanel getPanel() { return this; }
    }

    // ==========================================
    // --- SUPPLIER MANAGEMENT PANEL ---
    // ==========================================
    class SupplierManagementPanel extends JPanel {
        private ControllerUtama controller;
        private JTable table;
        private DefaultTableModel tableModel;
        private JTextField txtNama, txtAlamat, txtTelepon;
        private JButton btnSave, btnDelete, btnCancel;
        private int selectedId = 0;

        public SupplierManagementPanel(ControllerUtama controller) {
            this.controller = controller;
            setLayout(new BorderLayout(10, 10));
            setBorder(new EmptyBorder(20, 20, 20, 20));
            initComponents();
        }

        private void initComponents() {
            tableModel = new DefaultTableModel(new Object[]{"ID", "Nama Supplier", "Alamat", "Telepon"}, 0) {
                @Override public boolean isCellEditable(int row, int col) { return false; }
            };
            table = new JTable(tableModel);
            styleTable(table);
            table.setAutoCreateRowSorter(true);
            table.getSelectionModel().addListSelectionListener(e -> {
                if (!e.getValueIsAdjusting() && table.getSelectedRow() != -1) loadSelectedData();
            });

            JPanel formPanel = new JPanel(new GridLayout(3, 2, 10, 10));
            formPanel.setBorder(BorderFactory.createTitledBorder("Form Supplier"));
            txtNama = new JTextField(); txtAlamat = new JTextField(); txtTelepon = new JTextField();
            formPanel.add(new JLabel("Nama:")); formPanel.add(txtNama);
            formPanel.add(new JLabel("Alamat:")); formPanel.add(txtAlamat);
            formPanel.add(new JLabel("Telepon:")); formPanel.add(txtTelepon);

            JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
            btnSave = new JButton("Simpan"); styleButton(btnSave, new Color(40, 167, 69));
            btnDelete = new JButton("Hapus"); styleButton(btnDelete, new Color(220, 53, 69));
            btnCancel = new JButton("Batal"); styleButton(btnCancel, new Color(108, 117, 125));
            btnDelete.setVisible(false);

            buttonPanel.add(btnSave); buttonPanel.add(btnDelete); buttonPanel.add(btnCancel);
            add(new JScrollPane(table), BorderLayout.CENTER);
            add(new JPanel(new BorderLayout()) {{
                add(formPanel, BorderLayout.CENTER);
                add(buttonPanel, BorderLayout.SOUTH);
            }}, BorderLayout.SOUTH);

            btnSave.addActionListener(e -> saveSupplier());
            btnDelete.addActionListener(e -> deleteSupplier());
            btnCancel.addActionListener(e -> clearForm());
        }

        public void refreshData() {
            try {
                List<SupplierModel> list = controller.getAllSuppliers();
                tableModel.setRowCount(0);
                for (SupplierModel s : list) {
                    tableModel.addRow(new Object[]{s.getIdSupplier(), s.getNamaSupplier(), s.getAlamat(), s.getTelepon()});
                }
                clearForm();
            } catch (Exception e) { e.printStackTrace(); }
        }

        private void loadSelectedData() {
            int row = table.getSelectedRow();
            if (row != -1) {
                selectedId = (int) tableModel.getValueAt(row, 0);
                txtNama.setText((String) tableModel.getValueAt(row, 1));
                txtAlamat.setText((String) tableModel.getValueAt(row, 2));
                txtTelepon.setText((String) tableModel.getValueAt(row, 3));
                btnSave.setText("Ubah"); btnDelete.setVisible(true);
            }
        }

        private void clearForm() {
            selectedId = 0; txtNama.setText(""); txtAlamat.setText(""); txtTelepon.setText("");
            btnSave.setText("Simpan"); btnDelete.setVisible(false); table.clearSelection();
        }

        private void saveSupplier() {
            if (txtNama.getText().isEmpty()) return;
            try {
                SupplierModel model = new SupplierModel(selectedId, txtNama.getText(), txtAlamat.getText(), txtTelepon.getText());
                controller.saveSupplier(model);
                showToast("Supplier Disimpan", SupplierManagementPanel.this);
                refreshData();
            } catch (Exception e) { JOptionPane.showMessageDialog(this, "Gagal: " + e.getMessage()); }
        }

        private void deleteSupplier() {
            if (selectedId == 0) return;
            if (JOptionPane.showConfirmDialog(this, "Hapus?", "Konfirmasi", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
                try {
                    controller.deleteSupplier(selectedId);
                    showToast("Supplier Dihapus", SupplierManagementPanel.this);
                    refreshData();
                } catch (Exception e) { JOptionPane.showMessageDialog(this, "Gagal: " + e.getMessage()); }
            }
        }
    }

    // ==========================================
    // --- HISTORY PANEL ---
    // ==========================================
    class HistoryPanel extends JPanel {
        private ControllerUtama controller;
        private JTable historyTable;
        private DefaultTableModel tableModel;
        private JComboBox<String> cmbUser;
        private JButton btnFilter, btnClearFilter, btnDeleteAll, btnDeleteSelected;

        public HistoryPanel(ControllerUtama controller) {
            this.controller = controller;
            setLayout(new BorderLayout(10, 10));
            setBorder(new EmptyBorder(20, 20, 20, 20));
            initComponents();
            setupFilterListeners();
        }

        private void initComponents() {
            tableModel = new DefaultTableModel(new Object[]{"ID", "Waktu", "User", "Tipe", "Aktivitas"}, 0) {
                @Override public boolean isCellEditable(int row, int column) { return false; }
            };

            historyTable = new JTable(tableModel);
            styleTable(historyTable);
            historyTable.setAutoCreateRowSorter(true);
            historyTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
            
            historyTable.getColumnModel().getColumn(3).setCellRenderer(new StatusRenderer());
            historyTable.getColumnModel().getColumn(0).setPreferredWidth(50);
            historyTable.getColumnModel().getColumn(1).setPreferredWidth(150);

            JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
            filterPanel.setBorder(BorderFactory.createTitledBorder("Filter Log"));

            List<String> userList = controller.getAllUsers().stream().map(u -> u.getUsername()).collect(Collectors.toList());
            userList.add(0, "Semua Pengguna");
            cmbUser = new JComboBox<>(userList.toArray(new String[0]));

            btnFilter = new JButton("Filter"); styleButton(btnFilter, ACCENT_BLUE);
            btnClearFilter = new JButton("Reset"); styleButton(btnClearFilter, Color.GRAY);

            filterPanel.add(new JLabel("User:")); filterPanel.add(cmbUser);
            filterPanel.add(btnFilter); filterPanel.add(btnClearFilter);

            JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
            btnDeleteSelected = new JButton("Hapus Terpilih"); styleButton(btnDeleteSelected, new Color(255, 193, 7));
            btnDeleteSelected.setForeground(Color.BLACK);

            btnDeleteAll = new JButton("Bersihkan Semua Log"); styleButton(btnDeleteAll, new Color(220, 53, 69));

            btnDeleteSelected.addActionListener(e -> {
                int selectedRow = historyTable.getSelectedRow();
                if (selectedRow == -1) { JOptionPane.showMessageDialog(this, "Pilih baris log dulu."); return; }
                int modelRow = historyTable.convertRowIndexToModel(selectedRow);
                int idLog = (int) tableModel.getValueAt(modelRow, 0);

                if (JOptionPane.showConfirmDialog(this, "Hapus log ID: " + idLog + "?", "Konfirmasi", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
                    controller.deleteSingleLog(idLog); refreshData();
                }
            });

            btnDeleteAll.addActionListener(e -> {
                if (JOptionPane.showConfirmDialog(this, "Hapus SELURUH riwayat?", "BAHAYA", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
                    controller.clearAllHistory(); refreshData();
                }
            });

            if (controller.getLoggedInUser().isAdmin()) {
                actionPanel.add(btnDeleteSelected);
                actionPanel.add(Box.createHorizontalStrut(10));
                actionPanel.add(btnDeleteAll);
            }

            add(filterPanel, BorderLayout.NORTH);
            add(new JScrollPane(historyTable), BorderLayout.CENTER);
            add(actionPanel, BorderLayout.SOUTH);
        }

        private void updateTable(List<HistoryModel> historyList) {
            tableModel.setRowCount(0);
            for (HistoryModel h : historyList) {
                tableModel.addRow(new Object[]{h.id, h.timestamp, h.username, h.tipeAksi, h.activity});
            }
        }

        private void setupFilterListeners() {
            btnFilter.addActionListener(e -> {
                String selectedUser = (String) cmbUser.getSelectedItem();
                String filterValue = (selectedUser != null && !selectedUser.equals("Semua Pengguna")) ? selectedUser : null;
                updateTable(controller.getAllHistory(filterValue));
            });
            btnClearFilter.addActionListener(e -> {
                cmbUser.setSelectedItem("Semua Pengguna");
                updateTable(controller.getAllHistory(null));
            });
        }

        public void refreshData() {
            String filterUser = (String) cmbUser.getSelectedItem();
            if (filterUser != null && filterUser.equals("Semua Pengguna")) filterUser = null;
            try { updateTable(controller.getAllHistory(filterUser)); } catch (Exception e) { e.printStackTrace(); }
        }

        public JPanel getPanel() { return this; }

        class StatusRenderer extends javax.swing.table.DefaultTableCellRenderer {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                if (value != null) {
                    String status = value.toString();
                    c.setFont(c.getFont().deriveFont(Font.BOLD));
                    setHorizontalAlignment(SwingConstants.CENTER);
                    if (!isSelected) {
                        switch (status) {
                            case "CREATE": c.setForeground(new Color(40, 167, 69)); break;
                            case "UPDATE": c.setForeground(new Color(23, 162, 184)); break;
                            case "DELETE": c.setForeground(new Color(220, 53, 69)); break;
                            default: c.setForeground(Color.BLACK);
                        }
                    }
                }
                return c;
            }
        }
    }

    // ==========================================
    // --- TRANSACTION PANEL ---
    // ==========================================
    class TransactionPanel extends JPanel {
        private ControllerUtama controller;
        private DataManagementPanel dataPanel;
        private DashboardPanel dashboardPanel;

        private JTextField txtSearchCatalog;
        private JTable tableCatalog;
        private DefaultTableModel modelCatalog;

        private JTextField txtNamaPelanggan;
        private JTable tableCart;
        private DefaultTableModel modelCart;
        private JLabel lblGrandTotal;
        private JButton btnBayar, btnHapusItem;

        private List<CartItem> keranjangBelanja = new ArrayList<>();
        private List<ItemModel> allItemsCache = new ArrayList<>();

        public TransactionPanel(ControllerUtama controller, DataManagementPanel dataPanel, DashboardPanel dashboardPanel) {
            this.controller = controller;
            this.dataPanel = dataPanel;
            this.dashboardPanel = dashboardPanel;

            setLayout(new BorderLayout());

            JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, createLeftPanel(), createRightPanel());
            splitPane.setResizeWeight(0.6);
            splitPane.setDividerSize(5);

            add(splitPane, BorderLayout.CENTER);
            refreshData();
        }

        private JPanel createLeftPanel() {
            JPanel panel = new JPanel(new BorderLayout(10, 10));
            panel.setBorder(new EmptyBorder(10, 10, 10, 10));

            JPanel searchPanel = new JPanel(new BorderLayout(5, 5));
            searchPanel.setBorder(BorderFactory.createTitledBorder("Katalog Barang"));
            txtSearchCatalog = new JTextField();
            txtSearchCatalog.putClientProperty("JTextField.placeholderText", "Cari nama atau kode barang...");
            txtSearchCatalog.setFont(new Font("SansSerif", Font.PLAIN, 14));

            txtSearchCatalog.getDocument().addDocumentListener(new DocumentListener() {
                public void changedUpdate(DocumentEvent e) { filterCatalog(); }
                public void removeUpdate(DocumentEvent e) { filterCatalog(); }
                public void insertUpdate(DocumentEvent e) { filterCatalog(); }
            });

            searchPanel.add(txtSearchCatalog, BorderLayout.CENTER);

            modelCatalog = new DefaultTableModel(new Object[]{"Kode", "Nama Barang", "Kategori", "Stok", "Harga"}, 0) {
                @Override public boolean isCellEditable(int row, int col) { return false; }
            };
            tableCatalog = new JTable(modelCatalog);
            styleTable(tableCatalog);
            tableCatalog.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

            tableCatalog.addMouseListener(new MouseAdapter() {
                public void mouseClicked(MouseEvent evt) {
                    if (evt.getClickCount() == 2) {
                        addItemToCartFromCatalog();
                    }
                }
            });

            panel.add(searchPanel, BorderLayout.NORTH);
            panel.add(new JScrollPane(tableCatalog), BorderLayout.CENTER);

            JLabel hintLabel = new JLabel("Tip: Klik 2x pada barang untuk menambahkan ke keranjang.");
            hintLabel.setForeground(Color.GRAY);
            panel.add(hintLabel, BorderLayout.SOUTH);

            return panel;
        }

        private JPanel createRightPanel() {
            JPanel panel = new JPanel(new BorderLayout(10, 10));
            panel.setBorder(new EmptyBorder(10, 10, 10, 10));
            panel.setBackground(new Color(245, 245, 245));

            JPanel headerPanel = new JPanel(new GridLayout(2, 1, 5, 5));
            headerPanel.setBorder(BorderFactory.createTitledBorder("Informasi Transaksi"));
            headerPanel.setBackground(new Color(245, 245, 245));

            txtNamaPelanggan = new JTextField();
            txtNamaPelanggan.putClientProperty("JTextField.placeholderText", "Nama Pelanggan (Wajib)");
            headerPanel.add(new JLabel("Pelanggan:"));
            headerPanel.add(txtNamaPelanggan);

            modelCart = new DefaultTableModel(new Object[]{"Nama", "Qty", "Subtotal"}, 0) {
                @Override public boolean isCellEditable(int row, int col) { return false; }
            };
            tableCart = new JTable(modelCart);
            styleTable(tableCart);

            JPanel footerPanel = new JPanel(new BorderLayout(10, 10));
            footerPanel.setBackground(new Color(245, 245, 245));

            lblGrandTotal = new JLabel("Rp 0", SwingConstants.RIGHT);
            lblGrandTotal.setFont(new Font("SansSerif", Font.BOLD, 36));
            lblGrandTotal.setForeground(new Color(40, 167, 69));

            JPanel btnPanel = new JPanel(new GridLayout(1, 2, 10, 0));
            btnHapusItem = new JButton("Hapus Item");
            styleButton(btnHapusItem, new Color(220, 53, 69));

            btnBayar = new JButton("BAYAR & CETAK");
            styleButton(btnBayar, new Color(0, 123, 255));
            btnBayar.setPreferredSize(new Dimension(100, 50));

            btnPanel.add(btnHapusItem);
            btnPanel.add(btnBayar);

            footerPanel.add(new JLabel("Total Pembayaran:"), BorderLayout.NORTH);
            footerPanel.add(lblGrandTotal, BorderLayout.CENTER);
            footerPanel.add(btnPanel, BorderLayout.SOUTH);

            panel.add(headerPanel, BorderLayout.NORTH);
            panel.add(new JScrollPane(tableCart), BorderLayout.CENTER);
            panel.add(footerPanel, BorderLayout.SOUTH);

            btnHapusItem.addActionListener(e -> hapusItemCart());
            btnBayar.addActionListener(e -> prosesPembayaran());

            return panel;
        }

        public void refreshData() {
            new SwingWorker<List<ItemModel>, Void>() {
                @Override
                protected List<ItemModel> doInBackground() throws Exception {
                    return controller.getAllItems();
                }

                @Override
                protected void done() {
                    try {
                        allItemsCache = get();
                        filterCatalog();
                    } catch (Exception e) { e.printStackTrace(); }
                }
            }.execute();
        }

        private void filterCatalog() {
            String keyword = txtSearchCatalog.getText().toLowerCase();
            modelCatalog.setRowCount(0);
            NumberFormat fmt = NumberFormat.getCurrencyInstance(new Locale("id", "ID"));

            for (ItemModel item : allItemsCache) {
                if (item.kodeBarang.toLowerCase().contains(keyword) ||
                        item.namaBarang.toLowerCase().contains(keyword) ||
                        item.kategori.toLowerCase().contains(keyword)) {

                    modelCatalog.addRow(new Object[]{
                            item.kodeBarang, item.namaBarang, item.kategori, item.stok, fmt.format(item.hargaJual)
                    });
                }
            }
        }

        private void addItemToCartFromCatalog() {
            int row = tableCatalog.getSelectedRow();
            if (row == -1) return;

            String kode = (String) modelCatalog.getValueAt(row, 0);
            ItemModel selectedItem = allItemsCache.stream().filter(i -> i.kodeBarang.equals(kode)).findFirst().orElse(null);

            if (selectedItem == null) return;

            String strQty = JOptionPane.showInputDialog(this, "Masukkan jumlah beli untuk " + selectedItem.namaBarang + ":", "1");
            if (strQty == null || strQty.isEmpty()) return;

            try {
                int qty = Integer.parseInt(strQty);
                if (qty <= 0) return;

                int existingQty = 0;
                for (CartItem c : keranjangBelanja) {
                    if (c.getKodeBarang().equals(kode)) existingQty += c.getQty();
                }

                if (qty + existingQty > selectedItem.stok) {
                    JOptionPane.showMessageDialog(this, "Stok tidak cukup! Sisa: " + selectedItem.stok, "Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }

                CartItem cartItem = new CartItem(selectedItem.kodeBarang, selectedItem.namaBarang, selectedItem.hargaJual, qty);
                keranjangBelanja.add(cartItem);
                updateCartTable();
                
                showToast("Item Ditambahkan", TransactionPanel.this);

            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(this, "Masukkan angka yang valid!");
            }
        }

        private void hapusItemCart() {
            int row = tableCart.getSelectedRow();
            if (row != -1) {
                keranjangBelanja.remove(row);
                updateCartTable();
            }
        }

        private void updateCartTable() {
            modelCart.setRowCount(0);
            double total = 0;
            NumberFormat fmt = NumberFormat.getCurrencyInstance(new Locale("id", "ID"));

            for (CartItem item : keranjangBelanja) {
                modelCart.addRow(new Object[]{item.getNamaBarang(), item.getQty(), fmt.format(item.getSubtotal())});
                total += item.getSubtotal();
            }
            lblGrandTotal.setText(fmt.format(total));
        }

            private void cetakStruk(String namaPelanggan, List<CartItem> items, String totalBayar) {
            StringBuilder struk = new StringBuilder();
            NumberFormat fmt = NumberFormat.getCurrencyInstance(new Locale("id", "ID"));
            
            // Format Tanggal Sekarang
            java.text.SimpleDateFormat dateFmt = new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
            String tanggal = dateFmt.format(new java.util.Date());

            // --- HEADER ---
            struk.append("========================================\n");
            struk.append("       BUKTI MUTASI BARANG KELUAR       \n");
            struk.append("========================================\n");
            
            // --- METADATA TRANSAKSI ---
            struk.append("Tanggal    : ").append(tanggal).append("\n");
            struk.append("Pelanggan  : ").append(namaPelanggan).append("\n");
            
            // --- TABEL BARANG ---
            struk.append("----------------------------------------\n");
            // Header Kolom (Item rata kiri, Qty tengah, Subtotal rata kanan)
            struk.append(String.format("%-18s %3s %15s\n", "Item", "Qty", "Subtotal"));
            struk.append("----------------------------------------\n");

            // Loop Barang
            for (CartItem item : items) {
                String nama = item.getNamaBarang();
                // Potong nama jika terlalu panjang agar struk rapi (maks 18 karakter)
                if (nama.length() > 18) {
                    nama = nama.substring(0, 15) + "...";
                }
                
                struk.append(String.format("%-18s %3d %15s\n", 
                    nama, 
                    item.getQty(), 
                    fmt.format(item.getSubtotal())));
            }

            // --- TOTAL & FOOTER ---
            struk.append("----------------------------------------\n");
            struk.append(String.format("TOTAL BAYAR        : %18s\n", totalBayar));
            struk.append("========================================\n");
            
            // Footer Formal (Pengganti Terima Kasih)
            struk.append("   Petugas : ").append(controller.getLoggedInUser().getUsername()).append("\n");
            struk.append("   (Dokumen ini sah sebagai bukti)      \n");
            struk.append("========================================\n");

            // --- OUTPUT KE FILE & LAYAR ---
            try {
                // 1. Simpan ke File
                String fileName = "Struk_Mutasi_" + System.currentTimeMillis() + ".txt";
                FileWriter writer = new FileWriter(fileName);
                writer.write(struk.toString());
                writer.close();

                // 2. Tampilkan di Layar
                JTextArea textArea = new JTextArea(struk.toString());
                textArea.setEditable(false);
                textArea.setFont(new Font("Monospaced", Font.PLAIN, 12)); // Font Monospaced agar rapi
                textArea.setMargin(new Insets(10, 10, 10, 10));

                JOptionPane.showMessageDialog(this, new JScrollPane(textArea), 
                    "Cetak Struk Berhasil", JOptionPane.INFORMATION_MESSAGE);

            } catch (IOException e) {
                JOptionPane.showMessageDialog(this, "Gagal mencetak struk: " + e.getMessage());
            }
        }

        private void prosesPembayaran() {
            String nama = txtNamaPelanggan.getText().trim();
            if (nama.isEmpty()) { JOptionPane.showMessageDialog(this, "Nama Pelanggan wajib diisi!"); return; }
            if (keranjangBelanja.isEmpty()) { JOptionPane.showMessageDialog(this, "Keranjang belanja kosong!"); return; }

            String totalBayarStr = lblGrandTotal.getText();
            List<CartItem> itemsUntukStruk = new ArrayList<>(keranjangBelanja);

            int confirm = JOptionPane.showConfirmDialog(this, "Total Transaksi: " + totalBayarStr + "\nLanjutkan?", "Konfirmasi", JOptionPane.YES_NO_OPTION);

            if (confirm == JOptionPane.YES_OPTION) {
                boolean success = controller.prosesTransaksiKeluar(nama, keranjangBelanja);
                if (success) {
                    cetakStruk(nama, itemsUntukStruk, totalBayarStr);
                    keranjangBelanja.clear();
                    updateCartTable();
                    txtNamaPelanggan.setText("");
                    refreshData();
                    dataPanel.refreshData();
                    dashboardPanel.refreshData();
                    showToast("Transaksi Selesai!", TransactionPanel.this);
                }
            }
        }
    }

    // ==========================================
    // --- CLASS HELPER UNTUK ANIMASI (FIXED) ---
    // ==========================================
    static class AnimationUtil {
        
        // 1. Micro-Interaction: Smooth Hover Effect
        public static void addSmoothHover(JComponent component, Color defaultColor, Color hoverColor) {
            component.setBackground(defaultColor);
            component.addMouseListener(new MouseAdapter() {
                Timer timer;
                
                @Override
                public void mouseEntered(MouseEvent e) {
                    stopTimer();
                    timer = new Timer(15, evt -> {
                        float ratio = 0.1f;
                        Color current = component.getBackground();
                        int r = (int) (current.getRed() + (hoverColor.getRed() - current.getRed()) * ratio);
                        int g = (int) (current.getGreen() + (hoverColor.getGreen() - current.getGreen()) * ratio);
                        int b = (int) (current.getBlue() + (hoverColor.getBlue() - current.getBlue()) * ratio);
                        Color newColor = new Color(r, g, b);
                        
                        if (Math.abs(r - hoverColor.getRed()) < 5 && Math.abs(g - hoverColor.getGreen()) < 5 && Math.abs(b - hoverColor.getBlue()) < 5) {
                            component.setBackground(hoverColor);
                            ((Timer)evt.getSource()).stop();
                        } else {
                            component.setBackground(newColor);
                        }
                    });
                    timer.start();
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    stopTimer();
                    component.setBackground(defaultColor); // Simple reset for snappy feel
                }

                private void stopTimer() {
                    if (timer != null && timer.isRunning()) timer.stop();
                }
            });
        }

        // 2. Data Viz Animation: Bar Chart Growth
        public static void animateBarChart(JFreeChart chart, DefaultCategoryDataset finalDataset) {
            DefaultCategoryDataset currentDataset = new DefaultCategoryDataset();
            chart.getCategoryPlot().setDataset(currentDataset);
            
            Timer timer = new Timer(30, null);
            final int[] steps = {0};
            final int totalSteps = 20;

            timer.addActionListener(e -> {
                steps[0]++;
                currentDataset.clear();
                
                if (finalDataset.getColumnCount() > 0) {
                    for (int i = 0; i < finalDataset.getColumnCount(); i++) {
                        Number targetVal = finalDataset.getValue(0, i);
                        Comparable<?> key = finalDataset.getColumnKey(i);
                        Comparable<?> rowKey = finalDataset.getRowKey(0);
                        
                        double currentVal = (targetVal.doubleValue() / totalSteps) * steps[0];
                        currentDataset.addValue(currentVal, rowKey, key);
                    }
                }

                if (steps[0] >= totalSteps) {
                    ((Timer)e.getSource()).stop();
                    chart.getCategoryPlot().setDataset(finalDataset);
                }
            });
            timer.start();
        }

        // 3. Staggered Entrance
        public static void staggeredShow(List<JComponent> components, int delayBetween) {
            for (JComponent c : components) c.setVisible(false);

            Timer timer = new Timer(delayBetween, null);
            final int[] index = {0};

            timer.addActionListener(e -> {
                if (index[0] < components.size()) {
                    components.get(index[0]).setVisible(true);
                    index[0]++;
                } else {
                    ((Timer)e.getSource()).stop();
                }
            });
            timer.start();
        }
    }
}