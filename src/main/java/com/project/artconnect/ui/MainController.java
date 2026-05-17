package com.project.artconnect.ui;

import com.project.artconnect.util.ConnectionManager;
import com.project.artconnect.util.UserSwitcher;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.control.TextField;
import javafx.application.Platform;
import java.sql.SQLException;

public class MainController {
    @FXML
    @SuppressWarnings("unused")
    private TabPane mainTabPane;
    
    @FXML
    private TextField userSwitchField;
    
    @FXML
    @SuppressWarnings("unused")
    private Button switchButton;
    
    @FXML
    @SuppressWarnings("unused")
    private Label currentUserLabel;
    @FXML
    private Tab advancedTestingTab;
    private int advancedTestingTabIndex = -1;

    @FXML
    public void initialize() {
        // Set initial role display
        updateUserDisplay();
        if (mainTabPane != null && advancedTestingTab != null) {
            advancedTestingTabIndex = mainTabPane.getTabs().indexOf(advancedTestingTab);
        }
        updateAdvancedTestingVisibility();
    }

    @FXML
    @SuppressWarnings("unused")
    private void handleUserSwitch() {
        String input = userSwitchField.getText().trim();
        
        if (input.isEmpty()) {
            showError("Please enter a user ID or 'admin'");
            return;
        }
        
        try {
            if (input.equalsIgnoreCase("admin")) {
                // Switch to admin role directly
                UserSwitcher.switchToAdmin();
                updateUserDisplay();
                updateAdvancedTestingVisibility();
                RefreshableRegistry.refreshAll();
                userSwitchField.clear();
                showSuccess("Switched to Administrator role");
            } else {
                // Try to parse as user ID
                try {
                    long userId = Long.parseLong(input);
                    ConnectionManager.UserRole role = UserSwitcher.switchToUserId(userId);
                    
                    if (role != null) {
                        updateUserDisplay();
                        updateAdvancedTestingVisibility();
                        RefreshableRegistry.refreshAll();
                        userSwitchField.clear();
                        showSuccess("Switched to User " + userId + " (" + UserSwitcher.getCurrentRoleDisplayName() + ")");
                    } else {
                        showError("User with ID " + userId + " not found in database");
                    }
                } catch (NumberFormatException e) {
                    showError("Invalid input. Please enter a user ID (number) or 'admin'");
                }
            }
        } catch (SQLException | RuntimeException e) {
            showError("Error switching user: " + e.getMessage());
        }
    }
    
    /**
     * Update the current user display label.
     */
    private void updateUserDisplay() {
        String displayName = UserSwitcher.getCurrentRoleDisplayName();
        currentUserLabel.setText("Current: " + displayName);
    }

    private void updateAdvancedTestingVisibility() {
        if (advancedTestingTab == null) {
            return;
        }
        boolean isAdmin = ConnectionManager.getUserRole() == ConnectionManager.UserRole.ADMIN;
        if (mainTabPane == null) {
            advancedTestingTab.setDisable(!isAdmin);
            return;
        }

        if (isAdmin) {
            if (!mainTabPane.getTabs().contains(advancedTestingTab)) {
                int insertIndex = advancedTestingTabIndex >= 0 ? advancedTestingTabIndex : mainTabPane.getTabs().size();
                insertIndex = Math.min(insertIndex, mainTabPane.getTabs().size());
                mainTabPane.getTabs().add(insertIndex, advancedTestingTab);
            }
        } else {
            mainTabPane.getTabs().remove(advancedTestingTab);
        }
    }
    
    /**
     * Show error alert dialog.
     */
    private void showError(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Error");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
    
    /**
     * Show success alert dialog.
     */
    private void showSuccess(String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Success");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    @FXML
    @SuppressWarnings("unused")
    private void handleExit() {
        Platform.exit();
    }
}
