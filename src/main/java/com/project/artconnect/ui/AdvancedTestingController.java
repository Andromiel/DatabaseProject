package com.project.artconnect.ui;

import com.project.artconnect.util.ConnectionManager;
import com.project.artconnect.util.ConnectionManager.UserRole;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TextField;
import javafx.scene.control.TextArea;
import javafx.scene.layout.FlowPane;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

public class AdvancedTestingController {
    @FXML
    private ComboBox<String> testSelectorOne;
    @FXML
    private ComboBox<String> testSelectorTwo;
    @FXML
    private ComboBox<String> testSelectorThree;
    @FXML
    private ComboBox<String> testSelectorFour;
    @FXML
    private ComboBox<String> testSelectorFive;
    @FXML
    private FlowPane functionParamsPane;
    @FXML
    private FlowPane procedureParamsPane;
    @FXML
    private TextArea outputArea;

    private final List<TextField> functionParamFields = new ArrayList<>();
    private List<FunctionParam> currentFunctionParams = new ArrayList<>();
    private final List<TextField> procedureParamFields = new ArrayList<>();
    private List<ProcedureParam> currentProcedureParams = new ArrayList<>();

    @FXML
    public void initialize() {
        try {
            testSelectorOne.setItems(FXCollections.observableArrayList(loadViews()));
            testSelectorTwo.setItems(FXCollections.observableArrayList(loadFunctions()));
            testSelectorThree.setItems(FXCollections.observableArrayList(loadProcedures()));
            testSelectorFour.setItems(FXCollections.observableArrayList(loadTriggers()));
            testSelectorFive.setItems(FXCollections.observableArrayList(loadRoles()));
            testSelectorTwo.valueProperty().addListener((obs, oldValue, newValue) -> renderFunctionParams(newValue));
            testSelectorThree.valueProperty().addListener((obs, oldValue, newValue) -> renderProcedureParams(newValue));
        } catch (SQLException e) {
            appendOutput("Error loading metadata: " + e.getMessage());
        }
    }

    @FXML
    @SuppressWarnings("unused")
    private void handleTestOne() {
        String viewName = testSelectorOne.getValue();
        if (viewName == null || viewName.isBlank()) {
            appendOutput("Select a view before testing.");
            return;
        }

        String sql = "SELECT * FROM " + quoteIdentifier(viewName);
        try (Connection conn = ConnectionManager.getConnection(UserRole.ADMIN);
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            appendOutput(formatResultSet(rs, 50));
        } catch (SQLException e) {
            appendOutput("Error executing view: " + e.getMessage());
        }
    }

