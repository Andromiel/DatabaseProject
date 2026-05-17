package com.project.artconnect.ui;

import com.project.artconnect.model.Artist;
import com.project.artconnect.model.Discipline;
import com.project.artconnect.service.ArtistService;
import com.project.artconnect.util.ServiceProvider;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.control.cell.TextFieldTableCell;
import java.util.List;
import java.util.stream.Collectors;

public class ArtistController implements RefreshableRegistry.Refreshable {
    @FXML
    private TextField searchField;
    @FXML
    private ComboBox<Discipline> disciplineFilter;
    @FXML
    private TextField cityFilterField;
    @FXML
    private ComboBox<String> yearComparisonBox;
    @FXML
    private TextField yearFilterField;
    @FXML
    private TableColumn<Artist, String> artistIdColumn;
    @FXML
    private TableColumn<Artist, String> firstNameColumn;
    @FXML
    private TableColumn<Artist, String> lastNameColumn;
    @FXML
    private TableView<Artist> artistTable;
    @FXML
    private TableColumn<Artist, String> nameColumn;
    @FXML
    private TableColumn<Artist, String> cityColumn;
    @FXML
    private TableColumn<Artist, String> emailColumn;
    @FXML
    private TableColumn<Artist, String> yearColumn;

    private final ArtistService artistService = ServiceProvider.getArtistService();

    @FXML
    public void initialize() {
        artistTable.setEditable(true);
        artistTable.getSelectionModel().setCellSelectionEnabled(true);
        artistIdColumn.setCellValueFactory(cellData -> new SimpleStringProperty(
            cellData.getValue() != null && cellData.getValue().getArtistId() != null
                ? String.valueOf(cellData.getValue().getArtistId())
                : ""));
        artistIdColumn.setCellFactory(TextFieldTableCell.forTableColumn());
        artistIdColumn.setOnEditCommit(event -> event.getRowValue().setArtistId(parseLongOrNull(event.getNewValue())));
        firstNameColumn.setCellValueFactory(cellData -> new SimpleStringProperty(getFirstName(cellData.getValue())));
        firstNameColumn.setCellFactory(TextFieldTableCell.forTableColumn());
        firstNameColumn.setOnEditCommit(event -> {
            Artist artist = event.getRowValue();
            artist.setName(mergeNameParts(event.getNewValue(), getLastName(artist)));
        });
        lastNameColumn.setCellValueFactory(cellData -> new SimpleStringProperty(getLastName(cellData.getValue())));
        lastNameColumn.setCellFactory(TextFieldTableCell.forTableColumn());
        lastNameColumn.setOnEditCommit(event -> {
            Artist artist = event.getRowValue();
            artist.setName(mergeNameParts(getFirstName(artist), event.getNewValue()));
        });
        nameColumn.setCellValueFactory(new PropertyValueFactory<>("name"));
        nameColumn.setCellFactory(TextFieldTableCell.forTableColumn());
        nameColumn.setOnEditCommit(event -> event.getRowValue().setName(event.getNewValue()));

        cityColumn.setCellValueFactory(new PropertyValueFactory<>("city"));
        cityColumn.setCellFactory(TextFieldTableCell.forTableColumn());
        cityColumn.setOnEditCommit(event -> event.getRowValue().setCity(event.getNewValue()));

        emailColumn.setCellValueFactory(new PropertyValueFactory<>("contactEmail"));
        emailColumn.setCellFactory(TextFieldTableCell.forTableColumn());
        emailColumn.setOnEditCommit(event -> event.getRowValue().setContactEmail(event.getNewValue()));

        yearColumn.setCellValueFactory(cellData -> new SimpleStringProperty(
            cellData.getValue() != null && cellData.getValue().getBirthYear() != null
                ? String.valueOf(cellData.getValue().getBirthYear())
                : ""));
        yearColumn.setCellFactory(TextFieldTableCell.forTableColumn());
        yearColumn.setOnEditCommit(event -> {
            event.getRowValue().setBirthYear(event.getNewValue() == null || event.getNewValue().isBlank()
                    ? null
                    : Integer.valueOf(event.getNewValue().trim()));
        });

        disciplineFilter.setItems(FXCollections.observableArrayList(artistService.getAllDisciplines()));
        yearComparisonBox.setItems(FXCollections.observableArrayList("=", ">", ">=", "<", "<="));
        yearComparisonBox.getSelectionModel().select("=");
        refreshTable();
        RefreshableRegistry.register(this);
    }
    
