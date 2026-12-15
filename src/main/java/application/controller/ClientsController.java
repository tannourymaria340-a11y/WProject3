package application.controller;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.regex.Pattern;

import application.models.Client;
import application.models.ClientsStore;
import javafx.collections.ListChangeListener;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.RadioButton;
import javafx.scene.control.Slider;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.control.Toggle;
import javafx.scene.control.ToggleGroup;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.text.Text;
import javafx.stage.Stage;

/**
 * Controller of Clients.fxml.
 * It only talks to the view and to ClientsStore - never to a list or a database directly.
 */
public class ClientsController {

    // ---------------------------------------------------------------- form
    @FXML private TextField idFld;
    @FXML private TextField nameFld;
    @FXML private TextField emailFld;
    @FXML private TextField phoneFld;
    @FXML private TextField companyFld;
    @FXML private TextField jobTitleFld;
    @FXML private TextField addressFld;
    @FXML private TextField cityFld;
    @FXML private ComboBox<String> countryBox;
    @FXML private TextField postalCodeFld;
    @FXML private DatePicker birthDatePicker;
    @FXML private RadioButton maleRadio;
    @FXML private RadioButton femaleRadio;
    @FXML private RadioButton otherRadio;
    @FXML private ToggleGroup genderGroup;
    @FXML private ComboBox<String> typeBox;
    @FXML private ComboBox<String> statusBox;
    @FXML private TextField websiteFld;
    @FXML private CheckBox vipCheck;
    @FXML private Slider ratingSlider;
    @FXML private Label ratingLbl;
    @FXML private TextArea notesArea;

    // -------------------------------------------------------------- search
    @FXML private TextField searchFld;
    @FXML private ComboBox<String> statusFilterBox;
    @FXML private Button resetFiltersBtn;

    // --------------------------------------------------------------- table
    @FXML private TableView<Client> clientsTable;
    @FXML private TableColumn<Client, Number> idCol;
    @FXML private TableColumn<Client, String> nameCol;
    @FXML private TableColumn<Client, String> emailCol;
    @FXML private TableColumn<Client, String> phoneCol;
    @FXML private TableColumn<Client, String> countryCol;
    @FXML private TableColumn<Client, String> statusCol;
    @FXML private TableColumn<Client, Boolean> vipCol;
    @FXML private TableColumn<Client, Number> ratingCol;

    // ------------------------------------------------------------- buttons
    @FXML private Button addBtn;
    @FXML private Button editBtn;
    @FXML private Button deleteBtn;
    @FXML private Button clearBtn;
    @FXML private Button backBtn;
    @FXML private Label countLbl;
    @FXML private Text errorMsg;
    @FXML private Text statusMsg;

    // --------------------------------------------------------------- model
    private final ClientsStore clientsStore = ClientsStore.getInstance();
    private FilteredList<Client> filteredClients;

    // ---------------------------------------------------------- validation
    private static final Pattern EMAIL_PATTERN =
            Pattern.compile("^[A-Za-z0-9._%+-]+@[A-Za-z0-9-]+(\\.[A-Za-z0-9-]+)*\\.[A-Za-z]{2,}$");
    private static final Pattern PHONE_PATTERN = Pattern.compile("^\\+?[0-9 ()\\-]{7,20}$");
    private static final Pattern POSTAL_PATTERN = Pattern.compile("^[A-Za-z0-9 \\-]{3,10}$");
    private static final Pattern WEBSITE_PATTERN =
            Pattern.compile("^(https?://|www\\.)\\S+\\.\\S+$", Pattern.CASE_INSENSITIVE);

    // ------------------------------------------------------ initialization
    @FXML
    public void initialize() {
        // 1. columns <-> Client properties
        idCol.setCellValueFactory(new PropertyValueFactory<>("id"));
        nameCol.setCellValueFactory(new PropertyValueFactory<>("name"));
        emailCol.setCellValueFactory(new PropertyValueFactory<>("email"));
        phoneCol.setCellValueFactory(new PropertyValueFactory<>("phone"));
        countryCol.setCellValueFactory(new PropertyValueFactory<>("country"));
        statusCol.setCellValueFactory(new PropertyValueFactory<>("status"));
        vipCol.setCellValueFactory(new PropertyValueFactory<>("vip"));
        ratingCol.setCellValueFactory(new PropertyValueFactory<>("rating"));

        // show Yes / No instead of true / false
        vipCol.setCellFactory(col -> new TableCell<Client, Boolean>() {
            @Override
            protected void updateItem(Boolean item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null : (item ? "Yes" : "No"));
            }
        });

        // 2. table items: store list -> filter (search) -> sort (column headers)
        filteredClients = new FilteredList<>(clientsStore.getClientsList(), c -> true);
        SortedList<Client> sortedClients = new SortedList<>(filteredClients);
        sortedClients.comparatorProperty().bind(clientsTable.comparatorProperty());
        clientsTable.setItems(sortedClients);

