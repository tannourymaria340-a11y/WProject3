package application.controller;

import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

import application.models.Product;
import application.models.ProductsStore;
import javafx.collections.ListChangeListener;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.css.PseudoClass;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.RadioButton;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.Toggle;
import javafx.scene.control.ToggleGroup;
import javafx.scene.control.cell.PropertyValueFactory;

// CONTROLLER: connects Products.fxml with Product and ProductsStore
public class ProductsController {

    // A product with this many or fewer in stock is shown in red
    private static final int LOW_STOCK_LIMIT = 5;
    private static final String ALL_CATEGORIES = "All categories";

    // Used by Products.css to color the table rows
    private static final PseudoClass LOW_STOCK = PseudoClass.getPseudoClass("low-stock");
    private static final PseudoClass NOT_FOR_SALE = PseudoClass.getPseudoClass("unavailable");

    // ---------------------------------------------------------- form (left)
    @FXML private TextField idField;
    @FXML private TextField nameField;
    @FXML private ComboBox<String> categoryCombo;      // drop-down list
    @FXML private TextField priceField;
    @FXML private TextField quantityField;
    @FXML private ToggleGroup unitGroup;               // radio buttons
    @FXML private RadioButton pieceRadio;
    @FXML private RadioButton boxRadio;
    @FXML private RadioButton packRadio;
    @FXML private CheckBox availableCheck;             // checkbox
    @FXML private TextField descriptionField;

    // ------------------------------------------------------ filters (top)
    @FXML private TextField searchField;
    @FXML private ComboBox<String> categoryFilter;
    @FXML private CheckBox availableOnlyCheck;
    @FXML private CheckBox lowStockCheck;

    // ------------------------------------------------------- table (right)
    @FXML private TableView<Product> productTable;

    @FXML private TableColumn<Product, Integer> idColumn;
    @FXML private TableColumn<Product, String> nameColumn;
    @FXML private TableColumn<Product, String> categoryColumn;
    @FXML private TableColumn<Product, Double> priceColumn;
    @FXML private TableColumn<Product, Integer> quantityColumn;
    @FXML private TableColumn<Product, String> unitColumn;
    @FXML private TableColumn<Product, Boolean> availableColumn;
    @FXML private TableColumn<Product, String> descriptionColumn;

    // ----------------------------------------------------- summary (bottom)
    @FXML private Label summaryLabel;

    private FilteredList<Product> filteredProducts;
    private Product selectedProduct;

    @FXML
    public void initialize() {
        setUpColumns();
        setUpRowColors();

        // The table shows the store's list through a filter and a sorter,
        // so the filters and clicking on column headers both work
        filteredProducts = new FilteredList<>(ProductsStore.getProductList(), p -> true);
        SortedList<Product> sortedProducts = new SortedList<>(filteredProducts);
        sortedProducts.comparatorProperty().bind(productTable.comparatorProperty());
        productTable.setItems(sortedProducts);

        filteredProducts.addListener((ListChangeListener<Product>) change -> updateSummary());

        loadCategories();
        loadProducts();

        // Filters react immediately while typing or clicking
        searchField.textProperty().addListener((obs, oldText, newText) -> applyFilters());
        categoryFilter.valueProperty().addListener((obs, oldValue, newValue) -> applyFilters());
        availableOnlyCheck.selectedProperty().addListener((obs, oldValue, newValue) -> applyFilters());
        lowStockCheck.selectedProperty().addListener((obs, oldValue, newValue) -> applyFilters());

        // When a row is clicked, show its information in the form
        productTable.getSelectionModel()
                .selectedItemProperty()
                .addListener((observable, oldProduct, newProduct) -> {
                    selectedProduct = newProduct;
                    if (newProduct != null) {
                        displayProduct(newProduct);
                    }
                });

        clearFields();
        updateSummary();
    }

    // ================================================================ CRUD

    // ADD
    @FXML
    public void addProduct() {

        if (!validateFields()) {
            return;
        }

        Product product = readForm();

        try {
            if (ProductsStore.findProductById(product.getId()) != null) {
                showError("Duplicate ID", "A product with ID " + product.getId() + " already exists.");
                return;
            }
            ProductsStore.addProduct(product);
        } catch (SQLException e) {
            showError("Database Error", "Could not add the product.\n" + e.getMessage());
            return;
        }

        clearFields();
        applyFilters();
    }

    // UPDATE
    @FXML
    public void updateProduct() {

        if (selectedProduct == null) {
            showError("No Product Selected", "Select a product from the table first.");
            return;
        }

        if (!validateFields()) {
            return;
        }

        Product edited = readForm();
        int oldId = selectedProduct.getId();

        try {
            // the id was changed to one that another product already uses
            if (edited.getId() != oldId && ProductsStore.findProductById(edited.getId()) != null) {
                showError("Duplicate ID", "A product with ID " + edited.getId() + " already exists.");
                return;
            }

            // Save to MySQL first, then change the row in the table,
            // so the table never shows a change that failed to save
            ProductsStore.updateProduct(oldId, edited);
            selectedProduct.copyFrom(edited);
        } catch (SQLException e) {
            showError("Database Error", "Could not update the product.\n" + e.getMessage());
            return;
        }

        productTable.refresh();
        clearFields();
        applyFilters();
    }

