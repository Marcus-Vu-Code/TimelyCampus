package s25.cs151.application.controller;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Stage;
import s25.cs151.application.model.DatabaseConnector;
import s25.cs151.application.model.OfficeHoursSchedule;
import s25.cs151.application.model.Searchable;

import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;


public class EditScheduleController implements Searchable {
    @FXML private TextField searchField;
    @FXML private TableView<OfficeHoursSchedule> searchResultsTable;
    @FXML private Label noMatchLabel;
    @FXML private TableColumn<OfficeHoursSchedule, String> studentNameColumn;
    @FXML private TableColumn<OfficeHoursSchedule, String> dateColumn;
    @FXML private TableColumn<OfficeHoursSchedule, String> timeSlotColumn;
    @FXML private TableColumn<OfficeHoursSchedule, String> courseColumn;
    @FXML private TableColumn<OfficeHoursSchedule, String> reasonColumn;
    @FXML private TableColumn<OfficeHoursSchedule, String> commentColumn;

    @FXML
    @Override
    public void initialize() {
        studentNameColumn.setCellValueFactory(new PropertyValueFactory<>("studentName"));
        dateColumn.setCellValueFactory(new PropertyValueFactory<>("scheduleDate"));
        timeSlotColumn.setCellValueFactory(new PropertyValueFactory<>("timeSlot"));
        courseColumn.setCellValueFactory(new PropertyValueFactory<>("course"));
        reasonColumn.setCellValueFactory(new PropertyValueFactory<>("reason"));
        commentColumn.setCellValueFactory(new PropertyValueFactory<>("comment"));

        loadAllSchedules();
    }

    private void loadAllSchedules() {
        List<OfficeHoursSchedule> schedules = new ArrayList<>();
        String sql = "SELECT * FROM officeHoursSchedule ORDER BY scheduleDate DESC, timeSlot DESC";

        try (Connection conn = DatabaseConnector.connect();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                schedules.add(new OfficeHoursSchedule(
                        rs.getString("studentName"),
                        rs.getString("scheduleDate"),
                        rs.getString("timeSlot"),
                        rs.getString("course"),
                        rs.getString("reason"),
                        rs.getString("comment")
                ));
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        searchResultsTable.getItems().setAll(schedules);
        noMatchLabel.setVisible(schedules.isEmpty());
    }

    // In EditScheduleController.java
    public void refreshTableData() {
        initialize();
        // If there was a search query, reapply it
        String currentSearch = searchField.getText();
        if (currentSearch != null && !currentSearch.isEmpty()) {
            search(currentSearch);
        }
    }

    @FXML
    @Override
    public void search(String query) {
        String input = query.toLowerCase().trim();
        List<OfficeHoursSchedule> results = new ArrayList<>();

        String sql = "SELECT * FROM officeHoursSchedule WHERE LOWER(studentName) " +
                "LIKE ? ORDER BY scheduleDate DESC, timeSlot DESC";

        try (Connection conn = DatabaseConnector.connect();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, "%" + input + "%");

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    results.add(new OfficeHoursSchedule(
                            rs.getString("studentName"),
                            rs.getString("scheduleDate"),
                            rs.getString("timeSlot"),
                            rs.getString("course"),
                            rs.getString("reason"),
                            rs.getString("comment")
                    ));
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        searchResultsTable.getItems().setAll(results);

        // If results is empty, show "no match" message
        if (results.isEmpty()) {
            noMatchLabel.setVisible(true);
        } else {
            noMatchLabel.setVisible(false);
        }
    }

    @FXML
    private void onSearchButtonClick() {
        String query = searchField.getText();
        search(query); // Use the search method from the Searchable interface
    }

    @FXML
    private void onEditButtonClick() {
        OfficeHoursSchedule selectedSchedule = searchResultsTable.getSelectionModel().getSelectedItem();

        if (selectedSchedule == null) {
            Alert alert = new Alert(Alert.AlertType.WARNING);
            alert.setContentText("Please select an entry to edit.");
            alert.showAndWait();
            return;
        }

        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/s25/cs151/application/view/EditScheduleForm.fxml"));
            Parent root = loader.load();

            EditOfficeHoursController controller = loader.getController();
            controller.setParentController(this); // Pass this controller as parent
            controller.initialize(selectedSchedule);

            Stage stage = new Stage();
            stage.setTitle("Edit Office Hour Schedule");
            stage.setScene(new Scene(root));

            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setContentText("Error opening the edit form.");
            alert.showAndWait();
        }
    }
}
