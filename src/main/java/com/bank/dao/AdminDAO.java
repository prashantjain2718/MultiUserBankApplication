package com.bank.dao;

import com.bank.entity.User;
import com.bank.util.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class AdminDAO {

    public List<User> getPendingDeletions() {
        String sql = "SELECT u.*, un.First_Name, un.Last_Name FROM User u " +
                     "LEFT JOIN User_Name un ON u.UID = un.UID " +
                     "WHERE u.Deletion_Requested_At IS NOT NULL";
        List<User> list = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                User user = new User();
                user.setUid(rs.getString("UID"));
                user.setUname(rs.getString("Uname"));
                user.setDeletionRequestedAt(rs.getTimestamp("Deletion_Requested_At"));
                user.setFirstName(rs.getString("First_Name"));
                user.setLastName(rs.getString("Last_Name"));
                list.add(user);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public void rejectDeletion(String uid) {
        String sql = "UPDATE User SET Status = 'ACTIVE', Deletion_Requested_At = NULL WHERE UID = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, uid);
            stmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void approveAndArchive(String uid) {
        String archiveUserSql = "INSERT INTO Deleted_Users (UID, Uname, First_Name, Last_Name, Mobile_No, Role) " +
                "SELECT u.UID, u.Uname, un.First_Name, un.Last_Name, u.Mobile_No, u.Role FROM User u " +
                "LEFT JOIN User_Name un ON u.UID = un.UID WHERE u.UID = ?";
                
        String archiveAcctSql = "INSERT INTO Deleted_Accounts (AC_No, UID, Uname, AC_Type, Balance) " +
                "SELECT AC_No, UID, Uname, AC_Type, Balance FROM Account WHERE UID = ?";
                
        String deleteSql = "DELETE FROM User WHERE UID = ?";

        Connection conn = null;
        try {
            conn = DatabaseConnection.getConnection();
            conn.setAutoCommit(false);

            try (PreparedStatement s1 = conn.prepareStatement(archiveUserSql);
                 PreparedStatement s2 = conn.prepareStatement(archiveAcctSql);
                 PreparedStatement s3 = conn.prepareStatement(deleteSql)) {

                s1.setString(1, uid);
                s1.executeUpdate();

                s2.setString(1, uid);
                s2.executeUpdate();

                s3.setString(1, uid);
                s3.executeUpdate(); // Will cascade delete accounts & user_names due to FK ON DELETE CASCADE

                conn.commit();
            } catch (SQLException ex) {
                conn.rollback();
                throw ex;
            } finally {
                conn.setAutoCommit(true);
            }
        } catch (SQLException e) {
            e.printStackTrace();
            throw new RuntimeException("Failed to archive and delete.");
        }
    }

    public List<String> getLoginHistory(String uid) {
        String sql = "SELECT Login_Timestamp FROM Login_History WHERE UID = ? ORDER BY Login_Timestamp DESC";
        List<String> list = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, uid);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                list.add(rs.getTimestamp("Login_Timestamp").toString());
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public List<String> getDeletedUsersRecords() {
        String sql = "SELECT * FROM Deleted_Users ORDER BY Archived_At DESC";
        List<String> records = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                String record = String.format("Archive ID: %d | UID: %s | Username: %s | Name: %s %s | Mobile: %s | Role: %s | Archived_At: %s",
                        rs.getInt("Archive_ID"),
                        rs.getString("UID"),
                        rs.getString("Uname"),
                        rs.getString("First_Name"),
                        rs.getString("Last_Name"),
                        rs.getString("Mobile_No"),
                        rs.getString("Role"),
                        rs.getTimestamp("Archived_At"));
                records.add(record);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return records;
    }
}
