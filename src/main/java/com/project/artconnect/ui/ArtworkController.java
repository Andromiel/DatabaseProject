package com.project.artconnect.ui;

import com.project.artconnect.model.Artwork;
import com.project.artconnect.model.Artist;
import com.project.artconnect.model.Gallery;
import com.project.artconnect.service.ArtworkService;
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
import java.util.List;
import java.util.stream.Collectors;

public class ArtworkController implements RefreshableRegistry.Refreshable {
    @FXML
    private TableView<Artwork> artworkTable;
    @FXML
    private TableColumn<Artwork, String> titleColumn;
    @FXML
    private TableColumn<Artwork, String> artworkIdColumn;
    @FXML
    private TableColumn<Artwork, String> typeColumn;
    @FXML
    private TableColumn<Artwork, String> priceColumn;
    @FXML
    private TableColumn<Artwork, String> statusColumn;
    @FXML
    private TableColumn<Artwork, String> artistColumn;
    @FXML
    private TableColumn<Artwork, String> artistIdColumn;
    @FXML
    private TableColumn<Artwork, String> galleryIdColumn;
    @FXML
    private TableColumn<Artwork, String> galleryColumn;
    @FXML
    private TextField typeFilterField;
    @FXML
    private ComboBox<String> priceComparisonBox;
    @FXML
    private TextField priceFilterField;

    private final ArtworkService artworkService = ServiceProvider.getArtworkService();

    @FXML
    public void initialize() {
        artworkTable.setEditable(true);
        artworkTable.getSelectionModel().setCellSelectionEnabled(true);
        artworkIdColumn.setCellValueFactory(cellData -> new SimpleStringProperty(
            cellData.getValue() != null && cellData.getValue().getArtworkId() != null
                ? String.valueOf(cellData.getValue().getArtworkId())
                : ""));
        artworkIdColumn.setCellFactory(TextFieldTableCell.forTableColumn());
        artworkIdColumn.setOnEditCommit(event -> event.getRowValue().setArtworkId(parseLongOrNull(event.getNewValue())));
        titleColumn.setCellValueFactory(new PropertyValueFactory<>("title"));
        titleColumn.setCellFactory(TextFieldTableCell.forTableColumn());
        titleColumn.setOnEditCommit(event -> event.getRowValue().setTitle(event.getNewValue()));

        typeColumn.setCellValueFactory(new PropertyValueFactory<>("type"));
        typeColumn.setCellFactory(TextFieldTableCell.forTableColumn());
        typeColumn.setOnEditCommit(event -> event.getRowValue().setType(event.getNewValue()));

        priceColumn.setCellValueFactory(cellData -> new SimpleStringProperty(String.valueOf(cellData.getValue().getPrice())));
        priceColumn.setCellFactory(TextFieldTableCell.forTableColumn());
        priceColumn.setOnEditCommit(event -> event.getRowValue().setPrice(parseDouble(event.getNewValue())));

        statusColumn.setCellValueFactory(cellData -> new SimpleStringProperty(
            cellData.getValue().getStatus() != null ? cellData.getValue().getStatus().name() : ""));
        statusColumn.setCellFactory(TextFieldTableCell.forTableColumn());
        statusColumn.setOnEditCommit(event -> event.getRowValue().setStatus(
                event.getNewValue() == null || event.getNewValue().isBlank()
                        ? null
                        : Artwork.Status.valueOf(event.getNewValue().trim().toUpperCase())));

        artistColumn.setCellValueFactory(cellData -> new SimpleStringProperty(
                cellData.getValue().getArtist() != null ? cellData.getValue().getArtist().getName() : "Unknown"));
        artistColumn.setCellFactory(TextFieldTableCell.forTableColumn());
        artistColumn.setOnEditCommit(event -> {
            Artwork artwork = event.getRowValue();
            Artist artist = artwork.getArtist() != null ? artwork.getArtist() : new Artist();
            artist.setName(event.getNewValue());
            artwork.setArtist(artist);
        });

        galleryColumn.setCellValueFactory(cellData -> new SimpleStringProperty(
            cellData.getValue().getGallery() != null ? cellData.getValue().getGallery().getName() : ""));
        galleryColumn.setCellFactory(TextFieldTableCell.forTableColumn());
        galleryColumn.setOnEditCommit(event -> {
            Artwork artwork = event.getRowValue();
            Gallery gallery = artwork.getGallery() != null ? artwork.getGallery() : new Gallery();
            gallery.setName(event.getNewValue());
            artwork.setGallery(gallery);
        });

        artistIdColumn.setCellValueFactory(cellData -> new SimpleStringProperty(
            cellData.getValue() != null && cellData.getValue().getArtistId() != null
                ? String.valueOf(cellData.getValue().getArtistId())
                : ""));
        artistIdColumn.setCellFactory(TextFieldTableCell.forTableColumn());
        artistIdColumn.setOnEditCommit(event -> event.getRowValue().setArtistId(parseLongOrNull(event.getNewValue())));
        galleryIdColumn.setCellValueFactory(cellData -> new SimpleStringProperty(
            cellData.getValue() != null && cellData.getValue().getGalleryId() != null
                ? String.valueOf(cellData.getValue().getGalleryId())
                : ""));
        galleryIdColumn.setCellFactory(TextFieldTableCell.forTableColumn());
        galleryIdColumn.setOnEditCommit(event -> event.getRowValue().setGalleryId(parseLongOrNull(event.getNewValue())));

        artworkTable.setItems(FXCollections.observableArrayList(artworkService.getAllArtworks()));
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
    private void handleFilter() {
        applyFilters();
    }

    @FXML
    @SuppressWarnings("unused")
    private void handleClearFilters() {
        typeFilterField.clear();
        priceComparisonBox.getSelectionModel().select("=");
        priceFilterField.clear();
        applyFilters();
    }

    @FXML
    @SuppressWarnings("unused")
    private void handleValidate() {
        artworkTable.edit(-1, null);
        Artwork selected = artworkTable.getSelectionModel().getSelectedItem();
        if (selected == null || isBlank(selected.getTitle())) {
            showAlert(Alert.AlertType.WARNING, "Select a row and fill in the artwork title first.");
            return;
        }

        if (artworkService.getArtworkByTitle(selected.getTitle()).isPresent()) {
            artworkService.updateArtwork(selected);
            showAlert(Alert.AlertType.INFORMATION, "Artwork updated.");
        } else {
            artworkService.createArtwork(selected);
            showAlert(Alert.AlertType.INFORMATION, "Artwork created.");
        }

        RefreshableRegistry.refreshAll();
    }

    @FXML
    @SuppressWarnings("unused")
    private void handleDelete() {
        Artwork selected = artworkTable.getSelectionModel().getSelectedItem();
        if (selected == null || isBlank(selected.getTitle())) {
            showAlert(Alert.AlertType.WARNING, "Select a row to delete.");
            return;
        }

        artworkService.deleteArtwork(selected.getTitle());
        showAlert(Alert.AlertType.INFORMATION, "Artwork deleted.");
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
        List<Artwork> artworks = artworkService.getAllArtworks().stream()
                .filter(artwork -> matchesText(artwork.getType(), typeFilterField.getText()))
                .filter(artwork -> matchesNumber(artwork.getPrice(), priceComparisonBox.getValue(), priceFilterField.getText()))
                .collect(Collectors.toList());

        ObservableList<Artwork> display = FXCollections.observableArrayList(artworks);
        display.add(new Artwork());
        artworkTable.setItems(display);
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
