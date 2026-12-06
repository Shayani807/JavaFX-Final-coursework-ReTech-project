package com.retech.controller;

import com.retech.dao.CustomerDAO;
import com.retech.model.Customer;
import com.retech.model.Invoice;
import com.retech.model.Payment;
import com.retech.model.Repair;
import com.retech.model.RepairPart;
import com.retech.model.SparePart;
import com.retech.service.InvoiceService;
import com.retech.service.PaymentService;
import com.retech.service.RepairPartService;
import com.retech.service.RepairService;
import com.retech.service.SparePartService;

import javafx.beans.property.SimpleObjectProperty;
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
import javafx.print.PrinterJob;

import javafx.util.StringConverter;

import java.io.IOException;
import java.math.BigDecimal;
import java.text.NumberFormat;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;

public class InvoicePaymentController {



    @FXML private ComboBox<Repair> repairComboBox;

    @FXML private TextField invoiceNumberField;
    @FXML private TextField repairIdField;
    @FXML private TextField customerField;
    @FXML private TextField customerPhoneField;
    @FXML private TextField deviceField;
    @FXML private TextField brandModelField;
    @FXML private TextField serialNumberField;
    @FXML private TextField faultField;

    @FXML private TableView<RepairPart> partsTable;

    @FXML private TableColumn<RepairPart, String> partNameColumn;
    @FXML private TableColumn<RepairPart, Integer> quantityColumn;
    @FXML private TableColumn<RepairPart, BigDecimal> unitPriceColumn;
    @FXML private TableColumn<RepairPart, BigDecimal> lineTotalColumn;

    @FXML private Label partsTotalLabel;
    @FXML private TextField serviceChargeField;
    @FXML private Label grandTotalLabel;

    @FXML private TextField amountPaidField;
    @FXML private ComboBox<String> paymentMethodComboBox;
    @FXML private Label changeLabel;
    @FXML private Label messageLabel;


    private final InvoiceService invoiceService =
            new InvoiceService();

    private final PaymentService paymentService =
            new PaymentService();

    private final RepairService repairService =
            new RepairService();

    private final RepairPartService repairPartService =
            new RepairPartService();

    private final SparePartService sparePartService =
            new SparePartService();

    private final CustomerDAO customerDAO =
            new CustomerDAO();



    private Repair selectedRepair;
    private Invoice currentInvoice;

    private BigDecimal currentPartsTotal = BigDecimal.ZERO;
    private BigDecimal currentServiceCharge = BigDecimal.ZERO;
    private BigDecimal currentGrandTotal = BigDecimal.ZERO;

    private final ObservableList<RepairPart> allocationList =
            FXCollections.observableArrayList();

    private final Map<Integer, String> partNames =
            new HashMap<>();

    private final NumberFormat currencyFormat =
            NumberFormat.getNumberInstance(Locale.US);



    @FXML
    public void initialize() {

        currencyFormat.setMinimumFractionDigits(2);
        currencyFormat.setMaximumFractionDigits(2);

        setupRepairComboBox();
        setupPaymentMethodComboBox();
        setupPartsTable();

        loadPartNames();
        loadReadyRepairs();

        clearFormFields();

        showMessage(
                "Select a repair to create or view its invoice.",
                false
        );
    }



    private void setupRepairComboBox() {

        repairComboBox.setConverter(new StringConverter<>() {

            @Override
            public String toString(Repair repair) {

                if (repair == null) {
                    return "";
                }

                return repair.getRepairRef()
                        + " - "
                        + repair.getBrand()
                        + " "
                        + repair.getModel();
            }

            @Override
            public Repair fromString(String string) {
                return null;
            }
        });
    }

    private void loadReadyRepairs() {

        List<Repair> repairs =
                repairService.getRepairsByStatus(
                        "Ready for Collection"
                );

        repairComboBox.setItems(
                FXCollections.observableArrayList(repairs)
        );
    }



    private void setupPaymentMethodComboBox() {

        paymentMethodComboBox.setItems(
                FXCollections.observableArrayList(
                        "Cash",
                        "Card"
                )
        );

        paymentMethodComboBox.setValue("Cash");
    }



