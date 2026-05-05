package ui;

import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;

public class UIUtils {

    public static final Color ACCENT    = new Color(59, 130, 246);
    public static final Color DANGER    = new Color(220, 53, 69);
    public static final Color SUCCESS   = new Color(34, 197, 94);
    public static final Color BG        = new Color(245, 247, 252);
    public static final Color CARD_BG   = Color.WHITE;
    public static final Color TEXT_DARK = new Color(20, 25, 50);
    public static final Color TEXT_MUTED= new Color(100, 110, 140);

    public static JButton primaryButton(String text) {
        JButton b = new JButton(text);
        b.setBackground(ACCENT);
        b.setForeground(Color.WHITE);
        b.setFont(new Font("SansSerif", Font.BOLD, 13));
        b.setFocusPainted(false);
        b.setBorderPainted(false);
        b.setContentAreaFilled(true);
        b.setOpaque(true);
        b.setCursor(new Cursor(Cursor.HAND_CURSOR));
        b.setBorder(BorderFactory.createEmptyBorder(8, 16, 8, 16));
        return b;
    }

    public static JButton dangerButton(String text) {
        JButton b = primaryButton(text);
        b.setBackground(DANGER);
        return b;
    }

    public static JButton successButton(String text) {
        JButton b = primaryButton(text);
        b.setBackground(SUCCESS);
        return b;
    }

    public static JTable styledTable(String[] cols) {
        DefaultTableModel model = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable table = new JTable(model);
        table.setFont(new Font("SansSerif", Font.PLAIN, 13));
        table.setRowHeight(30);
        table.setGridColor(new Color(230, 233, 240));
        table.setSelectionBackground(new Color(219, 234, 254));
        table.setSelectionForeground(TEXT_DARK);
        table.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 13));
        table.getTableHeader().setBackground(new Color(241, 244, 250));
        table.getTableHeader().setForeground(TEXT_MUTED);
        table.setShowVerticalLines(false);
        return table;
    }

    public static JTextField formField(String placeholder) {
        JTextField f = new JTextField(20);
        f.setFont(new Font("SansSerif", Font.PLAIN, 13));
        f.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(210, 215, 230)),
            BorderFactory.createEmptyBorder(6, 10, 6, 10)
        ));
        return f;
    }

    public static JLabel formLabel(String text) {
        JLabel l = new JLabel(text);
        l.setFont(new Font("SansSerif", Font.BOLD, 12));
        l.setForeground(TEXT_MUTED);
        return l;
    }

    public static JPanel cardPanel() {
        JPanel p = new JPanel();
        p.setBackground(CARD_BG);
        p.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(220, 225, 235)),
            BorderFactory.createEmptyBorder(16, 16, 16, 16)
        ));
        return p;
    }

    public static JPanel sectionHeader(String title) {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT));
        p.setOpaque(false);
        JLabel l = new JLabel(title);
        l.setFont(new Font("SansSerif", Font.BOLD, 18));
        l.setForeground(TEXT_DARK);
        p.add(l);
        return p;
    }

    public static void addFormRow(JPanel panel, GridBagConstraints gbc, int row, String label, JComponent field) {
        gbc.gridx = 0; gbc.gridy = row; gbc.weightx = 0.3;
        panel.add(formLabel(label), gbc);
        gbc.gridx = 1; gbc.weightx = 0.7;
        panel.add(field, gbc);
    }
}