        // 3. Edit and Delete are disabled until a row is selected
        editBtn.disableProperty().bind(clientsTable.getSelectionModel().selectedItemProperty().isNull());
        deleteBtn.disableProperty().bind(clientsTable.getSelectionModel().selectedItemProperty().isNull());

        // 4. selecting a row fills the form
        clientsTable.getSelectionModel().selectedItemProperty().addListener((obs, oldC, newC) -> {
            if (newC != null) {
                fillForm(newC);
                clearMessages();
            }
        });

        // 5. rating slider -> label
        ratingSlider.valueProperty().addListener((obs, o, n) ->
                ratingLbl.setText(n.intValue() + " / 5"));

        // 6. search + status filter
        statusFilterBox.getSelectionModel().selectFirst();
        searchFld.textProperty().addListener((obs, o, n) -> applyFilter());
        statusFilterBox.valueProperty().addListener((obs, o, n) -> applyFilter());

        // 7. counter
        filteredClients.addListener((ListChangeListener<Client>) change -> updateCount());
        updateCount();

        // 8. default values for a new client
        typeBox.getSelectionModel().selectFirst();
        statusBox.getSelectionModel().selectFirst();
    }

    // ---------------------------------------------------------------- CRUD
    /** CREATE */
    @FXML
    void addClient(ActionEvent event) {
        clearMessages();
        Client data = readForm();
        List<String> errors = validate(data, 0);
        if (!errors.isEmpty()) {
            showErrors(errors);
            return;
        }
        Client created = clientsStore.createClient(data);
        clearForm(null);
        showStatus("Client \"" + created.getName() + "\" added (id " + created.getId() + ").");
    }

    /** UPDATE */
    @FXML
    void editClient(ActionEvent event) {
        clearMessages();
        Client selected = clientsTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            return;
        }
        Client data = readForm();
        List<String> errors = validate(data, selected.getId());
        if (!errors.isEmpty()) {
            showErrors(errors);
            return;
        }
        clientsStore.updateClient(selected, data);
        clientsTable.refresh();
        showStatus("Client \"" + selected.getName() + "\" updated.");
    }

    /** DELETE (with confirmation) */
    @FXML
    void deleteClient(ActionEvent event) {
        clearMessages();
        Client selected = clientsTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            return;
        }
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Delete client");
        confirm.setHeaderText("Delete \"" + selected.getName() + "\"?");
        confirm.setContentText("This action cannot be undone.");
        Optional<ButtonType> result = confirm.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            String name = selected.getName();
            clientsStore.deleteClient(selected);
            clearForm(null);
            showStatus("Client \"" + name + "\" deleted.");
        }
    }

    // ------------------------------------------------------------- helpers
    @FXML
    void clearForm(ActionEvent event) {
        clientsTable.getSelectionModel().clearSelection();
        idFld.clear();
        nameFld.clear();
        emailFld.clear();
        phoneFld.clear();
        companyFld.clear();
        jobTitleFld.clear();
        addressFld.clear();
        cityFld.clear();
        countryBox.getSelectionModel().clearSelection();
        postalCodeFld.clear();
        birthDatePicker.setValue(null);
        genderGroup.selectToggle(null);
        typeBox.getSelectionModel().selectFirst();
        statusBox.getSelectionModel().selectFirst();
        websiteFld.clear();
        vipCheck.setSelected(false);
        ratingSlider.setValue(3);
        notesArea.clear();
        if (event != null) {          // user pressed "Clear Form"
            clearMessages();
        }
    }

    @FXML
    void resetFilters(ActionEvent event) {
        searchFld.clear();
        statusFilterBox.getSelectionModel().selectFirst();
    }

    /**
     * Back to Home.
     * HomeController opens this page in its own management Stage, while the Home
     * window stays open behind it. Closing this Stage brings the user back to Home.
     */
    @FXML
    void backToHome(ActionEvent event) {
        Stage stage = (Stage) backBtn.getScene().getWindow();
        stage.close();
    }

    private void fillForm(Client c) {
        idFld.setText(String.valueOf(c.getId()));
        nameFld.setText(c.getName());
        emailFld.setText(c.getEmail());
        phoneFld.setText(c.getPhone());
        companyFld.setText(c.getCompany());
        jobTitleFld.setText(c.getJobTitle());
        addressFld.setText(c.getAddress());
        cityFld.setText(c.getCity());
        countryBox.setValue(emptyToNull(c.getCountry()));
        postalCodeFld.setText(c.getPostalCode());
        birthDatePicker.setValue(c.getBirthDate());
        selectGender(c.getGender());
        typeBox.setValue(emptyToNull(c.getClientType()));
        statusBox.setValue(emptyToNull(c.getStatus()));
        websiteFld.setText(c.getWebsite());
        vipCheck.setSelected(c.isVip());
        ratingSlider.setValue(c.getRating());
        notesArea.setText(c.getNotes());
    }

    /** Builds a Client object from the form values (not yet stored). */
    private Client readForm() {
        Client c = new Client();
        c.setName(nameFld.getText().trim());
        c.setEmail(emailFld.getText().trim());
        c.setPhone(phoneFld.getText().trim());
        c.setCompany(companyFld.getText().trim());
        c.setJobTitle(jobTitleFld.getText().trim());
        c.setAddress(addressFld.getText().trim());
        c.setCity(cityFld.getText().trim());
        c.setCountry(nullToEmpty(countryBox.getValue()));
        c.setPostalCode(postalCodeFld.getText().trim());
        c.setBirthDate(birthDatePicker.getValue());
        c.setGender(getSelectedGender());
        c.setClientType(nullToEmpty(typeBox.getValue()));
        c.setStatus(nullToEmpty(statusBox.getValue()));
        c.setWebsite(websiteFld.getText().trim());
        c.setVip(vipCheck.isSelected());
        c.setRating((int) ratingSlider.getValue());
        c.setNotes(notesArea.getText() == null ? "" : notesArea.getText().trim());
        return c;
    }

    private String getSelectedGender() {
        Toggle t = genderGroup.getSelectedToggle();
        return t == null ? "" : String.valueOf(t.getUserData());
    }

    private void selectGender(String gender) {
        genderGroup.selectToggle(null);
        for (Toggle t : genderGroup.getToggles()) {
            if (t.getUserData() != null && t.getUserData().equals(gender)) {
                genderGroup.selectToggle(t);
            }
        }
    }

    /** Returns the list of validation errors (empty list = valid). */
    private List<String> validate(Client c, int currentId) {
        List<String> errors = new ArrayList<>();

        if (c.getName().isEmpty()) {
            errors.add("Name is required.");
        } else if (c.getName().length() < 2) {
            errors.add("Name must contain at least 2 characters.");
        }

        if (c.getEmail().isEmpty()) {
            errors.add("Email is required.");
        } else if (!EMAIL_PATTERN.matcher(c.getEmail()).matches()) {
            errors.add("Email is not valid (example: name@example.com).");
        } else if (clientsStore.emailExists(c.getEmail(), currentId)) {
            errors.add("Another client already uses this email.");
        }

        if (!c.getPhone().isEmpty() && !PHONE_PATTERN.matcher(c.getPhone()).matches()) {
            errors.add("Phone must contain 7-20 digits (+, spaces, - and ( ) allowed).");
        }
        if (!c.getPostalCode().isEmpty() && !POSTAL_PATTERN.matcher(c.getPostalCode()).matches()) {
            errors.add("Postal code must be 3-10 letters/digits.");
        }
        if (!c.getWebsite().isEmpty() && !WEBSITE_PATTERN.matcher(c.getWebsite()).matches()) {
            errors.add("Website must start with http://, https:// or www.");
        }
        if (c.getBirthDate() != null && c.getBirthDate().isAfter(LocalDate.now())) {
            errors.add("Birth date cannot be in the future.");
        }
        if (c.getGender().isEmpty()) {
            errors.add("Please choose a gender.");
        }
        if (c.getCountry().isEmpty()) {
            errors.add("Please choose a country.");
        }
        if (c.getClientType().isEmpty()) {
            errors.add("Client type is required.");
        }
        if (c.getStatus().isEmpty()) {
            errors.add("Status is required.");
        }
        return errors;
    }

    private void applyFilter() {
        String text = searchFld.getText() == null ? "" : searchFld.getText().trim().toLowerCase();
        String status = statusFilterBox.getValue();
        filteredClients.setPredicate(c -> {
            boolean statusOk = status == null || status.equals("All") || status.equalsIgnoreCase(c.getStatus());
            boolean textOk = text.isEmpty()
                    || c.getName().toLowerCase().contains(text)
                    || c.getEmail().toLowerCase().contains(text)
                    || c.getPhone().toLowerCase().contains(text)
                    || c.getCompany().toLowerCase().contains(text)
                    || c.getCity().toLowerCase().contains(text)
                    || c.getCountry().toLowerCase().contains(text);
            return statusOk && textOk;
        });
        updateCount();
    }

    private void updateCount() {
        countLbl.setText("Showing " + filteredClients.size() + " of " + clientsStore.count());
    }

    private void showErrors(List<String> errors) {
        statusMsg.setText("");
        StringBuilder sb = new StringBuilder();
        for (String e : errors) {
            sb.append("Error: ").append(e).append("\n");
        }
        errorMsg.setText(sb.toString().trim());
    }

    private void showStatus(String msg) {
        errorMsg.setText("");
        statusMsg.setText(msg);
    }

    private void clearMessages() {
        errorMsg.setText("");
        statusMsg.setText("");
    }

    private static String emptyToNull(String s) {
        return (s == null || s.isEmpty()) ? null : s;
    }

    private static String nullToEmpty(String s) {
        return s == null ? "" : s;
    }
}
