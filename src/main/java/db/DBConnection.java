package db;

import java.sql.*;

public class DBConnection {

	private static final String URL = "jdbc:sqlserver://localhost:20811;databaseName=GestionUni;encrypt=false;trustServerCertificate=true";
    private static final String USER = "sa";
    private static final String PASS = "1234";
    private static Connection conn;


    public static Connection getConnection() throws SQLException {
        if (conn == null || conn.isClosed()) {
                conn = DriverManager.getConnection(URL, USER, PASS);
        }
        return conn;
    }
}