    @Override
    public void refresh() {
        applyFilters();
    }

    @FXML
    @SuppressWarnings("unused")
    private void handleSearch() {
        applyFilters();
    }

    @FXML
    @SuppressWarnings("unused")
    private void handleReset() {
        searchField.clear();
        disciplineFilter.setValue(null);
        cityFilterField.clear();
        yearComparisonBox.getSelectionModel().select("=");
        yearFilterField.clear();
        refreshTable();
    }

    @FXML
    @SuppressWarnings("unused")
    private void handleValidate() {
        artistTable.edit(-1, null);
        Artist selected = artistTable.getSelectionModel().getSelectedItem();
        if (selected == null || isBlank(selected)) {
            showAlert(Alert.AlertType.WARNING, "Select a row and fill in at least the name.");
            return;
        }

        if (artistService.getArtistByName(selected.getName()).isPresent()) {
            artistService.updateArtist(selected);
            showAlert(Alert.AlertType.INFORMATION, "Artist updated.");
        } else {
            artistService.createArtist(selected);
            showAlert(Alert.AlertType.INFORMATION, "Artist created.");
        }

        RefreshableRegistry.refreshAll();
    }

    @FXML
    @SuppressWarnings("unused")
    private void handleDelete() {
        Artist selected = artistTable.getSelectionModel().getSelectedItem();
        if (selected == null || isBlank(selected)) {
            showAlert(Alert.AlertType.WARNING, "Select a row to delete.");
            return;
        }

        artistService.deleteArtist(selected.getName());
        showAlert(Alert.AlertType.INFORMATION, "Artist deleted.");
        RefreshableRegistry.refreshAll();
    }

    private void refreshTable() {
        ObservableList<Artist> artists = FXCollections.observableArrayList(artistService.getAllArtists());
        artists.add(new Artist());
        artistTable.setItems(artists);
    }

    private void applyFilters() {
        List<Artist> artists = artistService.getAllArtists().stream()
                .filter(artist -> matchesName(artist, searchField.getText()))
                .filter(artist -> matchesDiscipline(artist, disciplineFilter.getValue()))
                .filter(artist -> matchesText(artist.getCity(), cityFilterField.getText()))
                .filter(artist -> matchesYear(artist.getBirthYear(), yearComparisonBox.getValue(), yearFilterField.getText()))
                .collect(Collectors.toList());

        ObservableList<Artist> display = FXCollections.observableArrayList(artists);
        display.add(new Artist());
        artistTable.setItems(display);
    }

    private String getFirstName(Artist artist) {
        if (artist == null || artist.getName() == null) {
            return "";
        }
        String[] parts = artist.getName().trim().split(" ", 2);
        return parts.length > 0 ? parts[0] : "";
    }

    private String getLastName(Artist artist) {
        if (artist == null || artist.getName() == null) {
            return "";
        }
        String[] parts = artist.getName().trim().split(" ", 2);
        return parts.length > 1 ? parts[1] : "";
    }

    private boolean matchesName(Artist artist, String query) {
        return query == null || query.isBlank() || (artist.getName() != null && artist.getName().toLowerCase().contains(query.toLowerCase()));
    }

    private boolean matchesDiscipline(Artist artist, Discipline discipline) {
        return discipline == null || artist.getDisciplines().stream().anyMatch(d -> d.getName().equalsIgnoreCase(discipline.getName()));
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
        Integer target = Integer.valueOf(targetText.trim());
        return switch (operator) {
            case ">" -> value > target;
            case ">=" -> value >= target;
            case "<" -> value < target;
            case "<=" -> value <= target;
            default -> value.equals(target);
        };
    }

    private boolean isBlank(Artist artist) {
        return artist.getName() == null || artist.getName().isBlank();
    }

    private Long parseLongOrNull(String value) {
        return value == null || value.isBlank() ? null : Long.valueOf(value.trim());
    }

    private String mergeNameParts(String firstName, String lastName) {
        String first = firstName != null ? firstName.trim() : "";
        String last = lastName != null ? lastName.trim() : "";
        return (first + " " + last).trim();
    }

    private void showAlert(Alert.AlertType type, String message) {
        Alert alert = new Alert(type);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
