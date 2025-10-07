package s25.cs151.application.controller;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import s25.cs151.application.model.Course;
import s25.cs151.application.model.DatabaseConnector;
import s25.cs151.application.model.OfficeHoursSchedule;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;


public class EditOfficeHoursController {

    @FXML private TextField studentNameField;
    @FXML private DatePicker scheduleDatePicker;
    @FXML private ComboBox<String> timeSlotScheduleComboBox;
    @FXML private ComboBox<String> courseScheduleComboBox;
    @FXML private TextArea reasonField;
    @FXML private TextArea commentField;
    @FXML private Button saveButton;

    private EditScheduleController parentController;

    // Setter for parent controller
    public void setParentController(EditScheduleController parentController) {
        this.parentController = parentController;
    }

    private OfficeHoursSchedule officeHoursSchedule;

    // Method to initialize the form with the selected OfficeHoursSchedule
    public void initialize(OfficeHoursSchedule schedule) {
        this.officeHoursSchedule = schedule;

        // Fetch time slots and courses from the database
        List<String> timeSlots = DatabaseConnector.getTimeSlots();
        List<Course> courses = DatabaseConnector.getCourses(); // Fetch courses from the database
        List<String> formattedCourses = courses.stream()
                .sorted((c1, c2) -> c2.getCourseCode().compareTo(c1.getCourseCode())) // Sort courses in descending order
                .map(course -> course.getCourseCode() + "-" + course.getSectionNumber()) // Format course code and section
                .collect(Collectors.toList());

        // Populate the fields with the data from the OfficeHoursSchedule
        studentNameField.setText(schedule.getStudentName());


        String dateString = schedule.getScheduleDate();// Convert the scheduleDate from String to LocalDate
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd"); // Assuming the date format is yyyy-MM-dd
        LocalDate scheduleDate = LocalDate.parse(dateString, formatter);
        scheduleDatePicker.setValue(scheduleDate); // Sets the value to the DatePicker

        // Populate time slots ComboBoxes
        timeSlotScheduleComboBox.getItems().addAll(timeSlots);
        timeSlotScheduleComboBox.setValue(schedule.getTimeSlot());


        //populate courses combobox
        courseScheduleComboBox.getItems().addAll(formattedCourses);

        // Set the course from the schedule if it exists in the list
        String selectedCourse = schedule.getCourse();
        if (formattedCourses.contains(selectedCourse)) {
            courseScheduleComboBox.setValue(selectedCourse);
        } else {
            courseScheduleComboBox.setValue(null); // Clear selection if the course is not in the list
        }


        // Set reason and comment fields
        reasonField.setText(schedule.getReason());
        commentField.setText(schedule.getComment());
    }

    @FXML
    private void onSaveButtonClick() {
        // Get updated values from the form fields
        String studentName = studentNameField.getText();
        String scheduleDate = scheduleDatePicker.getValue().toString();
        String timeSlot = timeSlotScheduleComboBox.getValue();
        String course = courseScheduleComboBox.getValue();
        String reason = reasonField.getText();
        String comment = commentField.getText();

        // SQL to update the schedule in the database
        String sql = "UPDATE officeHoursSchedule SET studentName = ?, scheduleDate = ?, timeSlot = ?, " +
                "course = ?, reason = ?, comment = ? WHERE studentName = ? AND scheduleDate = ? AND timeSlot = ?";

        try (Connection conn = DatabaseConnector.connect();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            // Parameters for the update
            stmt.setString(1, studentName);
            stmt.setString(2, scheduleDate);
            stmt.setString(3, timeSlot);
            stmt.setString(4, course);
            stmt.setString(5, reason);
            stmt.setString(6, comment);

            // Identifies the record to update based on the original officeHoursSchedule values
            stmt.setString(7, officeHoursSchedule.getStudentName());
            stmt.setString(8, officeHoursSchedule.getScheduleDate());
            stmt.setString(9, officeHoursSchedule.getTimeSlot());

            // Update
            stmt.executeUpdate();

            if (parentController != null) {
                parentController.refreshTableData(); // Call the public method
            }

            // Success message
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setContentText("Office hour schedule updated successfully.");
            alert.showAndWait();


        } catch (SQLException e) {
            e.printStackTrace();
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setContentText("Error while updating the schedule.");
            alert.showAndWait();
        }
    }

}
