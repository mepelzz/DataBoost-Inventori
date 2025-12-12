package com.inventori.app.view;

import org.jfree.data.category.DefaultCategoryDataset;
import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public class AnimationUtil {

    // --- 1. MICRO-INTERACTION: Smooth Color Transition (Hover Button) ---
    public static void addSmoothHover(JComponent component, Color defaultColor, Color hoverColor) {
        component.setBackground(defaultColor);
        
        component.addMouseListener(new MouseAdapter() {
            Timer timer;
            
            @Override
            public void mouseEntered(MouseEvent e) {
                stopTimer();
                timer = new Timer(10, new ActionListener() {
                    float ratio = 0.0f;
                    @Override
                    public void actionPerformed(ActionEvent e) {
                        ratio += 0.1f; // Kecepatan transisi
                        if (ratio >= 1.0f) {
                            component.setBackground(hoverColor);
                            ((Timer)e.getSource()).stop();
                        } else {
                            component.setBackground(blendColors(defaultColor, hoverColor, ratio));
                        }
                    }
                });
                timer.start();
            }

            @Override
            public void mouseExited(MouseEvent e) {
                stopTimer();
                timer = new Timer(10, new ActionListener() {
                    float ratio = 0.0f;
                    @Override
                    public void actionPerformed(ActionEvent e) {
                        ratio += 0.1f;
                        if (ratio >= 1.0f) {
                            component.setBackground(defaultColor);
                            ((Timer)e.getSource()).stop();
                        } else {
                            component.setBackground(blendColors(hoverColor, defaultColor, ratio));
                        }
                    }
                });
                timer.start();
            }

            private void stopTimer() {
                if (timer != null && timer.isRunning()) timer.stop();
            }
        });
    }

    private static Color blendColors(Color c1, Color c2, float ratio) {
        int r = (int) (c1.getRed() * (1 - ratio) + c2.getRed() * ratio);
        int g = (int) (c1.getGreen() * (1 - ratio) + c2.getGreen() * ratio);
        int b = (int) (c1.getBlue() * (1 - ratio) + c2.getBlue() * ratio);
        return new Color(r, g, b);
    }

    // --- 2. STAGGERED ENTRANCE: Kartu Dashboard ---
    public static void animateStaggeredEntrance(JComponent container) {
        Component[] components = container.getComponents();
        for (Component c : components) {
            if (c instanceof JComponent) {
                ((JComponent) c).setOpaque(false); // Sembunyikan dulu (hack transparansi)
            }
        }

        Timer timer = new Timer(100, new ActionListener() { // Interval 100ms antar kartu
            int index = 0;
            @Override
            public void actionPerformed(ActionEvent e) {
                if (index >= components.length) {
                    ((Timer)e.getSource()).stop();
                    return;
                }
                Component c = components[index];
                if (c instanceof JComponent) {
                    fadeInComponent((JComponent) c);
                }
                index++;
            }
        });
        timer.setInitialDelay(200);
        timer.start();
    }

    private static void fadeInComponent(JComponent c) {
        c.setOpaque(true);
        // Animasi slide up kecil (translasi) sulit di LayoutManager standar Swing,
        // jadi kita mainkan Alpha/Visibility atau Repaint
        c.setVisible(true); 
        c.repaint();
    }

    // --- 3. DATA VISUALIZATION: Bar Chart Growing Animation ---
    public static void animateBarChart(DefaultCategoryDataset dataset, String rowKey, String colKey, Number targetValue) {
        dataset.setValue(0, rowKey, colKey); // Reset ke 0

        Timer timer = new Timer(15, null);
        timer.addActionListener(new ActionListener() {
            double current = 0;
            double target = targetValue.doubleValue();
            double step = target / 30; // Animasi selesai dalam 30 frame

            @Override
            public void actionPerformed(ActionEvent e) {
                current += step;
                if (current >= target) {
                    dataset.setValue(target, rowKey, colKey);
                    timer.stop();
                } else {
                    dataset.setValue(current, rowKey, colKey);
                }
            }
        });
        timer.start();
    }
}