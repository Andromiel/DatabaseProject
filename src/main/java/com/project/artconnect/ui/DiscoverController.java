package com.project.artconnect.ui;

import com.project.artconnect.model.Exhibition;
import com.project.artconnect.model.Workshop;
import com.project.artconnect.service.ExhibitionService;
import com.project.artconnect.service.WorkshopService;
import com.project.artconnect.util.ConnectionManager;
import com.project.artconnect.util.ServiceProvider;
import com.project.artconnect.model.AppUser;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;
import javafx.scene.layout.*;
import javafx.geometry.Insets;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;

public class DiscoverController implements RefreshableRegistry.Refreshable {
    @FXML
    private FlowPane discoverPane;
    @FXML
    private TextField themeFilterField;
    @FXML
    private ComboBox<String> priceComparisonBox;
    @FXML
    private TextField priceFilterField;
    @FXML
    private ListView<String> bookingsList;

    private final ExhibitionService exhibitionService = ServiceProvider.getExhibitionService();
    private final WorkshopService workshopService = ServiceProvider.getWorkshopService();
    private static final DateTimeFormatter BOOKING_DATE_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    @FXML
    public void initialize() {
        priceComparisonBox.setItems(FXCollections.observableArrayList("=", ">", ">=", "<", "<="));
        priceComparisonBox.getSelectionModel().select("=");
        RefreshableRegistry.register(this);
        refreshCards();
    }
    
    @Override
    public void refresh() {
        refreshCards();
    }

    @FXML
    @SuppressWarnings("unused")
    private void handleFilter() {
        refreshCards();
    }

    @FXML
    @SuppressWarnings("unused")
    private void handleClearFilters() {
        themeFilterField.clear();
        priceComparisonBox.getSelectionModel().select("=");
        priceFilterField.clear();
        refreshCards();
    }
    
    private void refreshCards() {
        discoverPane.getChildren().clear();
        filterExhibitions().stream().limit(3).forEach(this::addExhibitionCard);
        filterWorkshops().stream().limit(3).forEach(this::addWorkshopCard);
        refreshBookingsList();
    }

    private void refreshBookingsList() {
        if (bookingsList == null) {
            return;
        }

        Long currentUserId = ConnectionManager.getCurrentUserId();
        if (currentUserId == null) {
            bookingsList.setItems(FXCollections.observableArrayList("Switch to a user to view workshop bookings."));
            return;
        }

        AppUser member = new AppUser();
        member.setUserId(currentUserId);
        List<String> bookingItems = workshopService.getBookingsByMember(member).stream()
                .map(this::formatBooking)
                .collect(Collectors.toList());

        if (bookingItems.isEmpty()) {
            bookingItems = List.of("No bookings yet for user #" + currentUserId + ".");
        }

        ObservableList<String> items = FXCollections.observableArrayList(bookingItems);
        bookingsList.setItems(items);
    }

    private String formatBooking(com.project.artconnect.model.Booking booking) {
        String title = booking.getWorkshop() != null ? booking.getWorkshop().getTitle() : "Unknown workshop";
        String date = booking.getBookingDate() != null ? booking.getBookingDate().format(BOOKING_DATE_FORMAT) : "unknown date";
        String status = booking.getPaymentStatus() != null ? booking.getPaymentStatus() : "UNKNOWN";
        return title + " | booked " + date + " | status: " + status;
    }

    private List<Exhibition> filterExhibitions() {
        return exhibitionService.getAllExhibitions().stream()
                .filter(exhibition -> themeFilterField.getText() == null || themeFilterField.getText().isBlank()
                        || (exhibition.getTheme() != null && exhibition.getTheme().toLowerCase().contains(themeFilterField.getText().toLowerCase())))
                .collect(Collectors.toList());
    }

    private List<Workshop> filterWorkshops() {
        return workshopService.getAllWorkshops().stream()
                .filter(workshop -> matchesNumber(workshop.getPrice(), priceComparisonBox.getValue(), priceFilterField.getText()))
                .collect(Collectors.toList());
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

    private void addExhibitionCard(Exhibition e) {
        VBox card = new VBox(5);
        card.setPadding(new Insets(10));
        card.setStyle(
                "-fx-background-color: #e3f2fd; -fx-border-color: #2196f3; -fx-border-radius: 5; -fx-background-radius: 5;");
        card.setPrefWidth(250);
        card.getChildren().addAll(
                new Label("FEATURED EXHIBITION"),
                new Label(e.getTitle()) {
                    {
                        setStyle("-fx-font-weight: bold;");
                    }
                },
                new Label("Theme: " + e.getTheme()),
                new Label("Gallery: " + (e.getGallery() != null ? e.getGallery().getName() : "Unknown")));
        discoverPane.getChildren().add(card);
    }

    private void addWorkshopCard(Workshop w) {
        VBox card = new VBox(5);
        card.setPadding(new Insets(10));
        card.setStyle(
                "-fx-background-color: #f1f8e9; -fx-border-color: #4caf50; -fx-border-radius: 5; -fx-background-radius: 5;");
        card.setPrefWidth(250);
        card.getChildren().addAll(
                new Label("UPCOMING WORKSHOP"),
                new Label(w.getTitle()) {
                    {
                        setStyle("-fx-font-weight: bold;");
                    }
                },
                new Label("Instructor: " + (w.getInstructor() != null ? w.getInstructor().getName() : "Unknown")),
                new Label("Price: $" + w.getPrice()));

        if (ConnectionManager.getUserRole() != ConnectionManager.UserRole.ADMIN) {
            Button bookButton = new Button("Book workshop");
            bookButton.setMaxWidth(Double.MAX_VALUE);
            bookButton.setOnAction(event -> handleBookWorkshop(w));
            card.getChildren().add(bookButton);
        }

        discoverPane.getChildren().add(card);
    }

    private void handleBookWorkshop(Workshop workshop) {
        Long currentUserId = ConnectionManager.getCurrentUserId();
        if (currentUserId == null) {
            showAlert(Alert.AlertType.WARNING, "Please switch to a user before booking a workshop.");
            return;
        }

        try {
            AppUser member = new AppUser();
            member.setUserId(currentUserId);
            workshopService.bookWorkshop(workshop, member);

            showAlert(Alert.AlertType.INFORMATION, "Workshop booked for user #" + currentUserId + ".");
            refreshCards();
        } catch (RuntimeException e) {
            showAlert(Alert.AlertType.ERROR, e.getMessage());
        }
    }

    private void showAlert(Alert.AlertType type, String message) {
        Alert alert = new Alert(type);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
