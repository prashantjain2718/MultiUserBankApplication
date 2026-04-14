package com.bank.dao;

import com.bank.entity.Account;
import com.bank.util.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class AccountDAO {

    public boolean save(Account account) {
        String sql = "INSERT INTO Account (AC_No, UID, Uname, AC_Type, Balance, PIN, Status) VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
             
            stmt.setString(1, account.getAcNo());
            stmt.setString(2, account.getUid());
            stmt.setString(3, account.getUname());
            stmt.setString(4, account.getAcType());
            stmt.setDouble(5, account.getBalance());
            stmt.setString(6, account.getPin());
            stmt.setString(7, account.getStatus());
            
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public Account findById(String acNo) {
        String sql = "SELECT * FROM Account WHERE AC_No = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
             
            stmt.setString(1, acNo);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return extractAccount(rs);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public List<Account> findByUid(String uid) {
        String sql = "SELECT * FROM Account WHERE UID = ?";
        List<Account> accounts = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
             
            stmt.setString(1, uid);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                accounts.add(extractAccount(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return accounts;
    }

    public boolean updateBalance(String acNo, double newBalance) {
        String sql = "UPDATE Account SET Balance = ? WHERE AC_No = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
             
            stmt.setDouble(1, newBalance);
            stmt.setString(2, acNo);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean updateStatus(String acNo, String status) {
        String sql = "UPDATE Account SET Status = ? WHERE AC_No = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
             
            stmt.setString(1, status);
            stmt.setString(2, acNo);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean deleteById(String acNo) {
        String sql = "DELETE FROM Account WHERE AC_No = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
             
            stmt.setString(1, acNo);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    private Account extractAccount(ResultSet rs) throws SQLException {
        Account account = new Account();
        account.setAcNo(rs.getString("AC_No"));
        account.setUid(rs.getString("UID"));
        account.setUname(rs.getString("Uname"));
        account.setAcType(rs.getString("AC_Type"));
        account.setBalance(rs.getDouble("Balance"));
        account.setPin(rs.getString("PIN"));
        account.setStatus(rs.getString("Status"));
        return account;
    }
}
