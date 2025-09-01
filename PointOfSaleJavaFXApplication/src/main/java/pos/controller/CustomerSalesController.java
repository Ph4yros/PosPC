package pos.controller;

import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import pos.dao.CustomerDAO;
import pos.dao.SaleDAO;
import pos.dao.SaleItemDAO;
import pos.model.Customer;
import pos.model.Sale;
import pos.model.SaleItem;

import java.awt.*;
import java.io.File;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class CustomerSalesController {

    @FXML private Label customerNameLabel;
    @FXML private Label totalDebtLabel;
    @FXML private TableView<Sale> salesTable;
    @FXML private TableColumn<Sale, String> dateColumn;
    @FXML private TableColumn<Sale, Double> totalColumn;
    @FXML private TableColumn<Sale, Double> paidColumn;
    @FXML private TableColumn<Sale, Double> balanceColumn;
    @FXML private TableView<SaleItem> saleItemsTable;
    @FXML private TableColumn<SaleItem, String> productNameColumn;
    @FXML private TableColumn<SaleItem, Integer> quantityColumn;
    @FXML private TableColumn<SaleItem, Double> unitPriceColumn;
    @FXML private TableColumn<SaleItem, Double> totalPriceColumn;
    @FXML private TableColumn<SaleItem,Double> discountColumn;
    @FXML private TableColumn<Sale, Void> openInvoiceColumn;

    private Customer customer;
    private SaleDAO saleDAO;
    private ObservableList<Sale> salesList = FXCollections.observableArrayList();
    private ObservableList<SaleItem> saleItems = FXCollections.observableArrayList();
    private SaleItemDAO saleItemDAO = new SaleItemDAO();

    @FXML
    public void initialize() {
        saleDAO = new SaleDAO();

        dateColumn.setCellValueFactory(cellData -> {
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");
            return new ReadOnlyStringWrapper(cellData.getValue().getDate().format(formatter));
        });

        totalColumn.setCellValueFactory(cellData -> new ReadOnlyObjectWrapper<>(cellData.getValue().getTotalAmount()));
        paidColumn.setCellValueFactory(cellData -> new ReadOnlyObjectWrapper<>(cellData.getValue().getPaidAmount()));
        balanceColumn.setCellValueFactory(cellData -> new ReadOnlyObjectWrapper<>(cellData.getValue().getBalance()));

        productNameColumn.setCellValueFactory(data -> data.getValue().productNameProperty());
        quantityColumn.setCellValueFactory(data -> data.getValue().quantityProperty().asObject());
        unitPriceColumn.setCellValueFactory(data -> data.getValue().unitPriceProperty().asObject());
        totalPriceColumn.setCellValueFactory(data -> data.getValue().totalPriceProperty().asObject());
        discountColumn.setCellValueFactory(data -> data.getValue().discountProperty().asObject());
        discountColumn.setCellFactory(col -> new TableCell<SaleItem, Double>() {
            @Override
            protected void updateItem(Double item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText("%" + String.format("%.1f", item));
                }
            }
        });


        salesTable.setItems(salesList);
        saleItemsTable.setItems(saleItems);

        salesTable.getSelectionModel().selectedItemProperty().addListener((obs, oldSale, newSale) -> {
            if (newSale != null) {
                loadSaleItems(newSale.getId());
            } else {
                saleItems.clear();
            }
        });

        addOpenInvoiceButtonToTable();
    }

    private void loadSaleItems(int saleId) {
        saleItems.clear();
        List<SaleItem> items = saleItemDAO.getSaleItemsBySaleId(saleId);
        saleItems.addAll(items);
    }


    public void setCustomer(Customer customer) {
        this.customer = customer;
        customerNameLabel.setText(customer.getName());

        loadSales();
        calculateAndShowDebt();
    }

    private void loadSales() {
        salesList.clear();

        List<Sale> list = saleDAO.getSalesByCustomerId(customer.getId());
        salesList.addAll(list);
    }

    private void calculateAndShowDebt() {
        double initDebt = customer.getBalance();
        double totalDebt = 0;
        for (Sale s : salesList) {
            totalDebt += s.getBalance();
        }
        totalDebtLabel.setText(String.format("%.2f", totalDebt) + " TL" + "(" + "Tanımlanan Borcu:" + String.format("%.2f",initDebt) + "TL" + ")");
    }

    @FXML
    private void handleClearSaleDebt() {
        Sale selectedSale = salesTable.getSelectionModel().getSelectedItem();

        if (selectedSale == null) {
            showInfo("Uyarı", "Lütfen borcunu kapatmak istediğiniz bir satış seçin.");
            return;
        }

        if (selectedSale.getBalance() <= 0) {
            showInfo("Bilgi", "Bu satışın zaten borcu yok.");
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Satış Borcunu Kapat");
        confirm.setHeaderText(null);
        confirm.setContentText("Bu satışın borcunu kapatmak istediğinizden emin misiniz?");

        confirm.showAndWait().ifPresent(result -> {
            if (result == ButtonType.OK) {
                selectedSale.setPaidAmount(selectedSale.getTotalAmount());
                selectedSale.setBalance(0.0);
                saleDAO.updateSalePayment(selectedSale);

                double newBalance = customer.getBalance() - selectedSale.getBalance();
                if (newBalance < 0) newBalance = 0;
                customer.setBalance(newBalance);
                new CustomerDAO().updateBalance(customer.getId(), newBalance);

                loadSales();
                calculateAndShowDebt();
                saleItems.clear();

                showInfo("Başarılı", "Satış borcu kapatıldı.");
            }
        });
    }
    private void showInfo(String title, String msg) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(msg);
        alert.showAndWait();
    }


    private void addOpenInvoiceButtonToTable() {
        openInvoiceColumn.setCellFactory(param -> new TableCell<>() {
            private final Button openButton = new Button("Aç");

            {
                openButton.setOnAction(event -> {
                    Sale sale = getTableView().getItems().get(getIndex());
                    String filePath = sale.getBill();

                    if (filePath != null && !filePath.isEmpty()) {
                        try {
                            File baseDir = new File(System.getProperty("user.dir"));
                            File file = new File(baseDir, filePath);

                            if (file.exists()) {
                                Desktop.getDesktop().open(file);
                            } else {
                                System.out.println("Dosya bulunamadı: " + file.getAbsolutePath());
                            }
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    } else {
                        System.out.println("Fatura yolu boş");
                    }
                });
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) {
                    setGraphic(null);
                } else {
                    setGraphic(openButton);
                }
            }
        });
    }


}
