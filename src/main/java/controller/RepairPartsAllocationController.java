package com.retech.controller;

import com.retech.model.Repair;
import com.retech.model.RepairPart;
import com.retech.model.SparePart;
import com.retech.service.RepairPartService;
import com.retech.service.RepairService;
import com.retech.service.SparePartService;

import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;
import javafx.util.StringConverter;

import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;

public class RepairPartsAllocationController {

    // SERVICES
    private final RepairService repairService = new RepairService();
    private final SparePartService sparePartService = new SparePartService();
    private final RepairPartService repairPartService = new RepairPartService();

    // SUMMARY LABELS
    @FXML private Label totalAllocationsLabel;
    @FXML private Label totalPartsCostLabel;
    @FXML private Label selectedRepairLabel;

    // COMBO BOXES
    @FXML private ComboBox<Repair> repairComboBox;
    @FXML private ComboBox<SparePart> sparePartComboBox;

    // INPUT FIELDS
    @FXML private TextField availableStockField;
    @FXML private TextField unitPriceField;
    @FXML private TextField quantityField;
    @FXML private TextField lineTotalField;

    @FXML private Label messageLabel;

    // TABLE
    @FXML private TableView<AllocationRow> allocationsTable;

    @FXML private TableColumn<AllocationRow, Integer> allocationIdColumn;
    @FXML private TableColumn<AllocationRow, Integer> partIdColumn;
    @FXML private TableColumn<AllocationRow, String> partNameColumn;
    @FXML private TableColumn<AllocationRow, Integer> quantityColumn;
    @FXML private TableColumn<AllocationRow, String> unitPriceColumn;
    @FXML private TableColumn<AllocationRow, String> lineTotalColumn;
    @FXML private TableColumn<AllocationRow, String> allocatedDateColumn;

    private final ObservableList<AllocationRow> allocationList =
            FXCollections.observableArrayList();

    private Repair selectedRepair;

    private final DateTimeFormatter dateFormatter =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    // INITIALIZE
    @FXML
    public void initialize() {

        setupTable();
        setupRepairComboBox();
        setupSparePartComboBox();

        quantityField.textProperty().addListener(
                (observable, oldValue, newValue) -> calculateLineTotal()
        );

        loadRepairs();
        loadSpareParts();

        clearPartForm();

        showMessage("Select a repair to allocate spare parts.", false);
    }

    // TABLE SETUP
    private void setupTable() {

        allocationIdColumn.setCellValueFactory(data ->
                new ReadOnlyObjectWrapper<>(
                        data.getValue().getRepairPart().getRepairPartId()
                )
        );

        partIdColumn.setCellValueFactory(data ->
                new ReadOnlyObjectWrapper<>(
                        data.getValue().getRepairPart().getPartId()
                )
        );

        partNameColumn.setCellValueFactory(data ->
                new ReadOnlyStringWrapper(
                        data.getValue().getPartName()
                )
        );

        quantityColumn.setCellValueFactory(data ->
                new ReadOnlyObjectWrapper<>(
                        data.getValue().getRepairPart().getQuantity()
                )
        );

        unitPriceColumn.setCellValueFactory(data ->
                new ReadOnlyStringWrapper(
                        formatMoney(data.getValue().getRepairPart().getUnitPrice())
                )
        );

        lineTotalColumn.setCellValueFactory(data ->
                new ReadOnlyStringWrapper(
                        formatMoney(data.getValue().getRepairPart().getLineTotal())
                )
        );

        allocatedDateColumn.setCellValueFactory(data -> {

            LocalDateTime date =
                    data.getValue().getRepairPart().getAllocatedAt();

            String formattedDate =
                    date == null ? "-" : date.format(dateFormatter);

            return new ReadOnlyStringWrapper(formattedDate);
        });

        allocationsTable.setItems(allocationList);
    }

    // REPAIR COMBO BOX
    private void setupRepairComboBox() {

        repairComboBox.setConverter(new StringConverter<>() {

            @Override
            public String toString(Repair repair) {

                if (repair == null) {
                    return "";
                }

                return repair.getRepairRef()
                        + " | "
                        + repair.getDeviceType()
                        + " - "
                        + repair.getBrand()
                        + " "
                        + repair.getModel()
                        + " | "
                        + repair.getStatus();
            }

            @Override
            public Repair fromString(String string) {
                return null;
            }
        });

        repairComboBox.getSelectionModel()
                .selectedItemProperty()
                .addListener((observable, oldRepair, newRepair) -> {

                    selectedRepair = newRepair;

                    if (newRepair != null) {

                        selectedRepairLabel.setText(
                                newRepair.getRepairRef()
                                        + " - "
                                        + newRepair.getBrand()
                                        + " "
                                        + newRepair.getModel()
                        );

                        loadAllocations(newRepair.getRepairId());

                    } else {

                        selectedRepairLabel.setText("No repair selected");
                        allocationList.clear();
                        updateSummary();
                    }

                    clearPartForm();
                    showMessage("", false);
                });
    }