    private void setupPartsTable() {

        partNameColumn.setCellValueFactory(cell -> {

            int partId = cell.getValue().getPartId();

            String name = partNames.getOrDefault(
                    partId,
                    "Part ID: " + partId
            );

            return new SimpleStringProperty(name);
        });

        quantityColumn.setCellValueFactory(
                new PropertyValueFactory<>("quantity")
        );

        unitPriceColumn.setCellValueFactory(
                new PropertyValueFactory<>("unitPrice")
        );

        lineTotalColumn.setCellValueFactory(
                new PropertyValueFactory<>("lineTotal")
        );

        partsTable.setItems(allocationList);
    }

    private void loadPartNames() {

        partNames.clear();

        List<SparePart> spareParts =
                sparePartService.getAllSpareParts();

        for (SparePart part : spareParts) {

            partNames.put(
                    part.getPartId(),
                    part.getPartName()
            );
        }
    }



    @FXML
    private void handleLoadRepair() {

        Repair repair = repairComboBox.getValue();

        if (repair == null) {

            showMessage(
                    "Please select a repair first.",
                    true
            );

            return;
        }

        selectedRepair =
                repairService.getRepairById(
                        repair.getRepairId()
                );

        if (selectedRepair == null) {

            showMessage(
                    "Repair details could not be loaded.",
                    true
            );

            return;
        }

        if (!"Ready for Collection".equalsIgnoreCase(
                selectedRepair.getStatus())) {

            showMessage(
                    "Only Ready for Collection repairs can be invoiced.",
                    true
            );

            return;
        }

        loadCustomerDetails();
        loadRepairDetails();
        loadAllocatedParts();

        // Check existing invoice
        currentInvoice =
                invoiceService.getInvoiceByRepairId(
                        selectedRepair.getRepairId()
                );

        if (currentInvoice != null) {

            displayExistingInvoice();

            if ("Paid".equalsIgnoreCase(
                    currentInvoice.getStatus())) {

                showMessage(
                        "This invoice is already paid.",
                        false
                );

            } else {

                showMessage(
                        "Existing unpaid invoice loaded.",
                        false
                );
            }

        } else {

            invoiceNumberField.clear();

            BigDecimal serviceCharge =
                    selectedRepair.getServiceCharge();

            if (serviceCharge == null) {
                serviceCharge = BigDecimal.ZERO;
            }

            serviceChargeField.setText(
                    serviceCharge.toPlainString()
            );

            calculateTotals();

            showMessage(
                    "Repair loaded. You can create the invoice.",
                    false
            );
        }
    }



    private void loadCustomerDetails() {

        Customer customer =
                customerDAO.getCustomerById(
                        selectedRepair.getCustomerId()
                );

        if (customer == null) {

            customerField.setText("Customer not found");
            customerPhoneField.clear();

            return;
        }

        customerField.setText(
                customer.getFullName()
        );

        customerPhoneField.setText(
                customer.getPhone()
        );
    }



    private void loadRepairDetails() {

        repairIdField.setText(
                selectedRepair.getRepairRef()
        );

        deviceField.setText(
                selectedRepair.getDeviceType()
        );

        brandModelField.setText(
                selectedRepair.getBrand()
                        + " "
                        + selectedRepair.getModel()
        );

        serialNumberField.setText(
                selectedRepair.getSerialNumber() == null
                        ? ""
                        : selectedRepair.getSerialNumber()
        );

        faultField.setText(
                selectedRepair.getIssueDescription() == null
                        ? ""
                        : selectedRepair.getIssueDescription()
        );
    }



    private void loadAllocatedParts() {

        allocationList.clear();

        List<RepairPart> parts =
                repairPartService.getRepairPartsByRepairId(
                        selectedRepair.getRepairId()
                );

        allocationList.addAll(parts);

        currentPartsTotal = BigDecimal.ZERO;

        for (RepairPart part : parts) {

            if (part.getLineTotal() != null) {

                currentPartsTotal =
                        currentPartsTotal.add(
                                part.getLineTotal()
                        );
            }
        }

        partsTotalLabel.setText(
                formatCurrency(currentPartsTotal)
        );

        calculateTotals();
    }



    @FXML
    private void handleCalculateTotal() {

        if (selectedRepair == null) {

            showMessage(
                    "Please load a repair first.",
                    true
            );

            return;
        }

        if (currentInvoice != null) {

            showMessage(
                    "An invoice already exists. Its total cannot be changed.",
                    true
            );

            return;
        }

        calculateTotals();
    }

