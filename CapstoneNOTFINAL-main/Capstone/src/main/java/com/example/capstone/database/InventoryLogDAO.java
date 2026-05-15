package com.example.capstone.database;

import com.example.capstone.model.InventoryLog;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class InventoryLogDAO {

    private Connection getConnection() {
        return DBConnection.getInstance().getConnection();
    }

    public List<InventoryLog> getRecentLogs() {
        List<InventoryLog> logs = new ArrayList<>();
        String sql = "SELECT il.*, p.name AS product_name, COALESCE(u.full_name, 'System') AS user_name "
                + "FROM inventory_logs il "
                + "JOIN products p ON il.product_id = p.product_id "
                + "LEFT JOIN users u ON il.user_id = u.user_id "
                + "ORDER BY il.logged_at DESC, il.log_id DESC";

        try {
            Statement statement = getConnection().createStatement();
            ResultSet resultSet = statement.executeQuery(sql);

            while (resultSet.next()) {
                InventoryLog log = new InventoryLog();
                log.setLogId(resultSet.getInt("log_id"));
                log.setProductId(resultSet.getInt("product_id"));
                log.setProductName(resultSet.getString("product_name"));
                log.setUserName(resultSet.getString("user_name"));
                log.setChangeType(resultSet.getString("change_type"));
                log.setQuantityBefore(resultSet.getInt("quantity_before"));
                log.setQuantityChange(resultSet.getInt("quantity_change"));
                log.setQuantityAfter(resultSet.getInt("quantity_after"));
                log.setNote(resultSet.getString("note"));
                log.setLoggedAt(String.valueOf(resultSet.getTimestamp("logged_at")));
                logs.add(log);
            }
        } catch (Exception e) {
            System.out.println("Error loading inventory logs: " + e.getMessage());
        }

        return logs;
    }
}
