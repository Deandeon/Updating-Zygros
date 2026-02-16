package com.zygrospsgen.passwordmanager;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class PasswordDAO {

    // Get ALL saved passwords - FIXED COLUMN NAMES
    public static List<PasswordEntry> getAllPasswords(int userId) {
        List<PasswordEntry> list = new ArrayList<>();
        String sql = "SELECT pass_id, user_id, site_name, site_username, password, created_at " +
                "FROM passwords WHERE user_id = ?";

        try (Connection conn = DBConnection.connect();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, userId);
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                PasswordEntry entry = new PasswordEntry(
                        rs.getInt("pass_id"),
                        rs.getInt("user_id"),
                        rs.getString("site_name"),
                        rs.getString("site_username"),
                        rs.getString("password"),
                        rs.getString("created_at")
                );
                list.add(entry);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return list;
    }

    // Search passwords - FIXED COLUMN NAMES
    public static List<PasswordEntry> searchPasswords(int userId, String keyword) {
        List<PasswordEntry> list = new ArrayList<>();
        String sql = "SELECT pass_id, user_id, site_name, site_username, password, created_at " +
                "FROM passwords WHERE user_id = ? " +
                "AND (site_name LIKE ? OR site_username LIKE ?)";

        try (Connection conn = DBConnection.connect();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            String query = "%" + keyword + "%";
            pstmt.setInt(1, userId);
            pstmt.setString(2, query);
            pstmt.setString(3, query);

            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                PasswordEntry entry = new PasswordEntry(
                        rs.getInt("pass_id"),
                        rs.getInt("user_id"),
                        rs.getString("site_name"),
                        rs.getString("site_username"),
                        rs.getString("password"),
                        rs.getString("created_at")
                );
                list.add(entry);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return list;
    }

    // Insert password - FIXED COLUMN NAMES
    public static void addPassword(int userId, String siteName, String siteUsername, String password) {
        String sql = "INSERT INTO passwords(user_id, site_name, site_username, password) " +
                "VALUES(?, ?, ?, ?)";

        try (Connection conn = DBConnection.connect();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, userId);
            pstmt.setString(2, siteName);
            pstmt.setString(3, siteUsername);
            pstmt.setString(4, password);
            pstmt.executeUpdate();

            System.out.println("Password saved successfully!");

        } catch (SQLException e) {
            System.out.println("Error inserting password: " + e.getMessage());
        }
    }

    public static void addPassword(PasswordEntry entry) {
        addPassword(entry.getUserId(), entry.getSiteName(), entry.getSiteUsername(), entry.getPassword());
    }

}