    private void calculateTotals() {

        try {

            String serviceText =
                    serviceChargeField.getText().trim();

            if (serviceText.isEmpty()) {
                serviceText = "0";
            }

            currentServiceCharge =
                    new BigDecimal(serviceText);

            if (currentServiceCharge.compareTo(
                    BigDecimal.ZERO) < 0) {

                throw new NumberFormatException();
            }

            currentGrandTotal =
                    currentPartsTotal.add(
                            currentServiceCharge
                    );

            partsTotalLabel.setText(
                    formatCurrency(currentPartsTotal)
            );

            grandTotalLabel.setText(
                    formatCurrency(currentGrandTotal)
            );

        } catch (NumberFormatException e) {

            currentServiceCharge = BigDecimal.ZERO;
            currentGrandTotal = BigDecimal.ZERO;

            grandTotalLabel.setText("Invalid amount");

            showMessage(
                    "Please enter a valid service charge.",
                    true
            );
        }
    }


    @FXML
    private void handleCreateInvoice() {

        if (selectedRepair == null) {

            showMessage(
                    "Please load a repair first.",
                    true
            );

            return;
        }

        if (currentInvoice != null) {

            showMessage(
                    "An invoice already exists for this repair.",
                    true
            );

            return;
        }

        calculateTotals();

        if (currentGrandTotal.compareTo(
                BigDecimal.ZERO) < 0) {

            showMessage(
                    "Invalid invoice total.",
                    true
            );

            return;
        }

        // Save the edited service charge to repair
        selectedRepair.setServiceCharge(
                currentServiceCharge
        );

        boolean repairUpdated =
                repairService.updateRepair(selectedRepair);

        if (!repairUpdated) {

            showMessage(
                    "Could not update repair service charge.",
                    true
            );

            return;
        }

        // Create invoice through service
        currentInvoice =
                invoiceService.createInvoice(
                        selectedRepair.getRepairId()
                );

        if (currentInvoice == null) {

            showMessage(
                    "Invoice creation failed. Please check database.",
                    true
            );

            return;
        }

        invoiceNumberField.setText(
                currentInvoice.getInvoiceNumber()
        );

        currentGrandTotal =
                currentInvoice.getGrandTotal();

        grandTotalLabel.setText(
                formatCurrency(currentGrandTotal)
        );

        showMessage(
                "Invoice created successfully.",
                false
        );
    }



    private void displayExistingInvoice() {

        invoiceNumberField.setText(
                currentInvoice.getInvoiceNumber()
        );

        currentPartsTotal =
                currentInvoice.getPartsTotal();

        currentServiceCharge =
                currentInvoice.getServiceCharge();

        currentGrandTotal =
                currentInvoice.getGrandTotal();

        partsTotalLabel.setText(
                formatCurrency(currentPartsTotal)
        );

        serviceChargeField.setText(
                currentServiceCharge.toPlainString()
        );

        grandTotalLabel.setText(
                formatCurrency(currentGrandTotal)
        );

        // Existing invoice must not be edited
        serviceChargeField.setEditable(false);
    }



