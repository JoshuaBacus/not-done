package com.example.capstone.controller;

import com.example.capstone.MainApplication;
import com.example.capstone.database.CategoryDAO;
import com.example.capstone.database.InventoryLogDAO;
import com.example.capstone.database.ProductDAO;
import com.example.capstone.database.SalesDAO;
import com.example.capstone.database.SupplierDAO;
import com.example.capstone.database.UserDAO;
import com.example.capstone.model.Category;
import com.example.capstone.model.InventoryLog;
import com.example.capstone.model.Product;
import com.example.capstone.model.SaleRecord;
import com.example.capstone.model.Supplier;
import com.example.capstone.model.User;
import com.example.capstone.util.AsyncLoader;
import com.example.capstone.util.SessionManager;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.List;

public class MainController {

    @FXML private Label statSkuLabel;
    @FXML private Label statValueLabel;
    @FXML private Label statLowLabel;
    @FXML private Label selectedStockLabel;
    @FXML private Label currentUserLabel;
    @FXML private TextField searchField;
    @FXML private ComboBox<Category> categoryFilter;
    @FXML private ComboBox<Supplier> supplierFilter;
    @FXML private ComboBox<String> stockFilter;

    @FXML private TableView<Product> productTable;
    @FXML private TableColumn<Product, Integer> idColumn;
    @FXML private TableColumn<Product, String> nameColumn;
    @FXML private TableColumn<Product, String> categoryColumn;
    @FXML private TableColumn<Product, String> supplierColumn;
    @FXML private TableColumn<Product, Double> priceColumn;
    @FXML private TableColumn<Product, Integer> qtyColumn;

    @FXML private TableView<Category> categoryTable;
    @FXML private TableColumn<Category, Integer> catIdColumn;
    @FXML private TableColumn<Category, String> catNameColumn;
    @FXML private TableColumn<Category, String> catDescColumn;

    @FXML private TableView<Supplier> supplierTable;
    @FXML private TableColumn<Supplier, Integer> supIdColumn;
    @FXML private TableColumn<Supplier, String> supNameColumn;
    @FXML private TableColumn<Supplier, String> supContactColumn;
    @FXML private TableColumn<Supplier, String> supPhoneColumn;
    @FXML private TableColumn<Supplier, String> supEmailColumn;

    @FXML private ComboBox<Product> saleProductCombo;
    @FXML private TextField saleQuantityField;
    @FXML private TextField saleNoteField;
    @FXML private TableView<SaleRecord> salesTable;
    @FXML private TableColumn<SaleRecord, Integer> saleIdColumn;
    @FXML private TableColumn<SaleRecord, String> saleDateColumn;
    @FXML private TableColumn<SaleRecord, String> saleUserColumn;
    @FXML private TableColumn<SaleRecord, String> saleProductColumn;
    @FXML private TableColumn<SaleRecord, Integer> saleQtyColumn;
    @FXML private TableColumn<SaleRecord, Double> salePriceColumn;
    @FXML private TableColumn<SaleRecord, Double> saleSubtotalColumn;

    @FXML private TableView<InventoryLog> logTable;
    @FXML private TableColumn<InventoryLog, Integer> logIdColumn;
    @FXML private TableColumn<InventoryLog, String> logProductColumn;
    @FXML private TableColumn<InventoryLog, String> logUserColumn;
    @FXML private TableColumn<InventoryLog, String> logTypeColumn;
    @FXML private TableColumn<InventoryLog, Integer> logBeforeColumn;
    @FXML private TableColumn<InventoryLog, Integer> logChangeColumn;
    @FXML private TableColumn<InventoryLog, Integer> logAfterColumn;
    @FXML private TableColumn<InventoryLog, String> logNoteColumn;
    @FXML private TableColumn<InventoryLog, String> logDateColumn;

    @FXML private TableView<User> userTable;
    @FXML private TableColumn<User, Integer> userIdColumn;
    @FXML private TableColumn<User, String> userNameColumn;
    @FXML private TableColumn<User, String> userFullNameColumn;
    @FXML private TableColumn<User, String> userRoleColumn;

