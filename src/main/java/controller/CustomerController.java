package com.retech.controller;

import com.retech.dao.CustomerDAO;
import com.retech.model.Customer;
import com.retech.util.ValidationUtil;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.List;
import java.util.Optional;

public class CustomerController {

    @FXML private TextField customerIdField;
    @FXML private TextField customerRefField;
    @FXML private TextField fullNameField;
    @FXML private TextField emailField;
    @FXML private TextField phoneField;
    @FXML private TextField addressField;
    @FXML private TextField searchField;

    @FXML private Label statusLabel;

    @FXML private TableView<Customer> customerTable;

    @FXML private TableColumn<Customer, Integer> customerIdColumn;
    @FXML private TableColumn<Customer, String> customerRefColumn;
    @FXML private TableColumn<Customer, String> fullNameColumn;
    @FXML private TableColumn<Customer, String> emailColumn;
    @FXML private TableColumn<Customer, String> phoneColumn;
    @FXML private TableColumn<Customer, String> addressColumn;

    private final CustomerDAO customerDAO = new CustomerDAO();

    private final ObservableList<Customer> customerList =
            FXCollections.observableArrayList();

    @FXML
    public void initialize() {

        setupTable();

        loadCustomers();

        customerTable.getSelectionModel()
                .selectedItemProperty()
                .addListener((observable, oldValue, newValue) -> {

                    if (newValue != null) {
                        fillForm(newValue);
                    }
                });
    }

    // SETUP TABLE COLUMNS
    private void setupTable() {

        customerIdColumn.setCellValueFactory(
                new PropertyValueFactory<>("customerId")
        );

        customerRefColumn.setCellValueFactory(
                new PropertyValueFactory<>("customerRef")
        );

        fullNameColumn.setCellValueFactory(
                new PropertyValueFactory<>("fullName")
        );

        emailColumn.setCellValueFactory(
                new PropertyValueFactory<>("email")
        );

        phoneColumn.setCellValueFactory(
                new PropertyValueFactory<>("phone")
        );

        addressColumn.setCellValueFactory(
                new PropertyValueFactory<>("address")
        );

        customerTable.setItems(customerList);
    }

    // LOAD CUSTOMERS
    private void loadCustomers() {

        List<Customer> customers = customerDAO.getAllCustomers();

        customerList.setAll(customers);

    }

    // FILL FORM WHEN TABLE ROW SELECTED
    private void fillForm(Customer customer) {

        customerIdField.setText(
                String.valueOf(customer.getCustomerId())
        );

        customerRefField.setText(customer.getCustomerRef());
        fullNameField.setText(customer.getFullName());
        emailField.setText(customer.getEmail());
        phoneField.setText(customer.getPhone());
        addressField.setText(customer.getAddress());

        showStatus("Customer selected successfully.", false);
    }

    // GET FORM DATA
    private Customer getFormCustomer() {

        Customer customer = new Customer();

        if (!customerIdField.getText().isEmpty()) {

            customer.setCustomerId(
                    Integer.parseInt(customerIdField.getText())
            );
        }

        customer.setCustomerRef(customerRefField.getText().trim());
        customer.setFullName(fullNameField.getText().trim());
        customer.setEmail(emailField.getText().trim());
        customer.setPhone(phoneField.getText().trim());
        customer.setAddress(addressField.getText().trim());

        return customer;
    }

    // VALIDATE FORM
    private boolean validateForm() {

        String customerRef = customerRefField.getText().trim();
        String fullName = fullNameField.getText().trim();
        String email = emailField.getText().trim();
        String phone = phoneField.getText().trim();

        if (!ValidationUtil.isNotEmpty(customerRef)) {
            showStatus("Please enter customer reference.", true);
            customerRefField.requestFocus();
            return false;
        }

        if (!ValidationUtil.isNotEmpty(fullName)) {
            showStatus("Please enter customer full name.", true);
            fullNameField.requestFocus();
            return false;
        }

        if (!ValidationUtil.isNotEmpty(phone)) {
            showStatus("Please enter customer phone number.", true);
            phoneField.requestFocus();
            return false;
        }

        if (!ValidationUtil.isValidPhone(phone)) {
            showStatus("Please enter a valid phone number.", true);
            phoneField.requestFocus();
            return false;
        }

        if (!email.isEmpty() && !ValidationUtil.isValidEmail(email)) {
            showStatus("Please enter a valid email address.", true);
            emailField.requestFocus();
            return false;
        }

        return true;
    }

    // SAVE CUSTOMER
    @FXML
    private void handleSaveCustomer() {

        if (!validateForm()) {
            return;
        }

        Customer customer = getFormCustomer();

        boolean saved = customerDAO.addCustomer(customer);

        if (saved) {

            showStatus("Customer saved successfully!", false);

            clearForm();
            loadCustomers();

        } else {

            showStatus(
                    "Unable to save customer. Check reference and database.",
                    true
            );
        }
    }