    @FXML
    private void handleProcessPayment() {

        if (selectedRepair == null) {

            showMessage(
                    "Please select a repair.",
                    true
            );

            return;
        }

        if (currentInvoice == null) {

            showMessage(
                    "Please create the invoice first.",
                    true
            );

            return;
        }

        if ("Paid".equalsIgnoreCase(
                currentInvoice.getStatus())) {

            showMessage(
                    "This invoice has already been paid.",
                    true
            );

            return;
        }

        BigDecimal amountPaid;

        try {

            amountPaid = new BigDecimal(
                    amountPaidField.getText().trim()
            );

            if (amountPaid.compareTo(
                    BigDecimal.ZERO) <= 0) {

                throw new NumberFormatException();
            }

        } catch (Exception e) {

            showMessage(
                    "Please enter a valid payment amount.",
                    true
            );

            return;
        }

        String paymentMethod =
                paymentMethodComboBox.getValue();

        if (paymentMethod == null) {

            showMessage(
                    "Please select Cash or Card.",
                    true
            );

            return;
        }

        // Check full payment
        if ("Cash".equalsIgnoreCase(paymentMethod)
                && amountPaid.compareTo(currentGrandTotal) < 0) {

            showMessage(
                    "Insufficient cash. Full payment is required.",
                    true
            );

            return;
        }

        if ("Card".equalsIgnoreCase(paymentMethod)
                && amountPaid.compareTo(currentGrandTotal) != 0) {

            showMessage(
                    "Card payment must equal the invoice total.",
                    true
            );

            return;
        }

        Payment payment = new Payment();

        payment.setInvoiceId(
                currentInvoice.getInvoiceId()
        );

        payment.setAmountPaid(amountPaid);
        payment.setPaymentMethod(paymentMethod);
        payment.setPaymentDate(LocalDateTime.now());

        payment.calculateChange(currentGrandTotal);

        boolean paymentSaved =
                paymentService.processPayment(payment);

        if (!paymentSaved) {

            showMessage(
                    "Payment failed. Please check the payment details.",
                    true
            );

            return;
        }

        // Payment saved successfully.
        // Now mark the repair as Collected.
        boolean collected =
                repairService.updateRepairStatus(
                        selectedRepair.getRepairId(),
                        "Collected"
                );

        if (collected) {

            currentInvoice.setStatus("Paid");

            BigDecimal change =
                    payment.getChangeAmount() == null
                            ? BigDecimal.ZERO
                            : payment.getChangeAmount();

            changeLabel.setText(
                    formatCurrency(change)
            );

            showMessage(
                    "Payment successful! Repair marked as Collected.",
                    false
            );

            loadReadyRepairs();

            repairComboBox.getSelectionModel().clearSelection();

        } else {

            currentInvoice.setStatus("Paid");

            showMessage(
                    "Payment saved, but repair status could not be updated. Please check Repair Management.",
                    true
            );
        }
    }



    @FXML
    private void handleClear() {

        clearFormFields();

        repairComboBox.getSelectionModel().clearSelection();

        selectedRepair = null;
        currentInvoice = null;

        allocationList.clear();

        currentPartsTotal = BigDecimal.ZERO;
        currentServiceCharge = BigDecimal.ZERO;
        currentGrandTotal = BigDecimal.ZERO;

        serviceChargeField.setEditable(true);

        loadReadyRepairs();

        showMessage(
                "Form cleared.",
                false
        );
    }

    private void clearFormFields() {

        invoiceNumberField.clear();
        repairIdField.clear();
        customerField.clear();
        customerPhoneField.clear();
        deviceField.clear();
        brandModelField.clear();
        serialNumberField.clear();
        faultField.clear();

        serviceChargeField.clear();
        amountPaidField.clear();

        partsTotalLabel.setText("0.00");
        grandTotalLabel.setText("0.00");
        changeLabel.setText("0.00");

        serviceChargeField.setEditable(true);
    }



    @FXML
    private void handlePrintInvoice() {

        if (currentInvoice == null) {

            showMessage(
                    "Please create or load an invoice first.",
                    true
            );

            return;
        }

        String invoiceText = buildInvoiceText();

        TextArea printableArea = new TextArea(invoiceText);

        printableArea.setWrapText(true);
        printableArea.setEditable(false);

        PrinterJob printerJob = PrinterJob.createPrinterJob();

        if (printerJob == null) {

            showMessage(
                    "No printer is available.",
                    true
            );

            return;
        }

        boolean proceed =
                printerJob.showPrintDialog(
                        invoiceNumberField.getScene().getWindow()
                );

        if (proceed) {

            boolean printed =
                    printerJob.printPage(printableArea);

            if (printed) {

                printerJob.endJob();

                showMessage(
                        "Invoice sent to printer.",
                        false
                );

            } else {

                printerJob.cancelJob();

                showMessage(
                        "Printing failed.",
                        true
                );
            }
        }
    }



    @FXML
    private void handleExportPDF() {

        if (currentInvoice == null) {

            showMessage(
                    "Please create or load an invoice first.",
                    true
            );

            return;
        }

        Alert alert = new Alert(Alert.AlertType.INFORMATION);

        alert.setTitle("Export Invoice");
        alert.setHeaderText("Save Invoice as PDF");

        alert.setContentText(
                "Select 'Microsoft Print to PDF' in the printer dialog, "
                        + "then choose a location to save your invoice as a PDF."
        );

        alert.showAndWait();

        handlePrintInvoice();
    }