    // DELETE (asks first)
    @FXML
    public void deleteProduct() {

        if (selectedProduct == null) {
            showError("No Product Selected", "Select a product from the table first.");
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Delete Product");
        confirm.setHeaderText("Delete \"" + selectedProduct.getName() + "\"?");
        confirm.setContentText("This product will be removed permanently.");

        Optional<ButtonType> answer = confirm.showAndWait();
        if (answer.isEmpty() || answer.get() != ButtonType.OK) {
            return;
        }

        try {
            ProductsStore.deleteProduct(selectedProduct);
        } catch (SQLIntegrityConstraintViolationException e) {
            showError("Product In Use",
                    "This product is used in an order, so it can't be deleted.\n"
                  + "Untick \"Available for sale\" instead to stop selling it.");
            return;
        } catch (SQLException e) {
            showError("Database Error", "Could not delete the product.\n" + e.getMessage());
            return;
        }

        clearFields();
    }

    // CLEAR the form
    @FXML
    public void clearFields() {
        idField.clear();
        nameField.clear();
        categoryCombo.getSelectionModel().clearSelection();
        categoryCombo.setValue(null);
        priceField.clear();
        quantityField.clear();
        pieceRadio.setSelected(true);
        availableCheck.setSelected(true);
        descriptionField.clear();

        selectedProduct = null;
        productTable.getSelectionModel().clearSelection();
    }

    // ============================================================= FILTERS

    // RESET the filters and reload everything from MySQL
    @FXML
    public void resetFilters() {
        searchField.clear();
        categoryFilter.setValue(ALL_CATEGORIES);
        availableOnlyCheck.setSelected(false);
        lowStockCheck.setSelected(false);
        clearFields();
        loadProducts();
        applyFilters();
    }

    // Show only the products that match every filter
    private void applyFilters() {
        String text = searchField.getText() == null ? "" : searchField.getText().trim().toLowerCase();
        String category = categoryFilter.getValue();
        boolean onlyAvailable = availableOnlyCheck.isSelected();
        boolean onlyLowStock = lowStockCheck.isSelected();

        filteredProducts.setPredicate(p ->
                (text.isEmpty()
                        || String.valueOf(p.getId()).contains(text)
                        || contains(p.getName(), text)
                        || contains(p.getDescription(), text))
                && (category == null || ALL_CATEGORIES.equals(category) || category.equals(p.getCategory()))
                && (!onlyAvailable || p.isAvailable())
                && (!onlyLowStock || p.getQuantity() <= LOW_STOCK_LIMIT));

        updateSummary();
    }

    // Bottom bar: how many products are shown, their stock value, how many are low
    private void updateSummary() {
        double stockValue = 0;
        int lowStock = 0;

        for (Product p : filteredProducts) {
            stockValue += p.getPrice() * p.getQuantity();
            if (p.getQuantity() <= LOW_STOCK_LIMIT) {
                lowStock++;
            }
        }

        summaryLabel.setText(String.format(Locale.US,
                "%d of %d products   \u00B7   Stock value $%,.2f   \u00B7   %d low in stock",
                filteredProducts.size(), ProductsStore.getProductList().size(), stockValue, lowStock));
    }

    // ============================================================== SET-UP

    private void setUpColumns() {
        idColumn.setCellValueFactory(new PropertyValueFactory<>("id"));
        nameColumn.setCellValueFactory(new PropertyValueFactory<>("name"));
        categoryColumn.setCellValueFactory(new PropertyValueFactory<>("category"));
        priceColumn.setCellValueFactory(new PropertyValueFactory<>("price"));
        quantityColumn.setCellValueFactory(new PropertyValueFactory<>("quantity"));
        unitColumn.setCellValueFactory(new PropertyValueFactory<>("unit"));
        availableColumn.setCellValueFactory(new PropertyValueFactory<>("available"));
        descriptionColumn.setCellValueFactory(new PropertyValueFactory<>("description"));

        // Price shown as money: $15.99
        priceColumn.setCellFactory(column -> new TableCell<Product, Double>() {
            @Override
            protected void updateItem(Double price, boolean empty) {
                super.updateItem(price, empty);
                setText(empty || price == null ? null : String.format(Locale.US, "$%,.2f", price));
            }
        });

        // Available shown as Yes / No instead of true / false
        availableColumn.setCellFactory(column -> new TableCell<Product, Boolean>() {
            @Override
            protected void updateItem(Boolean available, boolean empty) {
                super.updateItem(available, empty);
                setText(empty || available == null ? null : (available ? "Yes" : "No"));
            }
        });
    }

    // Low-stock rows turn red, products not for sale turn grey (see Products.css)
    private void setUpRowColors() {
        productTable.setRowFactory(table -> new TableRow<Product>() {
            @Override
            protected void updateItem(Product product, boolean empty) {
                super.updateItem(product, empty);
                boolean hasProduct = !empty && product != null;
                pseudoClassStateChanged(LOW_STOCK, hasProduct && product.getQuantity() <= LOW_STOCK_LIMIT);
                pseudoClassStateChanged(NOT_FOR_SALE, hasProduct && !product.isAvailable());
            }
        });
    }

    // Fill both category drop-downs from the MySQL "categories" table
    private void loadCategories() {
        categoryFilter.getItems().setAll(ALL_CATEGORIES);
        categoryFilter.setValue(ALL_CATEGORIES);

        try {
            List<String> categories = ProductsStore.getCategories();
            categoryCombo.getItems().setAll(categories);
            categoryFilter.getItems().addAll(categories);
        } catch (SQLException e) {
            showError("Database Error", "Could not load the categories.\n" + e.getMessage());
        }
    }

    private void loadProducts() {
        try {
            ProductsStore.getProducts();
        } catch (SQLException e) {
            showError("Database Error", "Could not load the products.\n" + e.getMessage());
        }
    }

    // ============================================================= HELPERS

    // Build a Product from the form (call validateFields() first)
    private Product readForm() {
        return new Product(
                Integer.parseInt(idField.getText().trim()),
                nameField.getText().trim(),
                categoryCombo.getValue(),
                Double.parseDouble(priceField.getText().trim()),
                Integer.parseInt(quantityField.getText().trim()),
                selectedUnit(),
                availableCheck.isSelected(),
                descriptionField.getText().trim());
    }

    // Put the selected product's data in the form
    private void displayProduct(Product product) {
        idField.setText(String.valueOf(product.getId()));
        nameField.setText(product.getName());
        categoryCombo.setValue(product.getCategory());
        priceField.setText(String.format(Locale.US, "%.2f", product.getPrice()));
        quantityField.setText(String.valueOf(product.getQuantity()));
        selectUnit(product.getUnit());
        availableCheck.setSelected(product.isAvailable());
        descriptionField.setText(product.getDescription());
    }

    // The text of the chosen radio button: Piece, Box or Pack
    private String selectedUnit() {
        Toggle selected = unitGroup.getSelectedToggle();
        return selected == null ? pieceRadio.getText() : ((RadioButton) selected).getText();
    }

    private void selectUnit(String unit) {
        for (Toggle toggle : unitGroup.getToggles()) {
            if (((RadioButton) toggle).getText().equals(unit)) {
                toggle.setSelected(true);
                return;
            }
        }
        pieceRadio.setSelected(true);
    }

    // Check what the user typed (details are optional)
    private boolean validateFields() {

        if (idField.getText().trim().isEmpty()
                || nameField.getText().trim().isEmpty()
                || priceField.getText().trim().isEmpty()
                || quantityField.getText().trim().isEmpty()) {
            showError("Missing Information", "Please fill in ID, name, price and quantity.");
            return false;
        }

        if (categoryCombo.getValue() == null) {
            showError("Missing Category", "Please choose a category from the list.");
            return false;
        }

        try {
            if (Integer.parseInt(idField.getText().trim()) <= 0) {
                showError("Invalid ID", "ID must be a positive number.");
                return false;
            }
        } catch (NumberFormatException e) {
            showError("Invalid ID", "ID must be a whole number, for example 12.");
            return false;
        }

        if (nameField.getText().trim().length() > 100) {
            showError("Invalid Name", "Name can be at most 100 characters.");
            return false;
        }

        // price: a number >= 0 with at most 2 decimals (matches DECIMAL(10,2) in MySQL)
        if (!priceField.getText().trim().matches("\\d{1,8}(\\.\\d{1,2})?")) {
            showError("Invalid Price", "Price must be a number like 12 or 12.50 (up to 2 decimals).");
            return false;
        }

        try {
            if (Integer.parseInt(quantityField.getText().trim()) < 0) {
                showError("Invalid Quantity", "Quantity cannot be negative.");
                return false;
            }
        } catch (NumberFormatException e) {
            showError("Invalid Quantity", "Quantity must be a whole number, for example 25.");
            return false;
        }

        if (descriptionField.getText().trim().length() > 255) {
            showError("Invalid Details", "Details can be at most 255 characters.");
            return false;
        }

        return true;
    }

    private static boolean contains(String value, String lowerCaseText) {
        return value != null && value.toLowerCase().contains(lowerCaseText);
    }

    private void showError(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
