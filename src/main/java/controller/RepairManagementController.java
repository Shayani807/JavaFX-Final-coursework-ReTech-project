package com.retech.controller;

import com.retech.dao.CustomerDAO;
import com.retech.model.Customer;
import com.retech.model.Repair;
import com.retech.service.RepairService;

import javafx.beans.property.SimpleStringProperty;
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
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class RepairManagementController {

    // SERVICES AND DAO
    private final RepairService repairService = new RepairService();
    private final CustomerDAO customerDAO = new CustomerDAO();

    // TABLE DATA
    private final ObservableList<Repair> repairList =
            FXCollections.observableArrayList();

    private final Map<Integer, String> customerNames = new HashMap<>();

    private Repair selectedRepair;

    // SEARCH AND FILTER
    @FXML
    private TextField searchField;

    @FXML
    private ComboBox<String> filterStatusComboBox;

    // TABLE
    @FXML
    private TableView<Repair> repairsTable;

    @FXML
    private TableColumn<Repair, String> repairRefColumn;

    @FXML
    private TableColumn<Repair, String> customerColumn;

    @FXML
    private TableColumn<Repair, String> deviceColumn;

    @FXML
    private TableColumn<Repair, String> brandModelColumn;

    @FXML
    private TableColumn<Repair, String> technicianColumn;

    @FXML
    private TableColumn<Repair, LocalDate> receivedDateColumn;

    @FXML
    private TableColumn<Repair, LocalDate> completionDateColumn;

    @FXML
    private TableColumn<Repair, String> statusColumn;

    // REPAIR DETAILS
    @FXML
    private TextField repairIdField;

    @FXML
    private TextField customerField;

    @FXML
    private TextField deviceField;

    @FXML
    private TextField brandField;

    @FXML
    private TextField modelField;

    @FXML
    private TextField technicianField;

    @FXML
    private DatePicker receivedDatePicker;

    @FXML
    private DatePicker completionDatePicker;

    @FXML
    private TextArea diagnosisArea;

    @FXML
    private TextArea technicianNotesArea;

    @FXML
    private ComboBox<String> statusComboBox;

    @FXML
    private TextField serviceChargeField;

    @FXML
    private Label messageLabel;


    // INITIALIZE
    @FXML
    public void initialize() {

        setupTable();

        setupStatusComboBoxes();

        loadCustomerNames();

        loadRepairs();

        repairsTable.getSelectionModel()
                .selectedItemProperty()
                .addListener((observable, oldValue, newValue) -> {

                    if (newValue != null) {
                        showRepairDetails(newValue);
                    }
                });

        searchField.textProperty().addListener(
                (observable, oldValue, newValue) -> applyFilters()
        );

        filterStatusComboBox.valueProperty().addListener(
                (observable, oldValue, newValue) -> applyFilters()
        );
    }


    // SETUP TABLE COLUMNS
    private void setupTable() {

        repairRefColumn.setCellValueFactory(
                new PropertyValueFactory<>("repairRef")
        );

        customerColumn.setCellValueFactory(cellData -> {

            int customerId = cellData.getValue().getCustomerId();

            String name = customerNames.getOrDefault(
                    customerId, "Unknown Customer"
            );

            return new SimpleStringProperty(name);
        });

        deviceColumn.setCellValueFactory(
                new PropertyValueFactory<>("deviceType")
        );

        brandModelColumn.setCellValueFactory(cellData -> {

            Repair repair = cellData.getValue();

            String value = repair.getBrand() + " / "
                    + repair.getModel();

            return new SimpleStringProperty(value);
        });

        technicianColumn.setCellValueFactory(
                new PropertyValueFactory<>("assignedTechnician")
        );

        receivedDateColumn.setCellValueFactory(
                new PropertyValueFactory<>("receivedDate")
        );

        completionDateColumn.setCellValueFactory(
                new PropertyValueFactory<>("estimatedCompletionDate")
        );

        statusColumn.setCellValueFactory(
                new PropertyValueFactory<>("status")
        );

        repairsTable.setItems(repairList);
    }


    // SETUP STATUS OPTIONS
    private void setupStatusComboBoxes() {

        ObservableList<String> statuses =
                FXCollections.observableArrayList(
                        "All Statuses",
                        "Received",
                        "Diagnosing",
                        "In Progress",
                        "Ready for Collection",
                        "Collected",
                        "Cancelled"
                );

        filterStatusComboBox.setItems(statuses);
        filterStatusComboBox.setValue("All Statuses");

        statusComboBox.setItems(
                FXCollections.observableArrayList(
                        "Received",
                        "Diagnosing",
                        "In Progress",
                        "Ready for Collection",
                        "Collected",
                        "Cancelled"
                )
        );
    }


    // LOAD CUSTOMER NAMES
    private void loadCustomerNames() {

        customerNames.clear();

        List<Customer> customers = customerDAO.getAllCustomers();

        for (Customer customer : customers) {

            customerNames.put(
                    customer.getCustomerId(),
                    customer.getFullName()
            );
        }
    }


    // LOAD REPAIR RECORDS
    private void loadRepairs() {

        loadCustomerNames();

        repairList.clear();

        List<Repair> repairs = repairService.getAllRepairs();

        if (repairs != null) {
            repairList.addAll(repairs);
        }

        repairsTable.refresh();
    }


    // SEARCH AND FILTER
    private void applyFilters() {

        String keyword = searchField.getText() == null
                ? ""
                : searchField.getText().trim().toLowerCase();

        String selectedStatus = filterStatusComboBox.getValue();

        List<Repair> allRepairs = repairService.getAllRepairs();

        repairList.clear();

        if (allRepairs == null) {
            return;
        }

        for (Repair repair : allRepairs) {

            int customerId = repair.getCustomerId();

            String customerName = customerNames.getOrDefault(
                    customerId, ""
            );

            String searchText = (
                    repair.getRepairRef() + " "
                            + customerName + " "
                            + repair.getDeviceType() + " "
                            + repair.getBrand() + " "
                            + repair.getModel()
            ).toLowerCase();

            boolean matchesSearch =
                    keyword.isEmpty() || searchText.contains(keyword);

            boolean matchesStatus =
                    selectedStatus == null
                            || selectedStatus.equals("All Statuses")
                            || selectedStatus.equals(repair.getStatus());

            if (matchesSearch && matchesStatus) {
                repairList.add(repair);
            }
        }

        repairsTable.refresh();
    }


    @FXML
    private void handleSearch() {
        applyFilters();
    }


    @FXML
    private void handleClearSearch() {

        searchField.clear();

        filterStatusComboBox.setValue("All Statuses");

        loadRepairs();
    }


    @FXML
    private void handleRefresh() {

        loadRepairs();

        showMessage("Repair records refreshed.");
    }


    // DISPLAY SELECTED REPAIR
    private void showRepairDetails(Repair repair) {

        selectedRepair = repair;

        repairIdField.setText(repair.getRepairRef());

        customerField.setText(
                customerNames.getOrDefault(
                        repair.getCustomerId(), "Unknown Customer"
                )
        );

        deviceField.setText(repair.getDeviceType());

        brandField.setText(repair.getBrand());

        modelField.setText(repair.getModel());

        technicianField.setText(
                repair.getAssignedTechnician() == null
                        ? ""
                        : repair.getAssignedTechnician()
        );

        receivedDatePicker.setValue(repair.getReceivedDate());

        completionDatePicker.setValue(
                repair.getEstimatedCompletionDate()
        );

        diagnosisArea.setText(
                repair.getDiagnosis() == null
                        ? ""
                        : repair.getDiagnosis()
        );

        technicianNotesArea.setText(
                repair.getTechnicianNotes() == null
                        ? ""
                        : repair.getTechnicianNotes()
        );

        statusComboBox.setValue(repair.getStatus());

        serviceChargeField.setText(
                repair.getServiceCharge() == null
                        ? "0.00"
                        : repair.getServiceCharge().toPlainString()
        );

        showMessage("");
    }


    // UPDATE REPAIR
    @FXML
    private void handleUpdateRepair() {

        if (selectedRepair == null) {

            showAlert(
                    Alert.AlertType.WARNING,
                    "Select Repair",
                    "Please select a repair record from the table."
            );

            return;
        }

        try {

            // CHECK TERMINAL STATUSES
            String currentStatus = selectedRepair.getStatus();

            if ("Collected".equals(currentStatus)
                    || "Cancelled".equals(currentStatus)) {

                showAlert(
                        Alert.AlertType.WARNING,
                        "Cannot Update",
                        "Collected or Cancelled repairs cannot be updated."
                );

                return;
            }

            // READ SERVICE CHARGE
            BigDecimal serviceCharge =
                    new BigDecimal(serviceChargeField.getText().trim());

            if (serviceCharge.compareTo(BigDecimal.ZERO) < 0) {

                showAlert(
                        Alert.AlertType.WARNING,
                        "Invalid Charge",
                        "Service charge cannot be negative."
                );

                return;
            }

            // READ DATES
            LocalDate receivedDate = receivedDatePicker.getValue();

            LocalDate completionDate = completionDatePicker.getValue();

            if (receivedDate == null) {

                showAlert(
                        Alert.AlertType.WARNING,
                        "Invalid Date",
                        "Received date is required."
                );

                return;
            }

            if (completionDate != null
                    && completionDate.isBefore(receivedDate)) {

                showAlert(
                        Alert.AlertType.WARNING,
                        "Invalid Date",
                        "Estimated completion date cannot be before received date."
                );

                return;
            }

            String newStatus = statusComboBox.getValue();

            if (newStatus == null || newStatus.isBlank()) {

                showAlert(
                        Alert.AlertType.WARNING,
                        "Select Status",
                        "Please select a repair status."
                );

                return;
            }

            // PRESERVE EXISTING REPAIR INFORMATION
            Repair updatedRepair = selectedRepair;

            updatedRepair.setAssignedTechnician(
                    technicianField.getText().trim()
            );

            updatedRepair.setDiagnosis(
                    diagnosisArea.getText().trim()
            );

            updatedRepair.setTechnicianNotes(
                    technicianNotesArea.getText().trim()
            );

            updatedRepair.setServiceCharge(serviceCharge);

            updatedRepair.setReceivedDate(receivedDate);

            updatedRepair.setEstimatedCompletionDate(completionDate);

            // Keep the existing status while updating other details.
            updatedRepair.setStatus(currentStatus);

            boolean detailsUpdated =
                    repairService.updateRepair(updatedRepair);

            if (!detailsUpdated) {

                showAlert(
                        Alert.AlertType.ERROR,
                        "Update Failed",
                        "Could not update repair details. Please check the database."
                );

                return;
            }

            // UPDATE STATUS THROUGH SERVICE VALIDATION
            if (!currentStatus.equals(newStatus)) {

                boolean statusUpdated =
                        repairService.updateRepairStatus(
                                selectedRepair.getRepairId(),
                                newStatus
                        );

                if (!statusUpdated) {

                    loadRepairs();

                    showAlert(
                            Alert.AlertType.WARNING,
                            "Status Not Updated",
                            "Repair details were saved, but the selected status "
                                    + "change was rejected. Check the allowed status sequence."
                    );

                    return;
                }
            }

            loadRepairs();

            repairsTable.getSelectionModel().clearSelection();

            clearForm();

            showAlert(
                    Alert.AlertType.INFORMATION,
                    "Success",
                    "Repair details updated successfully!"
            );

        } catch (NumberFormatException e) {

            showAlert(
                    Alert.AlertType.WARNING,
                    "Invalid Amount",
                    "Please enter a valid service charge."
            );

        } catch (Exception e) {

            e.printStackTrace();

            showAlert(
                    Alert.AlertType.ERROR,
                    "Error",
                    "An unexpected error occurred while updating the repair."
            );
        }
    }


    // CLEAR FORM
    @FXML
    private void handleClearForm() {

        repairsTable.getSelectionModel().clearSelection();

        clearForm();

        showMessage("Form cleared.");
    }


    private void clearForm() {

        selectedRepair = null;

        repairIdField.clear();
        customerField.clear();
        deviceField.clear();
        brandField.clear();
        modelField.clear();
        technicianField.clear();

        receivedDatePicker.setValue(null);
        completionDatePicker.setValue(null);

        diagnosisArea.clear();
        technicianNotesArea.clear();

        statusComboBox.setValue(null);

        serviceChargeField.clear();
    }


    // MESSAGE
    private void showMessage(String message) {

        messageLabel.setText(message);
    }


    // ALERT
    private void showAlert(
            Alert.AlertType type,
            String title,
            String message) {

        Alert alert = new Alert(type);

        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);

        alert.showAndWait();
    }


    // NAVIGATION
    private void openScreen(String fxmlPath, String title) {

        try {

            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource(fxmlPath)
            );

            Parent root = loader.load();

            Stage stage = (Stage) repairsTable.getScene().getWindow();

            Scene scene = new Scene(root, 1200, 750);

            stage.setScene(scene);
            stage.setTitle(title);
            stage.show();

        } catch (IOException | NullPointerException e) {

            e.printStackTrace();

            showAlert(
                    Alert.AlertType.ERROR,
                    "Navigation Error",
                    "Could not open " + title
                            + ". Please check whether the FXML file exists."
            );
        }
    }


    // SIDEBAR NAVIGATION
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
        loadRepairs();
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


    // LOGOUT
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