    // SPARE PART COMBO BOX
    private void setupSparePartComboBox() {

        sparePartComboBox.setConverter(new StringConverter<>() {

            @Override
            public String toString(SparePart part) {

                if (part == null) {
                    return "";
                }

                return part.getPartCode()
                        + " - "
                        + part.getPartName()
                        + " (Stock: "
                        + part.getQuantity()
                        + ")";
            }

            @Override
            public SparePart fromString(String string) {
                return null;
            }
        });

        sparePartComboBox.getSelectionModel()
                .selectedItemProperty()
                .addListener((observable, oldPart, newPart) -> {

                    if (newPart != null) {

                        availableStockField.setText(
                                String.valueOf(newPart.getQuantity())
                        );

                        unitPriceField.setText(
                                formatMoney(newPart.getUnitPrice())
                        );

                    } else {

                        availableStockField.clear();
                        unitPriceField.clear();
                    }

                    calculateLineTotal();
                });
    }

    // LOAD ACTIVE REPAIRS
    private void loadRepairs() {

        List<Repair> repairs = repairService.getAllRepairs();

        repairs.removeIf(repair ->
                "Collected".equalsIgnoreCase(repair.getStatus())
                        || "Cancelled".equalsIgnoreCase(repair.getStatus())
        );

        repairComboBox.setItems(
                FXCollections.observableArrayList(repairs)
        );
    }

    // LOAD AVAILABLE SPARE PARTS
    private void loadSpareParts() {

        List<SparePart> parts = sparePartService.getAvailableParts();

        sparePartComboBox.setItems(
                FXCollections.observableArrayList(parts)
        );
    }

    // LOAD ALLOCATIONS FOR SELECTED REPAIR
    private void loadAllocations(int repairId) {

        allocationList.clear();

        List<RepairPart> repairParts =
                repairPartService.getRepairPartsByRepairId(repairId);

        List<SparePart> allParts =
                sparePartService.getAllSpareParts();

        for (RepairPart repairPart : repairParts) {

            String partName = "Part #" + repairPart.getPartId();

            for (SparePart part : allParts) {

                if (part.getPartId() == repairPart.getPartId()) {
                    partName = part.getPartName();
                    break;
                }
            }

            allocationList.add(
                    new AllocationRow(repairPart, partName)
            );
        }

        updateSummary();
    }

    // CALCULATE LINE TOTAL
    private void calculateLineTotal() {

        try {

            SparePart selectedPart =
                    sparePartComboBox.getValue();

            if (selectedPart == null) {
                lineTotalField.clear();
                return;
            }

            int quantity = Integer.parseInt(
                    quantityField.getText().trim()
            );

            if (quantity <= 0) {
                lineTotalField.clear();
                return;
            }

            BigDecimal total = selectedPart.getUnitPrice()
                    .multiply(BigDecimal.valueOf(quantity));

            lineTotalField.setText(formatMoney(total));

        } catch (Exception e) {

            lineTotalField.clear();
        }
    }

    // ALLOCATE PART
    @FXML
    private void handleAllocatePart() {

        if (selectedRepair == null) {

            showMessage("Please select a repair.", true);
            return;
        }

        if ("Collected".equalsIgnoreCase(selectedRepair.getStatus())
                || "Cancelled".equalsIgnoreCase(selectedRepair.getStatus())) {

            showMessage("Parts cannot be allocated to this repair.", true);
            return;
        }

        SparePart selectedPart = sparePartComboBox.getValue();

        if (selectedPart == null) {

            showMessage("Please select a spare part.", true);
            return;
        }

        int quantity;

        try {

            quantity = Integer.parseInt(
                    quantityField.getText().trim()
            );

        } catch (NumberFormatException e) {

            showMessage("Enter a valid quantity.", true);
            return;
        }

        if (quantity <= 0) {

            showMessage("Quantity must be greater than zero.", true);
            return;
        }

        if (quantity > selectedPart.getQuantity()) {

            showMessage(
                    "Insufficient stock! Available: "
                            + selectedPart.getQuantity(),
                    true
            );
            return;
        }

        RepairPart repairPart = new RepairPart();

        repairPart.setRepairId(selectedRepair.getRepairId());
        repairPart.setPartId(selectedPart.getPartId());
        repairPart.setQuantity(quantity);
        repairPart.setUnitPrice(selectedPart.getUnitPrice());

        repairPart.calculateLineTotal();

        boolean saved = repairPartService.addRepairPart(repairPart);

        if (saved) {

            showMessage("Spare part allocated successfully!", false);

            loadAllocations(selectedRepair.getRepairId());

            loadSpareParts();

            clearPartForm();

        } else {

            showMessage(
                    "Allocation failed! Check stock or invoice status.",
                    true
            );

            loadSpareParts();
        }
    }

