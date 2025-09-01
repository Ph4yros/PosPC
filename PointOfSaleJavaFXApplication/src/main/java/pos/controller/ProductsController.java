package pos.controller;

import javafx.animation.PauseTransition;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.BorderPane;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import javafx.util.Duration;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.ss.usermodel.Cell;
import pos.dao.ProductDAO;
import pos.model.Product;


import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.util.List;

public class ProductsController {

    @FXML
    private BorderPane mainPane;

    @FXML
    private TextField searchField;

    @FXML
    private TableView<Product> productTable;

    @FXML
    private TableColumn<Product, String> barcodeColumn;

    @FXML
    private TableColumn<Product, String> nameColumn;

    @FXML
    private TableColumn<Product, Double> priceColumn;

    @FXML
    private TableColumn<Product, Integer> stockColumn;

    @FXML
    private TableColumn<Product,Double> purchasePriceColumn;

    @FXML
    private TableColumn<Product,String> unitColumn;

    @FXML
    private TableColumn <Product,Double> vatColumn;

    private ProductDAO productDAO;
    private ObservableList<Product> productList;

    private PauseTransition pause = new PauseTransition(Duration.millis(300));

    @FXML
    public void initialize() {
        productDAO = new ProductDAO();

        barcodeColumn.setCellValueFactory(new PropertyValueFactory<>("barcode"));
        nameColumn.setCellValueFactory(new PropertyValueFactory<>("name"));
        priceColumn.setCellValueFactory(new PropertyValueFactory<>("price"));
        stockColumn.setCellValueFactory(new PropertyValueFactory<>("stock"));
        purchasePriceColumn.setCellValueFactory(new PropertyValueFactory<>("purchasePrice"));
        unitColumn.setCellValueFactory(new PropertyValueFactory<>("unit"));
        vatColumn.setCellValueFactory(new PropertyValueFactory<>("vat"));

        searchField.setOnKeyPressed(event -> {
            switch (event.getCode()) {
                case ENTER:
                    handleSearch();
                    break;
            }
        });


        searchField.textProperty().addListener((obs, oldVal, newVal) -> {
            pause.setOnFinished(event -> handleSearch());
            pause.playFromStart();
        });

        loadProducts();
    }

    private void loadProducts() {
        Task<List<Product>> task = new Task<>() {
            @Override
            protected List<Product> call() throws Exception {
                return productDAO.getAllProducts();
            }
        };

        task.setOnSucceeded(e -> {
            productList = FXCollections.observableArrayList(task.getValue());
            productTable.setItems(productList);
        });

        task.setOnFailed(e -> {
            task.getException().printStackTrace();
            showAlert(Alert.AlertType.ERROR, "Hata", "Ürünler yüklenirken hata oluştu!");
        });

        Thread thread = new Thread(task);
        thread.setDaemon(true);
        thread.start();
    }

    @FXML
    private void handleSearch() {
        String keyword = searchField.getText().toLowerCase().trim();

        if (keyword.isEmpty()) {
            productTable.setItems(productList);
        } else {
            ObservableList<Product> filtered = productList.filtered(p ->
                    p.getName().toLowerCase().contains(keyword) ||
                            p.getBarcode().toLowerCase().contains(keyword)
            );
            productTable.setItems(filtered);
        }
    }


    @FXML
    private void handleDelete() {
        Product selected = productTable.getSelectionModel().getSelectedItem();
        if (selected != null) {
            boolean deleted = productDAO.deleteProduct(selected.getId());
            if (deleted) {
                productList.remove(selected);
            } else {
                showAlert(Alert.AlertType.ERROR, "Hata", "Ürün silinemedi!");
            }
        } else {
            showAlert(Alert.AlertType.WARNING, "Uyarı", "Önce bir ürün seçiniz!");
        }
    }

    @FXML
    private void handleGoToAddUpdate() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/product_form.fxml"));
            Parent root = loader.load();

