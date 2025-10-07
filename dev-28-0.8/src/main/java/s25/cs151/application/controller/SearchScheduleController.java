package s25.cs151.application.controller;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import s25.cs151.application.model.OfficeHoursSchedule;
import s25.cs151.application.model.Searchable;
import s25.cs151.application.model.DatabaseConnector;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class SearchScheduleController implements Searchable {

    @FXML private TextField searchField;
    @FXML private TableView<OfficeHoursSchedule> searchResultsTable;
    @FXML private TableColumn<OfficeHoursSchedule, String> studentNameColumn;
    @FXML private TableColumn<OfficeHoursSchedule, String> dateColumn;
    @FXML private TableColumn<OfficeHoursSchedule, String> timeSlotColumn;
    @FXML private TableColumn<OfficeHoursSchedule, String> courseColumn;
    @FXML private TableColumn<OfficeHoursSchedule, String> reasonColumn;
    @FXML private TableColumn<OfficeHoursSchedule, String> commentColumn;
    @FXML private Label noMatchLabel;
    @FXML private Button deleteButton;

    @FXML
    @Override
    public void initialize() {
        // Set up table columns
        studentNameColumn.setCellValueFactory(new PropertyValueFactory<>("studentName"));
        dateColumn.setCellValueFactory(new PropertyValueFactory<>("scheduleDate"));
        timeSlotColumn.setCellValueFactory(new PropertyValueFactory<>("timeSlot"));
        courseColumn.setCellValueFactory(new PropertyValueFactory<>("course"));
        reasonColumn.setCellValueFactory(new PropertyValueFactory<>("reason"));
        commentColumn.setCellValueFactory(new PropertyValueFactory<>("comment"));

        // Load all schedules when the page opens
        loadAllSchedules();
        searchResultsTable.setColumnResizePolicy(TableView.UNCONSTRAINED_RESIZE_POLICY);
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

    @FXML
    private void onDeleteButtonClick() {
        // Get the selected item from the table
        OfficeHoursSchedule selectedSchedule = searchResultsTable.getSelectionModel().getSelectedItem();

        if (selectedSchedule == null) {
            // Show an alert if no item is selected
            Alert alert = new Alert(Alert.AlertType.WARNING);
            alert.setContentText("Please select an entry to delete.");
            alert.showAndWait();
            return;
        }

        // Confirm deletion
        Alert confirmationAlert = new Alert(Alert.AlertType.CONFIRMATION);
        confirmationAlert.setContentText("Are you sure you want to delete this schedule?" +
                "\nStudent Name: " + selectedSchedule.getStudentName() +
                "\nScheduled Date: " + selectedSchedule.getScheduleDate() +
                "\nTime Slot: " + selectedSchedule.getTimeSlot());
        confirmationAlert.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                // Delete the selected schedule from the database
                String sql = "DELETE FROM officeHoursSchedule WHERE studentName = ? AND scheduleDate = ? AND timeSlot = ?";

                try (Connection conn = DatabaseConnector.connect();
                     PreparedStatement stmt = conn.prepareStatement(sql)) {

                    stmt.setString(1, selectedSchedule.getStudentName());
                    stmt.setString(2, selectedSchedule.getScheduleDate());
                    stmt.setString(3, selectedSchedule.getTimeSlot());
                    stmt.executeUpdate();

                    // Remove the selected item from the table
                    searchResultsTable.getItems().remove(selectedSchedule);

                    // Show success message
                    Alert successAlert = new Alert(Alert.AlertType.INFORMATION);
                    successAlert.setContentText("Schedule deleted successfully!");
                    successAlert.showAndWait();

                } catch (SQLException e) {
                    e.printStackTrace();
                    Alert errorAlert = new Alert(Alert.AlertType.ERROR);
                    errorAlert.setContentText("An error occurred while deleting the schedule.");
                    errorAlert.showAndWait();
                }
            }
        });
    }

    /*
    * Search method as part of Searchable interface.
    * - danna
    */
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
}
