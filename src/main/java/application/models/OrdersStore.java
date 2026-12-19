package application.models;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

import application.db.DatabaseConnection;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

// MODEL: reads and saves Orders in the MySQL "orders" table
public class OrdersStore {

    private static final ObservableList<Order> orders =
            FXCollections.observableArrayList();

    // client and product names come from the clients and products tables (JOIN),
    // and the total is quantity x product price
    private static final String SELECT =
            "SELECT o.id, o.client_id, c.name AS client_name, o.product_id, p.name AS product_name, "
          + "o.quantity, o.quantity * p.price AS total, o.order_date, o.status "
          + "FROM orders o "
          + "JOIN clients c ON c.id = o.client_id "
          + "JOIN products p ON p.id = o.product_id ";

    private static Order fromRow(ResultSet rs) throws SQLException {
        return new Order(
                rs.getInt("id"),
                rs.getInt("client_id"),
                rs.getString("client_name"),
                rs.getInt("product_id"),
                rs.getString("product_name"),
                rs.getInt("quantity"),
                rs.getDouble("total"),
                rs.getDate("order_date").toString(),
                rs.getString("status"));
    }

    /** SELECT: reloads all orders from MySQL and returns the list. */
    public static ObservableList<Order> getOrders() throws SQLException {
        orders.clear();

        try (Connection con = DatabaseConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(SELECT + "ORDER BY o.id")) {

            while (rs.next()) {
                orders.add(fromRow(rs));
            }
        }
        return orders;
    }

    /** INSERT, then reloads the order so its names and total are filled in. */
    public static void addOrder(Order o) throws SQLException {
        String sql = "INSERT INTO orders (id, client_id, product_id, quantity, order_date, status) "
                   + "VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, o.getId());
            ps.setInt(2, o.getClientId());
            ps.setInt(3, o.getProductId());
            ps.setInt(4, o.getQuantity());
            ps.setDate(5, Date.valueOf(o.getOrderDate()));
            ps.setString(6, o.getStatus());
            ps.executeUpdate();
        }
        getOrders();
    }

    /** UPDATE: oldId is the id the order had BEFORE editing. */
    public static void updateOrder(int oldId, Order o) throws SQLException {
        String sql = "UPDATE orders SET id = ?, client_id = ?, product_id = ?, quantity = ?, "
                   + "order_date = ?, status = ? WHERE id = ?";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, o.getId());
            ps.setInt(2, o.getClientId());
            ps.setInt(3, o.getProductId());
            ps.setInt(4, o.getQuantity());
            ps.setDate(5, Date.valueOf(o.getOrderDate()));
            ps.setString(6, o.getStatus());
            ps.setInt(7, oldId);
            ps.executeUpdate();
        }
        getOrders();
    }

    /** DELETE */
    public static void deleteOrder(Order o) throws SQLException {
        String sql = "DELETE FROM orders WHERE id = ?";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, o.getId());
            ps.executeUpdate();
        }
        orders.remove(o);
    }

    /** SELECT one: returns the order with this id, or null. */
    public static Order findOrderById(int id) throws SQLException {
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(SELECT + "WHERE o.id = ?")) {

            ps.setInt(1, id);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return fromRow(rs);
                }
            }
        }
        return null;
    }
}
