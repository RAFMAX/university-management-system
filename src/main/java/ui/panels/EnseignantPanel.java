package ui.panels;

import dao.EnseignantDAO;
import model.Enseignant;
import ui.UIUtils;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class EnseignantPanel extends JPanel {

    private final EnseignantDAO dao = new EnseignantDAO();
    private JTable table;
    private DefaultTableModel model;

    public EnseignantPanel() {
        setLayout(new BorderLayout());
        setBackground(UIUtils.BG);
        add(UIUtils.sectionHeader("Gestion des Enseignants"), BorderLayout.NORTH);

        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 8));
        toolbar.setOpaque(false);
        JButton btnAdd = UIUtils.primaryButton("+ Ajouter");
        JButton btnEdit = UIUtils.primaryButton("✎ Modifier");
        JButton btnDel = UIUtils.dangerButton("✕ Supprimer");
        JButton btnRef = UIUtils.successButton("↻ Actualiser");
        toolbar.add(btnAdd); toolbar.add(btnEdit); toolbar.add(btnDel); toolbar.add(btnRef);

        table = UIUtils.styledTable(new String[]{"ID", "Nom", "Spécialité"});
        model = (DefaultTableModel) table.getModel();

        JPanel center = new JPanel(new BorderLayout());
        center.setOpaque(false);
        center.setBorder(BorderFactory.createEmptyBorder(0, 16, 16, 16));
        center.add(toolbar, BorderLayout.NORTH);
        center.add(new JScrollPane(table), BorderLayout.CENTER);
        add(center, BorderLayout.CENTER);

        loadData();

        btnAdd.addActionListener(e -> showForm(null));
        btnEdit.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row < 0) { JOptionPane.showMessageDialog(this, "Sélectionner un enseignant."); return; }
            int id = (int) model.getValueAt(row, 0);
            try {
                Enseignant en = dao.getAll().stream().filter(x -> x.getId() == id).findFirst().orElse(null);
                showForm(en);
            } catch (Exception ex) { JOptionPane.showMessageDialog(this, ex.getMessage()); }
        });
        btnDel.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row < 0) { JOptionPane.showMessageDialog(this, "Sélectionner un enseignant."); return; }
            int id = (int) model.getValueAt(row, 0);
            if (JOptionPane.showConfirmDialog(this, "Supprimer ?", "Confirmation", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
                try { dao.delete(id); loadData(); }
                catch (Exception ex) { JOptionPane.showMessageDialog(this, ex.getMessage()); }
            }
        });
        btnRef.addActionListener(e -> loadData());
    }

    private void loadData() {
        model.setRowCount(0);
        try {
            for (Enseignant e : dao.getAll())
                model.addRow(new Object[]{e.getId(), e.getNom(), e.getSpecialite()});
        } catch (Exception ex) { JOptionPane.showMessageDialog(this, ex.getMessage()); }
    }

    private void showForm(Enseignant existing) {
        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this),
            existing == null ? "Ajouter Enseignant" : "Modifier Enseignant", true);
        dialog.setSize(380, 220);
        dialog.setLocationRelativeTo(this);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(6, 6, 6, 6);

        JTextField fNom  = UIUtils.formField(""); if (existing != null) fNom.setText(existing.getNom());
        JTextField fSpec = UIUtils.formField(""); if (existing != null) fSpec.setText(existing.getSpecialite());

        UIUtils.addFormRow(form, gbc, 0, "Nom", fNom);
        UIUtils.addFormRow(form, gbc, 1, "Spécialité", fSpec);

        JButton btnSave = UIUtils.primaryButton(existing == null ? "Ajouter" : "Enregistrer");
        gbc.gridx = 0; gbc.gridy = 2; gbc.gridwidth = 2;
        form.add(btnSave, gbc);

        btnSave.addActionListener(e -> {
            try {
                Enseignant en = new Enseignant(existing == null ? 0 : existing.getId(), fNom.getText().trim(), fSpec.getText().trim());
                if (existing == null) dao.insert(en); else dao.update(en);
                loadData(); dialog.dispose();
            } catch (Exception ex) { JOptionPane.showMessageDialog(dialog, ex.getMessage()); }
        });

        dialog.add(form);
        dialog.setVisible(true);
    }
}