    private String buildInvoiceText() {

        StringBuilder text = new StringBuilder();

        text.append("========================================\n");
        text.append("                 RETECH\n");
        text.append("       REPAIR SERVICE INVOICE\n");
        text.append("========================================\n\n");

        text.append("Invoice Number: ")
                .append(currentInvoice.getInvoiceNumber())
                .append("\n");

        text.append("Repair Reference: ")
                .append(selectedRepair.getRepairRef())
                .append("\n");

        text.append("Customer: ")
                .append(customerField.getText())
                .append("\n");

        text.append("Phone: ")
                .append(customerPhoneField.getText())
                .append("\n");

        text.append("Device: ")
                .append(deviceField.getText())
                .append("\n");

        text.append("Brand / Model: ")
                .append(brandModelField.getText())
                .append("\n");

        text.append("Serial Number: ")
                .append(serialNumberField.getText())
                .append("\n\n");

        text.append("----------------------------------------\n");
        text.append("SPARE PARTS\n");
        text.append("----------------------------------------\n");

        for (RepairPart part : allocationList) {

            text.append(
                    partNames.getOrDefault(
                            part.getPartId(),
                            "Part"
                    )
            );

            text.append(" | Qty: ")
                    .append(part.getQuantity());

            text.append(" | Unit: ")
                    .append(part.getUnitPrice());

            text.append(" | Total: ")
                    .append(part.getLineTotal())
                    .append("\n");
        }

        text.append("\n----------------------------------------\n");

        text.append("Parts Total: ")
                .append(formatCurrency(currentInvoice.getPartsTotal()))
                .append("\n");

        text.append("Service Charge: ")
                .append(formatCurrency(currentInvoice.getServiceCharge()))
                .append("\n");

        text.append("----------------------------------------\n");

        text.append("GRAND TOTAL: ")
                .append(formatCurrency(currentInvoice.getGrandTotal()))
                .append("\n");

        text.append("Invoice Status: ")
                .append(currentInvoice.getStatus())
                .append("\n");

        text.append("\n========================================\n");
        text.append("          Thank you for choosing ReTech!\n");
        text.append("========================================\n");

        return text.toString();
    }



    private String formatCurrency(BigDecimal amount) {

        if (amount == null) {
            amount = BigDecimal.ZERO;
        }

        return "Rs. " + currencyFormat.format(amount);
    }



    private void showMessage(String message, boolean error) {

        messageLabel.setText(message);

        if (error) {
            messageLabel.setStyle(
                    "-fx-text-fill: #d32f2f;"
            );
        } else {
            messageLabel.setStyle(
                    "-fx-text-fill: #16834a;"
            );
        }
    }



    private void navigate(String path) {

        try {

            FXMLLoader loader =
                    new FXMLLoader(
                            getClass().getResource(path)
                    );

            Parent root = loader.load();

            Stage stage = (Stage)
                    repairComboBox.getScene()
                            .getWindow();

            stage.setScene(new Scene(root));

            stage.centerOnScreen();

        } catch (IOException | RuntimeException e) {

            e.printStackTrace();

            showMessage(
                    "Could not open screen: " + path,
                    true
            );
        }
    }

    @FXML
    private void handleDashboard() {
        navigate("/fxml/Dashboard.fxml");
    }

    @FXML
    private void handleCustomers() {
        navigate("/fxml/Customer.fxml");
    }

    @FXML
    private void handleDeviceIntake() {
        navigate("/fxml/DeviceIntake.fxml");
    }

    @FXML
    private void handleRepairManagement() {
        navigate("/fxml/RepairManagement.fxml");
    }

    @FXML
    private void handleSpareParts() {
        navigate("/fxml/SpareParts.fxml");
    }

    @FXML
    private void handlePartsAllocation() {
        navigate("/fxml/RepairPartsAllocation.fxml");
    }

    @FXML
    private void handleInvoicePayment() {
        navigate("/fxml/InvoicePayment.fxml");
    }

    @FXML
    private void handleRepairHistory() {
        navigate("/fxml/RepairHistory.fxml");
    }

    @FXML
    private void handleReports() {
        navigate("/fxml/Reports.fxml");
    }

    @FXML
    private void handleLogout() {

        Alert alert = new Alert(
                Alert.AlertType.CONFIRMATION
        );

        alert.setTitle("Logout");
        alert.setHeaderText("Are you sure?");
        alert.setContentText("Do you want to logout?");

        Optional<ButtonType> result =
                alert.showAndWait();

        if (result.isPresent()
                && result.get() == ButtonType.OK) {

            navigate("/fxml/Login.fxml");
        }
    }
}