    // UPDATE CUSTOMER
    @FXML
    private void handleUpdateCustomer() {

        if (customerIdField.getText().isEmpty()) {

            showStatus("Please select a customer to update.", true);
            return;
        }

        if (!validateForm()) {
            return;
        }

        Customer customer = getFormCustomer();

        boolean updated = customerDAO.updateCustomer(customer);

        if (updated) {

            showStatus("Customer updated successfully!", false);

            clearForm();
            loadCustomers();

        } else {

            showStatus("Unable to update customer.", true);
        }
    }

    // DELETE CUSTOMER
    @FXML
    private void handleDeleteCustomer() {

        if (customerIdField.getText().isEmpty()) {

            showStatus("Please select a customer to delete.", true);
            return;
        }

        Alert confirmation = new Alert(
                Alert.AlertType.CONFIRMATION
        );

        confirmation.setTitle("Delete Customer");
        confirmation.setHeaderText("Confirm Customer Deletion");
        confirmation.setContentText(
                "Are you sure you want to delete this customer?"
        );

        Optional<ButtonType> result = confirmation.showAndWait();

        if (result.isPresent()
                && result.get() == ButtonType.OK) {

            int customerId = Integer.parseInt(
                    customerIdField.getText()
            );

            boolean deleted = customerDAO.deleteCustomer(customerId);

            if (deleted) {

                showStatus("Customer deleted successfully!", false);

                clearForm();
                loadCustomers();

            } else {

                showStatus(
                        "Cannot delete this customer. Customer may be linked to repair history.",
                        true
                );
            }
        }
    }

    // CLEAR FORM
    @FXML
    private void handleClear() {

        clearForm();

        showStatus("Form cleared successfully.", false);
    }

    private void clearForm() {

        customerIdField.clear();
        customerRefField.clear();
        fullNameField.clear();
        emailField.clear();
        phoneField.clear();
        addressField.clear();

        customerTable.getSelectionModel().clearSelection();

        customerRefField.requestFocus();
    }

    // SEARCH CUSTOMERS
    @FXML
    private void handleSearch() {

        String keyword = searchField.getText().trim();

        if (keyword.isEmpty()) {

            loadCustomers();
            showStatus("Showing all customers.", false);

            return;
        }

        List<Customer> results =
                customerDAO.searchCustomers(keyword);

        customerList.setAll(results);

        showStatus(
                results.size() + " customer(s) found.",
                false
        );
    }

    // CLEAR SEARCH
    @FXML
    private void handleClearSearch() {

        searchField.clear();

        loadCustomers();

        showStatus("Search cleared.", false);
    }

    // REFRESH TABLE
    @FXML
    private void handleRefresh() {

        loadCustomers();

        clearForm();

        showStatus("Customer list refreshed.", false);
    }

    // STATUS MESSAGE
    private void showStatus(String message, boolean error) {

        statusLabel.setText(message);

        if (error) {
            statusLabel.setStyle("-fx-text-fill: #c0392b;");
        } else {
            statusLabel.setStyle("-fx-text-fill: #218653;");
        }
    }

    // NAVIGATION
    private void openScreen(String path, String title) {

        try {

            Parent root = FXMLLoader.load(
                    getClass().getResource(path)
            );

            Stage stage = (Stage) customerTable.getScene().getWindow();

            stage.setScene(new Scene(root, 1200, 750));
            stage.setTitle(title);
            stage.centerOnScreen();
            stage.show();

        } catch (IOException | RuntimeException e) {

            e.printStackTrace();

            showStatus(
                    "Unable to open screen: " + title,
                    true
            );
        }
    }

    @FXML
    private void handleDashboard() {
        openScreen("/fxml/Dashboard.fxml", "ReTech - Dashboard");
    }

    @FXML
    private void handleCustomers() {
        loadCustomers();
    }

    @FXML
    private void handleDeviceIntake() {
        showStatus("Device Intake screen will be connected next.", false);
    }

    @FXML
    private void handleRepairManagement() {
        showStatus("Repair Management screen will be connected next.", false);
    }

    @FXML
    private void handleSpareParts() {
        showStatus("Spare Parts screen will be connected next.", false);
    }

    @FXML
    private void handlePartsAllocation() {
        showStatus("Parts Allocation screen will be connected next.", false);
    }

    @FXML
    private void handleInvoicePayment() {
        showStatus("Invoice & Payment screen will be connected next.", false);
    }

    @FXML
    private void handleRepairHistory() {
        showStatus("Repair History screen will be connected next.", false);
    }

    @FXML
    private void handleReports() {
        showStatus("Reports screen will be connected next.", false);
    }

    @FXML
    private void handleLogout() {

        Alert confirmation = new Alert(Alert.AlertType.CONFIRMATION);

        confirmation.setTitle("Logout");
        confirmation.setHeaderText("Logout from ReTech?");
        confirmation.setContentText("Are you sure you want to logout?");

        Optional<ButtonType> result = confirmation.showAndWait();

        if (result.isPresent() && result.get() == ButtonType.OK) {

            openScreen("/fxml/Login.fxml", "ReTech - Login");
        }
    }
}