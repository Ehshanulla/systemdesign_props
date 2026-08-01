package org.example;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class DBUtil {

    private static final String URL = "jdbc:mysql://localhost:3306/circuit_db";
    private static final String USER = "root";
    private static final String PASSWORD = "Yoyohoney@786";

    public static Connection getConnection() throws Exception {
        Class.forName("com.mysql.cj.jdbc.Driver");
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    public static boolean isServiceUp(String serviceName) {
        String query = "SELECT status FROM service_registry WHERE service_name = ?";
        System.out.println("DB CALL HAPPENING");
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(query)) {

            ps.setString(1, serviceName);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                return "UP".equalsIgnoreCase(rs.getString("status"));
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
        return false; // Default to DOWN if DB fails
    }
}