    @FXML
    @SuppressWarnings("unused")
    private void handleTestTwo() {
        String functionName = testSelectorTwo.getValue();
        if (functionName == null || functionName.isBlank()) {
            appendOutput("Select a function before testing.");
            return;
        }

        String placeholders = buildPlaceholders(functionParamFields.size());
        String sql = "SELECT " + quoteIdentifier(functionName) + "(" + placeholders + ") AS result";

        try (Connection conn = ConnectionManager.getConnection(UserRole.ADMIN);
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            for (int i = 0; i < functionParamFields.size(); i++) {
                String value = functionParamFields.get(i).getText();
                if (value == null || value.isBlank()) {
                    stmt.setNull(i + 1, Types.VARCHAR);
                } else {
                    stmt.setString(i + 1, value.trim());
                }
            }

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    appendOutput("Function result: " + rs.getString("result"));
                } else {
                    appendOutput("Function returned no result.");
                }
            }
        } catch (SQLException e) {
            appendOutput("Error executing function: " + e.getMessage());
        }
    }

    @FXML
    @SuppressWarnings("unused")
    private void handleTestThree() {
        String procedureName = testSelectorThree.getValue();
        if (procedureName == null || procedureName.isBlank()) {
            appendOutput("Select a procedure before testing.");
            return;
        }

        String placeholders = buildPlaceholders(procedureParamFields.size());
        String sql = "CALL " + quoteIdentifier(procedureName) + "(" + placeholders + ")";

        try (Connection conn = ConnectionManager.getConnection(UserRole.ADMIN);
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            for (int i = 0; i < procedureParamFields.size(); i++) {
                String value = procedureParamFields.get(i).getText();
                if (value == null || value.isBlank()) {
                    stmt.setNull(i + 1, Types.VARCHAR);
                } else {
                    stmt.setString(i + 1, value.trim());
                }
            }

            boolean hasResults = stmt.execute();
            if (hasResults) {
                try (ResultSet rs = stmt.getResultSet()) {
                    if (rs != null && rs.next()) {
                        appendOutput("Procedure executed successfully.");
                    } else {
                        appendOutput("Procedure executed successfully (no result set). ");
                    }
                }
            } else {
                appendOutput("Procedure executed successfully.");
            }
        } catch (SQLException e) {
            appendOutput("Error executing procedure: " + e.getMessage());
        }
    }

    @FXML
    @SuppressWarnings("unused")
    private void handleTestFour() {
        appendOutput("Test 4 triggered: " + testSelectorFour.getValue());
    }

    @FXML
    @SuppressWarnings("unused")
    private void handleTestFive() {
        appendOutput("Test 5 triggered: " + testSelectorFive.getValue());
    }

    private void appendOutput(String message) {
        if (outputArea.getText() == null || outputArea.getText().isBlank()) {
            outputArea.setText(message);
        } else {
            outputArea.appendText("\n" + message);
        }
    }

    private List<String> loadViews() throws SQLException {
        String sql = "SELECT TABLE_NAME FROM INFORMATION_SCHEMA.VIEWS WHERE TABLE_SCHEMA = DATABASE() ORDER BY TABLE_NAME";
        return loadList(sql, "TABLE_NAME");
    }

    private List<String> loadFunctions() throws SQLException {
        String sql = "SHOW FUNCTION STATUS WHERE Db = DATABASE()";
        return loadList(sql, "Name");
    }

    private List<String> loadProcedures() throws SQLException {
        String sql = "SHOW PROCEDURE STATUS WHERE Db = DATABASE()";
        return loadList(sql, "Name");
    }

    private List<String> loadTriggers() throws SQLException {
        String sql = "SELECT TRIGGER_NAME FROM INFORMATION_SCHEMA.TRIGGERS " +
                "WHERE TRIGGER_SCHEMA = DATABASE() ORDER BY TRIGGER_NAME";
        return loadList(sql, "TRIGGER_NAME");
    }

    private List<String> loadRoles() throws SQLException {
        String sql = "SELECT user AS role_name " +
"FROM mysql.user "+
"WHERE host = '%' "+
  "AND NOT LENGTH(authentication_string);";
        return loadList(sql, "role_name");
    }

    private void renderFunctionParams(String functionName) {
        functionParamsPane.getChildren().clear();
        functionParamFields.clear();
        currentFunctionParams = new ArrayList<>();

        if (functionName == null || functionName.isBlank()) {
            return;
        }

        try {
            currentFunctionParams = loadFunctionParams(functionName);
            for (FunctionParam param : currentFunctionParams) {
                TextField field = new TextField();
                field.setPromptText(param.getDisplayName());
                field.setPrefWidth(140.0);
                functionParamsPane.getChildren().add(field);
                functionParamFields.add(field);
            }
        } catch (SQLException e) {
            appendOutput("Error loading function params: " + e.getMessage());
        }
    }

    private void renderProcedureParams(String procedureName) {
        procedureParamsPane.getChildren().clear();
        procedureParamFields.clear();
        currentProcedureParams = new ArrayList<>();

        if (procedureName == null || procedureName.isBlank()) {
            return;
        }

        try {
            currentProcedureParams = loadProcedureParams(procedureName);
            for (ProcedureParam param : currentProcedureParams) {
                TextField field = new TextField();
                field.setPromptText(param.getDisplayName());
                field.setPrefWidth(140.0);
                procedureParamsPane.getChildren().add(field);
                procedureParamFields.add(field);
            }
        } catch (SQLException e) {
            appendOutput("Error loading procedure params: " + e.getMessage());
        }
    }

    private List<FunctionParam> loadFunctionParams(String functionName) throws SQLException {
        String sql = "SELECT ORDINAL_POSITION, PARAMETER_NAME, DATA_TYPE, PARAMETER_MODE " +
                "FROM INFORMATION_SCHEMA.PARAMETERS " +
                "WHERE SPECIFIC_SCHEMA = DATABASE() " +
                "AND SPECIFIC_NAME = ? " +
                "AND ROUTINE_TYPE = 'FUNCTION' " +
                "AND PARAMETER_MODE IN ('IN', 'INOUT') " +
                "ORDER BY ORDINAL_POSITION";

        List<FunctionParam> params = new ArrayList<>();
        try (Connection conn = ConnectionManager.getConnection(UserRole.ADMIN);
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, functionName);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    int position = rs.getInt("ORDINAL_POSITION");
                    String name = rs.getString("PARAMETER_NAME");
                    String type = rs.getString("DATA_TYPE");
                    params.add(new FunctionParam(position, name, type));
                }
            }
        }
        return params;
    }

    private List<ProcedureParam> loadProcedureParams(String procedureName) throws SQLException {
        String sql = "SELECT ORDINAL_POSITION, PARAMETER_NAME, DATA_TYPE, PARAMETER_MODE " +
                "FROM INFORMATION_SCHEMA.PARAMETERS " +
                "WHERE SPECIFIC_SCHEMA = DATABASE() " +
                "AND SPECIFIC_NAME = ? " +
                "AND ROUTINE_TYPE = 'PROCEDURE' " +
                "AND PARAMETER_MODE IN ('IN', 'INOUT') " +
                "ORDER BY ORDINAL_POSITION";

        List<ProcedureParam> params = new ArrayList<>();
        try (Connection conn = ConnectionManager.getConnection(UserRole.ADMIN);
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, procedureName);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    int position = rs.getInt("ORDINAL_POSITION");
                    String name = rs.getString("PARAMETER_NAME");
                    String type = rs.getString("DATA_TYPE");
                    params.add(new ProcedureParam(position, name, type));
                }
            }
        }
        return params;
    }

    private String buildPlaceholders(int count) {
        if (count <= 0) {
            return "";
        }
        return String.join(",", java.util.Collections.nCopies(count, "?"));
    }

    private String quoteIdentifier(String name) {
        return "`" + name.replace("`", "``") + "`";
    }

    private List<String> loadList(String sql, String column) throws SQLException {
        List<String> items = new ArrayList<>();
        try (Connection conn = ConnectionManager.getConnection(UserRole.ADMIN);
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                String value = rs.getString(column);
                if (value != null) {
                    items.add(value);
                }
            }
        }
        return items;
    }

    private static class FunctionParam {
        private final int position;
        private final String name;
        private final String type;

        private FunctionParam(int position, String name, String type) {
            this.position = position;
            this.name = name;
            this.type = type;
        }

        private String getDisplayName() {
            String safeName = (name == null || name.isBlank()) ? "param" + position : name;
            if (type == null || type.isBlank()) {
                return safeName;
            }
            return safeName + " (" + type + ")";
        }
    }

    private String formatResultSet(ResultSet rs, int maxRows) throws SQLException {
        StringBuilder builder = new StringBuilder();
        var meta = rs.getMetaData();
        int columnCount = meta.getColumnCount();

        for (int i = 1; i <= columnCount; i++) {
            builder.append(meta.getColumnLabel(i));
            if (i < columnCount) {
                builder.append(" | ");
            }
        }
        builder.append("\n");

        int rowCount = 0;
        while (rs.next() && rowCount < maxRows) {
            for (int i = 1; i <= columnCount; i++) {
                String value = rs.getString(i);
                builder.append(value != null ? value : "NULL");
                if (i < columnCount) {
                    builder.append(" | ");
                }
            }
            builder.append("\n");
            rowCount++;
        }

        if (rowCount == 0) {
            return "View returned no rows.";
        }
        if (rs.next()) {
            builder.append("... (truncated)");
        }

        return builder.toString().trim();
    }

    private static class ProcedureParam {
        private final int position;
        private final String name;
        private final String type;

        private ProcedureParam(int position, String name, String type) {
            this.position = position;
            this.name = name;
            this.type = type;
        }

        private String getDisplayName() {
            String safeName = (name == null || name.isBlank()) ? "param" + position : name;
            if (type == null || type.isBlank()) {
                return safeName;
            }
            return safeName + " (" + type + ")";
        }
    }
}
