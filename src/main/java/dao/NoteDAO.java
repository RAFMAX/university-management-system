package dao;

import db.DBConnection;
import model.Etudiant;

import java.sql.*;
import java.util.*;

public class NoteDAO {

    public void insertNote(int idEtudiant, int idModule, double valeur, String type, String session) throws SQLException {
        String sql = "INSERT INTO NOTE (Note_V, Note_T, Note_S, ID_Etudiant, ID_Module) VALUES (?,?,?,?,?)";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setDouble(1, valeur);
            ps.setString(2, type);
            ps.setString(3, session);
            ps.setInt(4, idEtudiant);
            ps.setInt(5, idModule);
            ps.executeUpdate();
        }
    }

    public List<String[]> getNotesAvant(int idEtudiant) throws SQLException {
        List<String[]> list = new ArrayList<>();
        String sql = """
            SELECT m.Nom_M, n.Note_T, n.Note_V
            FROM NOTE n
            JOIN MODULE m ON n.ID_Module = m.ID_Module
            WHERE n.ID_Etudiant = ? AND n.Note_S = 'Normale'
            ORDER BY m.Nom_M
        """;
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setInt(1, idEtudiant);
            ResultSet rs = ps.executeQuery();
            while (rs.next())
                list.add(new String[]{
                    rs.getString("Nom_M"),
                    rs.getString("Note_T"),
                    String.valueOf(rs.getDouble("Note_V"))
                });
        }
        return list;
    }

    public List<String[]> getNotesApres(int idEtudiant) throws SQLException {
        List<String[]> list = new ArrayList<>();
        String sql = """
            SELECT m.Nom_M, n.Note_T, n.Note_S, n.Note_V
            FROM NOTE n
            JOIN MODULE m ON n.ID_Module = m.ID_Module
            WHERE n.ID_Etudiant = ?
            ORDER BY m.Nom_M, n.Note_S
        """;
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setInt(1, idEtudiant);
            ResultSet rs = ps.executeQuery();
            while (rs.next())
                list.add(new String[]{
                    rs.getString("Nom_M"),
                    rs.getString("Note_T"),
                    rs.getString("Note_S"),
                    String.valueOf(rs.getDouble("Note_V"))
                });
        }
        return list;
    }

    public List<String[]> getMoyennesAvant(int idEtudiant) throws SQLException {
        List<String[]> list = new ArrayList<>();
        String sql = """
            SELECT m.Nom_M,
                   MAX(CASE WHEN n.Note_T='CC' THEN n.Note_V END) AS cc,
                   MAX(CASE WHEN n.Note_T='Examen' THEN n.Note_V END) AS exam,
                   i.Mod_Av
            FROM INSCRIPTION i
            JOIN MODULE m ON i.ID_Module = m.ID_Module
            LEFT JOIN NOTE n ON n.ID_Etudiant = i.ID_Etudiant AND n.ID_Module = i.ID_Module AND n.Note_S = 'Normale'
            WHERE i.ID_Etudiant = ?
            GROUP BY m.Nom_M, i.Mod_Av
        """;
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setInt(1, idEtudiant);
            ResultSet rs = ps.executeQuery();
            while (rs.next())
                list.add(new String[]{
                    rs.getString("Nom_M"),
                    rs.getString("cc"),
                    rs.getString("exam"),
                    rs.getString("Mod_Av")
                });
        }
        return list;
    }

    public List<String[]> getMoyennesApres(int idEtudiant) throws SQLException {
        List<String[]> list = new ArrayList<>();
        String sql = """
            SELECT m.Nom_M, i.Mod_Av, i.Mod_Ap, i.Valide,
                   CASE WHEN i.Mod_Ap IS NOT NULL THEN
                       CASE WHEN i.Mod_Ap > i.Mod_Av THEN i.Mod_Ap ELSE i.Mod_Av END
                   ELSE i.Mod_Av END AS Finale
            FROM INSCRIPTION i
            JOIN MODULE m ON i.ID_Module = m.ID_Module
            WHERE i.ID_Etudiant = ?
        """;
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setInt(1, idEtudiant);
            ResultSet rs = ps.executeQuery();
            while (rs.next())
                list.add(new String[]{
                    rs.getString("Nom_M"),
                    rs.getString("Mod_Av"),
                    rs.getString("Mod_Ap") != null ? rs.getString("Mod_Ap") : "-",
                    rs.getString("Finale"),
                    rs.getInt("Valide") == 1 ? "Validé" : "Non validé"
                });
        }
        return list;
    }

    public void inscrire(int idEtudiant, int idModule) throws SQLException {
        String sql = "INSERT INTO INSCRIPTION (ID_Etudiant, ID_Module) VALUES (?,?)";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setInt(1, idEtudiant);
            ps.setInt(2, idModule);
            ps.executeUpdate();
        }
    }

    public void updateMoyenneAvant(int idEtudiant, int idModule, double moy) throws SQLException {
        String sql = "UPDATE INSCRIPTION SET Mod_Av=?, Valide=? WHERE ID_Etudiant=? AND ID_Module=?";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setDouble(1, moy);
            if (moy >= 10) {
            	ps.setInt(2, 1);	
            }else {
            	ps.setInt(2, 0);
            }
            ps.setInt(3, idEtudiant);
            ps.setInt(4, idModule);
            ps.executeUpdate();
        }
    }

    public void updateMoyenneApres(int idEtudiant, int idModule, double moy) throws SQLException {
        String sql = "UPDATE INSCRIPTION SET Mod_Ap=?, Valide=? WHERE ID_Etudiant=? AND ID_Module=?";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setDouble(1, moy);
            if (moy >= 10) {
            	ps.setInt(2, 1);	
            }else {
            	ps.setInt(2, 0);
            }
            ps.setInt(3, idEtudiant);
            ps.setInt(4, idModule);
            ps.executeUpdate();
        }
    }
    
}
