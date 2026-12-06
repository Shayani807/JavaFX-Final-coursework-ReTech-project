package com.retech.controller;

import com.retech.model.SparePart;
import com.retech.service.SparePartService;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.paint.Color;
import javafx.stage.Stage;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public class SparePartsController {



    private final SparePartService sparePartService =
            new SparePartService();

    private final ObservableList<SparePart> sparePartList =
            FXCollections.observableArrayList();

    private SparePart selectedPart;




    @FXML
    private TextField partIdField;

    @FXML
    private TextField partCodeField;

    @FXML
    private TextField partNameField;

    @FXML
    private ComboBox<String> categoryComboBox;

    @FXML
    private TextField compatibleDeviceField;

    @FXML
    private TextField unitPriceField;

    @FXML
    private TextField quantityField;

    @FXML
    private TextField reorderLevelField;

    @FXML
    private Label stockStatusLabel;

    @FXML
    private Label messageLabel;




    @FXML
    private Label totalPartsLabel;

    @FXML
    private Label availableStockLabel;

    @FXML
    private Label lowStockLabel;



    @FXML
    private TextField searchField;




    @FXML
    private TableView<SparePart> partsTable;

    @FXML
    private TableColumn<SparePart, Integer> partIdColumn;

    @FXML
    private TableColumn<SparePart, String> partCodeColumn;

    @FXML
    private TableColumn<SparePart, String> partNameColumn;

    @FXML
    private TableColumn<SparePart, String> categoryColumn;

    @FXML
    private TableColumn<SparePart, String> compatibleDeviceColumn;

    @FXML
    private TableColumn<SparePart, BigDecimal> unitPriceColumn;

    @FXML
    private TableColumn<SparePart, Integer> quantityColumn;

    @FXML
    private TableColumn<SparePart, Integer> reorderLevelColumn;

    @FXML
    private TableColumn<SparePart, String> stockStatusColumn;




    @FXML
    public void initialize() {

        setupCategories();

        setupTable();

        setupTableSelection();

        loadSpareParts();

        clearForm();
    }




    private void setupCategories() {

        categoryComboBox.setItems(
                FXCollections.observableArrayList(
                        "Battery",
                        "Display",
                        "Screen",
                        "Keyboard",
                        "Motherboard",
                        "Charging Port",
                        "Camera",
                        "Speaker",
                        "Memory",
                        "Storage",
                        "Cable",
                        "Other"
                )
        );
    }




    private void setupTable() {

        partIdColumn.setCellValueFactory(
                new PropertyValueFactory<>("partId")
        );

        partCodeColumn.setCellValueFactory(
                new PropertyValueFactory<>("partCode")
        );

        partNameColumn.setCellValueFactory(
                new PropertyValueFactory<>("partName")
        );

        categoryColumn.setCellValueFactory(
                new PropertyValueFactory<>("category")
        );

        compatibleDeviceColumn.setCellValueFactory(
                new PropertyValueFactory<>("compatibleDevice")
        );

        unitPriceColumn.setCellValueFactory(
                new PropertyValueFactory<>("unitPrice")
        );

        quantityColumn.setCellValueFactory(
                new PropertyValueFactory<>("quantity")
        );

        reorderLevelColumn.setCellValueFactory(
                new PropertyValueFactory<>("reorderLevel")
        );

        setupStockStatusColumn();

        partsTable.setItems(sparePartList);
    }




    private void setupStockStatusColumn() {

        stockStatusColumn.setCellFactory(column ->
                new TableCell<SparePart, String>() {

                    private final Label statusLabel = new Label();

                    @Override
                    protected void updateItem(
                            String item,
                            boolean empty) {

                        super.updateItem(item, empty);

                        if (empty) {

                            setGraphic(null);
                            return;
                        }

                        SparePart part = getTableView()
                                .getItems()
                                .get(getIndex());

                        if (part.isLowStock()) {

                            statusLabel.setText("LOW STOCK");

                            statusLabel.setTextFill(
                                    Color.web("#bd6b16")
                            );

                            statusLabel.setStyle(
                                    "-fx-background-color: #fff0d6;" +
                                            "-fx-background-radius: 12;" +
                                            "-fx-padding: 5 9;" +
                                            "-fx-font-size: 10px;" +
                                            "-fx-font-weight: bold;"
                            );

                        } else {

                            statusLabel.setText("IN STOCK");

                            statusLabel.setTextFill(
                                    Color.web("#168454")
                            );

                            statusLabel.setStyle(
                                    "-fx-background-color: #e3f4e9;" +
                                            "-fx-background-radius: 12;" +
                                            "-fx-padding: 5 9;" +
                                            "-fx-font-size: 10px;" +
                                            "-fx-font-weight: bold;"
                            );
                        }

                        setGraphic(statusLabel);
                    }
                }
        );
    }




    private void setupTableSelection() {

        partsTable.getSelectionModel()
                .selectedItemProperty()
                .addListener((observable, oldValue, newValue) -> {

                    if (newValue != null) {

                        selectedPart = newValue;

                        showPartDetails(newValue);
                    }
                });
    }




    private void loadSpareParts() {

        try {

            List<SparePart> parts =
                    sparePartService.getAllSpareParts();

            displayParts(parts);

            showMessage(
                    "Spare parts loaded successfully.",
                    false
            );

        } catch (Exception e) {

            e.printStackTrace();

            showMessage(
                    "Unable to load spare parts: " + e.getMessage(),
                    true
            );
        }
    }


    // ==============================
    // DISPLAY PARTS
    // ==============================

    private void displayParts(List<SparePart> parts) {

        sparePartList.clear();

        if (parts != null) {

            sparePartList.addAll(parts);
        }

        partsTable.refresh();

        updateSummary();
    }




    private void updateSummary() {

        int totalParts = sparePartList.size();

        int totalQuantity = 0;

        int lowStockCount = 0;

        for (SparePart part : sparePartList) {

            totalQuantity += part.getQuantity();

            if (part.isLowStock()) {

                lowStockCount++;
            }
        }

        totalPartsLabel.setText(
                String.valueOf(totalParts)
        );

        availableStockLabel.setText(
                String.valueOf(totalQuantity)
        );

        lowStockLabel.setText(
                String.valueOf(lowStockCount)
        );
    }




    private void showPartDetails(SparePart part) {

        partIdField.setText(
                String.valueOf(part.getPartId())
        );

        partCodeField.setText(
                part.getPartCode()
        );

        partNameField.setText(
                part.getPartName()
        );

        categoryComboBox.setValue(
                part.getCategory()
        );

        compatibleDeviceField.setText(
                part.getCompatibleDevice() == null
                        ? ""
                        : part.getCompatibleDevice()
        );

        unitPriceField.setText(
                part.getUnitPrice().toString()
        );

        quantityField.setText(
                String.valueOf(part.getQuantity())
        );

        reorderLevelField.setText(
                String.valueOf(part.getReorderLevel())
        );

        updateStockStatus(part);

        showMessage("", false);
    }




    private void updateStockStatus(SparePart part) {

        if (part.isLowStock()) {

            stockStatusLabel.setText(
                    "LOW STOCK - Restock Required"
            );

            stockStatusLabel.setStyle(
                    "-fx-background-color: #fff0d6;" +
                            "-fx-text-fill: #bd6b16;" +
                            "-fx-background-radius: 7;" +
                            "-fx-padding: 11 12;" +
                            "-fx-font-weight: bold;"
            );

        } else {

            stockStatusLabel.setText(
                    "Available"
            );

            stockStatusLabel.setStyle(
                    "-fx-background-color: #e3f4e9;" +
                            "-fx-text-fill: #168454;" +
                            "-fx-background-radius: 7;" +
                            "-fx-padding: 11 12;" +
                            "-fx-font-weight: bold;"
            );
        }
    }




    private SparePart getFormData() {

        String partCode =
                partCodeField.getText().trim();

        String partName =
                partNameField.getText().trim();

        String category =
                categoryComboBox.getValue();

        String compatibleDevice =
                compatibleDeviceField.getText().trim();

        String priceText =
                unitPriceField.getText().trim();

        String quantityText =
                quantityField.getText().trim();

        String reorderText =
                reorderLevelField.getText().trim();


        if (partCode.isEmpty()
                || partName.isEmpty()
                || category == null
                || priceText.isEmpty()
                || quantityText.isEmpty()
                || reorderText.isEmpty()) {

            throw new IllegalArgumentException(
                    "Please fill all required fields."
            );
        }

        BigDecimal price =
                new BigDecimal(priceText);

        int quantity =
                Integer.parseInt(quantityText);

        int reorderLevel =
                Integer.parseInt(reorderText);


        if (price.compareTo(BigDecimal.ZERO) < 0) {

            throw new IllegalArgumentException(
                    "Unit price cannot be negative."
            );
        }

        if (quantity < 0 || reorderLevel < 0) {

            throw new IllegalArgumentException(
                    "Quantity and reorder level cannot be negative."
            );
        }


        SparePart part = new SparePart();

        if (selectedPart != null) {

            part.setPartId(selectedPart.getPartId());
        }

        part.setPartCode(partCode);

        part.setPartName(partName);

        part.setCategory(category);

        part.setCompatibleDevice(compatibleDevice);

        part.setUnitPrice(price);

        part.setQuantity(quantity);

        part.setReorderLevel(reorderLevel);

        return part;
    }



    @FXML
    private void handleAddPart() {

        try {

            SparePart part = getFormData();

            boolean success =
                    sparePartService.addSparePart(part);

            if (success) {

                loadSpareParts();

                clearForm();

                showMessage(
                        "Spare part added successfully!",
                        false
                );

            } else {

                showMessage(
                        "Unable to add part. Check duplicate Part Code and field values.",
                        true
                );
            }

        } catch (NumberFormatException e) {

            showMessage(
                    "Please enter valid numbers for price and quantity.",
                    true
            );

        } catch (IllegalArgumentException e) {

            showMessage(
                    e.getMessage(),
                    true
            );

        } catch (Exception e) {

            e.printStackTrace();

            showMessage(
                    "Error adding spare part: " + e.getMessage(),
                    true
            );
        }
    }




    @FXML
    private void handleUpdatePart() {

        if (selectedPart == null) {

            showMessage(
                    "Please select a spare part from the table.",
                    true
            );

            return;
        }

        try {

            SparePart part = getFormData();

            part.setPartId(selectedPart.getPartId());

            boolean success =
                    sparePartService.updateSparePart(part);

            if (success) {

                loadSpareParts();

                clearForm();

                showMessage(
                        "Spare part updated successfully!",
                        false
                );

            } else {

                showMessage(
                        "Unable to update spare part. Check the details.",
                        true
                );
            }

        } catch (NumberFormatException e) {

            showMessage(
                    "Please enter valid numeric values.",
                    true
            );

        } catch (IllegalArgumentException e) {

            showMessage(
                    e.getMessage(),
                    true
            );

        } catch (Exception e) {

            e.printStackTrace();

            showMessage(
                    "Error updating part: " + e.getMessage(),
                    true
            );
        }
    }




    @FXML
    private void handleDeletePart() {

        if (selectedPart == null) {

            showMessage(
                    "Please select a spare part to delete.",
                    true
            );

            return;
        }

        Alert alert = new Alert(
                Alert.AlertType.CONFIRMATION
        );

        alert.setTitle("Delete Spare Part");

        alert.setHeaderText(
                "Delete " + selectedPart.getPartName() + "?"
        );

        alert.setContentText(
                "Are you sure you want to delete this spare part?"
        );

        Optional<ButtonType> result =
                alert.showAndWait();

        if (result.isPresent()
                && result.get() == ButtonType.OK) {

            boolean success =
                    sparePartService.deleteSparePart(
                            selectedPart.getPartId()
                    );

            if (success) {

                loadSpareParts();

                clearForm();

                showMessage(
                        "Spare part deleted successfully.",
                        false
                );

            } else {

                showMessage(
                        "Cannot delete this part. It may be linked to repair history.",
                        true
                );
            }
        }
    }




    @FXML
    private void handleRestock() {

        if (selectedPart == null) {

            showMessage(
                    "Please select a spare part to restock.",
                    true
            );

            return;
        }

        TextInputDialog dialog =
                new TextInputDialog();

        dialog.setTitle("Restock Spare Part");

        dialog.setHeaderText(
                "Restock: " + selectedPart.getPartName()
        );

        dialog.setContentText(
                "Enter additional quantity:"
        );

        Optional<String> result =
                dialog.showAndWait();

        if (result.isEmpty()) {

            return;
        }

        try {

            int additionalQuantity =
                    Integer.parseInt(result.get().trim());

            if (additionalQuantity <= 0) {

                showMessage(
                        "Restock quantity must be greater than zero.",
                        true
                );

                return;
            }

            boolean success =
                    sparePartService.restockPart(
                            selectedPart.getPartId(),
                            additionalQuantity
                    );

            if (success) {

                loadSpareParts();

                clearForm();

                showMessage(
                        "Stock restocked successfully!",
                        false
                );

            } else {

                showMessage(
                        "Unable to restock this spare part.",
                        true
                );
            }

        } catch (NumberFormatException e) {

            showMessage(
                    "Please enter a valid whole number.",
                    true
            );
        }
    }




    @FXML
    private void handleSearch() {

        String keyword =
                searchField.getText().trim();

        try {

            List<SparePart> results =
                    sparePartService.searchSpareParts(keyword);

            displayParts(results);

            if (results == null || results.isEmpty()) {

                showMessage(
                        "No matching spare parts found.",
                        true
                );

            } else {

                showMessage(
                        results.size() + " spare part(s) found.",
                        false
                );
            }

        } catch (Exception e) {

            e.printStackTrace();

            showMessage(
                    "Search failed: " + e.getMessage(),
                    true
            );
        }
    }




    @FXML
    private void handleClearSearch() {

        searchField.clear();

        loadSpareParts();

        showMessage(
                "Search cleared.",
                false
        );
    }




    @FXML
    private void handleClear() {

        clearForm();

        showMessage(
                "Form cleared.",
                false
        );
    }


    private void clearForm() {

        selectedPart = null;

        partIdField.clear();

        partCodeField.clear();

        partNameField.clear();

        categoryComboBox.getSelectionModel().clearSelection();

        compatibleDeviceField.clear();

        unitPriceField.clear();

        quantityField.clear();

        reorderLevelField.clear();

        stockStatusLabel.setText("Select a part");

        stockStatusLabel.setStyle("");

        partsTable.getSelectionModel().clearSelection();
    }



    @FXML
    private void handleRefresh() {

        searchField.clear();

        loadSpareParts();

        clearForm();

        showMessage(
                "Inventory refreshed.",
                false
        );
    }




    private void showMessage(
            String message,
            boolean error) {

        messageLabel.setText(message);

        if (error) {

            messageLabel.setStyle(
                    "-fx-text-fill: #bd3535;" +
                            "-fx-font-weight: bold;"
            );

        } else {

            messageLabel.setStyle(
                    "-fx-text-fill: #168454;" +
                            "-fx-font-weight: bold;"
            );
        }
    }




    @FXML
    private void handleDashboard() {

        openScreen(
                "/fxml/Dashboard.fxml",
                "ReTech - Dashboard"
        );
    }


    @FXML
    private void handleCustomers() {

        openScreen(
                "/fxml/Customer.fxml",
                "ReTech - Customer Management"
        );
    }


    @FXML
    private void handleDeviceIntake() {

        openScreen(
                "/fxml/DeviceIntake.fxml",
                "ReTech - Device Intake"
        );
    }


    @FXML
    private void handleRepairManagement() {

        openScreen(
                "/fxml/RepairManagement.fxml",
                "ReTech - Repair Management"
        );
    }


    @FXML
    private void handleSpareParts() {

        loadSpareParts();
    }


    @FXML
    private void handlePartsAllocation() {

        openScreen(
                "/fxml/PartsAllocation.fxml",
                "ReTech - Parts Allocation"
        );
    }


    @FXML
    private void handleInvoicePayment() {

        openScreen(
                "/fxml/InvoicePayment.fxml",
                "ReTech - Invoice & Payment"
        );
    }


    @FXML
    private void handleRepairHistory() {

        openScreen(
                "/fxml/RepairHistory.fxml",
                "ReTech - Repair History"
        );
    }


    @FXML
    private void handleReports() {

        openScreen(
                "/fxml/Reports.fxml",
                "ReTech - Reports"
        );
    }




    private void openScreen(
            String path,
            String title) {

        try {

            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource(path)
            );

            Parent root = loader.load();

            Stage stage = (Stage) partsTable
                    .getScene()
                    .getWindow();

            Scene scene = new Scene(root, 1200, 750);

            stage.setScene(scene);

            stage.setTitle(title);

            stage.setWidth(1200);

            stage.setHeight(750);

            stage.centerOnScreen();

            stage.show();

        } catch (IOException | RuntimeException e) {

            e.printStackTrace();

            showAlert(
                    "Navigation Error",
                    "Unable to open page: " + path
                            + "\n" + e.getMessage()
            );
        }
    }




    @FXML
    private void handleLogout() {

        Alert alert = new Alert(
                Alert.AlertType.CONFIRMATION
        );

        alert.setTitle("Logout");

        alert.setHeaderText(
                "Are you sure you want to logout?"
        );

        alert.setContentText(
                "Do you want to return to the login page?"
        );

        Optional<ButtonType> result =
                alert.showAndWait();

        if (result.isPresent()
                && result.get() == ButtonType.OK) {

            openScreen(
                    "/fxml/Login.fxml",
                    "ReTech - Login"
            );
        }
    }




    private void showAlert(
            String title,
            String message) {

        Alert alert = new Alert(
                Alert.AlertType.ERROR
        );

        alert.setTitle(title);

        alert.setHeaderText(null);

        alert.setContentText(message);

        alert.showAndWait();
    }
}