package com.retech.controller;

import com.retech.dao.CustomerDAO;
import com.retech.dao.InvoiceDAO;
import com.retech.dao.RepairDAO;
import com.retech.dao.RepairPartDAO;
import com.retech.model.Customer;
import com.retech.model.Invoice;
import com.retech.model.Repair;
import com.retech.model.RepairPart;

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
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class RepairHistoryController {



    @FXML private TextField searchField;

    @FXML private ComboBox<String> statusFilterComboBox;

    @FXML private DatePicker fromDatePicker;
    @FXML private DatePicker toDatePicker;

    @FXML private TableView<HistoryRow> historyTable;

    @FXML private TableColumn<HistoryRow, String> repairIdColumn;
    @FXML private TableColumn<HistoryRow, String> customerColumn;
    @FXML private TableColumn<HistoryRow, String> deviceColumn;
    @FXML private TableColumn<HistoryRow, String> brandModelColumn;
    @FXML private TableColumn<HistoryRow, String> receivedDateColumn;
    @FXML private TableColumn<HistoryRow, String> completionDateColumn;
    @FXML private TableColumn<HistoryRow, String> statusColumn;
    @FXML private TableColumn<HistoryRow, String> invoiceTotalColumn;

    @FXML private Label recordCountLabel;
    @FXML private Label messageLabel;

    @FXML private TextField repairRefField;
    @FXML private TextField customerDetailsField;
    @FXML private TextField deviceDetailsField;
    @FXML private TextField technicianField;

    @FXML private TextArea diagnosisArea;
    @FXML private TextArea technicianNotesArea;



    private final RepairDAO repairDAO = new RepairDAO();
    private final CustomerDAO customerDAO = new CustomerDAO();
    private final InvoiceDAO invoiceDAO = new InvoiceDAO();
    private final RepairPartDAO repairPartDAO = new RepairPartDAO();



    private final ObservableList<HistoryRow> historyList =
            FXCollections.observableArrayList();

    private List<Repair> allRepairs = new ArrayList<>();

    private final Map<Integer, Customer> customerMap = new HashMap<>();

    private Repair selectedRepair;

    private final DateTimeFormatter formatter =
            DateTimeFormatter.ofPattern("yyyy-MM-dd");



    @FXML
    public void initialize() {

        setupTable();

        statusFilterComboBox.setItems(
                FXCollections.observableArrayList(
                        "All Statuses",
                        "Received",
                        "Diagnosing",
                        "In Progress",
                        "Ready for Collection",
                        "Collected",
                        "Cancelled"
                )
        );

        statusFilterComboBox.setValue("All Statuses");

        loadHistory();

        historyTable.getSelectionModel()
                .selectedItemProperty()
                .addListener((observable, oldValue, newValue) -> {

                    if (newValue != null) {
                        showRepairDetails(newValue.getRepairIdValue());
                    }
                });

        clearDetails();
    }



    private void setupTable() {

        repairIdColumn.setCellValueFactory(
                new PropertyValueFactory<>("repairId")
        );

        customerColumn.setCellValueFactory(
                new PropertyValueFactory<>("customer")
        );

        deviceColumn.setCellValueFactory(
                new PropertyValueFactory<>("device")
        );

        brandModelColumn.setCellValueFactory(
                new PropertyValueFactory<>("brandModel")
        );

        receivedDateColumn.setCellValueFactory(
                new PropertyValueFactory<>("receivedDate")
        );

        completionDateColumn.setCellValueFactory(
                new PropertyValueFactory<>("completionDate")
        );

        statusColumn.setCellValueFactory(
                new PropertyValueFactory<>("status")
        );

        invoiceTotalColumn.setCellValueFactory(
                new PropertyValueFactory<>("invoiceTotal")
        );

        historyTable.setItems(historyList);
    }



    private void loadHistory() {

        try {

            historyList.clear();
            customerMap.clear();

            List<Customer> customers = customerDAO.getAllCustomers();

            for (Customer customer : customers) {
                customerMap.put(
                        customer.getCustomerId(),
                        customer
                );
            }

            allRepairs = repairDAO.getAllRepairs();

            if (allRepairs == null) {
                allRepairs = new ArrayList<>();
            }

            for (Repair repair : allRepairs) {

                Customer customer =
                        customerMap.get(repair.getCustomerId());

                String customerName = customer != null
                        ? customer.getFullName()
                        : "Unknown Customer";

                String device = repair.getDeviceType();

                String brandModel =
                        safe(repair.getBrand()) + " / " +
                                safe(repair.getModel());

                String receivedDate =
                        formatDate(repair.getReceivedDate());

                String completionDate =
                        formatDate(repair.getEstimatedCompletionDate());

                String invoiceTotal = getInvoiceTotal(repair.getRepairId());

                HistoryRow row = new HistoryRow(
                        repair.getRepairId(),
                        String.valueOf(repair.getRepairId()),
                        customerName,
                        safe(device),
                        brandModel,
                        receivedDate,
                        completionDate,
                        safe(repair.getStatus()),
                        invoiceTotal
                );

                historyList.add(row);
            }

            recordCountLabel.setText(
                    "Total Records: " + historyList.size()
            );

            messageLabel.setText(
                    "Repair history loaded successfully."
            );

        } catch (Exception e) {

            showError(
                    "Unable to load repair history: " + e.getMessage()
            );
        }
    }



    private String getInvoiceTotal(int repairId) {

        try {

            Invoice invoice =
                    invoiceDAO.getInvoiceByRepairId(repairId);

            if (invoice == null) {
                return "Not Invoiced";
            }

            BigDecimal total = invoice.getGrandTotal();

            if (total == null) {
                total = BigDecimal.ZERO;
            }

            return "LKR " + total.toPlainString();

        } catch (Exception e) {

            return "Not Available";
        }
    }



    @FXML
    private void handleSearch() {

        String keyword = searchField.getText();

        applyFilters(keyword);
    }



    @FXML
    private void handleFilter() {

        applyFilters(searchField.getText());
    }



    @FXML
    private void handleDateFilter() {

        LocalDate fromDate = fromDatePicker.getValue();
        LocalDate toDate = toDatePicker.getValue();

        if (fromDate != null && toDate != null
                && toDate.isBefore(fromDate)) {

            showWarning(
                    "To Date cannot be earlier than From Date."
            );

            return;
        }

        applyFilters(searchField.getText());
    }



    private void applyFilters(String keyword) {

        historyList.clear();

        String search = keyword == null
                ? ""
                : keyword.trim().toLowerCase();

        String selectedStatus =
                statusFilterComboBox.getValue();

        LocalDate fromDate = fromDatePicker.getValue();
        LocalDate toDate = toDatePicker.getValue();

        for (Repair repair : allRepairs) {

            Customer customer =
                    customerMap.get(repair.getCustomerId());

            String customerName = customer != null
                    ? customer.getFullName()
                    : "Unknown Customer";

            String device = safe(repair.getDeviceType());
            String brand = safe(repair.getBrand());
            String model = safe(repair.getModel());

            String repairId =
                    String.valueOf(repair.getRepairId());

            String repairRef =
                    safe(repair.getRepairRef());

            String status =
                    safe(repair.getStatus());

            // SEARCH
            boolean matchesSearch =
                    repairId.toLowerCase().contains(search)
                            || repairRef.toLowerCase().contains(search)
                            || customerName.toLowerCase().contains(search)
                            || device.toLowerCase().contains(search)
                            || brand.toLowerCase().contains(search)
                            || model.toLowerCase().contains(search);

            if (!matchesSearch) {
                continue;
            }

            // STATUS FILTER
            if (selectedStatus != null
                    && !selectedStatus.equals("All Statuses")
                    && !selectedStatus.equals(status)) {

                continue;
            }

            // DATE FILTER
            LocalDate receivedDate =
                    repair.getReceivedDate();

            if (fromDate != null &&
                    (receivedDate == null ||
                            receivedDate.isBefore(fromDate))) {

                continue;
            }

            if (toDate != null &&
                    (receivedDate == null ||
                            receivedDate.isAfter(toDate))) {

                continue;
            }

            HistoryRow row = new HistoryRow(
                    repair.getRepairId(),
                    repairId,
                    customerName,
                    device,
                    brand + " / " + model,
                    formatDate(receivedDate),
                    formatDate(repair.getEstimatedCompletionDate()),
                    status,
                    getInvoiceTotal(repair.getRepairId())
            );

            historyList.add(row);
        }

        recordCountLabel.setText(
                "Total Records: " + historyList.size()
        );

        clearDetails();
    }



    private void showRepairDetails(int repairId) {

        selectedRepair = null;

        for (Repair repair : allRepairs) {

            if (repair.getRepairId() == repairId) {
                selectedRepair = repair;
                break;
            }
        }

        if (selectedRepair == null) {
            return;
        }

        Customer customer =
                customerMap.get(selectedRepair.getCustomerId());

        repairRefField.setText(
                safe(selectedRepair.getRepairRef())
        );

        customerDetailsField.setText(
                customer != null
                        ? customer.getFullName()
                        : "Unknown Customer"
        );

        deviceDetailsField.setText(
                safe(selectedRepair.getDeviceType()) + " - " +
                        safe(selectedRepair.getBrand()) + " " +
                        safe(selectedRepair.getModel())
        );

        technicianField.setText(
                safe(selectedRepair.getAssignedTechnician())
        );

        diagnosisArea.setText(
                safe(selectedRepair.getDiagnosis())
        );

        technicianNotesArea.setText(
                safe(selectedRepair.getTechnicianNotes())
        );

        messageLabel.setText(
                "Selected Repair: " +
                        selectedRepair.getRepairRef()
        );
    }



    @FXML
    private void handleViewParts() {

        if (selectedRepair == null) {
            showWarning("Please select a repair record first.");
            return;
        }

        List<RepairPart> parts =
                repairPartDAO.getRepairPartsByRepairId(
                        selectedRepair.getRepairId()
                );

        if (parts == null || parts.isEmpty()) {

            showInfo("No spare parts allocated for this repair.");

            return;
        }

        StringBuilder details = new StringBuilder();

        details.append("Allocated Spare Parts\n\n");

        BigDecimal total = BigDecimal.ZERO;

        for (RepairPart part : parts) {

            details.append("Part ID: ")
                    .append(part.getPartId())
                    .append("\n");

            details.append("Quantity: ")
                    .append(part.getQuantity())
                    .append("\n");

            details.append("Recorded Unit Price: LKR ")
                    .append(part.getUnitPrice())
                    .append("\n");

            details.append("Line Total: LKR ")
                    .append(part.getLineTotal())
                    .append("\n\n");

            if (part.getLineTotal() != null) {
                total = total.add(part.getLineTotal());
            }
        }

        details.append("--------------------------\n");
        details.append("Total Parts Cost: LKR ")
                .append(total.toPlainString());

        showInfo(details.toString());
    }


    @FXML
    private void handleViewInvoice() {

        if (selectedRepair == null) {
            showWarning("Please select a repair record first.");
            return;
        }

        Invoice invoice =
                invoiceDAO.getInvoiceByRepairId(
                        selectedRepair.getRepairId()
                );

        if (invoice == null) {

            showInfo("No invoice has been generated for this repair.");

            return;
        }

        String details =
                "Invoice Details\n\n" +
                        "Invoice Number: " + invoice.getInvoiceNumber() + "\n" +
                        "Repair ID: " + invoice.getRepairId() + "\n" +
                        "Parts Total: LKR " + invoice.getPartsTotal() + "\n" +
                        "Service Charge: LKR " + invoice.getServiceCharge() + "\n" +
                        "Grand Total: LKR " + invoice.getGrandTotal() + "\n" +
                        "Invoice Status: " + invoice.getStatus();

        showInfo(details);
    }



    @FXML
    private void handleClearDetails() {

        historyTable.getSelectionModel().clearSelection();

        clearDetails();
    }

    private void clearDetails() {

        selectedRepair = null;

        repairRefField.clear();
        customerDetailsField.clear();
        deviceDetailsField.clear();
        technicianField.clear();

        diagnosisArea.clear();
        technicianNotesArea.clear();
    }


    @FXML
    private void handleClearFilters() {

        searchField.clear();

        statusFilterComboBox.setValue("All Statuses");

        fromDatePicker.setValue(null);
        toDatePicker.setValue(null);

        clearDetails();

        historyTable.getSelectionModel().clearSelection();

        loadHistory();
    }



    @FXML
    private void handleRefresh() {

        clearDetails();

        loadHistory();

        applyFilters(searchField.getText());
    }



    private String formatDate(LocalDate date) {

        return date == null
                ? "-"
                : date.format(formatter);
    }

    private String safe(String value) {

        return value == null || value.isBlank()
                ? "-"
                : value;
    }

    private void showInfo(String message) {

        Alert alert = new Alert(Alert.AlertType.INFORMATION);

        alert.setTitle("ReTech - Information");
        alert.setHeaderText(null);
        alert.setContentText(message);

        alert.showAndWait();
    }

    private void showWarning(String message) {

        Alert alert = new Alert(Alert.AlertType.WARNING);

        alert.setTitle("ReTech - Warning");
        alert.setHeaderText(null);
        alert.setContentText(message);

        alert.showAndWait();
    }

    private void showError(String message) {

        Alert alert = new Alert(Alert.AlertType.ERROR);

        alert.setTitle("ReTech - Error");
        alert.setHeaderText("Operation Failed");
        alert.setContentText(message);

        alert.showAndWait();
    }



    private void navigate(String path, String title) {

        try {

            FXMLLoader loader =
                    new FXMLLoader(getClass().getResource(path));

            Parent root = loader.load();

            Stage stage =
                    (Stage) historyTable.getScene().getWindow();

            Scene scene = new Scene(root, 1200, 750);

            stage.setScene(scene);
            stage.setTitle(title);
            stage.centerOnScreen();
            stage.show();

        } catch (IOException e) {

            showError(
                    "Unable to open page: " + path +
                            "\n" + e.getMessage()
            );
        }
    }

    @FXML
    private void handleDashboard() {
        navigate("/fxml/Dashboard.fxml", "ReTech - Dashboard");
    }

    @FXML
    private void handleCustomers() {
        navigate("/fxml/Customer.fxml", "ReTech - Customers");
    }

    @FXML
    private void handleDeviceIntake() {
        navigate("/fxml/DeviceIntake.fxml", "ReTech - Device Intake");
    }

    @FXML
    private void handleRepairManagement() {
        navigate("/fxml/RepairManagement.fxml", "ReTech - Repair Management");
    }

    @FXML
    private void handleSpareParts() {
        navigate("/fxml/SpareParts.fxml", "ReTech - Spare Parts");
    }

    @FXML
    private void handlePartsAllocation() {
        navigate("/fxml/RepairPartsAllocation.fxml", "ReTech - Parts Allocation");
    }

    @FXML
    private void handleInvoicePayment() {
        navigate("/fxml/InvoicePayment.fxml", "ReTech - Invoice & Payment");
    }

    @FXML
    private void handleRepairHistory() {
        navigate("/fxml/RepairHistory.fxml", "ReTech - Repair History");
    }

    @FXML
    private void handleReports() {
        navigate("/fxml/Reports.fxml", "ReTech - Reports");
    }

    @FXML
    private void handleLogout() {
        navigate("/fxml/Login.fxml", "ReTech - Login");
    }


    public static class HistoryRow {

        private final int repairIdValue;

        private final String repairId;
        private final String customer;
        private final String device;
        private final String brandModel;
        private final String receivedDate;
        private final String completionDate;
        private final String status;
        private final String invoiceTotal;

        public HistoryRow(
                int repairIdValue,
                String repairId,
                String customer,
                String device,
                String brandModel,
                String receivedDate,
                String completionDate,
                String status,
                String invoiceTotal) {

            this.repairIdValue = repairIdValue;
            this.repairId = repairId;
            this.customer = customer;
            this.device = device;
            this.brandModel = brandModel;
            this.receivedDate = receivedDate;
            this.completionDate = completionDate;
            this.status = status;
            this.invoiceTotal = invoiceTotal;
        }

        public int getRepairIdValue() {
            return repairIdValue;
        }

        public String getRepairId() {
            return repairId;
        }

        public String getCustomer() {
            return customer;
        }

        public String getDevice() {
            return device;
        }

        public String getBrandModel() {
            return brandModel;
        }

        public String getReceivedDate() {
            return receivedDate;
        }

        public String getCompletionDate() {
            return completionDate;
        }

        public String getStatus() {
            return status;
        }

        public String getInvoiceTotal() {
            return invoiceTotal;
        }
    }
}