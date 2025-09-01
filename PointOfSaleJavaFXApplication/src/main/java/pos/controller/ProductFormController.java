package pos.controller;

import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TextField;
import pos.dao.ProductDAO;
import pos.model.Product;

public class ProductFormController {

    @FXML private TextField barcodeField;
    @FXML private TextField nameField;
    @FXML private TextField priceField;
    @FXML private TextField stockField;
    @FXML private TextField purchasePriceField;
    @FXML private ComboBox<String> unitField;
    @FXML private TextField vatField;
    @FXML private Button searchButtonForBarcode;
    @FXML private Button searchButtonForName;
    @FXML private Button saveButton;

    private ProductDAO productDAO = new ProductDAO();
    private Product currentProduct = null;

    @FXML
    private void initialize() {
        searchButtonForBarcode.setOnAction(e -> handleSearchWithBarcode());
        searchButtonForName.setOnAction(actionEvent -> handleSearchWithName());
        saveButton.setOnAction(e -> handleSave());
        barcodeField.setOnAction(e -> handleSearchWithBarcode());
        nameField.setOnAction(e -> handleSearchWithName());
    }

    private void handleSearchWithBarcode() {
        String barcode = barcodeField.getText().trim();
        if (barcode.isEmpty()) {
            showAlert("Hata", "Lütfen barkod girin.");
            return;
        }

        Product found = productDAO.findByBarcode(barcode);
        if (found != null) {
            currentProduct = found;
            nameField.setText(found.getName());
            priceField.setText(String.valueOf(found.getPrice()));
            stockField.setText(String.valueOf(found.getStock()));
            purchasePriceField.setText(String.valueOf(found.getPurchasePrice()));
            unitField.setValue(found.getUnit());
            vatField.setText(String.valueOf(found.getVat()));

            showAlert("Ürün Bulundu", "Ürünün Mevcut Bilgileri Getirildi.");
        } else {
            currentProduct = null;
            nameField.clear();
            priceField.clear();
            stockField.clear();
            purchasePriceField.clear();
            unitField.setValue("adet");
            vatField.clear();
            showAlert("Yeni Ürün", "Ürün bulunamadı. Yeni ürün olarak ekleyebilirsiniz.");
        }
    }

    private void handleSearchWithName() {
        String name = nameField.getText().trim();
        if(name.isEmpty()){
            showAlert("Hata","Lütfen isim girin.");
            return;
        }

        Product found = productDAO.findByName(name);
        if(found != null){
            currentProduct = found;
            barcodeField.setText(found.getBarcode());
            priceField.setText(String.valueOf(found.getPrice()));
            stockField.setText(String.valueOf(found.getStock()));
            purchasePriceField.setText(String.valueOf(found.getPurchasePrice()));
            unitField.setValue(found.getUnit());
            vatField.setText(String.valueOf(found.getVat()));
            showAlert("Ürün Bulundu","Ürünün Mevcut Bilgileri Getirildi");
        }else{
            currentProduct = null;
            barcodeField.clear();
            priceField.clear();
            stockField.clear();
            purchasePriceField.clear();
            unitField.setValue(null);
            vatField.clear();
            showAlert("Yeni Ürün", "Ürün bulunamadı. Yeni ürün olarak ekleyebilirsiniz.");

        }

    }

    private void handleSave() {
        String barcode = barcodeField.getText().trim();
        String name = nameField.getText().trim();
        String priceText = priceField.getText().trim();
        String stockText = stockField.getText().trim();
        String purchasePriceText = purchasePriceField.getText().trim();
        String unit = unitField.getValue().trim();
        String vatText = vatField.getText().trim();

        if (barcode.isEmpty() || name.isEmpty() || priceText.isEmpty() || stockText.isEmpty()) {
            showAlert("Hata", "Tüm alanları doldurmanız gerekir.");
            return;
        }

        try {
            double price = Double.parseDouble(priceText);
            int stock = Integer.parseInt(stockText);
            double purchasePrice = Double.parseDouble(purchasePriceText);
            double vat = Double.parseDouble(vatText);

            if (currentProduct == null) {
                Product newProduct = new Product();
                newProduct.setBarcode(barcode);
                newProduct.setName(name);
                newProduct.setPrice(price);
                newProduct.setStock(stock);
                newProduct.setPurchasePrice(purchasePrice);
                newProduct.setUnit(unit);
                newProduct.setVat(vat);

                boolean added = productDAO.addProduct(newProduct);
                if (added) {
                    showAlert("Başarılı", "Yeni ürün eklendi.");
                } else {
                    showAlert("Hata", "Ürün eklenemedi.");
                }
            } else {
                currentProduct.setName(name);
                currentProduct.setPrice(price);
                currentProduct.setStock(stock);
                currentProduct.setPurchasePrice(purchasePrice);
                currentProduct.setUnit(unit);
                currentProduct.setVat(vat);

                boolean updated = productDAO.updateProduct(currentProduct);
                if (updated) {
                    showAlert("Başarılı", "Ürün güncellendi.");
                } else {
                    showAlert("Hata", "Ürün güncellenemedi.");
                }
            }

        } catch (NumberFormatException e) {
            showAlert("Hata", "Fiyat ve stok sayısal olmalıdır.");
        }
    }

    @FXML
    private void handleClear() {
        barcodeField.clear();
        nameField.clear();
        priceField.clear();
        stockField.clear();
        purchasePriceField.clear();
        unitField.setValue(null);
        vatField.clear();
        currentProduct = null;
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
