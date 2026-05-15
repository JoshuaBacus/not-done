package com.example.capstone.database;

import com.example.capstone.model.Product;
import com.example.capstone.model.SaleRecord;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

public class SalesDAO {

    private final ProductDAO productDAO = new ProductDAO();

    private Connection getConnection() {
        return DBConnection.getInstance().getConnection();
    }

    public boolean recordSale(int productId, int quantitySold, Integer userId, String note) {
        Product product = productDAO.getById(productId);

        if (product == null || quantitySold <= 0 || product.getQuantity() < quantitySold) {
            return false;
        }

        double subtotal = product.getPrice() * quantitySold;
        Connection connection = getConnection();

        try {
            connection.setAutoCommit(false);

            int saleId;
            String saleSql = "INSERT INTO sales (user_id, total_amount, notes) VALUES (?, ?, ?)";
            PreparedStatement saleStatement = connection.prepareStatement(saleSql, Statement.RETURN_GENERATED_KEYS);

            if (userId == null) {
                saleStatement.setNull(1, Types.INTEGER);
            } else {
                saleStatement.setInt(1, userId);
            }

            saleStatement.setDouble(2, subtotal);
            saleStatement.setString(3, note);
            saleStatement.executeUpdate();

            ResultSet keys = saleStatement.getGeneratedKeys();
            if (!keys.next()) {
                connection.rollback();
                return false;
            }
            saleId = keys.getInt(1);

            String itemSql = "INSERT INTO sale_items (sale_id, product_id, quantity_sold, unit_price, subtotal) "
                    + "VALUES (?, ?, ?, ?, ?)";
            PreparedStatement itemStatement = connection.prepareStatement(itemSql);
            itemStatement.setInt(1, saleId);
            itemStatement.setInt(2, productId);
            itemStatement.setInt(3, quantitySold);
            itemStatement.setDouble(4, product.getPrice());
            itemStatement.setDouble(5, subtotal);
            itemStatement.executeUpdate();

            connection.commit();
            return true;
        } catch (Exception e) {
            try {
                connection.rollback();
            } catch (Exception rollbackError) {
                System.out.println("Rollback failed: " + rollbackError.getMessage());
            }
            System.out.println("Error recording sale: " + e.getMessage());
            return false;
        } finally {
            try {
                connection.setAutoCommit(true);
            } catch (Exception e) {
                System.out.println("Could not reset transaction state: " + e.getMessage());
            }
        }
    }

    public List<SaleRecord> getSalesReport() {
        List<SaleRecord> sales = new ArrayList<>();
        String sql = "SELECT s.sale_id, s.sale_date, COALESCE(u.full_name, 'System') AS recorded_by, "
                + "p.name AS product_name, si.quantity_sold, si.unit_price, si.subtotal, s.total_amount "
                + "FROM sales s "
                + "LEFT JOIN users u ON s.user_id = u.user_id "
                + "JOIN sale_items si ON s.sale_id = si.sale_id "
                + "JOIN products p ON si.product_id = p.product_id "
                + "ORDER BY s.sale_date DESC, s.sale_id DESC";

        try {
            Statement statement = getConnection().createStatement();
            ResultSet resultSet = statement.executeQuery(sql);

            while (resultSet.next()) {
                SaleRecord sale = new SaleRecord();
                sale.setSaleId(resultSet.getInt("sale_id"));
                sale.setSaleDate(String.valueOf(resultSet.getTimestamp("sale_date")));
                sale.setRecordedBy(resultSet.getString("recorded_by"));
                sale.setProductName(resultSet.getString("product_name"));
                sale.setQuantitySold(resultSet.getInt("quantity_sold"));
                sale.setUnitPrice(resultSet.getDouble("unit_price"));
                sale.setSubtotal(resultSet.getDouble("subtotal"));
                sale.setTotalAmount(resultSet.getDouble("total_amount"));
                sales.add(sale);
            }
        } catch (Exception e) {
            System.out.println("Error loading sales: " + e.getMessage());
        }

        return sales;
    }
}