    @FXML private TextField profileNameField;
    @FXML private TextField profileUsernameField;
    @FXML private PasswordField profilePasswordField;

    @FXML private VBox productsPane;
    @FXML private VBox categoriesPane;
    @FXML private VBox suppliersPane;
    @FXML private VBox salesPane;
    @FXML private VBox logsPane;
    @FXML private VBox usersPane;
    @FXML private VBox profilePane;

    @FXML private Button navProducts;
    @FXML private Button navCategories;
    @FXML private Button navSuppliers;
    @FXML private Button navSales;
    @FXML private Button navLogs;
    @FXML private Button navUsers;
    @FXML private Button navProfile;
    @FXML private Button deleteProductButton;
    @FXML private Button deleteCategoryButton;
    @FXML private Button deleteSupplierButton;

    private final ProductDAO productDAO = new ProductDAO();
    private final CategoryDAO categoryDAO = new CategoryDAO();
    private final SupplierDAO supplierDAO = new SupplierDAO();
    private final SalesDAO salesDAO = new SalesDAO();
    private final InventoryLogDAO inventoryLogDAO = new InventoryLogDAO();
    private final UserDAO userDAO = new UserDAO();

    private final ObservableList<Product> productList = FXCollections.observableArrayList();
    private final ObservableList<Category> categoryList = FXCollections.observableArrayList();
    private final ObservableList<Supplier> supplierList = FXCollections.observableArrayList();
    private final ObservableList<SaleRecord> saleList = FXCollections.observableArrayList();
    private final ObservableList<InventoryLog> logList = FXCollections.observableArrayList();
    private final ObservableList<User> userList = FXCollections.observableArrayList();

    private static final String ACTIVE_STYLE = "-fx-background-color: #2F6F5E; -fx-text-fill: white; "
            + "-fx-background-radius: 6; -fx-alignment: CENTER_LEFT; -fx-padding: 9 12;";
    private static final String INACTIVE_STYLE = "-fx-background-color: transparent; -fx-text-fill: #5B665F; "
            + "-fx-background-radius: 6; -fx-alignment: CENTER_LEFT; -fx-padding: 9 12;";

    @FXML
    public void initialize() {
        setupProductTable();
        setupCategoryTable();
        setupSupplierTable();
        setupSalesTable();
        setupLogTable();
        setupUserTable();
        setupFilters();
        setupSelection();
        applyRoleAccess();
        showProducts();
        loadDataInBackground();
    }

    private void setupProductTable() {
        idColumn.setCellValueFactory(new PropertyValueFactory<>("productId"));
        nameColumn.setCellValueFactory(new PropertyValueFactory<>("name"));
        categoryColumn.setCellValueFactory(new PropertyValueFactory<>("categoryName"));
        supplierColumn.setCellValueFactory(new PropertyValueFactory<>("supplierName"));
        priceColumn.setCellValueFactory(new PropertyValueFactory<>("price"));
        qtyColumn.setCellValueFactory(new PropertyValueFactory<>("quantity"));
        productTable.setItems(productList);
        productTable.setRowFactory(table -> new TableRow<Product>() {
            @Override
            protected void updateItem(Product product, boolean empty) {
                super.updateItem(product, empty);
                setStyle(!empty && product != null && product.isLowStock()
                        ? "-fx-background-color: #FFF1D6;" : "");
            }
        });
    }

    private void setupCategoryTable() {
        catIdColumn.setCellValueFactory(new PropertyValueFactory<>("categoryId"));
        catNameColumn.setCellValueFactory(new PropertyValueFactory<>("name"));
        catDescColumn.setCellValueFactory(new PropertyValueFactory<>("description"));
        categoryTable.setItems(categoryList);
    }

    private void setupSupplierTable() {
        supIdColumn.setCellValueFactory(new PropertyValueFactory<>("supplierId"));
        supNameColumn.setCellValueFactory(new PropertyValueFactory<>("name"));
        supContactColumn.setCellValueFactory(new PropertyValueFactory<>("contactName"));
        supPhoneColumn.setCellValueFactory(new PropertyValueFactory<>("phone"));
        supEmailColumn.setCellValueFactory(new PropertyValueFactory<>("email"));
        supplierTable.setItems(supplierList);
    }

