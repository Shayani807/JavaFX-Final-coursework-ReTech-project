package com.retech.controller;

import com.retech.dao.CustomerDAO;
import com.retech.model.Customer;
import com.retech.model.Repair;
import com.retech.service.RepairService;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;

import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.UUID;

public class DeviceIntakeController {

    @FXML
    private TextField repairIdField;

    @FXML
    private ComboBox<Customer> customerComboBox;

    @FXML
    private ComboBox<String> deviceTypeComboBox;

    @FXML
    private TextField brandField;

    @FXML
    private TextField modelField;

    @FXML
    private TextField serialNumberField;

    @FXML
    private TextArea issueDescriptionArea;

    @FXML
    private DatePicker receivedDatePicker;

    @FXML
    private DatePicker completionDatePicker;

    @FXML
    private TextField technicianField;

    @FXML
    private TextField serviceChargeField;

    @FXML
    private Label statusLabel;

    private final CustomerDAO customerDAO = new CustomerDAO();
    private final RepairService repairService = new RepairService();

    @FXML
    public void initialize() {

        setupCustomerComboBox();
        setupDeviceTypes();

        receivedDatePicker.setValue(LocalDate.now());

        repairIdField.setText("Auto Generated");

        showStatus("Ready to register a new repair.", false);
    }

    // LOAD CUSTOMERS FROM DATABASE
    private void setupCustomerComboBox() {

        List<Customer> customers = customerDAO.getAllCustomers();

        customerComboBox.setItems(
                FXCollections.observableArrayList(customers)
        );

        customerComboBox.setCellFactory(list -> new ListCell<>() {
            @Override
            protected void updateItem(Customer customer, boolean empty) {
                super.updateItem(customer, empty);

                if (empty || customer == null) {
                    setText(null);
                } else {
                    setText(customer.getCustomerRef()
                            + " - " + customer.getFullName());
                }
            }
        });

        customerComboBox.setButtonCell(new ListCell<>() {
            @Override
            protected void updateItem(Customer customer, boolean empty) {
                super.updateItem(customer, empty);

                if (empty || customer == null) {
                    setText(null);
                } else {
                    setText(customer.getCustomerRef()
                            + " - " + customer.getFullName());
                }
            }
        });
    }

    // DEVICE TYPE OPTIONS
    private void setupDeviceTypes() {

        deviceTypeComboBox.setItems(
                FXCollections.observableArrayList(
                        "Mobile Phone",
                        "Laptop",
                        "Tablet",
                        "Desktop Computer",
                        "Printer",
                        "Monitor",
                        "Other"
                )
        );
    }

    // REGISTER REPAIR
    @FXML
    private void handleRegisterRepair() {

        Customer selectedCustomer = customerComboBox.getValue();

        if (selectedCustomer == null) {
            showStatus("Please select a customer.", true);
            customerComboBox.requestFocus();
            return;
        }

        if (deviceTypeComboBox.getValue() == null
                || brandField.getText().trim().isEmpty()
                || modelField.getText().trim().isEmpty()
                || issueDescriptionArea.getText().trim().isEmpty()
                || technicianField.getText().trim().isEmpty()
                || serviceChargeField.getText().trim().isEmpty()) {

            showStatus("Please fill all required fields.", true);
            return;
        }

        if (receivedDatePicker.getValue() == null
                || completionDatePicker.getValue() == null) {

            showStatus("Please select both repair dates.", true);
            return;
        }

        LocalDate receivedDate = receivedDatePicker.getValue();
        LocalDate completionDate = completionDatePicker.getValue();

        if (completionDate.isBefore(receivedDate)) {
            showStatus(
                    "Estimated completion date cannot be before received date.",
                    true
            );
            return;
        }

        BigDecimal serviceCharge;

        try {
            serviceCharge = new BigDecimal(
                    serviceChargeField.getText().trim()
            );

            if (serviceCharge.compareTo(BigDecimal.ZERO) < 0) {
                showStatus("Service charge cannot be negative.", true);
                return;
            }

        } catch (NumberFormatException e) {
            showStatus("Please enter a valid service charge.", true);
            serviceChargeField.requestFocus();
            return;
        }

        Repair repair = new Repair();

        repair.setRepairRef(generateRepairReference());
        repair.setCustomerId(selectedCustomer.getCustomerId());

        repair.setDeviceType(deviceTypeComboBox.getValue());
        repair.setBrand(brandField.getText().trim());
        repair.setModel(modelField.getText().trim());

        String serialNumber = serialNumberField.getText().trim();

        repair.setSerialNumber(
                serialNumber.isEmpty() ? null : serialNumber
        );

        repair.setIssueDescription(
                issueDescriptionArea.getText().trim()
        );

        repair.setDiagnosis("");
        repair.setTechnicianNotes("");

        repair.setAssignedTechnician(
                technicianField.getText().trim()
        );

        repair.setReceivedDate(receivedDate);
        repair.setEstimatedCompletionDate(completionDate);
        repair.setServiceCharge(serviceCharge);
        repair.setStatus("Received");

        boolean saved = repairService.addRepair(repair);

        if (saved) {

            showStatus(
                    "Repair registered successfully! Reference: "
                            + repair.getRepairRef(),
                    false
            );

            clearForm();

        } else {

            showStatus(
                    "Unable to register repair. Please check the entered details and database connection.",
                    true
            );
        }
    }

