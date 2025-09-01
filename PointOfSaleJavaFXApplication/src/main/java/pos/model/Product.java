package pos.model;

import javafx.beans.property.*;

public class Product {
    private int id;
    private String barcode;
    private String name;
    private double price;
    private int stock;
    private double purchase_price;
    private String unit;
    private double vat;

    public Product() {}

    public Product(int id, String barcode, String name, double price, int stock,
                   double purchase_price, String unit, double vat) {
        this.id = id;
        this.barcode = barcode;
        this.name = name;
        this.price = price;
        this.stock = stock;
        this.purchase_price = purchase_price;
        this.unit = unit;
        this.vat = vat;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getBarcode() {
        return barcode;
    }

    public void setBarcode(String barcode) {
        this.barcode = barcode;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        this.price = price;
    }

    public int getStock() {
        return stock;
    }

    public void setStock(int stock) {
        this.stock = stock;
    }

    public double getPurchasePrice() {
        return purchase_price;
    }

    public void setPurchasePrice(double purchase_price) {
        this.purchase_price = purchase_price;
    }

    public String getUnit() {
        return unit;
    }

    public void setUnit(String unit) {
        this.unit = unit;
    }

    public double getVat() {
        return vat;
    }

    public void setVat(double vat) {
        this.vat = vat;
    }

    public StringProperty nameProperty() {
        return new SimpleStringProperty(name);
    }

    public StringProperty barcodeProperty() {
        return new SimpleStringProperty(barcode);
    }

    public DoubleProperty priceProperty() {
        return new SimpleDoubleProperty(price);
    }

    public IntegerProperty stockProperty() {
        return new SimpleIntegerProperty(stock);
    }

    public DoubleProperty purchasePriceProperty() {
        return new SimpleDoubleProperty(purchase_price);
    }

    public StringProperty unitProperty() {
        return new SimpleStringProperty(unit);
    }

    public DoubleProperty vatProperty() {
        return new SimpleDoubleProperty(vat);
    }
}
