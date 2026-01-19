package com.example.inventorysystem;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;

public class Authentication {

    public static boolean validateLogin(String username, String password) {
        try (Connection conn = DBConnection.getConnection()) {
            String sql = "SELECT Password FROM Users WHERE Username = ?";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, username);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                String encrypted = rs.getString("Password");
                String decrypted = EncryptUtil.decrypt(encrypted);
                return password.equals(decrypted);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    // run once to insert admin user automatically (if table empty)
    public static void createDefaultUserIfNone(String username, String password) {
        try (Connection conn = DBConnection.getConnection()) {
            Statement st = conn.createStatement();
            ResultSet rs = st.executeQuery("SELECT COUNT(*) AS count FROM Users");
            rs.next();
            if (rs.getInt("count") == 0) {
                String enc = EncryptUtil.encrypt(password);
                PreparedStatement ps = conn.prepareStatement("INSERT INTO Users (Username, Password) VALUES (?, ?)");
                ps.setString(1, username);
                ps.setString(2, enc);
                ps.executeUpdate();
                System.out.println("✅ Default user created: " + username);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}

