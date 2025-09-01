package pos.controller;

import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.TextFieldTableCell;
import javafx.scene.input.KeyCode;
import javafx.util.StringConverter;
import javafx.util.converter.DoubleStringConverter;
import javafx.util.converter.IntegerStringConverter;
import pos.dao.CustomerDAO;
import pos.dao.SaleDAO;
import pos.dao.SaleItemDAO;
import pos.model.*;
import pos.dao.ProductDAO;
import pos.util.InvoiceGenerator;
import pos.util.InvoicePrinter;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

public class SalesController {

    @FXML private TextField productNameField;
    @FXML private TableView<Product> productTable;
    @FXML private TableColumn<Product, String> barcodeColumn;
    @FXML private TableColumn<Product, String> productNameColumn;
    @FXML private TableColumn<Product, Double> productPriceColumn;
    @FXML private TableColumn<Product, Integer> productStockColumn;
    @FXML private TextField quantityField;
    @FXML private TableView<CartItem> cartTable;
    @FXML private TableColumn<CartItem, String> nameColumn;
    @FXML private TableColumn<CartItem, Integer> quantityColumn;
    @FXML private TableColumn<CartItem, Double> priceColumn;
    @FXML private TableColumn<CartItem, Double> amountColumn;
    @FXML private TableColumn<CartItem, Double> productDiscountColumn;
    @FXML private ComboBox<Customer> customerComboBox;
    @FXML private Label totalLabel;
    @FXML private TextField paidAmountField;
    @FXML private CheckBox printInvoiceCheckBox;
    @FXML private ComboBox<String> paymentMethodComboBox;
    @FXML private ComboBox<String> discountTypeComboBox;
    @FXML private TextField discountField;


    private ObservableList<CartItem> cartItems = FXCollections.observableArrayList();
    private ObservableList<Product> masterProductList = FXCollections.observableArrayList();
    private ObservableList<Product> filteredProductList = FXCollections.observableArrayList();
    private double total = 0;

    private CustomerDAO customerDAO = new CustomerDAO();
    private List<Product> allProducts;

