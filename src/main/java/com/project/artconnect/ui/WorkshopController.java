package com.project.artconnect.ui;

import com.project.artconnect.model.Workshop;
import com.project.artconnect.model.Artist;
import com.project.artconnect.service.WorkshopService;
import com.project.artconnect.util.ServiceProvider;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Alert;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import javafx.scene.control.cell.TextFieldTableCell;
import java.util.List;
import java.util.stream.Collectors;

public class WorkshopController implements RefreshableRegistry.Refreshable {
    @FXML
    private TableView<Workshop> workshopTable;
    @FXML
    private TableColumn<Workshop, String> workshopIdColumn;
    @FXML
    private TableColumn<Workshop, String> titleColumn;
    @FXML
    private TableColumn<Workshop, String> dateColumn;
    @FXML
    private TableColumn<Workshop, String> instructorColumn;
    @FXML
    private TableColumn<Workshop, String> priceColumn;
    @FXML
    private TableColumn<Workshop, String> artistIdColumn;
    @FXML
    private TableColumn<Workshop, String> levelColumn;
    @FXML
    private TextField levelFilterField;
    @FXML
    private ComboBox<String> priceComparisonBox;
    @FXML
    private TextField priceFilterField;

    private final WorkshopService workshopService = ServiceProvider.getWorkshopService();
    private static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    @FXML
    public void initialize() {
        workshopTable.setEditable(true);
        workshopTable.getSelectionModel().setCellSelectionEnabled(true);
        workshopIdColumn.setCellValueFactory(cellData -> new SimpleStringProperty(
            cellData.getValue() != null && cellData.getValue().getWorkshopId() != null
                ? String.valueOf(cellData.getValue().getWorkshopId())
                : ""));
        workshopIdColumn.setCellFactory(TextFieldTableCell.forTableColumn());
        workshopIdColumn.setOnEditCommit(event -> event.getRowValue().setWorkshopId(parseLongOrNull(event.getNewValue())));
        titleColumn.setCellValueFactory(new PropertyValueFactory<>("title"));
        titleColumn.setCellFactory(TextFieldTableCell.forTableColumn());
        titleColumn.setOnEditCommit(event -> event.getRowValue().setTitle(event.getNewValue()));

        dateColumn.setCellValueFactory(cellData -> new SimpleStringProperty(
                cellData.getValue().getDate() != null ? cellData.getValue().getDate().format(DATE_TIME_FORMATTER) : ""));
        dateColumn.setCellFactory(TextFieldTableCell.forTableColumn());
        dateColumn.setOnEditCommit(event -> event.getRowValue().setDate(
                event.getNewValue() == null || event.getNewValue().isBlank() ? null : LocalDateTime.parse(event.getNewValue().trim(), DATE_TIME_FORMATTER)));

        priceColumn.setCellValueFactory(cellData -> new SimpleStringProperty(String.valueOf(cellData.getValue().getPrice())));
        priceColumn.setCellFactory(TextFieldTableCell.forTableColumn());
        priceColumn.setOnEditCommit(event -> event.getRowValue().setPrice(parseDouble(event.getNewValue())));

        levelColumn.setCellValueFactory(new PropertyValueFactory<>("level"));
        levelColumn.setCellFactory(TextFieldTableCell.forTableColumn());
        levelColumn.setOnEditCommit(event -> event.getRowValue().setLevel(event.getNewValue()));

        instructorColumn.setCellValueFactory(cellData -> new SimpleStringProperty(
                cellData.getValue().getInstructor() != null ? cellData.getValue().getInstructor().getName()
                        : "Unknown"));
        instructorColumn.setCellFactory(TextFieldTableCell.forTableColumn());
        instructorColumn.setOnEditCommit(event -> {
            Workshop workshop = event.getRowValue();
            Artist instructor = workshop.getInstructor() != null ? workshop.getInstructor() : new Artist();
            instructor.setName(event.getNewValue());
            workshop.setInstructor(instructor);
        });

        artistIdColumn.setCellValueFactory(cellData -> new SimpleStringProperty(
            cellData.getValue() != null && cellData.getValue().getArtistId() != null
                ? String.valueOf(cellData.getValue().getArtistId())
                : ""));
        artistIdColumn.setCellFactory(TextFieldTableCell.forTableColumn());
        artistIdColumn.setOnEditCommit(event -> event.getRowValue().setArtistId(parseLongOrNull(event.getNewValue())));

        workshopTable.setItems(FXCollections.observableArrayList(workshopService.getAllWorkshops()));
        priceComparisonBox.setItems(FXCollections.observableArrayList("=", ">", ">=", "<", "<="));
        priceComparisonBox.getSelectionModel().select("=");
        refresh();
        RefreshableRegistry.register(this);
    }
    
    @Override
    public void refresh() {
        applyFilters();
    }

    @FXML
    @SuppressWarnings("unused")
    private void handleValidate() {
        workshopTable.edit(-1, null);
        Workshop selected = workshopTable.getSelectionModel().getSelectedItem();
        if (selected == null || isBlank(selected.getTitle())) {
            showAlert(Alert.AlertType.WARNING, "Select a row and fill in the workshop title first.");
            return;
        }

        if (workshopService.getWorkshopByTitle(selected.getTitle()).isPresent()) {
            workshopService.updateWorkshop(selected);
            showAlert(Alert.AlertType.INFORMATION, "Workshop updated.");
        } else {
            workshopService.createWorkshop(selected);
            showAlert(Alert.AlertType.INFORMATION, "Workshop created.");
        }

        RefreshableRegistry.refreshAll();
    }

    @FXML
    @SuppressWarnings("unused")
    private void handleDelete() {
        Workshop selected = workshopTable.getSelectionModel().getSelectedItem();
        if (selected == null || isBlank(selected.getTitle())) {
            showAlert(Alert.AlertType.WARNING, "Select a row to delete.");
            return;
        }

        workshopService.deleteWorkshop(selected.getTitle());
        showAlert(Alert.AlertType.INFORMATION, "Workshop deleted.");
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

    @FXML
    @SuppressWarnings("unused")
    private void handleFilter() {
        applyFilters();
    }

    @FXML
    @SuppressWarnings("unused")
    private void handleClearFilters() {
        levelFilterField.clear();
        priceComparisonBox.getSelectionModel().select("=");
        priceFilterField.clear();
        applyFilters();
    }

    private void applyFilters() {
        List<Workshop> workshops = workshopService.getAllWorkshops().stream()
                .filter(workshop -> matchesText(workshop.getLevel(), levelFilterField.getText()))
                .filter(workshop -> matchesNumber(workshop.getPrice(), priceComparisonBox.getValue(), priceFilterField.getText()))
                .collect(Collectors.toList());

        ObservableList<Workshop> display = FXCollections.observableArrayList(workshops);
        display.add(new Workshop());
        workshopTable.setItems(display);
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
