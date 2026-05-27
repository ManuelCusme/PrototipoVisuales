package com.empresa.sistema.vista;

import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.awt.Font;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;

public final class UITheme {

    public static final Color BACKGROUND = new Color(245, 246, 250);
    public static final Color SURFACE = Color.WHITE;
    public static final Color PRIMARY = new Color(19, 62, 135);
    public static final Color PRIMARY_DARK = new Color(13, 42, 92);
    public static final Color ACCENT = new Color(0, 140, 150);
    public static final Color TEXT = new Color(33, 37, 41);
    public static final Font TITLE_FONT = new Font("Segoe UI", Font.BOLD, 20);
    public static final Font SUBTITLE_FONT = new Font("Segoe UI", Font.PLAIN, 12);
    public static final Font LABEL_FONT = new Font("Segoe UI", Font.PLAIN, 13);
    public static final Font BUTTON_FONT = new Font("Segoe UI", Font.BOLD, 13);

    private UITheme() {
    }

    public static void decorateRoot(Container container) {
        container.setBackground(BACKGROUND);
        if (container instanceof JComponent component) {
            component.setBorder(new EmptyBorder(16, 16, 16, 16));
        }
    }

    public static void styleLabel(JLabel label, boolean title) {
        label.setForeground(TEXT);
        label.setFont(title ? TITLE_FONT : LABEL_FONT);
    }

    public static void styleField(JTextField field) {
        field.setFont(LABEL_FONT);
        field.setBackground(SURFACE);
        field.setForeground(TEXT);
        field.setBorder(javax.swing.BorderFactory.createCompoundBorder(
                javax.swing.BorderFactory.createLineBorder(new Color(210, 214, 220)),
                new EmptyBorder(8, 10, 8, 10)));
    }

    public static void styleButton(JButton button, boolean primary) {
        button.setFont(BUTTON_FONT);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setBorder(new EmptyBorder(10, 16, 10, 16));
        button.setForeground(Color.WHITE);
        button.setBackground(primary ? PRIMARY_DARK : ACCENT);
        button.setOpaque(true);
        button.setContentAreaFilled(true);
        button.setRolloverEnabled(true);
    }

    public static JPanel createCard() {
        JPanel card = new JPanel();
        card.setBackground(SURFACE);
        card.setBorder(new EmptyBorder(18, 18, 18, 18));
        return card;
    }

    public static void styleTree(Component component) {
        if (component instanceof JPanel panel) {
            panel.setBackground(BACKGROUND);
        }
    }
}