    @FXML
    public void initialize() {
        cartTable.setEditable(true);

        cartTable.setRowFactory(tv -> {
            TableRow<CartItem> row = new TableRow<>();

            ContextMenu contextMenu = new ContextMenu();
            MenuItem deleteItem = new MenuItem("Ürünü Sil");
            deleteItem.setOnAction(event -> {
                CartItem selectedItem = row.getItem();
                if (selectedItem != null) {
                    total -= selectedItem.getPrice();
                    cartItems.remove(selectedItem);
                    updateTotalLabel();
                }
            });
            contextMenu.getItems().add(deleteItem);


            row.contextMenuProperty().bind(
                    javafx.beans.binding.Bindings.when(row.emptyProperty())
                            .then((ContextMenu) null)
                            .otherwise(contextMenu)
            );

            return row;
        });


        nameColumn.setCellValueFactory(data -> data.getValue().nameProperty());
        quantityColumn.setCellValueFactory(data -> data.getValue().quantityProperty().asObject());
        quantityColumn.setCellFactory(TextFieldTableCell.forTableColumn(new IntegerStringConverter()));
        productDiscountColumn.setCellValueFactory(data -> data.getValue().discountProperty().asObject());
        productDiscountColumn.setCellFactory(column -> new TextFieldTableCell<>(new DoubleStringConverter()) {
            @Override
            public void updateItem(Double item, boolean empty) {
                super.updateItem(item, empty);
                if (!empty && item != null) {
                    setText(String.format("%%%s", (int) item.doubleValue()));
                } else {
                    setText(null);
                }
            }
        });

        amountColumn.setCellValueFactory(data -> {
            CartItem item = data.getValue();
            return new ReadOnlyObjectWrapper<>(item.getFinalPrice());
        });
        amountColumn.setCellFactory(column -> new TableCell<CartItem, Double>() {
            @Override
            protected void updateItem(Double amount, boolean empty) {
                super.updateItem(amount, empty);
                if (empty || amount == null) {
                    setText(null);
                } else {
                    setText(String.format("₺%.2f", amount));
                }
            }
        });

        productDiscountColumn.setOnEditCommit(event -> {
            CartItem item = event.getRowValue();
            double newDiscount = event.getNewValue();
            if (newDiscount < 0 || newDiscount > 100) {
                showAlert("İndirim yüzdesi 0-100 arası olmalıdır.");
                cartTable.refresh();
                return;
            }
            item.setDiscount(newDiscount);
            cartTable.refresh();
            updateTotalLabel();
        });

        quantityColumn.setOnEditCommit(event -> {
            CartItem item = event.getRowValue();
            int newQuantity = event.getNewValue();

            if (newQuantity <= 0) {
                showAlert("Miktar 1'den küçük olamaz!");
                cartTable.refresh();
                return;
            }

            ProductDAO productDAO = new ProductDAO();
            Product product = productDAO.findByName(item.getName());

            total -= item.getPrice();
            item.setQuantity(newQuantity);

            double unitPrice = product != null ? product.getPrice() : item.getPrice() / item.getQuantity();
            double newPrice = unitPrice * newQuantity;

            double newAmount = item.getUnitPrice() * item.getQuantity() * (1 - item.getDiscount() / 100.0);
            item.setPrice(newAmount);

            total += newPrice;

            updateTotalLabel();
            cartTable.refresh();


        });

        paymentMethodComboBox.setItems(FXCollections.observableArrayList("Nakit", "POS", "Açık Hesap"));
        paymentMethodComboBox.setValue("Nakit");

        priceColumn.setCellValueFactory(data -> new ReadOnlyObjectWrapper<>(data.getValue().getUnitPrice()));
        priceColumn.setCellFactory(column -> new TableCell<CartItem, Double>() {
            @Override
            protected void updateItem(Double price, boolean empty) {
                super.updateItem(price, empty);
                if (empty || price == null) {
                    setText(null);
                } else {
                    setText(String.format("₺%.2f", price));
                }
            }
        });
        cartTable.setItems(cartItems);

        loadCustomersIntoComboBox();

        barcodeColumn.setCellValueFactory(data -> data.getValue().barcodeProperty());
        productNameColumn.setCellValueFactory(data -> data.getValue().nameProperty());
        productPriceColumn.setCellValueFactory(data -> data.getValue().priceProperty().asObject());
        productStockColumn.setCellValueFactory(data -> data.getValue().stockProperty().asObject());

        productTable.setItems(filteredProductList);
        loadProducts();

        productNameField.textProperty().addListener((obs, oldVal, newVal) -> {
            String filter = newVal.toLowerCase();

            List<Product> filtered = masterProductList.stream()
                    .filter(p -> p.getName().toLowerCase().contains(filter)
                            || p.getBarcode().toLowerCase().contains(filter))
                    .toList();

            productTable.setItems(FXCollections.observableArrayList(filtered));
        });

        productTable.setRowFactory(tv -> {
            TableRow<Product> row = new TableRow<>();
            row.setOnMouseClicked(event -> {
                if (!row.isEmpty() && event.getClickCount() == 2) {
                    Product clickedProduct = row.getItem();
                    productNameField.setText(clickedProduct.getName());
                    quantityField.requestFocus();
                }
            });
            return row;
        });

        productNameField.setOnKeyPressed(event -> {
            if (event.getCode() == KeyCode.ENTER) {
                handleAddProduct();
                productNameField.requestFocus();
            }
        });

        quantityField.setOnKeyPressed(event -> {
            if (event.getCode() == KeyCode.ENTER) {
                handleAddProduct();
                productNameField.requestFocus();
            }
        });

        discountField.textProperty().addListener((obs, oldVal, newVal) -> updateTotalLabelDiscount());
        discountTypeComboBox.valueProperty().addListener((obs, oldVal, newVal) -> updateTotalLabelDiscount());
        discountTypeComboBox.setValue("%");
    }

