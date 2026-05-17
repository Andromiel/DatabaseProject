package com.project.artconnect.ui;

import com.project.artconnect.model.AppUser;
import com.project.artconnect.service.CommunityService;
import com.project.artconnect.util.ServiceProvider;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Alert;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.control.cell.TextFieldTableCell;
import javafx.beans.property.SimpleStringProperty;
import java.util.List;
import java.util.stream.Collectors;

public class CommunityController implements RefreshableRegistry.Refreshable {
    @FXML
    private TableView<AppUser> memberTable;
    @FXML
    private TableColumn<AppUser, String> userIdColumn;
    @FXML
    private TableColumn<AppUser, String> firstNameColumn;
    @FXML
    private TableColumn<AppUser, String> lastNameColumn;
    @FXML
    private TableColumn<AppUser, String> typeColumn;
    @FXML
    private TableColumn<AppUser, String> communityIdColumn;
    @FXML
    private TextField typeFilterField;
    @FXML
    private ComboBox<String> userIdComparisonBox;
    @FXML
    private TextField userIdFilterField;

    private final CommunityService communityService = ServiceProvider.getCommunityService();

    @FXML
    public void initialize() {
        memberTable.setEditable(true);
        memberTable.getSelectionModel().setCellSelectionEnabled(true);
        userIdColumn.setCellValueFactory(cellData -> new SimpleStringProperty(
                cellData.getValue() != null && cellData.getValue().getUserId() != null
                        ? String.valueOf(cellData.getValue().getUserId())
                        : ""));
        userIdColumn.setCellFactory(TextFieldTableCell.forTableColumn());
        userIdColumn.setOnEditCommit(event -> {
            event.getRowValue().setUserId(event.getNewValue() == null || event.getNewValue().isBlank()
                    ? null
                    : Long.valueOf(event.getNewValue().trim()));
        });

        firstNameColumn.setCellValueFactory(new PropertyValueFactory<>("firstName"));
        firstNameColumn.setCellFactory(TextFieldTableCell.forTableColumn());
        firstNameColumn.setOnEditCommit(event -> event.getRowValue().setFirstName(event.getNewValue()));

        lastNameColumn.setCellValueFactory(new PropertyValueFactory<>("lastName"));
        lastNameColumn.setCellFactory(TextFieldTableCell.forTableColumn());
        lastNameColumn.setOnEditCommit(event -> event.getRowValue().setLastName(event.getNewValue()));

        typeColumn.setCellValueFactory(new PropertyValueFactory<>("type"));
        typeColumn.setCellFactory(TextFieldTableCell.forTableColumn());
        typeColumn.setOnEditCommit(event -> event.getRowValue().setType(event.getNewValue()));

        communityIdColumn.setCellValueFactory(cellData -> new SimpleStringProperty(
                cellData.getValue() != null && cellData.getValue().getCommunityId() != null
                        ? String.valueOf(cellData.getValue().getCommunityId())
                        : ""));
        communityIdColumn.setCellFactory(TextFieldTableCell.forTableColumn());
        communityIdColumn.setOnEditCommit(event -> {
            event.getRowValue().setCommunityId(event.getNewValue() == null || event.getNewValue().isBlank()
                    ? null
                    : Long.valueOf(event.getNewValue().trim()));
        });

        memberTable.setItems(FXCollections.observableArrayList(communityService.getAllMembers()));
        userIdComparisonBox.setItems(FXCollections.observableArrayList("=", ">", ">=", "<", "<="));
        userIdComparisonBox.getSelectionModel().select("=");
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
        memberTable.edit(-1, null);
        AppUser selected = memberTable.getSelectionModel().getSelectedItem();
        if (selected == null || (selected.getUserId() == null && selected.getCommunityId() == null
                && isBlank(selected.getFirstName()) && isBlank(selected.getLastName()))) {
            showAlert(Alert.AlertType.WARNING, "Select a row and fill in the user data first.");
            return;
        }

        if (selected.getCommunityId() != null) {
            communityService.updateMember(selected);
            showAlert(Alert.AlertType.INFORMATION, "Community member updated.");
        } else {
            communityService.createMember(selected);
            showAlert(Alert.AlertType.INFORMATION, "Community member created.");
        }

        RefreshableRegistry.refreshAll();
    }

    @FXML
    @SuppressWarnings("unused")
    private void handleDelete() {
        AppUser selected = memberTable.getSelectionModel().getSelectedItem();
        if (selected == null || selected.getUserId() == null) {
            showAlert(Alert.AlertType.WARNING, "Select a row with a user ID to delete.");
            return;
        }

        communityService.deleteMember(selected.getUserId());
        showAlert(Alert.AlertType.INFORMATION, "Community member deleted.");
        RefreshableRegistry.refreshAll();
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
        typeFilterField.clear();
        userIdComparisonBox.getSelectionModel().select("=");
        userIdFilterField.clear();
        applyFilters();
    }

    private void applyFilters() {
        List<AppUser> members = communityService.getAllMembers().stream()
                .filter(member -> matchesText(member.getType(), typeFilterField.getText()))
                .filter(member -> matchesNumber(member.getUserId(), userIdComparisonBox.getValue(), userIdFilterField.getText()))
                .collect(Collectors.toList());

        ObservableList<AppUser> display = FXCollections.observableArrayList(members);
        display.add(new AppUser());
        memberTable.setItems(display);
    }

    private boolean matchesText(String value, String query) {
        return query == null || query.isBlank() || (value != null && value.toLowerCase().contains(query.toLowerCase()));
    }

    private boolean matchesNumber(Long value, String operator, String targetText) {
        if (targetText == null || targetText.isBlank() || operator == null || operator.isBlank()) {
            return true;
        }
        if (value == null) {
            return false;
        }
        long target = Long.parseLong(targetText.trim());
        return switch (operator) {
            case ">" -> value > target;
            case ">=" -> value >= target;
            case "<" -> value < target;
            case "<=" -> value <= target;
            default -> value == target;
        };
    }
}
