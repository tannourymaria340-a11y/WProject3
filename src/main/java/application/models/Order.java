package application.models;

import javafx.beans.property.DoubleProperty;
import javafx.beans.property.IntegerProperty;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;

// MODEL: one Order (one client buys one product)
public class Order {
    private final IntegerProperty id = new SimpleIntegerProperty();
    private final IntegerProperty clientId = new SimpleIntegerProperty();
    private final StringProperty clientName = new SimpleStringProperty();
    private final IntegerProperty productId = new SimpleIntegerProperty();
    private final StringProperty productName = new SimpleStringProperty();
    private final IntegerProperty quantity = new SimpleIntegerProperty();
    private final DoubleProperty total = new SimpleDoubleProperty();
    private final StringProperty orderDate = new SimpleStringProperty();   // yyyy-mm-dd
    private final StringProperty status = new SimpleStringProperty();

    public Order(int id, int clientId, String clientName, int productId, String productName,
                 int quantity, double total, String orderDate, String status) {
        this.id.set(id);
        this.clientId.set(clientId);
        this.clientName.set(clientName);
        this.productId.set(productId);
        this.productName.set(productName);
        this.quantity.set(quantity);
        this.total.set(total);
        this.orderDate.set(orderDate);
        this.status.set(status);
    }

    // id
    public int getId() { return id.get(); }
    public void setId(int value) { id.set(value); }
    public IntegerProperty idProperty() { return id; }

    // client
    public int getClientId() { return clientId.get(); }
    public void setClientId(int value) { clientId.set(value); }
    public IntegerProperty clientIdProperty() { return clientId; }

    public String getClientName() { return clientName.get(); }
    public void setClientName(String value) { clientName.set(value); }
    public StringProperty clientNameProperty() { return clientName; }

    // product
    public int getProductId() { return productId.get(); }
    public void setProductId(int value) { productId.set(value); }
    public IntegerProperty productIdProperty() { return productId; }

    public String getProductName() { return productName.get(); }
    public void setProductName(String value) { productName.set(value); }
    public StringProperty productNameProperty() { return productName; }

    // quantity
    public int getQuantity() { return quantity.get(); }
    public void setQuantity(int value) { quantity.set(value); }
    public IntegerProperty quantityProperty() { return quantity; }

    // total = quantity x product price
    public double getTotal() { return total.get(); }
    public void setTotal(double value) { total.set(value); }
    public DoubleProperty totalProperty() { return total; }

    // order date
    public String getOrderDate() { return orderDate.get(); }
    public void setOrderDate(String value) { orderDate.set(value); }
    public StringProperty orderDateProperty() { return orderDate; }

    // status (Pending, Shipped, Delivered, Cancelled)
    public String getStatus() { return status.get(); }
    public void setStatus(String value) { status.set(value); }
    public StringProperty statusProperty() { return status; }
}
