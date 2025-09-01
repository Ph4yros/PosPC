package pos.controller;

import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import pos.dao.CustomerDAO;
import pos.dao.SaleDAO;
import pos.dao.SaleItemDAO;
import pos.model.Customer;
import pos.model.Sale;
import pos.model.SaleItem;

import java.awt.*;
import java.io.File;
import java.text.DecimalFormat;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class SalesListController {

    @FXML
    private TableView<Sale> salesTable;

    @FXML
    private TableColumn<Sale, Integer> idColumn;

    @FXML
    private TableColumn<Sale, String> customerColumn;

    @FXML
    private TableColumn<Sale, Double> totalColumn;

    @FXML
    private  TableColumn<Sale,Double> paidColumn;

    @FXML
    private TableColumn<Sale,Double> totalDiscountColumn;

    @FXML
    private TableColumn<Sale, LocalDateTime> dateColumn;

    @FXML
    private TableColumn<Sale, String> paymentColumn;

    @FXML
    private TableColumn<Sale, Void> invoiceColumn;


    @FXML
    private TableView<SaleItem> saleItemsTable;

    @FXML
    private TableColumn<SaleItem, String> productNameColumn;

    @FXML
    private TableColumn<SaleItem, Integer> quantityColumn;

    @FXML
    private TableColumn<SaleItem, Double> priceColumn;

    @FXML
    private TableColumn<SaleItem,Double> discountColumn;



    private SaleDAO saleDAO;
    private CustomerDAO customerDAO = new CustomerDAO();
    private SaleItemDAO saleItemDAO = new SaleItemDAO();

    private final DecimalFormat currencyFormat = new DecimalFormat("#0.0");
    private Map<Integer, Double> saleIdToProductDiscountMap = new HashMap<>();

    @FXML
    public void initialize() {
        saleDAO = new SaleDAO();

        idColumn.setCellValueFactory(new PropertyValueFactory<>("id"));

        customerNameCache = new HashMap<>();

        customerColumn.setCellValueFactory(cellData -> {
            int customerId = cellData.getValue().getCustomerId();
            String name = customerNameCache.getOrDefault(customerId, "Bilinmiyor");
            return new SimpleStringProperty(name);
        });



        totalColumn.setCellValueFactory(new PropertyValueFactory<>("totalAmount"));
        totalColumn.setCellFactory(column -> new TableCell<Sale, Double>() {
            @Override
            protected void updateItem(Double item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText(currencyFormat.format(item) + " ₺");
                }
            }
        });
        paidColumn.setCellValueFactory(new PropertyValueFactory<>("paidAmount"));
        paidColumn.setCellFactory(column -> new TableCell<Sale, Double>() {
            @Override
            protected void updateItem(Double item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText(currencyFormat.format(item) + " ₺");
                }
            }
        });
        totalDiscountColumn.setCellValueFactory(cellData -> {
            Sale sale = cellData.getValue();
            double generalDiscount = sale.getDiscount();
            double productDiscount = saleIdToProductDiscountMap.getOrDefault(sale.getId(), 0.0);
            double totalDiscount = generalDiscount + productDiscount;
            return new SimpleDoubleProperty(totalDiscount).asObject();
        });
        totalDiscountColumn.setCellFactory(column -> new TableCell<Sale, Double>() {
            private final DecimalFormat df = new DecimalFormat("#0.0");

            @Override
            protected void updateItem(Double item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText(df.format(item) + " ₺");
                }
            }
        });

        dateColumn.setCellValueFactory(new PropertyValueFactory<>("date"));
        dateColumn.setCellFactory(column -> new TableCell<Sale, LocalDateTime>() {
            @Override
            protected void updateItem(LocalDateTime item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText(item.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")));
                }
            }
        });


        productNameColumn.setCellValueFactory(new PropertyValueFactory<>("productName"));
        quantityColumn.setCellValueFactory(new PropertyValueFactory<>("quantity"));
        priceColumn.setCellValueFactory(new PropertyValueFactory<>("totalPrice"));
        priceColumn.setCellFactory(column -> new TableCell<SaleItem, Double>() {
            @Override
            protected void updateItem(Double item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText(currencyFormat.format(item) + " ₺");
                }
            }
        });
        paymentColumn.setCellValueFactory(new PropertyValueFactory<>("paymentMethod"));
        discountColumn.setCellValueFactory(new PropertyValueFactory<>("discount"));
        discountColumn.setCellFactory(col -> new TableCell<SaleItem, Double>() {
            @Override
            protected void updateItem(Double item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText("%" + item);
                }
            }
        });

        loadSalesAsync();

        salesTable.getSelectionModel().selectedItemProperty().addListener((obs, oldSelection, newSelection) -> {
            if (newSelection != null) {
                loadSaleItemsAsync(newSelection.getId());
            }
        });

        addInvoiceButtonToTable();

    }

    private Map<Integer, String> customerNameCache;

    private void loadSalesAsync() {
        Task<List<Sale>> task = new Task<>() {
            @Override
            protected List<Sale> call() {
                return saleDAO.getAllSales();
            }
        };

        task.setOnSucceeded(e -> {
            List<Sale> sales = task.getValue();
            cacheCustomerNames(sales);

            for (Sale sale : sales) {
                List<SaleItem> items = saleItemDAO.getSaleItemsBySaleId(sale.getId());
                double productDiscountSum = calculateTotalProductDiscount(items);
                saleIdToProductDiscountMap.put(sale.getId(), productDiscountSum);
            }

            salesTable.setItems(FXCollections.observableArrayList(sales));
        });

        new Thread(task).start();
    }

    private void cacheCustomerNames(List<Sale> sales) {
        for (Sale sale : sales) {
            int customerId = sale.getCustomerId();
            if (!customerNameCache.containsKey(customerId)) {
                Customer customer = customerDAO.findById(customerId);
                customerNameCache.put(customerId, customer != null ? customer.getName() : "Bilinmiyor");
            }
        }
    }

    private void loadSaleItemsAsync(int saleId) {
        Task<List<SaleItem>> task = new Task<>() {
            @Override
            protected List<SaleItem> call() {
                return saleItemDAO.getSaleItemsBySaleId(saleId);
            }
        };

        task.setOnSucceeded(e -> {
            saleItemsTable.setItems(FXCollections.observableArrayList(task.getValue()));
        });

        new Thread(task).start();
    }


    private void loadSales() {
        List<Sale> sales = saleDAO.getAllSales();
        salesTable.setItems(FXCollections.observableArrayList(sales));
    }

    private void loadSaleItems(int saleId) {
        List<SaleItem> items = saleItemDAO.getSaleItemsBySaleId(saleId);
        saleItemsTable.setItems(FXCollections.observableArrayList(items));
    }

    private double calculateTotalProductDiscount(List<SaleItem> items) {
        double totalProductDiscount = 0;
        for (SaleItem item : items) {
            double discountAmount = item.getUnitPrice() * (item.getDiscount() / 100.0) * item.getQuantity();
            totalProductDiscount += discountAmount;
        }
        return totalProductDiscount;
    }

    private void addInvoiceButtonToTable() {
        invoiceColumn.setCellFactory(param -> new TableCell<>() {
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
                                System.out.println("Dosya bulunamadı: " + filePath);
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
