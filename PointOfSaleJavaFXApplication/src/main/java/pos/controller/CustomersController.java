package pos.controller;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Modality;
import javafx.stage.Stage;
import pos.dao.CustomerDAO;
import pos.model.Customer;

import java.io.IOException;
import java.util.List;

public class CustomersController {

    @FXML private TextField nameField;
    @FXML private TextField phoneField;
    @FXML private TextField debtField;
    @FXML private TableView<Customer> customerTable;
    @FXML private TableColumn<Customer, String> nameColumn;
    @FXML private TableColumn<Customer, String> phoneColumn;

    private ObservableList<Customer> customers = FXCollections.observableArrayList();
    private CustomerDAO customerDAO;

    @FXML
    public void initialize() {
        customerDAO = new CustomerDAO();

        nameColumn.setCellValueFactory(new PropertyValueFactory<>("name"));
        phoneColumn.setCellValueFactory(new PropertyValueFactory<>("phone"));

        loadCustomers();
        customerTable.setItems(customers);

        customerTable.setRowFactory(tv -> {
            TableRow<Customer> row = new TableRow<>();
            row.setOnMouseClicked(event -> {
                if (event.getClickCount() == 2 && (! row.isEmpty()) ) {
                    Customer rowData = row.getItem();
                    openCustomerSalesWindow(rowData);
                }
            });
            return row;
        });
    }

    private void loadCustomers() {
        customers.clear();
        List<Customer> list = customerDAO.getAllCustomers();
        customers.addAll(list);
    }

    @FXML
    private void handleAddCustomer() {
        String name = nameField.getText().trim();
        String phone = phoneField.getText().trim();
        String debtText = debtField.getText().trim();

        if (name.isEmpty() || phone.isEmpty()) {
            showAlert("Lütfen tüm alanları doldurun!", Alert.AlertType.WARNING);
            return;
        }

        double debt = 0;
        if (!debtText.isEmpty()) {
            try {
                debt = Double.parseDouble(debtText);
                if (debt < 0) {
                    showAlert("Borç negatif olamaz!", Alert.AlertType.WARNING);
                    return;
                }
            } catch (NumberFormatException e) {
                showAlert("Borç geçerli bir sayı olmalı!", Alert.AlertType.WARNING);
                return;
            }
        }

        Customer newCustomer = new Customer(name, phone, debt);
        boolean success = customerDAO.addCustomer(newCustomer);
        if (success) {
            loadCustomers();
            nameField.clear();
            phoneField.clear();
            debtField.clear();
        } else {
            showAlert("Müşteri eklenemedi!", Alert.AlertType.ERROR);
        }
    }


    @FXML
    private void handleDeleteCustomer() {
        Customer selected = customerTable.getSelectionModel().getSelectedItem();
        if (selected != null) {
            CustomerDAO dao = new CustomerDAO();
            if (dao.deleteCustomer(selected.getId())) {
                customers.remove(selected);
            }
        }
    }

    private void openCustomerSalesWindow(Customer customer) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/CustomerSales.fxml"));
            Parent root = loader.load();

            CustomerSalesController controller = loader.getController();
            controller.setCustomer(customer);

            Stage stage = new Stage();
            stage.setTitle(customer.getName() + " - Satışlar ve Borçlar");
            stage.setScene(new Scene(root));
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.show();

        } catch (IOException e) {
            e.printStackTrace();
        }
    }



    private void showAlert(String message, Alert.AlertType type) {
        Alert alert = new Alert(type);
        alert.setTitle("Bilgi");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
