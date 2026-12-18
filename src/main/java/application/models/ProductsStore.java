package application.models;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import application.db.DatabaseConnection;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

// MODEL: reads and saves Products in the MySQL "products" table
public class ProductsStore {

    private static final String COLUMNS =
            "id, name, category, price, quantity, unit, available, description";

    private static final ObservableList<Product> products =
            FXCollections.observableArrayList();

    /** The list shown in the table (no database call). */
    public static ObservableList<Product> getProductList() {
        return products;
    }

    /** SELECT: reloads all products from MySQL and returns the list. */
    public static ObservableList<Product> getProducts() throws SQLException {
        String sql = "SELECT " + COLUMNS + " FROM products ORDER BY id";

        List<Product> loaded = new ArrayList<>();

        try (Connection con = DatabaseConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            while (rs.next()) {
                loaded.add(readProduct(rs));
            }
        }
        products.setAll(loaded);
        return products;
    }

    /** SELECT: all category names, for the Category drop-down. */
    public static List<String> getCategories() throws SQLException {
        String sql = "SELECT name FROM categories ORDER BY name";

        List<String> names = new ArrayList<>();

        try (Connection con = DatabaseConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            while (rs.next()) {
                names.add(rs.getString("name"));
            }
        }
        return names;
    }

    /** INSERT */
    public static void addProduct(Product p) throws SQLException {
        String sql = "INSERT INTO products (" + COLUMNS + ") VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            fillProduct(ps, p);
            ps.executeUpdate();
        }
        products.add(p);
    }

    /** UPDATE: oldId is the id the product had BEFORE editing. */
    public static void updateProduct(int oldId, Product p) throws SQLException {
        String sql = "UPDATE products SET id = ?, name = ?, category = ?, price = ?, "
                   + "quantity = ?, unit = ?, available = ?, description = ? WHERE id = ?";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            fillProduct(ps, p);
            ps.setInt(9, oldId);
            ps.executeUpdate();
        }
    }

    /** DELETE */
    public static void deleteProduct(Product p) throws SQLException {
        String sql = "DELETE FROM products WHERE id = ?";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, p.getId());
            ps.executeUpdate();
        }
        products.remove(p);
    }

    /** SELECT one: returns the product with this id, or null. */
    public static Product findProductById(int id) throws SQLException {
        String sql = "SELECT " + COLUMNS + " FROM products WHERE id = ?";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, id);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return readProduct(rs);
                }
            }
        }
        return null;
    }

    // Put a product's values in the first 8 "?" of an INSERT or UPDATE
    private static void fillProduct(PreparedStatement ps, Product p) throws SQLException {
        ps.setInt(1, p.getId());
        ps.setString(2, p.getName());
        ps.setString(3, p.getCategory());
        ps.setDouble(4, p.getPrice());
        ps.setInt(5, p.getQuantity());
        ps.setString(6, p.getUnit());
        ps.setBoolean(7, p.isAvailable());
        ps.setString(8, p.getDescription().isEmpty() ? null : p.getDescription());
    }

    // Build a Product from the current row
    private static Product readProduct(ResultSet rs) throws SQLException {
        String description = rs.getString("description");
        return new Product(
                rs.getInt("id"),
                rs.getString("name"),
                rs.getString("category"),
                rs.getDouble("price"),
                rs.getInt("quantity"),
                rs.getString("unit"),
                rs.getBoolean("available"),
                description == null ? "" : description);
    }
}