    private void setupSalesTable() {
        saleIdColumn.setCellValueFactory(new PropertyValueFactory<>("saleId"));
        saleDateColumn.setCellValueFactory(new PropertyValueFactory<>("saleDate"));
        saleUserColumn.setCellValueFactory(new PropertyValueFactory<>("recordedBy"));
        saleProductColumn.setCellValueFactory(new PropertyValueFactory<>("productName"));
        saleQtyColumn.setCellValueFactory(new PropertyValueFactory<>("quantitySold"));
        salePriceColumn.setCellValueFactory(new PropertyValueFactory<>("unitPrice"));
        saleSubtotalColumn.setCellValueFactory(new PropertyValueFactory<>("subtotal"));
        salesTable.setItems(saleList);
    }

    private void setupLogTable() {
        logIdColumn.setCellValueFactory(new PropertyValueFactory<>("logId"));
        logProductColumn.setCellValueFactory(new PropertyValueFactory<>("productName"));
        logUserColumn.setCellValueFactory(new PropertyValueFactory<>("userName"));
        logTypeColumn.setCellValueFactory(new PropertyValueFactory<>("changeType"));
        logBeforeColumn.setCellValueFactory(new PropertyValueFactory<>("quantityBefore"));
        logChangeColumn.setCellValueFactory(new PropertyValueFactory<>("quantityChange"));
        logAfterColumn.setCellValueFactory(new PropertyValueFactory<>("quantityAfter"));
        logNoteColumn.setCellValueFactory(new PropertyValueFactory<>("note"));
        logDateColumn.setCellValueFactory(new PropertyValueFactory<>("loggedAt"));
        logTable.setItems(logList);
    }

    private void setupUserTable() {
        userIdColumn.setCellValueFactory(new PropertyValueFactory<>("userId"));
        userNameColumn.setCellValueFactory(new PropertyValueFactory<>("username"));
        userFullNameColumn.setCellValueFactory(new PropertyValueFactory<>("fullName"));
        userRoleColumn.setCellValueFactory(new PropertyValueFactory<>("role"));
        userTable.setItems(userList);
    }

    private void setupFilters() {
        stockFilter.getItems().setAll("All", "In Stock", "Low Stock", "Out of Stock");
        stockFilter.setValue("All");
        searchField.textProperty().addListener((observable, oldValue, newValue) -> applyProductFilters());
        categoryFilter.valueProperty().addListener((observable, oldValue, newValue) -> applyProductFilters());
        supplierFilter.valueProperty().addListener((observable, oldValue, newValue) -> applyProductFilters());
        stockFilter.valueProperty().addListener((observable, oldValue, newValue) -> applyProductFilters());
    }

    private void setupSelection() {
        productTable.getSelectionModel().selectedItemProperty().addListener(
                (observable, oldValue, newValue) -> updateSelectedStockLabel(newValue));
        updateSelectedStockLabel(null);
    }

    private void applyRoleAccess() {
        User user = SessionManager.getInstance().getCurrentUser();
        if (user == null) {
            return;
        }

        currentUserLabel.setText(user.getFullName() + " (" + user.getRole() + ")");
        profileNameField.setText(user.getFullName());
        profileUsernameField.setText(user.getUsername());

        boolean isAdmin = user.isAdmin();
        navUsers.setVisible(isAdmin);
        navUsers.setManaged(isAdmin);
        deleteProductButton.setDisable(!isAdmin);
        deleteCategoryButton.setDisable(!isAdmin);
        deleteSupplierButton.setDisable(!isAdmin);
    }

    private void loadDataInBackground() {
        AsyncLoader.run(
                () -> {
                    DashboardData data = new DashboardData();
                    data.products = productDAO.getAll();
                    data.categories = categoryDAO.getAll();
                    data.suppliers = supplierDAO.getAll();
                    data.sales = salesDAO.getSalesReport();
                    data.logs = inventoryLogDAO.getRecentLogs();
                    data.users = userDAO.getAll();
                    data.summary = productDAO.getSummary();
                    data.totalValue = productDAO.getTotalValue();
                    return data;
                },
                data -> {
                    productList.setAll(data.products);
                    categoryList.setAll(data.categories);
                    supplierList.setAll(data.suppliers);
                    saleList.setAll(data.sales);
                    logList.setAll(data.logs);
                    userList.setAll(data.users);
                    categoryFilter.setItems(FXCollections.observableArrayList(data.categories));
                    supplierFilter.setItems(FXCollections.observableArrayList(data.suppliers));
                    saleProductCombo.setItems(FXCollections.observableArrayList(data.products));
                    updateStatCards(data.summary, data.totalValue);
                },
                e -> showAlert("Could not load data.")
        );
    }

