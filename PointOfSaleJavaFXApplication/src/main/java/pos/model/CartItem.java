package pos.model;

import javafx.beans.property.*;

public class CartItem {
    private final StringProperty name;
    private final IntegerProperty quantity;
    private final DoubleProperty price;
    private DoubleProperty discount = new SimpleDoubleProperty(0);
    private StringProperty barcode;
    private DoubleProperty taxRate;
    private DoubleProperty taxValue;
    private DoubleProperty unitPrice = new SimpleDoubleProperty();

    public CartItem(String name, int quantity, double price) {
        this.name = new SimpleStringProperty(name);
        this.quantity = new SimpleIntegerProperty(quantity);
        this.price = new SimpleDoubleProperty(price);
    }

    public CartItem(String name, int quantity, double price,double taxRate,String barcode,double taxValue) {
        this.name = new SimpleStringProperty(name);
        this.quantity = new SimpleIntegerProperty(quantity);
        this.price = new SimpleDoubleProperty(price);
        this.barcode = new SimpleStringProperty(barcode);
        this.taxRate = new SimpleDoubleProperty(taxRate);
        this.taxValue = new SimpleDoubleProperty(taxValue);
    }

    public StringProperty nameProperty() {
        return name;
    }

    public IntegerProperty quantityProperty() {
        return quantity;
    }

    public DoubleProperty priceProperty() {
        return price;
    }

    public DoubleProperty discountProperty() {return discount;}

    public StringProperty barcodeProperty(){return barcode;}

    public DoubleProperty taxRateProperty(){return taxRate;}

    public DoubleProperty taxValueProperty(){return taxValue;}

    public DoubleProperty unitPriceProperty() {
        return unitPrice;
    }


    public String getName() {
        return name.get();
    }

    public int getQuantity() {
        return quantity.get();
    }

    public double getDiscount() {return discount.get();}

    public String getBarcode(){return barcode.get();}

    public double getTaxRate(){return taxRate.get();}

    public double getTaxValue(){return taxValue.get();}

    public double getUnitPrice() {
        return unitPrice.get();
    }

    public double getDiscountedUnitPrice() {
        double unitPrice = getPrice() / getQuantity();
        return unitPrice * (1 - getDiscount() / 100.0);
    }


    public double getFinalPrice() {
        double total = getPrice();
        double discountAmount = total * (getDiscount() / 100.0);
        return total - discountAmount;
    }




    public double getPrice() {
        return price.get();
    }

    public void setQuantity(int quantity) {
        this.quantity.set(quantity);
    }

    public void setPrice(double price) {
        this.price.set(price);
    }

    public void setDiscount(double discount) {this.discount.set(discount);}

    public void setBarcode(String barcode){this.barcode.set(barcode);}

    public void setTaxRate(double taxRate){this.taxRate.set(taxRate);}

    public void setTaxValue(double taxValue){this.taxValue.set(taxValue);}

    public void setUnitPrice(double unitPrice) {
        this.unitPrice.set(unitPrice);
    }
}
