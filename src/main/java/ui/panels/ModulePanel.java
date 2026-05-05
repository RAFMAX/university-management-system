package ui.panels;


import dao.*;
import model.*;
import model.Module;
import ui.UIUtils;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class ModulePanel extends JPanel {



    private final ModuleDAO moduleDAO       = new ModuleDAO();
    private final EnseignantDAO enseignantDAO = new EnseignantDAO();
    private final EtudiantDAO etudiantDAO   = new EtudiantDAO();
    private final NoteDAO noteDAO           = new NoteDAO();
    private JTable table;
    private DefaultTableModel model;
	public ModulePanel() {
		try {
	        ModuleDAO test = new ModuleDAO();
	        test.getAll();
	    } catch (Exception e) {
	        JOptionPane.showMessageDialog(null, "DB Error: " + e.getMessage());
	    }
		setLayout(new BorderLayout());
        setBackground(UIUtils.BG);
        add(UIUtils.sectionHeader("Gestion des Modules"), BorderLayout.NORTH);

        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 8));
        toolbar.setOpaque(false);
        JButton btnAdd    = UIUtils.primaryButton("+ Ajouter");
        JButton btnEdit   = UIUtils.primaryButton("✎ Modifier");
        JButton btnDel    = UIUtils.dangerButton("✕ Supprimer");
        JButton btnInscr  = UIUtils.successButton("➕ Inscrire Étudiant");
        JButton btnRef    = UIUtils.successButton("↻ Actualiser");
        toolbar.add(btnAdd); toolbar.add(btnEdit); toolbar.add(btnDel);
        toolbar.add(btnInscr); toolbar.add(btnRef);

        table = UIUtils.styledTable(new String[]{"ID", "Nom", "Coefficient", "Vol. Horaire", "ID Enseignant"});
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
            if (row < 0) { JOptionPane.showMessageDialog(this, "Sélectionner un module."); return; }
            int id = (int) model.getValueAt(table.convertRowIndexToModel(row), 0);
            try {
                Module m = moduleDAO.getAll().stream().filter(x -> x.getId() == id).findFirst().orElse(null);
                showForm(m);
            } catch (Exception ex) { JOptionPane.showMessageDialog(this, ex.getMessage()); }
        });
        btnDel.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row < 0) { JOptionPane.showMessageDialog(this, "Sélectionner un module."); return; }
            int id = (int) model.getValueAt(table.convertRowIndexToModel(row), 0);
            if (JOptionPane.showConfirmDialog(this, "Supprimer ?", "Confirmation", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
                try { moduleDAO.delete(id); loadData(); }
                catch (Exception ex) { JOptionPane.showMessageDialog(this, ex.getMessage()); }
            }
        });
        btnInscr.addActionListener(e -> showInscrireDialog());
        btnRef.addActionListener(e -> loadData());
    }

    private void loadData() {
        model.setRowCount(0);
        try {
            for (Module m : moduleDAO.getAll())
                model.addRow(new Object[]{m.getId(), m.getNom(), m.getCoefficient(), m.getVolumeHoraire(), m.getIdEnseignant()});
        } catch (Exception ex) { JOptionPane.showMessageDialog(this, ex.getMessage()); }
    }

    private void showForm(Module existing) {
        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this),
            existing == null ? "Ajouter Module" : "Modifier Module", true);
        dialog.setSize(400, 280);
        dialog.setLocationRelativeTo(this);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(6, 6, 6, 6);

        JTextField fNom   = UIUtils.formField(""); if (existing != null) fNom.setText(existing.getNom());
        JTextField fCoef  = UIUtils.formField(""); if (existing != null) fCoef.setText(String.valueOf(existing.getCoefficient()));
        JTextField fVol   = UIUtils.formField(""); if (existing != null) fVol.setText(String.valueOf(existing.getVolumeHoraire()));

        // Enseignant combo
        JComboBox<Enseignant> cbEns = new JComboBox<>();
        try {
            for (Enseignant en : enseignantDAO.getAll()) cbEns.addItem(en);
            if (existing != null) {
                for (int i = 0; i < cbEns.getItemCount(); i++)
                    if (cbEns.getItemAt(i).getId() == existing.getIdEnseignant()) { cbEns.setSelectedIndex(i); break; }
            }
        } catch (Exception ex) { JOptionPane.showMessageDialog(this, ex.getMessage()); }

        UIUtils.addFormRow(form, gbc, 0, "Nom", fNom);
        UIUtils.addFormRow(form, gbc, 1, "Coefficient", fCoef);
        UIUtils.addFormRow(form, gbc, 2, "Volume Horaire", fVol);
        UIUtils.addFormRow(form, gbc, 3, "Enseignant", cbEns);

        JButton btnSave = UIUtils.primaryButton(existing == null ? "Ajouter" : "Enregistrer");
        gbc.gridx = 0; gbc.gridy = 4; gbc.gridwidth = 2;
        form.add(btnSave, gbc);

        btnSave.addActionListener(e -> {
            try {
                Enseignant selEns = (Enseignant) cbEns.getSelectedItem();
                if (selEns == null) {
                    JOptionPane.showMessageDialog(dialog, "Veuillez sélectionner un enseignant.");
                    return;
                }
                Module m = new Module(
                    existing == null ? 0 : existing.getId(),
                    fNom.getText().trim(),
                    Integer.parseInt(fCoef.getText().trim()),
                    Integer.parseInt(fVol.getText().trim()),
                    selEns.getId()
                );
                if (existing == null) moduleDAO.insert(m); else moduleDAO.update(m);
                loadData(); dialog.dispose();
            } catch (Exception ex) { JOptionPane.showMessageDialog(dialog, "Erreur: " + ex.getMessage()); }
        });

        dialog.add(form);
        dialog.setVisible(true);
    }

    private void showInscrireDialog() {
        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "Inscrire Étudiant à un Module", true);
        dialog.setSize(380, 200);
        dialog.setLocationRelativeTo(this);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(8, 6, 8, 6);

        JComboBox<Etudiant> cbEt  = new JComboBox<>();
        JComboBox<Module>   cbMod = new JComboBox<>();
        try {
            for (Etudiant e : etudiantDAO.getAll()) cbEt.addItem(e);
            for (Module m : moduleDAO.getAll())     cbMod.addItem(m);
        } catch (Exception ex) { JOptionPane.showMessageDialog(this, ex.getMessage()); }

        UIUtils.addFormRow(form, gbc, 0, "Étudiant", cbEt);
        UIUtils.addFormRow(form, gbc, 1, "Module", cbMod);

        JButton btnSave = UIUtils.primaryButton("Inscrire");
        gbc.gridx = 0; gbc.gridy = 2; gbc.gridwidth = 2;
        form.add(btnSave, gbc);

        btnSave.addActionListener(e -> {
            try {
                Etudiant et = (Etudiant) cbEt.getSelectedItem();
                Module   m  = (Module)   cbMod.getSelectedItem();
                if (et == null || m == null) {
                    JOptionPane.showMessageDialog(dialog, "Veuillez sélectionner un étudiant et un module.");
                    return;
                }
                noteDAO.inscrire(et.getId(), m.getId());
                JOptionPane.showMessageDialog(dialog, "Inscription réussie !");
                dialog.dispose();
            } catch (Exception ex) { JOptionPane.showMessageDialog(dialog, "Erreur: " + ex.getMessage()); }
        });

        dialog.add(form);
        dialog.setVisible(true);
    }
}
