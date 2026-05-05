package dao;

import db.DBConnection;
import model.Enseignant;
import java.sql.*;
import java.util.*;

public class EnseignantDAO {

    public List<Enseignant> getAll() throws SQLException {
        List<Enseignant> list = new ArrayList<>();
        try (Statement st = DBConnection.getConnection().createStatement();
             ResultSet rs = st.executeQuery("SELECT * FROM ENSEIGNANT")) {
            while (rs.next())
                list.add(new Enseignant(
                    rs.getInt("ID_En"),
                    rs.getString("Nom_En"),
                    rs.getString("Spec_En")
                ));
        }
        return list;
    }

    public void insert(Enseignant e) throws SQLException {
        String sql = "INSERT INTO ENSEIGNANT (Nom_En, Spec_En) VALUES (?,?)";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setString(1, e.getNom());
            ps.setString(2, e.getSpecialite());
            ps.executeUpdate();
        }
    }

    public void update(Enseignant e) throws SQLException {
        String sql = "UPDATE ENSEIGNANT SET Nom_En=?, Spec_En=? WHERE ID_En=?";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setString(1, e.getNom());
            ps.setString(2, e.getSpecialite());
            ps.setInt(3, e.getId());
            ps.executeUpdate();
        }
    }

    public void delete(int id) throws SQLException {
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(
                "DELETE FROM ENSEIGNANT WHERE ID_En=?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }
}
