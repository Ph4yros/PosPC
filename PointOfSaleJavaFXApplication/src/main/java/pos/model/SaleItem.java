package pos.model;

import javafx.beans.property.*;

public class SaleItem {
    private IntegerProperty id;
    private IntegerProperty saleId;
    private IntegerProperty productId;
    private StringProperty productName;
    private IntegerProperty quantity;
    private DoubleProperty unitPrice;
    private DoubleProperty totalPrice;
    private StringProperty barcode;
    private DoubleProperty taxRate;
    private DoubleProperty discount;


    public SaleItem() {
        this.id = new SimpleIntegerProperty();
        this.saleId = new SimpleIntegerProperty();
        this.productId = new SimpleIntegerProperty();
        this.productName = new SimpleStringProperty();
        this.quantity = new SimpleIntegerProperty();
        this.unitPrice = new SimpleDoubleProperty();
        this.totalPrice = new SimpleDoubleProperty();
        this.barcode = new SimpleStringProperty();
        this.taxRate = new SimpleDoubleProperty();
        this.discount = new SimpleDoubleProperty();
    }

    // id
    public int getId() { return id.get(); }
    public void setId(int id) { this.id.set(id); }
    public IntegerProperty idProperty() { return id; }

    // saleId
    public int getSaleId() { return saleId.get(); }
    public void setSaleId(int saleId) { this.saleId.set(saleId); }
    public IntegerProperty saleIdProperty() { return saleId; }

    // productId
    public int getProductId() { return productId.get(); }
    public void setProductId(int productId) { this.productId.set(productId); }
    public IntegerProperty productIdProperty() { return productId; }

    // productName
    public String getProductName() { return productName.get(); }
    public void setProductName(String productName) { this.productName.set(productName); }
    public StringProperty productNameProperty() { return productName; }

    // quantity
    public int getQuantity() { return quantity.get(); }
    public void setQuantity(int quantity) { this.quantity.set(quantity); }
    public IntegerProperty quantityProperty() { return quantity; }

    // unitPrice
    public double getUnitPrice() { return unitPrice.get(); }
    public void setUnitPrice(double unitPrice) { this.unitPrice.set(unitPrice); }
    public DoubleProperty unitPriceProperty() { return unitPrice; }

    // totalPrice
    public double getTotalPrice() { return totalPrice.get(); }
    public void setTotalPrice(double totalPrice) { this.totalPrice.set(totalPrice); }
    public DoubleProperty totalPriceProperty() { return totalPrice; }

    //barcode
    public String getBarcode(){return barcode.get();}
    public void setBarcode(String barcode){ this.barcode.set(barcode);}
    public StringProperty barcodeProperty(){return barcode;}

    //taxRate
    public double getTaxRate(){return taxRate.get();}
    public void setTaxRate(double taxRate){this.taxRate.set(taxRate);}
    public DoubleProperty taxRateProperty(){return taxRate;}

    //discount
    public double getDiscount(){return discount.get();}
    public void setDiscount(double discount){this.discount.set(discount);}
    public DoubleProperty discountProperty(){return discount;}

    public void setPrice(double unitPrice) {
        this.unitPrice.set(unitPrice);
        this.totalPrice.set(unitPrice * getQuantity());
    }

}