    // REMOVE ALLOCATION
    @FXML
    private void handleRemoveAllocation() {

        AllocationRow selectedRow =
                allocationsTable.getSelectionModel().getSelectedItem();

        if (selectedRow == null) {

            showMessage("Please select an allocation to remove.", true);
            return;
        }

        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);

        alert.setTitle("Remove Allocation");
        alert.setHeaderText("Remove allocated spare part?");
        alert.setContentText(
                "The allocated quantity will be returned to stock."
        );

        Optional<ButtonType> result = alert.showAndWait();

        if (result.isEmpty()
                || result.get() != ButtonType.OK) {
            return;
        }

        int allocationId =
                selectedRow.getRepairPart().getRepairPartId();

        boolean removed =
                repairPartService.removeRepairPart(allocationId);

        if (removed) {

            showMessage("Allocation removed and stock restored.", false);

            if (selectedRepair != null) {
                loadAllocations(selectedRepair.getRepairId());
            }

            loadSpareParts();

        } else {

            showMessage(
                    "Cannot remove allocation. An invoice may already exist.",
                    true
            );
        }
    }

    // CLEAR INPUT FORM
    @FXML
    private void handleClear() {

        clearPartForm();
        showMessage("", false);
    }

    private void clearPartForm() {

        sparePartComboBox.getSelectionModel().clearSelection();

        availableStockField.clear();
        unitPriceField.clear();
        quantityField.clear();
        lineTotalField.clear();
    }

    // REFRESH
    @FXML
    private void handleRefresh() {

        Repair currentRepair = selectedRepair;

        loadRepairs();
        loadSpareParts();

        if (currentRepair != null) {

            for (Repair repair : repairComboBox.getItems()) {

                if (repair.getRepairId() == currentRepair.getRepairId()) {

                    repairComboBox.setValue(repair);
                    break;
                }
            }
        }

        if (selectedRepair != null) {

            loadAllocations(selectedRepair.getRepairId());
        }

        showMessage("Data refreshed successfully.", false);
    }

    // SUMMARY
    private void updateSummary() {

        totalAllocationsLabel.setText(
                String.valueOf(allocationList.size())
        );

        BigDecimal total = BigDecimal.ZERO;

        for (AllocationRow row : allocationList) {

            BigDecimal lineTotal =
                    row.getRepairPart().getLineTotal();

            if (lineTotal != null) {
                total = total.add(lineTotal);
            }
        }

        totalPartsCostLabel.setText(formatMoney(total));
    }

    // MESSAGE
    private void showMessage(String message, boolean error) {

        messageLabel.setText(message);

        if (error) {
            messageLabel.setStyle("-fx-text-fill: #dc2626;");
        } else {
            messageLabel.setStyle("-fx-text-fill: #15803d;");
        }
    }

    // CURRENCY FORMAT
    private String formatMoney(BigDecimal amount) {

        if (amount == null) {
            amount = BigDecimal.ZERO;
        }

        return "LKR " + amount.setScale(
                2, RoundingMode.HALF_UP
        ).toPlainString();
    }

    // NAVIGATION
    private void openScreen(String path, String title) {

        try {

            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource(path)
            );

            Parent root = loader.load();

            Stage stage = (Stage) allocationsTable
                    .getScene()
                    .getWindow();

            stage.setScene(new Scene(root));
            stage.setTitle(title);
            stage.centerOnScreen();
            stage.show();

        } catch (IOException | NullPointerException e) {

            e.printStackTrace();

            showMessage(
                    "Unable to open screen: " + path,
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
        openScreen("/fxml/Customer.fxml", "ReTech - Customer Management");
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
        openScreen("/fxml/SpareParts.fxml", "ReTech - Spare Parts Management");
    }

    @FXML
    private void handlePartsAllocation() {
        handleRefresh();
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
        alert.setContentText("You will return to the login screen.");

        Optional<ButtonType> result = alert.showAndWait();

        if (result.isPresent()
                && result.get() == ButtonType.OK) {

            openScreen("/fxml/Login.fxml", "ReTech - Login");
        }
    }

    // TABLE VIEW ROW MODEL
    public static class AllocationRow {

        private final RepairPart repairPart;
        private final String partName;

        public AllocationRow(RepairPart repairPart, String partName) {
            this.repairPart = repairPart;
            this.partName = partName;
        }

        public RepairPart getRepairPart() {
            return repairPart;
        }

        public String getPartName() {
            return partName;
        }
    }
}