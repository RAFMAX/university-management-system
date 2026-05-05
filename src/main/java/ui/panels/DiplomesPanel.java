package ui.panels;

import dao.EtudiantDAO;
import ui.UIUtils;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class DiplomesPanel extends JPanel {

    private final EtudiantDAO dao = new EtudiantDAO();
    private DefaultTableModel model;

    public DiplomesPanel() {
        setLayout(new BorderLayout());
        setBackground(UIUtils.BG);
        add(UIUtils.sectionHeader("Étudiants Diplômés"), BorderLayout.NORTH);

        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 8));
        toolbar.setOpaque(false);
        JButton btnRef = UIUtils.successButton("↻ Actualiser");
        toolbar.add(btnRef);

        JTable table = UIUtils.styledTable(new String[]{"ID", "Nom", "Prénom", "Date Diplôme", "Moyenne", "Session"});
        model = (DefaultTableModel) table.getModel();

        JPanel center = new JPanel(new BorderLayout());
        center.setOpaque(false);
        center.setBorder(BorderFactory.createEmptyBorder(0, 16, 16, 16));
        center.add(toolbar, BorderLayout.NORTH);
        center.add(new JScrollPane(table), BorderLayout.CENTER);
        add(center, BorderLayout.CENTER);

        loadData();
        btnRef.addActionListener(e -> loadData());
    }

    private void loadData() {
        model.setRowCount(0);
        try {
            for (String[] r : dao.getDiplomes())
                model.addRow(r);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Erreur: " + ex.getMessage());
        }
    }
}
