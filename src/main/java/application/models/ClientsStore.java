package application.models;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

import application.db.DatabaseConnection;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

// MODEL: reads and saves Clients in the MySQL "clients" table
public class ClientsStore {

    private static final ObservableList<Client> clients =
            FXCollections.observableArrayList();

    /** SELECT: reloads all clients from MySQL and returns the list. */
    public static ObservableList<Client> getClients() throws SQLException {
        String sql = "SELECT id, name, phone, email, address, type FROM clients ORDER BY id";

        clients.clear();

        try (Connection con = DatabaseConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            while (rs.next()) {
                clients.add(new Client(
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getString("phone"),
                        rs.getString("email"),
                        rs.getString("address"),
                        rs.getString("type")));
            }
        }
        return clients;
    }

    /** INSERT */
    public static void addClient(Client c) throws SQLException {
        String sql = "INSERT INTO clients (id, name, phone, email, address, type) "
                   + "VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, c.getId());
            ps.setString(2, c.getName());
            ps.setString(3, c.getPhone());
            ps.setString(4, c.getEmail());
            ps.setString(5, c.getAddress());
            ps.setString(6, c.getType());
            ps.executeUpdate();
        }
        clients.add(c);
    }

    /** UPDATE: oldId is the id the client had BEFORE editing. */
    public static void updateClient(int oldId, Client c) throws SQLException {
        String sql = "UPDATE clients SET id = ?, name = ?, phone = ?, email = ?, "
                   + "address = ?, type = ? WHERE id = ?";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, c.getId());
            ps.setString(2, c.getName());
            ps.setString(3, c.getPhone());
            ps.setString(4, c.getEmail());
            ps.setString(5, c.getAddress());
            ps.setString(6, c.getType());
            ps.setInt(7, oldId);
            ps.executeUpdate();
        }
    }

    /** DELETE */
    public static void deleteClient(Client c) throws SQLException {
        String sql = "DELETE FROM clients WHERE id = ?";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, c.getId());
            ps.executeUpdate();
        }
        clients.remove(c);
    }

    /** SELECT one: returns the client with this id, or null. */
    public static Client findClientById(int id) throws SQLException {
        String sql = "SELECT id, name, phone, email, address, type FROM clients WHERE id = ?";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, id);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Client(
                            rs.getInt("id"),
                            rs.getString("name"),
                            rs.getString("phone"),
                            rs.getString("email"),
                            rs.getString("address"),
                            rs.getString("type"));
                }
            }
        }
        return null;
    }
}
