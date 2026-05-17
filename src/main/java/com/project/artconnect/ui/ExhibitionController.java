package com.project.artconnect.ui;

import com.project.artconnect.model.Exhibition;
import com.project.artconnect.service.ExhibitionService;
import com.project.artconnect.util.ServiceProvider;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.control.cell.TextFieldTableCell;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;

public class ExhibitionController implements RefreshableRegistry.Refreshable {
    @FXML
    private TableView<Exhibition> exhibitionTable;
    @FXML
    private TableColumn<Exhibition, String> exhibitionIdColumn;
    @FXML
    private TableColumn<Exhibition, String> titleColumn;
    @FXML
    private TableColumn<Exhibition, String> dateColumn;
    @FXML
    private TableColumn<Exhibition, String> galleryIdColumn;
    @FXML
    private TableColumn<Exhibition, String> themeColumn;
    @FXML
    private TableColumn<Exhibition, String> galleryColumn;
    @FXML
    private TextField themeFilterField;
    @FXML
    private ComboBox<String> yearComparisonBox;
    @FXML
    private TextField yearFilterField;

    private final ExhibitionService exhibitionService = ServiceProvider.getExhibitionService();
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ISO_LOCAL_DATE;

    @FXML
    public void initialize() {
        exhibitionTable.setEditable(true);
        exhibitionTable.getSelectionModel().setCellSelectionEnabled(true);
        exhibitionIdColumn.setCellValueFactory(cellData -> new SimpleStringProperty(
            cellData.getValue() != null && cellData.getValue().getExhibitionId() != null
                ? String.valueOf(cellData.getValue().getExhibitionId())
                : ""));
        exhibitionIdColumn.setCellFactory(TextFieldTableCell.forTableColumn());
        exhibitionIdColumn.setOnEditCommit(event -> event.getRowValue().setExhibitionId(parseLongOrNull(event.getNewValue())));
        titleColumn.setCellValueFactory(new PropertyValueFactory<>("title"));
        titleColumn.setCellFactory(TextFieldTableCell.forTableColumn());
        titleColumn.setOnEditCommit(event -> event.getRowValue().setTitle(event.getNewValue()));

        dateColumn.setCellValueFactory(cellData -> new SimpleStringProperty(
                cellData.getValue().getStartDate() != null ? cellData.getValue().getStartDate().format(DATE_FORMATTER) : ""));
        dateColumn.setCellFactory(TextFieldTableCell.forTableColumn());
        dateColumn.setOnEditCommit(event -> event.getRowValue().setStartDate(
                event.getNewValue() == null || event.getNewValue().isBlank() ? null : LocalDate.parse(event.getNewValue().trim(), DATE_FORMATTER)));

        themeColumn.setCellValueFactory(new PropertyValueFactory<>("theme"));
        themeColumn.setCellFactory(TextFieldTableCell.forTableColumn());
        themeColumn.setOnEditCommit(event -> event.getRowValue().setTheme(event.getNewValue()));

        galleryColumn.setCellValueFactory(cellData -> new SimpleStringProperty(
                cellData.getValue().getGallery() != null ? cellData.getValue().getGallery().getName() : "Unknown"));
        galleryColumn.setCellFactory(TextFieldTableCell.forTableColumn());
        galleryColumn.setOnEditCommit(event -> {
            Exhibition exhibition = event.getRowValue();
            if (exhibition.getGallery() == null) {
                exhibition.setGallery(new com.project.artconnect.model.Gallery());
            }
            exhibition.getGallery().setName(event.getNewValue());
        });

        galleryIdColumn.setCellValueFactory(cellData -> new SimpleStringProperty(
                cellData.getValue() != null && cellData.getValue().getGalleryId() != null
                        ? String.valueOf(cellData.getValue().getGalleryId())
                        : ""));
        galleryIdColumn.setCellFactory(TextFieldTableCell.forTableColumn());
        galleryIdColumn.setOnEditCommit(event -> event.getRowValue().setGalleryId(parseLongOrNull(event.getNewValue())));

        yearComparisonBox.setItems(FXCollections.observableArrayList("=", ">", ">=", "<", "<="));
        yearComparisonBox.getSelectionModel().select("=");
        refreshData();
        RefreshableRegistry.register(this);
    }
    
    @Override
    public void refresh() {
        applyFilters();
    }

    private void refreshData() {
        applyFilters();
    }

    @FXML
    @SuppressWarnings("unused")
    private void handleValidate() {
        exhibitionTable.edit(-1, null);
        Exhibition selected = exhibitionTable.getSelectionModel().getSelectedItem();
        if (selected == null || isBlank(selected.getTitle())) {
            showAlert(Alert.AlertType.WARNING, "Select a row and fill in the exhibition title first.");
            return;
        }

        if (exhibitionService.getExhibitionByTitle(selected.getTitle()).isPresent()) {
            exhibitionService.updateExhibition(selected);
            showAlert(Alert.AlertType.INFORMATION, "Exhibition updated.");
        } else {
            exhibitionService.createExhibition(selected);
            showAlert(Alert.AlertType.INFORMATION, "Exhibition created.");
        }

        RefreshableRegistry.refreshAll();
    }

    @FXML
    @SuppressWarnings("unused")
    private void handleDelete() {
        Exhibition selected = exhibitionTable.getSelectionModel().getSelectedItem();
        if (selected == null || isBlank(selected.getTitle())) {
            showAlert(Alert.AlertType.WARNING, "Select a row to delete.");
            return;
        }

        exhibitionService.deleteExhibition(selected.getTitle());
        showAlert(Alert.AlertType.INFORMATION, "Exhibition deleted.");
        RefreshableRegistry.refreshAll();
    }

    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }

    private Long parseLongOrNull(String value) {
        return value == null || value.isBlank() ? null : Long.valueOf(value.trim());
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
        themeFilterField.clear();
        yearComparisonBox.getSelectionModel().select("=");
        yearFilterField.clear();
        applyFilters();
    }

    private void applyFilters() {
        List<Exhibition> exhibitions = exhibitionService.getAllExhibitions().stream()
                .filter(exhibition -> matchesText(exhibition.getTheme(), themeFilterField.getText()))
                .filter(exhibition -> matchesYear(exhibition.getStartDate() != null ? exhibition.getStartDate().getYear() : null,
                        yearComparisonBox.getValue(), yearFilterField.getText()))
                .collect(Collectors.toList());

        ObservableList<Exhibition> display = FXCollections.observableArrayList(exhibitions);
        display.add(new Exhibition());
        exhibitionTable.setItems(display);
    }

    private boolean matchesText(String value, String query) {
        return query == null || query.isBlank() || (value != null && value.toLowerCase().contains(query.toLowerCase()));
    }

    private boolean matchesYear(Integer value, String operator, String targetText) {
        if (targetText == null || targetText.isBlank() || operator == null || operator.isBlank()) {
            return true;
        }
        if (value == null) {
            return false;
        }
        int target = Integer.parseInt(targetText.trim());
        return switch (operator) {
            case ">" -> value > target;
            case ">=" -> value >= target;
            case "<" -> value < target;
            case "<=" -> value <= target;
            default -> value == target;
        };
    }
}
