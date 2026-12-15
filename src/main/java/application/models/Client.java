package application.models;

import java.time.LocalDate;

import javafx.beans.property.BooleanProperty;
import javafx.beans.property.IntegerProperty;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;

/**
 * Client data model (the "M" of MVC).
 * Every field is a JavaFX observable property so that the TableView
 * refreshes automatically whenever a value changes.
 */
public class Client {

    // ---- properties ----
    private final IntegerProperty id = new SimpleIntegerProperty(0);
    private final StringProperty name = new SimpleStringProperty("");
    private final StringProperty email = new SimpleStringProperty("");
    private final StringProperty phone = new SimpleStringProperty("");
    private final StringProperty company = new SimpleStringProperty("");
    private final StringProperty jobTitle = new SimpleStringProperty("");
    private final StringProperty address = new SimpleStringProperty("");
    private final StringProperty city = new SimpleStringProperty("");
    private final StringProperty country = new SimpleStringProperty("");
    private final StringProperty postalCode = new SimpleStringProperty("");
    private final ObjectProperty<LocalDate> birthDate = new SimpleObjectProperty<>();
    private final StringProperty gender = new SimpleStringProperty("");
    private final StringProperty clientType = new SimpleStringProperty("");
    private final StringProperty status = new SimpleStringProperty("");
    private final StringProperty website = new SimpleStringProperty("");
    private final BooleanProperty vip = new SimpleBooleanProperty(false);
    private final StringProperty notes = new SimpleStringProperty("");
    private final IntegerProperty rating = new SimpleIntegerProperty(3); // 0..5
    private final ObjectProperty<LocalDate> registeredDate = new SimpleObjectProperty<>();

    // ---- constructors ----
    public Client() {
        this.registeredDate.set(LocalDate.now());
    }

    public Client(String name, String email, String phone, String company, String jobTitle,
                  String address, String city, String country, String postalCode,
                  LocalDate birthDate, String gender, String clientType, String status,
                  String website, boolean vip, String notes, int rating) {
        this();
        setName(name);
        setEmail(email);
        setPhone(phone);
        setCompany(company);
        setJobTitle(jobTitle);
        setAddress(address);
        setCity(city);
        setCountry(country);
        setPostalCode(postalCode);
        setBirthDate(birthDate);
        setGender(gender);
        setClientType(clientType);
        setStatus(status);
        setWebsite(website);
        setVip(vip);
        setNotes(notes);
        setRating(rating);
    }

    /** Copies every editable field (all except id and registeredDate) from another client. */
    public void copyFrom(Client o) {
        setName(o.getName());
        setEmail(o.getEmail());
        setPhone(o.getPhone());
        setCompany(o.getCompany());
        setJobTitle(o.getJobTitle());
        setAddress(o.getAddress());
        setCity(o.getCity());
        setCountry(o.getCountry());
        setPostalCode(o.getPostalCode());
        setBirthDate(o.getBirthDate());
        setGender(o.getGender());
        setClientType(o.getClientType());
        setStatus(o.getStatus());
        setWebsite(o.getWebsite());
        setVip(o.isVip());
        setNotes(o.getNotes());
        setRating(o.getRating());
    }

    // ---- getters / setters / property getters ----
    public int getId() { return id.get(); }
    public void setId(int id) { this.id.set(id); }
    public IntegerProperty idProperty() { return id; }

    public String getName() { return name.get(); }
    public void setName(String name) { this.name.set(name); }
    public StringProperty nameProperty() { return name; }

    public String getEmail() { return email.get(); }
    public void setEmail(String email) { this.email.set(email); }
    public StringProperty emailProperty() { return email; }

    public String getPhone() { return phone.get(); }
    public void setPhone(String phone) { this.phone.set(phone); }
    public StringProperty phoneProperty() { return phone; }

    public String getCompany() { return company.get(); }
    public void setCompany(String company) { this.company.set(company); }
    public StringProperty companyProperty() { return company; }

    public String getJobTitle() { return jobTitle.get(); }
    public void setJobTitle(String jobTitle) { this.jobTitle.set(jobTitle); }
    public StringProperty jobTitleProperty() { return jobTitle; }

    public String getAddress() { return address.get(); }
    public void setAddress(String address) { this.address.set(address); }
    public StringProperty addressProperty() { return address; }

    public String getCity() { return city.get(); }
    public void setCity(String city) { this.city.set(city); }
    public StringProperty cityProperty() { return city; }

    public String getCountry() { return country.get(); }
    public void setCountry(String country) { this.country.set(country); }
    public StringProperty countryProperty() { return country; }

    public String getPostalCode() { return postalCode.get(); }
    public void setPostalCode(String postalCode) { this.postalCode.set(postalCode); }
    public StringProperty postalCodeProperty() { return postalCode; }

    public LocalDate getBirthDate() { return birthDate.get(); }
    public void setBirthDate(LocalDate birthDate) { this.birthDate.set(birthDate); }
    public ObjectProperty<LocalDate> birthDateProperty() { return birthDate; }

    public String getGender() { return gender.get(); }
    public void setGender(String gender) { this.gender.set(gender); }
    public StringProperty genderProperty() { return gender; }

    public String getClientType() { return clientType.get(); }
    public void setClientType(String clientType) { this.clientType.set(clientType); }
    public StringProperty clientTypeProperty() { return clientType; }

    public String getStatus() { return status.get(); }
    public void setStatus(String status) { this.status.set(status); }
    public StringProperty statusProperty() { return status; }

    public String getWebsite() { return website.get(); }
    public void setWebsite(String website) { this.website.set(website); }
    public StringProperty websiteProperty() { return website; }

    public boolean isVip() { return vip.get(); }
    public void setVip(boolean vip) { this.vip.set(vip); }
    public BooleanProperty vipProperty() { return vip; }

    public String getNotes() { return notes.get(); }
    public void setNotes(String notes) { this.notes.set(notes); }
    public StringProperty notesProperty() { return notes; }

    public int getRating() { return rating.get(); }
    public void setRating(int rating) { this.rating.set(rating); }
    public IntegerProperty ratingProperty() { return rating; }

    public LocalDate getRegisteredDate() { return registeredDate.get(); }
    public void setRegisteredDate(LocalDate registeredDate) { this.registeredDate.set(registeredDate); }
    public ObjectProperty<LocalDate> registeredDateProperty() { return registeredDate; }

    @Override
    public String toString() {
        return getName() + " (#" + getId() + ")";
    }
}
