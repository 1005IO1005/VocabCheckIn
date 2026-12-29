package com.vocabcheckin.ui;

import javax.swing.JButton;
import javax.swing.JComponent;
import java.awt.Color;
import java.awt.Font;
import java.awt.Insets;

/**
 * 浅色清爽主题：统一窗口配色与字体，便于界面代码复用。
 */
public final class Theme {
    public static final Color BG = new Color(0xF5F8FC);
    public static final Color PANEL = Color.WHITE;
    public static final Color TEXT = new Color(0x1F2937);
    public static final Color MUTED = new Color(0x64748B);
    public static final Color BORDER = new Color(0xD8E2EE);
    public static final Color HEADER_BG = new Color(0xE8F0FE);
    public static final Color PRIMARY = new Color(0x2563EB);
    public static final Color PRIMARY_TEXT = Color.WHITE;
    public static final Color SUCCESS = new Color(0x15803D);
    public static final Color SUCCESS_BG = new Color(0xDCFCE7);
    public static final Color DANGER = new Color(0xB91C1C);

    public static final Font TITLE = new Font("Microsoft YaHei", Font.BOLD, 16);
    public static final Font MAIN = new Font("Microsoft YaHei", Font.PLAIN, 13);
    public static final Font BOLD = new Font("Microsoft YaHei", Font.BOLD, 13);
    public static final Font WORD = new Font("Microsoft YaHei", Font.BOLD, 30);
    public static final Font SMALL = new Font("Microsoft YaHei", Font.PLAIN, 12);

    private Theme() {
    }

    /**
     * 主操作按钮（蓝色实心）
     */
    public static JButton primaryButton(String text) {
        JButton btn = new JButton(text);
        btn.setFont(BOLD);
        btn.setBackground(PRIMARY);
        btn.setForeground(PRIMARY_TEXT);
        btn.setFocusPainted(false);
        btn.setOpaque(true);
        btn.setBorderPainted(false);
        btn.setMargin(new Insets(6, 14, 6, 14));
        return btn;
    }

    /**
     * 普通操作按钮（白色描边）
     */
    public static JButton plainButton(String text) {
        JButton btn = new JButton(text);
        btn.setFont(MAIN);
        btn.setBackground(PANEL);
        btn.setForeground(TEXT);
        btn.setFocusPainted(false);
        btn.setOpaque(true);
        btn.setMargin(new Insets(6, 10, 6, 10));
        return btn;
    }

    public static void applyFont(JComponent comp, Font font) {
        comp.setFont(font);
    }
}