            Stage stage = new Stage();
            stage.setTitle("Ürün Ekle / Güncelle");
            stage.setScene(new Scene(root));

            Stage currentStage = (Stage) mainPane.getScene().getWindow();
            currentStage.close();

            stage.show();

        } catch (IOException e) {
            e.printStackTrace();
        }
    }


    @FXML
    private void handleImportExcel() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Excel Dosyası Seç");
        fileChooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("Excel Dosyaları", "*.xlsx", "*.xls")
        );

        File file = fileChooser.showOpenDialog(null);
        if (file != null) {
            importProductsFromExcel(file);
        }
    }


    private void importProductsFromExcel(File file) {
        try (FileInputStream fis = new FileInputStream(file);
             Workbook workbook = WorkbookFactory.create(fis)) {

            Sheet sheet = workbook.getSheetAt(0);

            boolean a2Failed = false;

            for (int rowIndex = 1; rowIndex <= sheet.getLastRowNum(); rowIndex++) {
                Row row = sheet.getRow(rowIndex);
                if (row == null) continue;

                try {
                    Cell barcodeCell = row.getCell(0);
                    Cell nameCell = row.getCell(1);
                    Cell stockCell = row.getCell(2);
                    Cell unitCell = row.getCell(3);
                    Cell priceCell = row.getCell(4);
                    Cell vatCell = row.getCell(5);
                    Cell purchasePriceCell = row.getCell(6);
                    if (barcodeCell == null || nameCell == null || stockCell == null || priceCell == null)
                        continue;

                    String barcode;
                    if (barcodeCell.getCellType() == CellType.STRING) {
                        barcode = barcodeCell.getStringCellValue().replace("\"", "").trim();
                    } else if (barcodeCell.getCellType() == CellType.NUMERIC) {
                        barcode = String.format("%.0f", barcodeCell.getNumericCellValue());
                    } else {
                        barcode = barcodeCell.toString().replace("\"", "").trim();
                    }

                    String name = nameCell.getStringCellValue();
                    int stock = (int) stockCell.getNumericCellValue();
                    double price = priceCell.getNumericCellValue();
                    String unit = unitCell.getStringCellValue();
                    double vat = vatCell.getNumericCellValue();
                    double purchasePrice = purchasePriceCell.getNumericCellValue();

                    Product existingProduct = productDAO.findByBarcode(barcode);

                    if (existingProduct == null) {
                        Product product = new Product();
                        product.setBarcode(barcode);
                        product.setName(name);
                        product.setPrice(price);
                        product.setStock(stock);
                        product.setUnit(unit);
                        product.setVat(vat);
                        product.setPurchasePrice(purchasePrice);
                        productDAO.addProduct(product);
                    } else {
                        existingProduct.setName(name);
                        existingProduct.setPrice(price);
                        existingProduct.setStock(stock);
                        existingProduct.setUnit(unit);
                        existingProduct.setVat(vat);
                        existingProduct.setPurchasePrice(purchasePrice);
                        productDAO.updateProduct(existingProduct);
                    }

                } catch (Exception e) {
                    if (rowIndex == 1 && !a2Failed) {
                        System.out.println("A2 satırı atlandı, hata: " + e.getMessage());
                        a2Failed = true;
                        continue;
                    } else {
                        System.out.println("Satır " + (rowIndex + 1) + " işlenemedi: " + e.getMessage());
                    }
                }
            }

            loadProducts();
            showAlert(Alert.AlertType.CONFIRMATION, "Excel İşlemi", "Excel'den ürünler başarıyla içe aktarıldı.");

        } catch (Exception e) {
            e.printStackTrace();
            showAlert(Alert.AlertType.ERROR, "Hata", "Excel dosyası okunamadı: " + e.getMessage());
        }
    }




    private void showAlert(Alert.AlertType type, String title, String msg) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setContentText(msg);
        alert.showAndWait();
    }
}