    private void reloadAllData() {
        productList.setAll(productDAO.getAll());
        categoryList.setAll(categoryDAO.getAll());
        supplierList.setAll(supplierDAO.getAll());
        saleList.setAll(salesDAO.getSalesReport());
        logList.setAll(inventoryLogDAO.getRecentLogs());
        userList.setAll(userDAO.getAll());
        categoryFilter.setItems(FXCollections.observableArrayList(categoryList));
        supplierFilter.setItems(FXCollections.observableArrayList(supplierList));
        saleProductCombo.setItems(FXCollections.observableArrayList(productList));
        refreshStatCards();
    }

    private void applyProductFilters() {
        String keyword = searchField.getText() == null ? "" : searchField.getText().trim();
        Category category = categoryFilter.getValue();
        Supplier supplier = supplierFilter.getValue();
        int categoryId = category == null ? 0 : category.getCategoryId();
        int supplierId = supplier == null ? 0 : supplier.getSupplierId();
        productList.setAll(productDAO.search(keyword, categoryId, supplierId, stockFilter.getValue()));
    }

    @FXML
    public void onClearProductFilters() {
        searchField.clear();
        categoryFilter.setValue(null);
        supplierFilter.setValue(null);
        stockFilter.setValue("All");
        productList.setAll(productDAO.getAll());
    }

    @FXML
    public void showProducts() {
        showPane(productsPane, navProducts);
    }

    @FXML
    public void showCategories() {
        categoryList.setAll(categoryDAO.getAll());
        showPane(categoriesPane, navCategories);
    }

    @FXML
    public void showSuppliers() {
        supplierList.setAll(supplierDAO.getAll());
        showPane(suppliersPane, navSuppliers);
    }

    @FXML
    public void showSales() {
        saleList.setAll(salesDAO.getSalesReport());
        saleProductCombo.setItems(FXCollections.observableArrayList(productDAO.getAll()));
        showPane(salesPane, navSales);
    }

    @FXML
    public void showLogs() {
        logList.setAll(inventoryLogDAO.getRecentLogs());
        showPane(logsPane, navLogs);
    }

    @FXML
    public void showUsers() {
        if (!SessionManager.getInstance().isAdmin()) {
            showAlert("Only admins can manage users.");
            return;
        }
        userList.setAll(userDAO.getAll());
        showPane(usersPane, navUsers);
    }

    @FXML
    public void showProfile() {
        showPane(profilePane, navProfile);
    }

    private void showPane(VBox paneToShow, Button activeButton) {
        VBox[] panes = {productsPane, categoriesPane, suppliersPane, salesPane, logsPane, usersPane, profilePane};
        Button[] buttons = {navProducts, navCategories, navSuppliers, navSales, navLogs, navUsers, navProfile};

        for (VBox pane : panes) {
            pane.setVisible(pane == paneToShow);
            pane.setManaged(pane == paneToShow);
        }

        for (Button button : buttons) {
            button.setStyle(button == activeButton ? ACTIVE_STYLE : INACTIVE_STYLE);
        }
    }

    @FXML
    public void onAddProduct() {
        openProductDialog(null);
    }

    @FXML
    public void onEditProduct() {
        Product product = productTable.getSelectionModel().getSelectedItem();
        if (product == null) {
            showAlert("Select a product to edit.");
            return;
        }
        openProductDialog(product);
    }

    @FXML
    public void onDeleteProduct() {
        Product product = productTable.getSelectionModel().getSelectedItem();
        if (product == null) {
            showAlert("Select a product to delete.");
            return;
        }
        if (showConfirm("Delete " + product.getName() + "?")) {
            productDAO.delete(product.getProductId());
            reloadAllData();
        }
    }

