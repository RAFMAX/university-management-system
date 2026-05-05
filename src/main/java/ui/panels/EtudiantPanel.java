package ui.panels;

import dao.EtudiantDAO;
import model.Etudiant;
import ui.UIUtils;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class EtudiantPanel extends JPanel {

    private final EtudiantDAO dao = new EtudiantDAO();
    private JTable table;
    private DefaultTableModel model;

    public EtudiantPanel() {
        setLayout(new BorderLayout(0, 0));
        setBackground(UIUtils.BG);

        add(UIUtils.sectionHeader("Gestion des Étudiants"), BorderLayout.NORTH);

        // Toolbar
        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 8));
        toolbar.setOpaque(false);
        JButton btnAdd  = UIUtils.primaryButton("+ Ajouter");
        JButton btnEdit = UIUtils.primaryButton("✎ Modifier");
        JButton btnDel  = UIUtils.dangerButton("✕ Supprimer");
        JButton btnRef  = UIUtils.successButton("↻ Actualiser");
        toolbar.add(btnAdd); toolbar.add(btnEdit); toolbar.add(btnDel); toolbar.add(btnRef);

        // Table
        String[] cols = {"ID", "Nom", "Prénom", "Date Naissance", "Email", "Spécialité"};
        table = UIUtils.styledTable(cols);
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
            if (row < 0) { JOptionPane.showMessageDialog(this, "Sélectionner un étudiant."); return; }
            int id = (int) model.getValueAt(row, 0);
            try {
                List<Etudiant> all = dao.getAll();
                Etudiant et = all.stream().filter(x -> x.getId() == id).findFirst().orElse(null);
                showForm(et);
            } catch (Exception ex) { JOptionPane.showMessageDialog(this, "Erreur: " + ex.getMessage()); }
        });
        btnDel.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row < 0) { JOptionPane.showMessageDialog(this, "Sélectionner un étudiant."); return; }
            int id = (int) model.getValueAt(row, 0);
            int confirm = JOptionPane.showConfirmDialog(this, "Supprimer cet étudiant ?", "Confirmation", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                try { dao.delete(id); loadData(); }
                catch (Exception ex) { JOptionPane.showMessageDialog(this, "Erreur: " + ex.getMessage()); }
            }
        });
        btnRef.addActionListener(e -> loadData());
    }

    private void loadData() {
        model.setRowCount(0);
        try {
            for (Etudiant e : dao.getAll())
                model.addRow(new Object[]{e.getId(), e.getNom(), e.getPrenom(), e.getDateNaissance(), e.getEmail(), e.getSpec()});
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Erreur chargement: " + ex.getMessage());
        }
    }

    private void showForm(Etudiant existing) {
        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this),
            existing == null ? "Ajouter Étudiant" : "Modifier Étudiant", true);
        dialog.setSize(420, 340);
        dialog.setLocationRelativeTo(this);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(6, 6, 6, 6);

        JTextField fNom    = UIUtils.formField(""); if (existing != null) fNom.setText(existing.getNom());
        JTextField fPrenom = UIUtils.formField(""); if (existing != null) fPrenom.setText(existing.getPrenom());
        JTextField fDate   = UIUtils.formField("YYYY-MM-DD"); if (existing != null) fDate.setText(existing.getDateNaissance());
        JTextField fEmail  = UIUtils.formField(""); if (existing != null) fEmail.setText(existing.getEmail());
        JTextField fSpec   = UIUtils.formField(""); if (existing != null) fSpec.setText(existing.getSpec());

        UIUtils.addFormRow(form, gbc, 0, "Nom", fNom);
        UIUtils.addFormRow(form, gbc, 1, "Prénom", fPrenom);
        UIUtils.addFormRow(form, gbc, 2, "Date Naissance", fDate);
        UIUtils.addFormRow(form, gbc, 3, "Email", fEmail);
        UIUtils.addFormRow(form, gbc, 4, "Spécialité", fSpec);

        JButton btnSave = UIUtils.primaryButton(existing == null ? "Ajouter" : "Enregistrer");
        gbc.gridx = 0; gbc.gridy = 5; gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.CENTER;
        form.add(btnSave, gbc);

        btnSave.addActionListener(e -> {
            try {
                Etudiant et = new Etudiant(
                    existing == null ? 0 : existing.getId(),
                    fNom.getText().trim(), fPrenom.getText().trim(),
                    fDate.getText().trim(), fEmail.getText().trim(), fSpec.getText().trim()
                );
                if (existing == null) dao.insert(et); else dao.update(et);
                loadData();
                dialog.dispose();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(dialog, "Erreur: " + ex.getMessage());
            }
        });

        dialog.add(form);
        dialog.setVisible(true);
    }
}