    private void loadProducts() {
        ProductDAO productDAO = new ProductDAO();
        List<Product> products = productDAO.getAllProducts();

                allProducts = products;
        masterProductList.setAll(products);
        productTable.setItems(masterProductList);
    }


    @FXML
    private void handleAddProduct() {
        String input = productNameField.getText().trim();
        String quantityText = quantityField.getText().trim();

        if (input.isEmpty()) {
            showAlert("Lütfen ürün adı/barkodu girin.");
            return;
        }

        int quantity = 1;
        if (!quantityText.isEmpty()) {
            try {
                quantity = Integer.parseInt(quantityText);
            } catch (NumberFormatException e) {
                showAlert("Geçerli bir sayı girin.");
                return;
            }
        }

        Product product = allProducts.stream()
                .filter(p -> p.getBarcode().equalsIgnoreCase(input) || p.getName().equalsIgnoreCase(input))
                .findFirst()
                .orElse(null);

        if (product == null) {
            showAlert("Ürün bulunamadı.");
            return;
        }

        for (CartItem item : cartItems) {
            if (item.getName().equalsIgnoreCase(product.getName())) {
                item.setQuantity(item.getQuantity() + quantity);
                item.setPrice(product.getPrice() * item.getQuantity());
                cartTable.refresh();
                total += product.getPrice() * quantity;
                updateTotalLabel();
                productNameField.clear();
                quantityField.clear();
                return;
            }
        }


        double unitPrice = product.getPrice();
        double itemTotal = unitPrice * quantity;
        double taxValue = (unitPrice*(product.getVat())/100.00);

        CartItem newItem = new CartItem(product.getName(), quantity, itemTotal,product.getVat(),product.getBarcode(),taxValue);
        newItem.setDiscount(0);
        newItem.setUnitPrice(unitPrice);
        newItem.setPrice(unitPrice * quantity);
        cartItems.add(newItem);
        total += itemTotal;
        updateTotalLabel();

        productNameField.clear();
        quantityField.clear();
    }