    @FXML
    public void onIncreaseStock() {
        changeSelectedStock(1);
    }

    @FXML
    public void onDecreaseStock() {
        changeSelectedStock(-1);
    }

    @FXML
    public void onRecordSale() {
        Product product = saleProductCombo.getValue();
        if (product == null || saleQuantityField.getText().trim().isEmpty()) {
            showAlert("Choose a product and enter quantity sold.");
            return;
        }

        try {
            int quantity = Integer.parseInt(saleQuantityField.getText().trim());
            Integer userId = SessionManager.getInstance().getCurrentUser().getUserId();
            boolean saved = salesDAO.recordSale(product.getProductId(), quantity, userId, saleNoteField.getText().trim());

            if (!saved) {
                showAlert("Sale could not be recorded. Check stock and quantity.");
                return;
            }

            saleQuantityField.clear();
            saleNoteField.clear();
            reloadAllData();
            showSales();
        } catch (NumberFormatException e) {
            showAlert("Quantity sold must be a whole number.");
        }
    }

    @FXML
    public void onAddCategory() {
        openCategoryDialog(null);
    }

    @FXML
    public void onEditCategory() {
        Category category = categoryTable.getSelectionModel().getSelectedItem();
        if (category == null) {
            showAlert("Select a category to edit.");
            return;
        }
        openCategoryDialog(category);
    }

    @FXML
    public void onDeleteCategory() {
        Category category = categoryTable.getSelectionModel().getSelectedItem();
        if (category == null) {
            showAlert("Select a category to delete.");
            return;
        }
        if (showConfirm("Delete category " + category.getName() + "?")) {
            categoryDAO.delete(category.getCategoryId());
            reloadAllData();
        }
    }

    @FXML
    public void onAddSupplier() {
        openSupplierDialog(null);
    }

    @FXML
    public void onEditSupplier() {
        Supplier supplier = supplierTable.getSelectionModel().getSelectedItem();
        if (supplier == null) {
            showAlert("Select a supplier to edit.");
            return;
        }
        openSupplierDialog(supplier);
    }

    @FXML
    public void onDeleteSupplier() {
        Supplier supplier = supplierTable.getSelectionModel().getSelectedItem();
        if (supplier == null) {
            showAlert("Select a supplier to delete.");
            return;
        }
        if (showConfirm("Delete supplier " + supplier.getName() + "?")) {
            supplierDAO.delete(supplier.getSupplierId());
            reloadAllData();
        }
    }

    @FXML
    public void onAddUser() {
        openUserDialog(null);
    }

    @FXML
    public void onEditUser() {
        User user = userTable.getSelectionModel().getSelectedItem();
        if (user == null) {
            showAlert("Select a user to edit.");
            return;
        }
        openUserDialog(user);
    }

    @FXML
    public void onDeleteUser() {
        User user = userTable.getSelectionModel().getSelectedItem();
        if (user == null) {
            showAlert("Select a user to deactivate.");
            return;
        }
        if (user.getUserId() == SessionManager.getInstance().getCurrentUser().getUserId()) {
            showAlert("You cannot deactivate your own account.");
            return;
        }
        if (showConfirm("Deactivate " + user.getFullName() + "?")) {
            userDAO.delete(user.getUserId());
            userList.setAll(userDAO.getAll());
        }
    }

    @FXML
    public void onSaveProfile() {
        User currentUser = SessionManager.getInstance().getCurrentUser();
        currentUser.setFullName(profileNameField.getText().trim());
        currentUser.setUsername(profileUsernameField.getText().trim());

        if (!profilePasswordField.getText().isEmpty()) {
            currentUser.setPassword(profilePasswordField.getText());
        }

        if (currentUser.getFullName().isEmpty() || currentUser.getUsername().isEmpty()) {
            showAlert("Full name and username are required.");
            return;
        }

        if (userDAO.update(currentUser)) {
            profilePasswordField.clear();
            currentUserLabel.setText(currentUser.getFullName() + " (" + currentUser.getRole() + ")");
            showAlert("Profile updated.");
        } else {
            showAlert("Profile could not be updated.");
        }
    }

