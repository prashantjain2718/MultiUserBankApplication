package com.bank.dao;

import com.bank.entity.Role;
import com.bank.entity.User;
import com.bank.util.DatabaseConnection;

import java.sql.*;

public class UserDAO {

    public boolean save(User user) {
        String sql1 = "INSERT INTO User (UID, Uname, Password, Mobile_No, Role, Status) VALUES (?, ?, ?, ?, ?, ?)";
        String sql2 = "INSERT INTO User_Name (UID, First_Name, Last_Name) VALUES (?, ?, ?)";
        
        Connection conn = null;
        try {
            conn = DatabaseConnection.getConnection();
            conn.setAutoCommit(false);
            
            try (PreparedStatement stmt1 = conn.prepareStatement(sql1);
                 PreparedStatement stmt2 = conn.prepareStatement(sql2)) {
                 
                stmt1.setString(1, user.getUid());
                stmt1.setString(2, user.getUname());
                stmt1.setString(3, user.getPassword());
                stmt1.setString(4, user.getMobileNo());
                stmt1.setString(5, user.getRole().name());
                stmt1.setString(6, user.getStatus());
                stmt1.executeUpdate();

                stmt2.setString(1, user.getUid());
                stmt2.setString(2, user.getFirstName());
                stmt2.setString(3, user.getLastName());
                stmt2.executeUpdate();
                
                conn.commit();
                return true;
            } catch (SQLException ex) {
                conn.rollback();
                ex.printStackTrace();
                return false;
            } finally {
                conn.setAutoCommit(true);
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public User findByUname(String uname) {
        String sql = "SELECT u.*, un.First_Name, un.Last_Name FROM User u " +
                     "LEFT JOIN User_Name un ON u.UID = un.UID WHERE u.Uname = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, uname);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return extractUser(rs);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public User findById(String uid) {
        String sql = "SELECT u.*, un.First_Name, un.Last_Name FROM User u " +
                     "LEFT JOIN User_Name un ON u.UID = un.UID WHERE u.UID = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, uid);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return extractUser(rs);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public void logLogin(String uid) {
        String sql = "INSERT INTO Login_History (UID, Login_Timestamp) VALUES (?, CURRENT_TIMESTAMP)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, uid);
            stmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public boolean requestDeletion(String uid) {
        String sql = "UPDATE User SET Status = 'PENDING_DELETION', Deletion_Requested_At = CURRENT_TIMESTAMP WHERE UID = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, uid);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    private User extractUser(ResultSet rs) throws SQLException {
        User user = new User();
        user.setUid(rs.getString("UID"));
        user.setUname(rs.getString("Uname"));
        user.setPassword(rs.getString("Password"));
        user.setMobileNo(rs.getString("Mobile_No"));
        user.setRole(Role.valueOf(rs.getString("Role")));
        user.setStatus(rs.getString("Status"));
        user.setDeletionRequestedAt(rs.getTimestamp("Deletion_Requested_At"));
        user.setFirstName(rs.getString("First_Name"));
        user.setLastName(rs.getString("Last_Name"));
        return user;
    }
}
