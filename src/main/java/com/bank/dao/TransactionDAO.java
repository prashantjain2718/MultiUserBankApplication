package com.bank.dao;

import com.bank.entity.StatementDTO;
import com.bank.entity.Transaction;
import com.bank.util.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class TransactionDAO {

    public boolean save(Transaction tx) {
        String sql = "INSERT INTO Transaction (TID, AC_No, Timestamp, Amount, Cr_Dr, Sender, Receiver, Sender_Name, Receiver_Name) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
             
            stmt.setString(1, tx.getTid());
            stmt.setString(2, tx.getAcNo());
            stmt.setTimestamp(3, tx.getTimestamp() != null ? tx.getTimestamp() : new Timestamp(System.currentTimeMillis()));
            stmt.setDouble(4, tx.getAmount());
            stmt.setString(5, tx.getCrDr());
            stmt.setString(6, tx.getSender());
            stmt.setString(7, tx.getReceiver());
            stmt.setString(8, tx.getSenderName());
            stmt.setString(9, tx.getReceiverName());
            
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public List<StatementDTO> getEnrichedStatements(String acNo) {
        String sql = "SELECT TID, Timestamp, Amount, Cr_Dr, Sender, Receiver, Sender_Name, Receiver_Name " +
                     "FROM Transaction WHERE AC_No = ? ORDER BY Timestamp ASC";

        List<StatementDTO> statements = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
             
            stmt.setString(1, acNo);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                statements.add(new StatementDTO(
                        rs.getString("TID"),
                        rs.getTimestamp("Timestamp"),
                        rs.getDouble("Amount"),
                        rs.getString("Cr_Dr"),
                        rs.getString("Sender_Name"),
                        rs.getString("Receiver_Name"),
                        rs.getString("Sender"),
                        rs.getString("Receiver")
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return statements;
    }
}
