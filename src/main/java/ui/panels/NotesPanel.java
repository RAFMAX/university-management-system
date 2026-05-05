package ui.panels;

import dao.*;
import model.*;
import model.Module;
import ui.UIUtils;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class NotesPanel extends JPanel {

    private final NoteDAO noteDAO           = new NoteDAO();
    private final EtudiantDAO etudiantDAO   = new EtudiantDAO();
    private final ModuleDAO moduleDAO       = new ModuleDAO();

    public NotesPanel() {
        setLayout(new BorderLayout());
        setBackground(UIUtils.BG);
        add(UIUtils.sectionHeader("Gestion des Notes"), BorderLayout.NORTH);

        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 8));
        toolbar.setOpaque(false);

        JButton btnAddNote      = UIUtils.primaryButton("+ Ajouter Note");
        JButton btnNotesAvant   = UIUtils.primaryButton("Notes Avant Rattrapage");
        JButton btnMoyAvant     = UIUtils.primaryButton("Moyenne Avant");
        JButton btnRattrapage   = UIUtils.dangerButton("Étudiants en Rattrapage");
        JButton btnNotesApres   = UIUtils.primaryButton("Notes Après Rattrapage");
        JButton btnMoyApres     = UIUtils.primaryButton("Moyenne Après");

        toolbar.add(btnAddNote);
        toolbar.add(btnNotesAvant);
        toolbar.add(btnMoyAvant);
        toolbar.add(btnRattrapage);
        toolbar.add(btnNotesApres);
        toolbar.add(btnMoyApres);

        JTable table = UIUtils.styledTable(new String[]{"Module", "Type", "Session", "Valeur"});
        DefaultTableModel model = (DefaultTableModel) table.getModel();

        JPanel center = new JPanel(new BorderLayout());
        center.setOpaque(false);
        center.setBorder(BorderFactory.createEmptyBorder(0, 16, 16, 16));
        center.add(toolbar, BorderLayout.NORTH);
        center.add(new JScrollPane(table), BorderLayout.CENTER);
        add(center, BorderLayout.CENTER);

        btnAddNote.addActionListener(e -> showAddNoteDialog());

        btnNotesAvant.addActionListener(e -> {
            Etudiant et = pickEtudiant();
            if (et == null) return;
            try {
                List<String[]> rows = noteDAO.getNotesAvant(et.getId());
                model.setRowCount(0);
                model.setColumnIdentifiers(new String[]{"Module", "Type", "Session", "Valeur"});
                for (String[] r : rows)
                    model.addRow(new Object[]{r[0], r[1], "Normale", r[2]});
            } catch (Exception ex) { JOptionPane.showMessageDialog(this, ex.getMessage()); }
        });

        btnMoyAvant.addActionListener(e -> {
            Etudiant et = pickEtudiant();
            if (et == null) return;
            try {
                List<String[]> rows = noteDAO.getMoyennesAvant(et.getId());
                model.setRowCount(0);
                model.setColumnIdentifiers(new String[]{"Module", "CC", "Examen", "Moyenne Normale"});
                for (String[] r : rows) model.addRow(r);
            } catch (Exception ex) { JOptionPane.showMessageDialog(this, ex.getMessage()); }
        });

        btnRattrapage.addActionListener(e -> {
            try {
                List<String[]> rows = etudiantDAO.getEnRattrapage();
                model.setRowCount(0);
                model.setColumnIdentifiers(new String[]{"ID", "Nom", "Prénom"});
                for (String[] r : rows) model.addRow(r);
            } catch (Exception ex) { JOptionPane.showMessageDialog(this, ex.getMessage()); }
        });

        btnNotesApres.addActionListener(e -> {
            Etudiant et = pickEtudiant();
            if (et == null) return;
            try {
                List<String[]> rows = noteDAO.getNotesApres(et.getId());
                model.setRowCount(0);
                model.setColumnIdentifiers(new String[]{"Module", "Type", "Session", "Valeur"});
                for (String[] r : rows) model.addRow(r);
            } catch (Exception ex) { JOptionPane.showMessageDialog(this, ex.getMessage()); }
        });

        btnMoyApres.addActionListener(e -> {
            Etudiant et = pickEtudiant();
            if (et == null) return;
            try {
                List<String[]> rows = noteDAO.getMoyennesApres(et.getId());
                model.setRowCount(0);
                model.setColumnIdentifiers(new String[]{"Module", "Moy. Avant", "Moy. Rattrapage", "Moy. Finale", "Statut"});
                for (String[] r : rows) model.addRow(r);
            } catch (Exception ex) { JOptionPane.showMessageDialog(this, ex.getMessage()); }
        });
    }

    private Etudiant pickEtudiant() {
        try {
            List<Etudiant> list = etudiantDAO.getAll();
            Etudiant[] arr = list.toArray(new Etudiant[0]);
            return (Etudiant) JOptionPane.showInputDialog(
                this, "Choisir un étudiant:", "Sélection",
                JOptionPane.PLAIN_MESSAGE, null, arr, arr.length > 0 ? arr[0] : null
            );
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage());
            return null;
        }
    }

    private void showAddNoteDialog() {
        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "Ajouter Note", true);
        dialog.setSize(400, 320);
        dialog.setLocationRelativeTo(this);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(6, 6, 6, 6);

        JComboBox<Etudiant> cbEt  = new JComboBox<>();
        JComboBox<Module>   cbMod = new JComboBox<>();
        JTextField fVal           = UIUtils.formField("0 - 20");
        JComboBox<String> cbType  = new JComboBox<>(new String[]{"CC", "Examen", "Rattrapage"});
        JComboBox<String> cbSess  = new JComboBox<>(new String[]{"Normale", "Rattrapage"});

        try {
            for (Etudiant e : etudiantDAO.getAll()) cbEt.addItem(e);
            for (Module m : moduleDAO.getAll())     cbMod.addItem(m);
        } catch (Exception ex) { JOptionPane.showMessageDialog(this, ex.getMessage()); }

        UIUtils.addFormRow(form, gbc, 0, "Étudiant", cbEt);
        UIUtils.addFormRow(form, gbc, 1, "Module",   cbMod);
        UIUtils.addFormRow(form, gbc, 2, "Valeur",   fVal);
        UIUtils.addFormRow(form, gbc, 3, "Type",     cbType);
        UIUtils.addFormRow(form, gbc, 4, "Session",  cbSess);

        JButton btnSave = UIUtils.primaryButton("Enregistrer");
        gbc.gridx = 0; gbc.gridy = 5; gbc.gridwidth = 2;
        form.add(btnSave, gbc);

        btnSave.addActionListener(e -> {
            try {
                Etudiant et  = (Etudiant) cbEt.getSelectedItem();
                Module   mod = (Module)   cbMod.getSelectedItem();
                if (et == null || mod == null) {
                    JOptionPane.showMessageDialog(dialog, "Veuillez sélectionner un étudiant et un module.");
                    return;
                }
                double   val = Double.parseDouble(fVal.getText().trim());
                String   type = (String) cbType.getSelectedItem();
                String   sess = (String) cbSess.getSelectedItem();

                noteDAO.insertNote(et.getId(), mod.getId(), val, type, sess);

                // Auto-calculate and update moyennes in INSCRIPTION
                if (type.equals("CC") || type.equals("Examen")) {
                    recalcMoyenneNormale(et.getId(), mod.getId());
                } else if (type.equals("Rattrapage")) {
                    noteDAO.updateMoyenneApres(et.getId(), mod.getId(), val);
                }

                JOptionPane.showMessageDialog(dialog, "Note ajoutée !");
                dialog.dispose();
            } catch (Exception ex) { JOptionPane.showMessageDialog(dialog, "Erreur: " + ex.getMessage()); }
        });

        dialog.add(form);
        dialog.setVisible(true);
    }

    private void recalcMoyenneNormale(int idEt, int idMod) {
        try {
            Module mod = moduleDAO.getAll().stream().filter(m -> m.getId() == idMod).findFirst().orElse(null);
            if (mod == null) return;
            String modName = mod.getNom();

            List<String[]> notes = noteDAO.getNotesAvant(idEt);
            double cc = -1, exam = -1;
            for (String[] n : notes) {
                if (n[0].equals(modName)) {
                    if (n[1].equals("CC"))     cc   = Double.parseDouble(n[2]);
                    if (n[1].equals("Examen")) exam = Double.parseDouble(n[2]);
                }
            }
            if (cc >= 0 && exam >= 0) {
                double moy = (cc * 40 + exam * 60) / 100.0;
                noteDAO.updateMoyenneAvant(idEt, idMod, moy);
            }
        } catch (Exception ex) {
            System.err.println("recalc error: " + ex.getMessage());
        }
    }
}
