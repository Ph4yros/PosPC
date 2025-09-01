package pos.model;

import java.time.LocalDateTime;
import javafx.beans.property.*;

public class Sale {
    private IntegerProperty id;
    private ObjectProperty<LocalDateTime> date;
    private IntegerProperty customerId;
    private DoubleProperty totalAmount;
    private DoubleProperty paidAmount;
    private DoubleProperty balance;
    private DoubleProperty taxRate;
    private DoubleProperty discount;
    private StringProperty bill;

    public Sale() {
        this.id = new SimpleIntegerProperty();
        this.date = new SimpleObjectProperty<>(LocalDateTime.now());
        this.customerId = new SimpleIntegerProperty();
        this.totalAmount = new SimpleDoubleProperty();
        this.paidAmount = new SimpleDoubleProperty();
        this.balance = new SimpleDoubleProperty();
        this.taxRate = new SimpleDoubleProperty();
        this.discount = new SimpleDoubleProperty();
        this.bill = new SimpleStringProperty();
    }

    // id
    public int getId() { return id.get(); }
    public void setId(int id) { this.id.set(id); }
    public IntegerProperty idProperty() { return id; }

    // date
    public LocalDateTime getDate() { return date.get(); }
    public void setDate(LocalDateTime date) { this.date.set(date); }
    public ObjectProperty<LocalDateTime> dateProperty() { return date; }

    // customerId
    public int getCustomerId() { return customerId.get(); }
    public void setCustomerId(int customerId) { this.customerId.set(customerId); }
    public IntegerProperty customerIdProperty() { return customerId; }

    // totalAmount
    public double getTotalAmount() { return totalAmount.get(); }
    public void setTotalAmount(double totalAmount) { this.totalAmount.set(totalAmount); }
    public DoubleProperty totalAmountProperty() { return totalAmount; }

    // paidAmount
    public double getPaidAmount() { return paidAmount.get(); }
    public void setPaidAmount(double paidAmount) { this.paidAmount.set(paidAmount); }
    public DoubleProperty paidAmountProperty() { return paidAmount; }

    // balance
    public double getBalance() { return balance.get(); }
    public void setBalance(double balance) { this.balance.set(balance); }
    public DoubleProperty balanceProperty() { return balance; }

    public String getBill(){return bill.get();}
    public void setBill(String bill){this.bill.set(bill);}
    public StringProperty billProperty(){return bill;}

    public String paymentMethod;
    public String getPaymentMethod() {
        return paymentMethod;
    }
    public void setPaymentMethod(String paymentMethod) {
        this.paymentMethod = paymentMethod;
    }

    public double getTaxRate(){return taxRate.get();}
    public void setTaxRate(double taxeRate){this.taxRate.set(taxeRate);}

    public double getDiscount() {return discount.get();}

    public void setDiscount(double discount) {this.discount.set(discount);}


}
