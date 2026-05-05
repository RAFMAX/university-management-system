package dao;

import db.DBConnection;
import model.Etudiant;
import java.sql.*;
import java.util.*;

public class EtudiantDAO {

    public List<Etudiant> getAll() throws SQLException {
        List<Etudiant> list = new ArrayList<>();
        String sql = "SELECT * FROM ETUDIANT";
        try (Statement st = DBConnection.getConnection().createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                list.add(new Etudiant(
                    rs.getInt("ID_Etudiant"),
                    rs.getString("Nom_Et"),
                    rs.getString("Prenom_Et"),
                    rs.getString("Date_N_Et"),
                    rs.getString("Email_Et"),
                    rs.getString("Spec_Et")
                ));
            }
        }
        return list;
    }

    public void insert(Etudiant e) throws SQLException {
        String sql = "INSERT INTO ETUDIANT (Nom_Et, Prenom_Et, Date_N_Et, Email_Et, Spec_Et) VALUES (?,?,?,?,?)";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setString(1, e.getNom());
            ps.setString(2, e.getPrenom());
            ps.setString(3, e.getDateNaissance());
            ps.setString(4, e.getEmail());
            ps.setString(5, e.getSpec());
            ps.executeUpdate();
        }
    }

    public void update(Etudiant e) throws SQLException {
        String sql = "UPDATE ETUDIANT SET Nom_Et=?, Prenom_Et=?, Date_N_Et=?, Email_Et=?, Spec_Et=? WHERE ID_Etudiant=?";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setString(1, e.getNom());
            ps.setString(2, e.getPrenom());
            ps.setString(3, e.getDateNaissance());
            ps.setString(4, e.getEmail());
            ps.setString(5, e.getSpec());
            ps.setInt(6, e.getId());
            ps.executeUpdate();
        }
    }

    public void delete(int id) throws SQLException {
        String sql = "DELETE FROM ETUDIANT WHERE ID_Etudiant=?";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    // Returns students who failed at least one module (Mod_Av < 10)
    public List<String[]> getEnRattrapage() throws SQLException {
        List<String[]> list = new ArrayList<>();
        String sql = """
            SELECT DISTINCT e.ID_Etudiant, e.Nom_Et, e.Prenom_Et
            FROM ETUDIANT e
            JOIN INSCRIPTION i ON e.ID_Etudiant = i.ID_Etudiant
            WHERE i.Mod_Av < 10 AND i.Valide = 0
        """;
        try (Statement st = DBConnection.getConnection().createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next())
                list.add(new String[]{
                    rs.getString("ID_Etudiant"),
                    rs.getString("Nom_Et"),
                    rs.getString("Prenom_Et")
                });
        }
        return list;
    }

    // Returns students who obtained diploma
    public List<String[]> getDiplomes() throws SQLException {
        List<String[]> list = new ArrayList<>();
        String sql = """
            SELECT e.ID_Etudiant, e.Nom_Et, e.Prenom_Et, d.Date_D
            FROM ETUDIANT e
            JOIN DIPLOME d ON e.ID_Etudiant = d.ID_Etudiant
        """;
        try (Statement st = DBConnection.getConnection().createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next())
                list.add(new String[]{
                    rs.getString("ID_Etudiant"),
                    rs.getString("Nom_Et"),
                    rs.getString("Prenom_Et"),
                    rs.getString("Date_D")
                });
        }
        return list;
    }
}
