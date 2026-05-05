package dao;

import db.DBConnection;
import model.Module;
import java.sql.*;
import java.util.*;

public class ModuleDAO {

    public List<Module> getAll() throws SQLException {
        List<Module> list = new ArrayList<>();
        try (Statement st = DBConnection.getConnection().createStatement();
             ResultSet rs = st.executeQuery("SELECT * FROM MODULE")) {
            while (rs.next())
                list.add(new Module(
                    rs.getInt("ID_Module"),
                    rs.getString("Nom_M"),
                    rs.getInt("Coef_M"),
                    rs.getInt("Vol_M"),
                    rs.getInt("ID_En")
                ));
        }
        return list;
    }

    public void insert(Module m) throws SQLException {
        String sql = "INSERT INTO MODULE (Nom_M, Coef_M, Vol_M, ID_En) VALUES (?,?,?,?)";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setString(1, m.getNom());
            ps.setInt(2, m.getCoefficient());
            ps.setInt(3, m.getVolumeHoraire());
            ps.setInt(4, m.getIdEnseignant());
            ps.executeUpdate();
        }
    }

    public void update(Module m) throws SQLException {
        String sql = "UPDATE MODULE SET Nom_M=?, Coef_M=?, Vol_M=?, ID_En=? WHERE ID_Module=?";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setString(1, m.getNom());
            ps.setInt(2, m.getCoefficient());
            ps.setInt(3, m.getVolumeHoraire());
            ps.setInt(4, m.getIdEnseignant());
            ps.setInt(5, m.getId());
            ps.executeUpdate();
        }
    }

    public void delete(int id) throws SQLException {
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(
                "DELETE FROM MODULE WHERE ID_Module=?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }
}
