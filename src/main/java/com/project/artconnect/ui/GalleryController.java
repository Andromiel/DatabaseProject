package com.project.artconnect.ui;

import com.project.artconnect.model.Gallery;
import com.project.artconnect.service.GalleryService;
import com.project.artconnect.util.ServiceProvider;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.beans.property.SimpleStringProperty;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Alert;
import javafx.scene.control.TableView;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.control.cell.TextFieldTableCell;
import java.util.List;
import java.util.stream.Collectors;

public class GalleryController implements RefreshableRegistry.Refreshable {
    @FXML
    private TableView<Gallery> galleryTable;
    @FXML
    private TableColumn<Gallery, String> galleryIdColumn;
    @FXML
    private TableColumn<Gallery, String> nameColumn;
    @FXML
    private TableColumn<Gallery, String> addressColumn;
    @FXML
    private TableColumn<Gallery, String> ownerColumn;
    @FXML
    private TableColumn<Gallery, String> ownerUserIdColumn;
    @FXML
    private TableColumn<Gallery, String> cityIdColumn;
    @FXML
    private TableColumn<Gallery, String> ratingColumn;
    @FXML
    private TextField ownerFilterField;
    @FXML
    private ComboBox<String> ratingComparisonBox;
    @FXML
    private TextField ratingFilterField;

    private final GalleryService galleryService = ServiceProvider.getGalleryService();

    @FXML
    public void initialize() {
        galleryTable.setEditable(true);
        galleryTable.getSelectionModel().setCellSelectionEnabled(true);
        galleryIdColumn.setCellValueFactory(cellData -> new SimpleStringProperty(
            cellData.getValue() != null && cellData.getValue().getGalleryId() != null
                ? String.valueOf(cellData.getValue().getGalleryId())
                : ""));
        galleryIdColumn.setCellFactory(TextFieldTableCell.forTableColumn());
        galleryIdColumn.setOnEditCommit(event -> event.getRowValue().setGalleryId(parseLongOrNull(event.getNewValue())));
        nameColumn.setCellValueFactory(new PropertyValueFactory<>("name"));
        nameColumn.setCellFactory(TextFieldTableCell.forTableColumn());
        nameColumn.setOnEditCommit(event -> event.getRowValue().setName(event.getNewValue()));

        addressColumn.setCellValueFactory(new PropertyValueFactory<>("address"));
        addressColumn.setCellFactory(TextFieldTableCell.forTableColumn());
        addressColumn.setOnEditCommit(event -> event.getRowValue().setAddress(event.getNewValue()));

        ownerColumn.setCellValueFactory(new PropertyValueFactory<>("ownerName"));
        ownerColumn.setCellFactory(TextFieldTableCell.forTableColumn());
        ownerColumn.setOnEditCommit(event -> event.getRowValue().setOwnerName(event.getNewValue()));

        ownerUserIdColumn.setCellValueFactory(cellData -> new SimpleStringProperty(
            cellData.getValue() != null && cellData.getValue().getOwnerUserId() != null
                ? String.valueOf(cellData.getValue().getOwnerUserId())
                : ""));
        ownerUserIdColumn.setCellFactory(TextFieldTableCell.forTableColumn());
        ownerUserIdColumn.setOnEditCommit(event -> event.getRowValue().setOwnerUserId(parseLongOrNull(event.getNewValue())));
        cityIdColumn.setCellValueFactory(cellData -> new SimpleStringProperty(
            cellData.getValue() != null && cellData.getValue().getCityId() != null
                ? String.valueOf(cellData.getValue().getCityId())
                : ""));
        cityIdColumn.setCellFactory(TextFieldTableCell.forTableColumn());
        cityIdColumn.setOnEditCommit(event -> event.getRowValue().setCityId(parseLongOrNull(event.getNewValue())));

        ratingColumn.setCellValueFactory(cellData -> new javafx.beans.property.SimpleStringProperty(String.valueOf(cellData.getValue().getRating())));
        ratingColumn.setCellFactory(TextFieldTableCell.forTableColumn());
        ratingColumn.setOnEditCommit(event -> event.getRowValue().setRating(parseDouble(event.getNewValue())));
        
        galleryTable.setItems(FXCollections.observableArrayList(galleryService.getAllGalleries()));
        ratingComparisonBox.setItems(FXCollections.observableArrayList("=", ">", ">=", "<", "<="));
        ratingComparisonBox.getSelectionModel().select("=");
        refresh();
        RefreshableRegistry.register(this);
    }
    
    @Override
    public void refresh() {
        applyFilters();
    }

    @FXML
    @SuppressWarnings("unused")
    private void handleFilter() {
        applyFilters();
    }

    @FXML
    @SuppressWarnings("unused")
    private void handleClearFilters() {
        ownerFilterField.clear();
        ratingComparisonBox.getSelectionModel().select("=");
        ratingFilterField.clear();
        applyFilters();
    }

    @FXML
    @SuppressWarnings("unused")
    private void handleValidate() {
        galleryTable.edit(-1, null);
        Gallery selected = galleryTable.getSelectionModel().getSelectedItem();
        if (selected == null || isBlank(selected.getName())) {
            showAlert(Alert.AlertType.WARNING, "Select a row and fill in the gallery name first.");
            return;
        }

        if (galleryService.getGalleryByName(selected.getName()).isPresent()) {
            galleryService.updateGallery(selected);
            showAlert(Alert.AlertType.INFORMATION, "Gallery updated.");
        } else {
            galleryService.createGallery(selected);
            showAlert(Alert.AlertType.INFORMATION, "Gallery created.");
        }

        RefreshableRegistry.refreshAll();
    }

    @FXML
    @SuppressWarnings("unused")
    private void handleDelete() {
        Gallery selected = galleryTable.getSelectionModel().getSelectedItem();
        if (selected == null || isBlank(selected.getName())) {
            showAlert(Alert.AlertType.WARNING, "Select a row to delete.");
            return;
        }

        galleryService.deleteGallery(selected.getName());
        showAlert(Alert.AlertType.INFORMATION, "Gallery deleted.");
        RefreshableRegistry.refreshAll();
    }

    private double parseDouble(String value) {
        return value == null || value.isBlank() ? 0.0 : Double.parseDouble(value.trim());
    }

    private Long parseLongOrNull(String value) {
        return value == null || value.isBlank() ? null : Long.valueOf(value.trim());
    }

    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }

    private void showAlert(Alert.AlertType type, String message) {
        Alert alert = new Alert(type);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void applyFilters() {
        List<Gallery> galleries = galleryService.getAllGalleries().stream()
                .filter(gallery -> matchesText(gallery.getOwnerName(), ownerFilterField.getText()))
                .filter(gallery -> matchesNumber(gallery.getRating(), ratingComparisonBox.getValue(), ratingFilterField.getText()))
                .collect(Collectors.toList());

        ObservableList<Gallery> display = FXCollections.observableArrayList(galleries);
        display.add(new Gallery());
        galleryTable.setItems(display);
    }

    private boolean matchesText(String value, String query) {
        return query == null || query.isBlank() || (value != null && value.toLowerCase().contains(query.toLowerCase()));
    }

    private boolean matchesNumber(double value, String operator, String targetText) {
        if (targetText == null || targetText.isBlank() || operator == null || operator.isBlank()) {
            return true;
        }
        double target = Double.parseDouble(targetText.trim());
        return switch (operator) {
            case ">" -> value > target;
            case ">=" -> value >= target;
            case "<" -> value < target;
            case "<=" -> value <= target;
            default -> value == target;
        };
    }
}