    @FXML
    public void onLogout() {
        SessionManager.getInstance().logout();
        try {
            FXMLLoader loader = new FXMLLoader(MainApplication.class.getResource("LoginView.fxml"));
            Stage stage = (Stage) productTable.getScene().getWindow();
            stage.setScene(new Scene(loader.load(), 900, 620));
            stage.centerOnScreen();
        } catch (Exception e) {
            showAlert("Could not return to login.");
        }
    }

    private void openProductDialog(Product oldProduct) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/example/capstone/AddProductView.fxml"));
            Parent root = loader.load();
            AddProductController controller = loader.getController();
            controller.setCategories(categoryDAO.getAll());
            controller.setSuppliers(supplierDAO.getAll());

            if (oldProduct != null) {
                controller.prefill(oldProduct);
            }

            Stage dialogStage = new Stage();
            dialogStage.initModality(Modality.APPLICATION_MODAL);
            dialogStage.setTitle(oldProduct == null ? "Add Product" : "Edit Product");
            dialogStage.setScene(new Scene(root));
            dialogStage.showAndWait();

            if (controller.isSaved()) {
                Product product = controller.getProduct();
                if (oldProduct == null) {
                    productDAO.add(product);
                } else {
                    product.setProductId(oldProduct.getProductId());
                    productDAO.update(product);
                }
                reloadAllData();
            }
        } catch (IOException e) {
            showAlert("Could not open product form.");
        }
    }

    private void openCategoryDialog(Category oldCategory) {
        Dialog<Category> dialog = createDialog(oldCategory == null ? "Add Category" : "Edit Category");
        TextField nameField = new TextField(oldCategory == null ? "" : oldCategory.getName());
        TextField descField = new TextField(oldCategory == null ? "" : oldCategory.getDescription());
        VBox box = formBox("Category Name", nameField, "Description", descField);
        dialog.getDialogPane().setContent(box);
        dialog.setResultConverter(button -> {
            if (button == ButtonType.OK && !nameField.getText().trim().isEmpty()) {
                Category category = oldCategory == null ? new Category() : oldCategory;
                category.setName(nameField.getText().trim());
                category.setDescription(descField.getText().trim());
                return category;
            }
            return null;
        });
        dialog.showAndWait();

        Category result = dialog.getResult();
        if (result != null) {
            if (oldCategory == null) {
                categoryDAO.add(result);
            } else {
                categoryDAO.update(result);
            }
            reloadAllData();
        }
    }

    private void openSupplierDialog(Supplier oldSupplier) {
        Dialog<Supplier> dialog = createDialog(oldSupplier == null ? "Add Supplier" : "Edit Supplier");
        TextField nameField = new TextField(oldSupplier == null ? "" : oldSupplier.getName());
        TextField contactField = new TextField(oldSupplier == null ? "" : oldSupplier.getContactName());
        TextField phoneField = new TextField(oldSupplier == null ? "" : oldSupplier.getPhone());
        TextField emailField = new TextField(oldSupplier == null ? "" : oldSupplier.getEmail());
        TextField addressField = new TextField(oldSupplier == null ? "" : oldSupplier.getAddress());
        VBox box = formBox("Company Name", nameField, "Contact Person", contactField,
                "Phone", phoneField, "Email", emailField, "Address", addressField);
        dialog.getDialogPane().setContent(box);
        dialog.setResultConverter(button -> {
            if (button == ButtonType.OK && !nameField.getText().trim().isEmpty()) {
                Supplier supplier = oldSupplier == null ? new Supplier() : oldSupplier;
                supplier.setName(nameField.getText().trim());
                supplier.setContactName(contactField.getText().trim());
                supplier.setPhone(phoneField.getText().trim());
                supplier.setEmail(emailField.getText().trim());
                supplier.setAddress(addressField.getText().trim());
                return supplier;
            }
            return null;
        });
        dialog.showAndWait();

        Supplier result = dialog.getResult();
        if (result != null) {
            if (oldSupplier == null) {
                supplierDAO.add(result);
            } else {
                supplierDAO.update(result);
            }
            reloadAllData();
        }
    }

    private void openUserDialog(User oldUser) {
        Dialog<User> dialog = createDialog(oldUser == null ? "Add User" : "Edit User");
        TextField fullNameField = new TextField(oldUser == null ? "" : oldUser.getFullName());
        TextField usernameField = new TextField(oldUser == null ? "" : oldUser.getUsername());
        PasswordField passwordField = new PasswordField();
        ComboBox<String> roleField = new ComboBox<>();
        roleField.getItems().setAll("staff", "admin");
        roleField.setValue(oldUser == null ? "staff" : oldUser.getRole());
        VBox box = formBox("Full Name", fullNameField, "Username", usernameField, "Password", passwordField);
        box.getChildren().addAll(new Label("Role"), roleField);
        dialog.getDialogPane().setContent(box);
        dialog.setResultConverter(button -> {
            if (button == ButtonType.OK
                    && !fullNameField.getText().trim().isEmpty()
                    && !usernameField.getText().trim().isEmpty()) {
                User user = oldUser == null ? new User() : oldUser;
                user.setFullName(fullNameField.getText().trim());
                user.setUsername(usernameField.getText().trim());
                user.setRole(roleField.getValue());
                if (oldUser == null || !passwordField.getText().isEmpty()) {
                    user.setPassword(passwordField.getText());
                }
                return user;
            }
            return null;
        });
        dialog.showAndWait();

        User result = dialog.getResult();
        if (result != null) {
            if (oldUser == null) {
                if (result.getPassword() == null || result.getPassword().isEmpty()) {
                    showAlert("Password is required for new users.");
                    return;
                }
                userDAO.add(result);
            } else {
                userDAO.update(result);
            }
            userList.setAll(userDAO.getAll());
        }
    }

    private Dialog createDialog(String title) {
        Dialog dialog = new Dialog<>();
        dialog.setTitle(title);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);
        return dialog;
    }

    private VBox formBox(Object... fields) {
        VBox box = new VBox();
        box.setSpacing(8);
        for (Object field : fields) {
            if (field instanceof String label) {
                box.getChildren().add(new Label(label));
            } else if (field instanceof TextField textField) {
                textField.setMinWidth(320);
                box.getChildren().add(textField);
            }
        }
        return box;
    }

    private void changeSelectedStock(int changeAmount) {
        Product selectedProduct = productTable.getSelectionModel().getSelectedItem();
        if (selectedProduct == null) {
            showAlert("Select a product first.");
            return;
        }

        Integer userId = SessionManager.getInstance().getCurrentUser().getUserId();
        String note = changeAmount > 0 ? "Stock increased from dashboard" : "Stock decreased from dashboard";

        if (!productDAO.adjustStock(selectedProduct.getProductId(), changeAmount, note, userId)) {
            showAlert("Stock update failed.");
            return;
        }

        reloadAllData();
        Product updatedProduct = productDAO.getById(selectedProduct.getProductId());
        updateSelectedStockLabel(updatedProduct);
    }

    private void refreshStatCards() {
        updateStatCards(productDAO.getSummary(), productDAO.getTotalValue());
    }

    private void updateStatCards(int[] summary, double totalValue) {
        statSkuLabel.setText(String.valueOf(summary[0]));
        statValueLabel.setText(String.format("PHP %,.2f", totalValue));
        statLowLabel.setText(String.valueOf(summary[1]));
    }

    private void updateSelectedStockLabel(Product product) {
        selectedStockLabel.setText(product == null ? "Selected Stock: --" : "Selected Stock: " + product.getQuantity());
    }

    private boolean showConfirm(String message) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION, message, ButtonType.OK, ButtonType.CANCEL);
        alert.setHeaderText(null);
        alert.showAndWait();
        return alert.getResult() == ButtonType.OK;
    }

    private void showAlert(String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION, message, ButtonType.OK);
        alert.setHeaderText(null);
        alert.showAndWait();
    }

    private static class DashboardData {
        List<Product> products;
        List<Category> categories;
        List<Supplier> suppliers;
        List<SaleRecord> sales;
        List<InventoryLog> logs;
        List<User> users;
        int[] summary;
        double totalValue;
    }
}
