package application.models;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

/**
 * Holds the list of clients and performs ALL the CRUD operations on it.
 *
 * IMPORTANT FOR MINI PROJECT 3:
 * The controller never touches the list or a database directly - it only calls
 * the public methods of this class. When the database is introduced, only the
 * bodies of the methods below must change (e.g. JDBC INSERT / SELECT / UPDATE /
 * DELETE). The controller and the FXML view stay exactly the same.
 */
public class ClientsStore {

    // One shared store for the whole application (so other views see the same data)
    private static final ClientsStore INSTANCE = new ClientsStore();

    public static ClientsStore getInstance() {
        return INSTANCE;
    }

    private final ObservableList<Client> clients = FXCollections.observableArrayList();
    private int nextId = 1; // simulates a database auto-increment id

    public ClientsStore() {
        loadSampleData();
    }

    // ------------------------------------------------------------------ READ

    /** The live observable list (bind it to the TableView). */
    public ObservableList<Client> getClientsList() {
        return clients;
    }

    /** Read all: returns a snapshot copy of every client. */
    public List<Client> getAll() {
        return new ArrayList<>(clients);
    }

    /** Read one by id, or null when not found. */
    public Client getById(int id) {
        for (Client c : clients) {
            if (c.getId() == id) {
                return c;
            }
        }
        return null;
    }

    public int count() {
        return clients.size();
    }

    /** True when another client (other than excludeId) already uses this e-mail. */
    public boolean emailExists(String email, int excludeId) {
        if (email == null || email.isBlank()) {
            return false;
        }
        for (Client c : clients) {
            if (c.getId() != excludeId && c.getEmail().equalsIgnoreCase(email.trim())) {
                return true;
            }
        }
        return false;
    }

    // ---------------------------------------------------------------- CREATE

    /** Adds a new client, assigns its id and registration date, and returns it. */
    public Client createClient(Client client) {
        if (client == null) {
            return null;
        }
        client.setId(nextId++);
        client.setRegisteredDate(LocalDate.now());
        clients.add(client);
        return client;
    }

    // ---------------------------------------------------------------- UPDATE

    /** Copies all the editable values of "data" into the existing client. */
    public void updateClient(Client existing, Client data) {
        if (existing != null && data != null) {
            existing.copyFrom(data);
        }
    }

    // ---------------------------------------------------------------- DELETE

    public void deleteClient(Client client) {
        if (client != null) {
            clients.remove(client);
        }
    }

    // ------------------------------------------------------------ sample data

    private void loadSampleData() {
        createClient(new Client("John Smith", "john.smith@example.com", "+1 212 555 0101", "Acme Corp",
                "Manager", "12 Broadway", "New York", "United States", "10004", LocalDate.of(1985, 3, 14),
                "Male", "Company", "Active", "https://www.acme.com", true, "Key account.", 5));
        createClient(new Client("Sara Khoury", "sara.khoury@example.com", "+961 3 123456", "Cedar Trading",
                "Director", "Hamra Street", "Beirut", "Lebanon", "1103", LocalDate.of(1990, 7, 2),
                "Female", "Company", "Active", "www.cedartrading.com", false, "", 3));
        createClient(new Client("Tom Baker", "tom.baker@example.com", "+44 20 7946 0958", "",
                "", "221 Baker Street", "London", "United Kingdom", "NW1 6XE", LocalDate.of(1978, 11, 30),
                "Male", "Individual", "Pending", "", false, "Waiting for documents.", 2));
        createClient(new Client("Layla Haddad", "layla.haddad@example.com", "+971 4 555 0199", "Gulf Logistics",
                "Procurement Officer", "Sheikh Zayed Rd", "Dubai", "United Arab Emirates", "00000", LocalDate.of(1992, 1, 21),
                "Female", "Company", "Active", "https://gulflogistics.example.com", true, "Prefers e-mail.", 4));
        createClient(new Client("Marco Rossi", "marco.rossi@example.com", "+39 06 5550 123", "",
                "Architect", "Via Roma 5", "Rome", "Italy", "00184", LocalDate.of(1983, 5, 9),
                "Male", "Individual", "Inactive", "", false, "Moved to another supplier.", 1));
        createClient(new Client("Anna Muller", "anna.muller@example.com", "+49 30 555 0142", "Muller GmbH",
                "CEO", "Unter den Linden 1", "Berlin", "Germany", "10117", LocalDate.of(1975, 9, 17),
                "Female", "Company", "Active", "https://mueller.example.de", true, "", 5));
    }
}