    // GENERATE UNIQUE REPAIR REFERENCE
    private String generateRepairReference() {

        String date = LocalDate.now().format(
                DateTimeFormatter.ofPattern("yyyyMMdd")
        );

        String uniqueCode = UUID.randomUUID()
                .toString()
                .substring(0, 6)
                .toUpperCase();

        return "REP-" + date + "-" + uniqueCode;
    }

    // CLEAR FORM
    @FXML
    private void handleClear() {
        clearForm();
        showStatus("Form cleared successfully.", false);
    }

    private void clearForm() {

        customerComboBox.getSelectionModel().clearSelection();
        deviceTypeComboBox.getSelectionModel().clearSelection();

        brandField.clear();
        modelField.clear();
        serialNumberField.clear();
        issueDescriptionArea.clear();

        receivedDatePicker.setValue(LocalDate.now());
        completionDatePicker.setValue(null);

        technicianField.clear();
        serviceChargeField.clear();

        repairIdField.setText("Auto Generated");
    }

    // STATUS MESSAGE
    private void showStatus(String message, boolean error) {

        statusLabel.setText(message);

        if (error) {
            statusLabel.setStyle(
                    "-fx-text-fill: #c0392b; -fx-font-weight: bold;"
            );
        } else {
            statusLabel.setStyle(
                    "-fx-text-fill: #16864d; -fx-font-weight: bold;"
            );
        }
    }

    // NAVIGATION
    private void openScreen(String path, String title) {

        try {

            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource(path)
            );

            Parent root = loader.load();

            Stage stage = (Stage) statusLabel.getScene().getWindow();

            Scene scene = new Scene(root, 1200, 750);

            stage.setScene(scene);
            stage.setTitle(title);
            stage.setWidth(1200);
            stage.setHeight(750);
            stage.centerOnScreen();

        } catch (IOException | NullPointerException e) {

            showStatus("Unable to open page: " + title, true);
            e.printStackTrace();
        }
    }

    @FXML
    private void handleDashboard() {
        openScreen("/fxml/Dashboard.fxml", "ReTech - Dashboard");
    }

    @FXML
    private void handleCustomers() {
        openScreen("/fxml/Customer.fxml", "ReTech - Customers");
    }

    @FXML
    private void handleDeviceIntake() {
        openScreen("/fxml/DeviceIntake.fxml", "ReTech - Device Intake");
    }

    @FXML
    private void handleRepairManagement() {
        openScreen("/fxml/RepairManagement.fxml", "ReTech - Repair Management");
    }

    @FXML
    private void handleSpareParts() {
        openScreen("/fxml/SpareParts.fxml", "ReTech - Spare Parts");
    }

    @FXML
    private void handlePartsAllocation() {
        openScreen("/fxml/PartsAllocation.fxml", "ReTech - Parts Allocation");
    }

    @FXML
    private void handleInvoicePayment() {
        openScreen("/fxml/InvoicePayment.fxml", "ReTech - Invoice & Payment");
    }

    @FXML
    private void handleRepairHistory() {
        openScreen("/fxml/RepairHistory.fxml", "ReTech - Repair History");
    }

    @FXML
    private void handleReports() {
        openScreen("/fxml/Reports.fxml", "ReTech - Reports");
    }

    @FXML
    private void handleLogout() {

        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);

        alert.setTitle("Logout");
        alert.setHeaderText("Are you sure you want to logout?");
        alert.setContentText("You will return to the login page.");

        alert.showAndWait().ifPresent(response -> {

            if (response == ButtonType.OK) {
                openScreen("/fxml/Login.fxml", "ReTech - Login");
            }
        });
    }
}