    @FXML
    private void handleCompleteSale() {
        if (cartItems.isEmpty()) {
            showAlert("Sepet boş.");
            return;
        }

        Customer customer = customerComboBox.getValue();

        String rawTotal = totalLabel.getText().replace("₺", "").trim();
        double totalFromLabel = Double.parseDouble(rawTotal.replace(",", "."));

        double paidAmount;
        String paidText = paidAmountField.getText();
        if (paidText == null || paidText.trim().isEmpty()) {
            paidAmount = totalFromLabel;
            paidAmountField.setText(String.format("%.2f", paidAmount));
        } else {
            try {
                String sanitized = paidText.replace(",", ".");
                paidAmount = Double.parseDouble(sanitized);
            } catch (NumberFormatException e) {
                paidAmount = totalFromLabel;
                paidAmountField.setText(String.format("%.2f", paidAmount));
            }
        }

        double balance = total - paidAmount;

        Sale sale = new Sale();
        String paymentMethod = paymentMethodComboBox.getValue();
        if (paymentMethod == null || paymentMethod.isEmpty()) {
            showAlert("Lütfen bir ödeme yöntemi seçin.");
            return;
        }
        if (paymentMethod.equals("Açık Hesap")) {
            paidAmount = 0.0;
            balance = total;
            paidAmountField.setText("0.00");
        }

        double totalVat = 0.0;
        for (CartItem item : cartItems) {
            double rate = item.getTaxRate();
            double itemPrice = item.getFinalPrice();
            double itemVat = itemPrice * (rate / (100 + rate));
            totalVat += itemVat;
        }

        double total_discount=0.0;
        String selectedType = discountTypeComboBox.getValue();
        if("%".equals(selectedType)){
            double total = Double.parseDouble(rawTotal.replace(",", "."));
            double discount = 0.0;
            String discountText = discountField.getText();
            if (discountText != null && !discountText.trim().isEmpty()) {
                discount = Double.parseDouble(discountText.replace(",", "."));
            }
            total_discount = (total*discount)/100.00;
        }else if("TL".equals(selectedType)){
            double discount = Double.parseDouble(discountField.getText().replace(",", "."));
            total_discount = discount;
        }




        sale.setPaymentMethod(paymentMethod);
        sale.setCustomerId(customer.getId());
        sale.setDate(LocalDateTime.now());
        sale.setTotalAmount(totalFromLabel);
        sale.setPaidAmount(paidAmount);
        sale.setBalance(balance);
        sale.setTaxRate(totalVat);
        sale.setDiscount(total_discount);

        SaleDAO saleDAO = new SaleDAO();
        int saleId = saleDAO.addSale(sale);
        String fileName = InvoiceGenerator.getInvoiceFileName(sale);
        sale.setBill(fileName);
        saleDAO.updateInvoicePath(sale);


        SaleItemDAO saleItemDAO = new SaleItemDAO();
        List<SaleItem> saleItemList = FXCollections.observableArrayList();
        for (CartItem item : cartItems) {
            SaleItem saleItem = new SaleItem();
            saleItem.setSaleId(saleId);
            saleItem.setProductName(item.getName());
            saleItem.setQuantity(item.getQuantity());
            saleItem.setPrice(item.getPrice());
            saleItem.setBarcode(item.getBarcode());
            saleItem.setTaxRate(item.getTaxRate());
            saleItem.setDiscount(item.getDiscount());
            saleItemDAO.addSaleItem(saleItem);
            saleItemList.add(saleItem);
        }

        double newCustomerBalance = customer.getBalance() + balance;
        customerDAO.updateBalance(customer.getId(), newCustomerBalance);

        ProductDAO productDAO = new ProductDAO();
        for (CartItem item : cartItems) {
            Product product = productDAO.findByName(item.getName());
            product.setStock(product.getStock() - item.getQuantity());
            productDAO.updateProduct(product);
        }

        try {
            String invoicePath = InvoiceGenerator.generateInvoice(sale, saleItemList, customer);
            if (printInvoiceCheckBox.isSelected()) {
                InvoicePrinter.printInvoice(invoicePath);
            }
        } catch (IOException e) {
            e.printStackTrace();
        }

        showAlert("Satış tamamlandı.");
        cartItems.clear();
        total = 0;
        updateTotalLabel();
        paidAmountField.clear();
    }

    private void updateTotalLabel() {
        double sum = cartItems.stream()
                .mapToDouble(CartItem::getFinalPrice)
                .sum();
        total = sum;
        totalLabel.setText(String.format("₺%.2f", total));
        updateTotalLabelDiscount();
    }

    private void loadCustomersIntoComboBox() {
        List<Customer> customers = customerDAO.getAllCustomers();

        Customer anonymousCustomer = new Customer();
        anonymousCustomer.setId(-1);
        anonymousCustomer.setName("Anonim");
        anonymousCustomer.setBalance(0);

        customers.add(0, anonymousCustomer);
        customerComboBox.setItems(FXCollections.observableArrayList(customers));
        customerComboBox.setValue(anonymousCustomer);

        customerComboBox.setConverter(new StringConverter<>() {
            @Override
            public String toString(Customer customer) {
                return customer != null ? customer.getName() : "";
            }

            @Override
            public Customer fromString(String string) {
                return null;
            }
        });
    }



    private void showAlert(String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Bilgi");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void updateTotalLabelDiscount() {
        double discount = 0.0;

        String discountText = discountField != null ? discountField.getText() : null;
        String discountType = discountTypeComboBox != null ? discountTypeComboBox.getValue() : null;

        if (discountText != null && !discountText.trim().isEmpty()) {
            try {
                double discountValue = Double.parseDouble(discountText.trim());
                if ("%".equals(discountType)) {
                    if (discountValue >= 0 && discountValue <= 100) {
                        discount = total * (discountValue / 100);
                    }
                } else if ("TL".equals(discountType)) {
                    if (discountValue >= 0 && discountValue <= total) {
                        discount = discountValue;
                    }
                }
            } catch (NumberFormatException ignored) {

            }
        }

        double discountedTotal = total - discount;
        totalLabel.setText(String.format("₺%.2f", discountedTotal));
    }

}
