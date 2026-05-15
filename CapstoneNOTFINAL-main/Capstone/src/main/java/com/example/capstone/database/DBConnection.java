package com.example.capstone.database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Simple Singleton database connection.
 * The synchronized methods show SYNCHRONIZATION.
 */
public class DBConnection {

    private static DBConnection instance;
    private Connection connection;

    private final String serverUrl =
            "jdbc:mysql://127.0.0.1:3306/" +
            "?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Asia/Manila";
    private final String databaseUrl =
            "jdbc:mysql://127.0.0.1:3306/inventory_db" +
            "?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Asia/Manila";
    private final String username = "root";
    private final String password = "";

    private DBConnection() {
        openConnection();
    }

    public static synchronized DBConnection getInstance() {
        if (instance == null) {
            instance = new DBConnection();
        }
        return instance;
    }

    public synchronized Connection getConnection() {
        try {
            if (connection == null || connection.isClosed()) {
                openConnection();
            }
        } catch (SQLException e) {
            System.out.println("Connection check error: " + e.getMessage());
        }
        return connection;
    }

    private void openConnection() {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            createDatabaseIfMissing();
            connection = DriverManager.getConnection(databaseUrl, username, password);
            createTablesIfMissing();
            System.out.println("Database connected.");
        } catch (ClassNotFoundException e) {
            System.out.println("MySQL driver not found.");
        } catch (SQLException e) {
            System.out.println("Database connection failed: " + e.getMessage());
        }
    }

    private void createDatabaseIfMissing() throws SQLException {
        try (Connection serverConnection = DriverManager.getConnection(serverUrl, username, password)) {
            serverConnection.createStatement().executeUpdate(
                    "CREATE DATABASE IF NOT EXISTS inventory_db "
                            + "CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci"
            );
        }
    }

    private void createTablesIfMissing() throws SQLException {
        createUsersTable();
        createCategoriesTable();
        createSuppliersTable();
        createProductsTable();
        createSalesTable();
        createSaleItemsTable();
        createInventoryLogsTable();
        createSaleTrigger();
        createDefaultAdmin();
    }

    private void createUsersTable() throws SQLException {
        connection.createStatement().executeUpdate(
                "CREATE TABLE IF NOT EXISTS users ("
                        + "user_id INT NOT NULL AUTO_INCREMENT,"
                        + "username VARCHAR(50) NOT NULL UNIQUE,"
                        + "password VARCHAR(255) NOT NULL,"
                        + "full_name VARCHAR(100) NOT NULL,"
                        + "role ENUM('admin','staff') NOT NULL DEFAULT 'staff',"
                        + "is_active TINYINT(1) NOT NULL DEFAULT 1,"
                        + "created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,"
                        + "PRIMARY KEY (user_id)"
                        + ")"
        );
    }

    private void createCategoriesTable() throws SQLException {
        connection.createStatement().executeUpdate(
                "CREATE TABLE IF NOT EXISTS categories ("
                        + "category_id INT NOT NULL AUTO_INCREMENT,"
                        + "name VARCHAR(100) NOT NULL UNIQUE,"
                        + "description TEXT,"
                        + "created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,"
                        + "PRIMARY KEY (category_id)"
                        + ")"
        );
    }

    private void createSuppliersTable() throws SQLException {
        connection.createStatement().executeUpdate(
                "CREATE TABLE IF NOT EXISTS suppliers ("
                        + "supplier_id INT NOT NULL AUTO_INCREMENT,"
                        + "name VARCHAR(150) NOT NULL,"
                        + "contact_name VARCHAR(100),"
                        + "phone VARCHAR(30),"
                        + "email VARCHAR(150),"
                        + "address TEXT,"
                        + "created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,"
                        + "PRIMARY KEY (supplier_id)"
                        + ")"
        );
    }

    private void createProductsTable() throws SQLException {
        connection.createStatement().executeUpdate(
                "CREATE TABLE IF NOT EXISTS products ("
                        + "product_id INT NOT NULL AUTO_INCREMENT,"
                        + "category_id INT,"
                        + "supplier_id INT,"
                        + "name VARCHAR(150) NOT NULL,"
                        + "description TEXT,"
                        + "quantity INT NOT NULL DEFAULT 0,"
                        + "price DECIMAL(10, 2) NOT NULL DEFAULT 0.00,"
                        + "low_stock_threshold INT NOT NULL DEFAULT 10,"
                        + "created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,"
                        + "updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,"
                        + "PRIMARY KEY (product_id),"
                        + "CONSTRAINT fk_product_category FOREIGN KEY (category_id) "
                        + "REFERENCES categories (category_id) ON DELETE SET NULL,"
                        + "CONSTRAINT fk_product_supplier FOREIGN KEY (supplier_id) "
                        + "REFERENCES suppliers (supplier_id) ON DELETE SET NULL"
                        + ")"
        );
    }

    private void createSalesTable() throws SQLException {
        connection.createStatement().executeUpdate(
                "CREATE TABLE IF NOT EXISTS sales ("
                        + "sale_id INT NOT NULL AUTO_INCREMENT,"
                        + "user_id INT,"
                        + "sale_date DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,"
                        + "total_amount DECIMAL(12, 2) NOT NULL DEFAULT 0.00,"
                        + "notes TEXT,"
                        + "PRIMARY KEY (sale_id),"
                        + "CONSTRAINT fk_sale_user FOREIGN KEY (user_id) "
                        + "REFERENCES users (user_id) ON DELETE SET NULL"
                        + ")"
        );
    }

    private void createSaleItemsTable() throws SQLException {
        connection.createStatement().executeUpdate(
                "CREATE TABLE IF NOT EXISTS sale_items ("
                        + "sale_item_id INT NOT NULL AUTO_INCREMENT,"
                        + "sale_id INT NOT NULL,"
                        + "product_id INT NOT NULL,"
                        + "quantity_sold INT NOT NULL,"
                        + "unit_price DECIMAL(10, 2) NOT NULL,"
                        + "subtotal DECIMAL(12, 2) NOT NULL,"
                        + "PRIMARY KEY (sale_item_id),"
                        + "CONSTRAINT fk_saleitem_sale FOREIGN KEY (sale_id) "
                        + "REFERENCES sales (sale_id) ON DELETE CASCADE,"
                        + "CONSTRAINT fk_saleitem_product FOREIGN KEY (product_id) "
                        + "REFERENCES products (product_id) ON DELETE RESTRICT"
                        + ")"
        );
    }

    private void createInventoryLogsTable() throws SQLException {
        connection.createStatement().executeUpdate(
                "CREATE TABLE IF NOT EXISTS inventory_logs ("
                        + "log_id INT NOT NULL AUTO_INCREMENT,"
                        + "product_id INT NOT NULL,"
                        + "user_id INT,"
                        + "change_type ENUM('add','remove','adjust','sale') NOT NULL,"
                        + "quantity_before INT NOT NULL,"
                        + "quantity_change INT NOT NULL,"
                        + "quantity_after INT NOT NULL,"
                        + "note VARCHAR(255),"
                        + "logged_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,"
                        + "PRIMARY KEY (log_id),"
                        + "CONSTRAINT fk_log_product FOREIGN KEY (product_id) "
                        + "REFERENCES products (product_id) ON DELETE CASCADE,"
                        + "CONSTRAINT fk_log_user FOREIGN KEY (user_id) "
                        + "REFERENCES users (user_id) ON DELETE SET NULL"
                        + ")"
        );
    }

    private void createSaleTrigger() throws SQLException {
        connection.createStatement().executeUpdate("DROP TRIGGER IF EXISTS trg_deduct_stock");
        connection.createStatement().executeUpdate(
                "CREATE TRIGGER trg_deduct_stock AFTER INSERT ON sale_items "
                        + "FOR EACH ROW BEGIN "
                        + "DECLARE v_before INT; "
                        + "DECLARE v_user_id INT; "
                        + "SELECT quantity INTO v_before FROM products WHERE product_id = NEW.product_id; "
                        + "SELECT user_id INTO v_user_id FROM sales WHERE sale_id = NEW.sale_id; "
                        + "UPDATE products SET quantity = quantity - NEW.quantity_sold "
                        + "WHERE product_id = NEW.product_id; "
                        + "INSERT INTO inventory_logs "
                        + "(product_id, user_id, change_type, quantity_before, quantity_change, quantity_after, note) "
                        + "VALUES (NEW.product_id, v_user_id, 'sale', v_before, -NEW.quantity_sold, "
                        + "v_before - NEW.quantity_sold, CONCAT('Sale ID: ', NEW.sale_id)); "
                        + "END"
        );
    }

    private void createDefaultAdmin() throws SQLException {
        connection.createStatement().executeUpdate(
                "INSERT IGNORE INTO users (username, password, full_name, role) "
                        + "VALUES ('admin', 'admin123', 'Administrator', 'admin')"
        );
    }
}
