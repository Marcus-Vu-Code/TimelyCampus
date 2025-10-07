package s25.cs151.application.controller;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;
import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import javafx.scene.Parent;
import javafx.scene.control.cell.PropertyValueFactory;
import java.sql.ResultSet;
import java.time.format.DateTimeFormatter;
import java.util.stream.Collectors;

import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import s25.cs151.application.model.Course;
import s25.cs151.application.model.DatabaseConnector;
import s25.cs151.application.model.OfficeHours;
import s25.cs151.application.model.TimeSlot;

import java.time.LocalDate;



public class MainController {
    // home.fxml components
    @FXML private Button setSemButton;
    @FXML private Button viewSemButton;
    @FXML private Button defineCoursesButton;
    @FXML private Button defineTimeSlotsButton;
    @FXML private Button viewTimeSlotsButton;

    // semester.fxml components
    @FXML private ChoiceBox<String> semChoiceBox;
    @FXML private TextField yearTextField;
    @FXML private CheckBox monCheckBox;
    @FXML private CheckBox tuesCheckBox;
    @FXML private CheckBox wedCheckBox;
    @FXML private CheckBox thursCheckBox;
    @FXML private CheckBox friCheckBox;
    @FXML private Button saveButton;

    // courses.fxml components
    @FXML private TextField courseCodeField;
    @FXML private TextField courseNameField;
    @FXML private TextField sectionNumberField;
    @FXML private Button saveCourseButton;

    // timeslots.fxml components
    @FXML private ComboBox<String> fromHourComboBox;
    @FXML private ComboBox<String> toHourComboBox;
    @FXML private Button addTimeSlotButton;
    @FXML private TableView<TimeSlot> timeSlotsPreviewTable;
    @FXML private TableColumn<TimeSlot, String> fromHourPreviewColumn;
    @FXML private TableColumn<TimeSlot, String> toHourPreviewColumn;
    @FXML private Button saveTimeSlotsButton;

    // table.fxml components (for office hours)
    @FXML private TableView<OfficeHours> semOfficeHoursTable;
    @FXML private TableColumn<OfficeHours, String> semColumn;
    @FXML private TableColumn<OfficeHours, Integer> yearColumn;
    @FXML private TableColumn<OfficeHours, String> daysColumn;

    // timeslotstable.fxml components
    @FXML private TableView<TimeSlot> timeSlotsTable;
    @FXML private TableColumn<TimeSlot, String> fromHourColumn;
    @FXML private TableColumn<TimeSlot, String> toHourColumn;

    // courses.fxml components
    @FXML private TableView<Course> coursesTable;
    @FXML private TableColumn<Course, String> courseCodeColumn;
    @FXML private TableColumn<Course, String> courseNameColumn;
    @FXML private TableColumn<Course, String> sectionNumberColumn;

    // officeHoursSchedule.fxml components
    @FXML private TextField studentNameField;
    @FXML private TextArea reasonField;
    @FXML private TextArea commentField;



    // Temporary list for time slots
    private List<TimeSlot> tempTimeSlots = new ArrayList<>();
    private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("HH:mm");

    @FXML
    protected void onSetSemButtonClick() {
        try {
            FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource("/s25/cs151/application/view/semester.fxml"));
            Scene scene = new Scene(fxmlLoader.load(), 433, 343);
            MainController controller = fxmlLoader.getController();
            controller.semChoiceBox.getItems().addAll("Fall", "Spring", "Summer", "Winter");
            controller.semChoiceBox.setValue("Spring");
            Stage setSem = new Stage();
            setSem.setTitle("");
            setSem.setScene(scene);
            setSem.showAndWait();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @FXML
    protected void onSaveButtonClick() throws SQLException {
        String semester = semChoiceBox.getValue();
        String year = yearTextField.getText();
        List<String> days = new ArrayList<>();
        if (monCheckBox.isSelected()) days.add("Monday");
        if (tuesCheckBox.isSelected()) days.add("Tuesday");
        if (wedCheckBox.isSelected()) days.add("Wednesday");
        if (thursCheckBox.isSelected()) days.add("Thursday");
        if (friCheckBox.isSelected()) days.add("Friday");
        if (semester == null || year.isEmpty() || days.isEmpty()) {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setContentText("Please fill in all fields and select at least one day.");
            alert.showAndWait();
            return;
        }
        if (!year.matches("\\d{4}")) {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Invalid Year");
            alert.setHeaderText(null);
            alert.setContentText("Year must be a 4 digit number");
            alert.showAndWait();
            return;
        }
        String sql = "INSERT INTO semOfficeHours (semester, year, days) VALUES (?, ?, ?)";
        try (Connection connection = DatabaseConnector.connect();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, semester);
            statement.setString(2, year);
            statement.setString(3, String.join(",", days));
            statement.executeUpdate();
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("");
            alert.setHeaderText(null);
            alert.setContentText("Office hours saved successfully!");
            alert.showAndWait();
        } catch (SQLException e) {
            if (e.getMessage().contains("UNIQUE constraint failed")) {
                Alert alert = new Alert(Alert.AlertType.ERROR);
                alert.setTitle("Duplicate Entry");
                alert.setHeaderText(null);
                alert.setContentText("Office hours for selected semester and year already exists.");
                alert.showAndWait();
            } else {
                e.printStackTrace();
                Alert alert = new Alert(Alert.AlertType.ERROR);
                alert.setTitle("Database Error");
                alert.setHeaderText(null);
                alert.setContentText("An error occurred while saving office hours.");
                alert.showAndWait();
            }
        }
    }

    @FXML
    protected void onViewSemButtonClick() throws IOException {
        FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource("/s25/cs151/application/view/table.fxml"));
        Parent root = fxmlLoader.load();
        Stage stage = new Stage();
        stage.setTitle("Office Hours");
        stage.setScene(new Scene(root));
        stage.show();
        MainController controller = fxmlLoader.getController();
        controller.loadOfficeHours();
    }

    @FXML
    protected void onDefineCoursesButtonClick() {
        try {
            FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource("/s25/cs151/application/view/courses.fxml"));
            Scene scene = new Scene(fxmlLoader.load(), 433, 343);
            Stage stage = new Stage();
            stage.setTitle("");
            stage.setScene(scene);
            stage.showAndWait();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @FXML
    protected void onSaveCourseButtonClick() throws SQLException {
        String courseCode = courseCodeField.getText().trim();
        String courseName = courseNameField.getText().trim();
        String sectionNumber = sectionNumberField.getText().trim();

        if (courseCode.isEmpty() || courseName.isEmpty() || sectionNumber.isEmpty()) {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setContentText("Please fill in all fields.");
            alert.showAndWait();
            return;
        }

        String sql = "INSERT INTO courses (courseCode, courseName, sectionNumber) VALUES (?, ?, ?)";
        try (Connection connection = DatabaseConnector.connect();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, courseCode);
            statement.setString(2, courseName);
            statement.setString(3, sectionNumber);
            statement.executeUpdate();
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("");
            alert.setHeaderText(null);
            alert.setContentText("Course saved successfully!");
            alert.showAndWait();
        } catch (SQLException e) {
            if (e.getMessage().contains("UNIQUE constraint failed")) {
                Alert alert = new Alert(Alert.AlertType.ERROR);
                alert.setTitle("Duplicate Entry");
                alert.setHeaderText(null);
                alert.setContentText("This course (code, name, section) already exists.");
                alert.showAndWait();
            } else {
                e.printStackTrace();
                Alert alert = new Alert(Alert.AlertType.ERROR);
                alert.setTitle("Database Error");
                alert.setHeaderText(null);
                alert.setContentText("An error occurred while saving the course.");
                alert.showAndWait();
            }
        }
    }

    @FXML
    protected void onDefineTimeSlotsButtonClick() {
        try {
            FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource("/s25/cs151/application/view/timeslots.fxml"));
            Scene scene = new Scene(fxmlLoader.load(), 433, 343);
            Stage stage = new Stage();
            stage.setTitle("");
            stage.setScene(scene);
            MainController controller = fxmlLoader.getController();
            controller.initializeTimeComboBoxes();
            controller.initializeTimeSlotsPreviewTable();
            stage.showAndWait();
            tempTimeSlots.clear(); // Clear after closing
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @FXML
    protected void onAddTimeSlotButtonClick() {
        String fromHour = fromHourComboBox.getValue();
        String toHour = toHourComboBox.getValue();

        if (fromHour == null || toHour == null) {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setContentText("Please select both From Hour and To Hour.");
            alert.showAndWait();
            return;
        }

        TimeSlot newTimeSlot = new TimeSlot(fromHour, toHour);
        // Check for duplicates in tempTimeSlots
        for (TimeSlot slot : tempTimeSlots) {
            if (slot.getFromHour().equals(fromHour) && slot.getToHour().equals(toHour)) {
                Alert alert = new Alert(Alert.AlertType.ERROR);
                alert.setContentText("This time slot is already added.");
                alert.showAndWait();
                return;
            }
        }

        tempTimeSlots.add(newTimeSlot);
        timeSlotsPreviewTable.getItems().add(newTimeSlot);
        fromHourComboBox.setValue(null);
        toHourComboBox.setValue(null);
    }

    @FXML
    protected void onSaveTimeSlotsButtonClick() {
        if (tempTimeSlots.isEmpty()) {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setContentText("No time slots to save.");
            alert.showAndWait();
            return;
        }

        String sql = "INSERT INTO timeSlots (fromHour, toHour) VALUES (?, ?)";
        try (Connection connection = DatabaseConnector.connect();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            for (TimeSlot slot : tempTimeSlots) {
                statement.setString(1, slot.getFromHour());
                statement.setString(2, slot.getToHour());
                statement.addBatch();
            }
            statement.executeBatch();
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setContentText("Time slots saved successfully!");
            alert.showAndWait();
            tempTimeSlots.clear();
            timeSlotsPreviewTable.getItems().clear();
        } catch (SQLException e) {
            if (e.getMessage().contains("UNIQUE constraint failed")) {
                Alert alert = new Alert(Alert.AlertType.ERROR);
                alert.setContentText("Duplicate time slot detected in database.");
                alert.showAndWait();
            } else {
                e.printStackTrace();
                Alert alert = new Alert(Alert.AlertType.ERROR);
                alert.setContentText("Error saving time slots.");
                alert.showAndWait();
            }
        }
    }

    @FXML
    protected void onViewTimeSlotsButtonClick() {
        try {
            FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource("/s25/cs151/application/view/timeslotstable.fxml"));
            Scene scene = new Scene(fxmlLoader.load(), 433, 343);
            Stage stage = new Stage();
            stage.setTitle("Semester Time Slots");
            stage.setScene(scene);
            MainController controller = fxmlLoader.getController();
            controller.loadTimeSlots(); // Load time slots into the table
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void loadOfficeHours() {
        List<OfficeHours> officeHoursList = new ArrayList<>();
        String sql = "SELECT semester, year, days FROM semOfficeHours ORDER BY year DESC, " +
                "CASE semester " +
                "WHEN 'Winter' THEN 1 " +
                "WHEN 'Fall' THEN 2 " +
                "WHEN 'Summer' THEN 3 " +
                "WHEN 'Spring' THEN 4 " +
                "END ASC;";
        try (Connection connection = DatabaseConnector.connect();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) {
                String semester = resultSet.getString("semester");
                int year = resultSet.getInt("year");
                String days = resultSet.getString("days");
                officeHoursList.add(new OfficeHours(semester, year, days));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        semColumn.setCellValueFactory(new PropertyValueFactory<>("semester"));
        yearColumn.setCellValueFactory(new PropertyValueFactory<>("year"));
        daysColumn.setCellValueFactory(new PropertyValueFactory<>("days"));
        semOfficeHoursTable.getItems().setAll(officeHoursList);
    }

    private void initializeTimeComboBoxes() {
        List<String> timeOptions = new ArrayList<>();
        for (int hour = 0; hour < 24; hour++) {
            for (int minute = 0; minute < 60; minute += 15) {
                String time = String.format("%02d:%02d", hour, minute);
                timeOptions.add(time);
            }
        }
        fromHourComboBox.getItems().setAll(timeOptions);
        toHourComboBox.getItems().setAll(timeOptions);
    }

    private void initializeTimeSlotsPreviewTable() {
        fromHourPreviewColumn.setCellValueFactory(new PropertyValueFactory<>("fromHour"));
        toHourPreviewColumn.setCellValueFactory(new PropertyValueFactory<>("toHour"));
        timeSlotsPreviewTable.getItems().clear();
        timeSlotsPreviewTable.getItems().addAll(tempTimeSlots);
    }

    private void loadTimeSlots() {
        List<TimeSlot> timeSlots = new ArrayList<>();
        String sql = "SELECT fromHour, toHour FROM timeSlots ORDER BY fromHour ASC";

        try (Connection connection = DatabaseConnector.connect();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {

            while (resultSet.next()) {
                String fromHour = resultSet.getString("fromHour");
                String toHour = resultSet.getString("toHour");
                timeSlots.add(new TimeSlot(fromHour, toHour));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        fromHourColumn.setCellValueFactory(new PropertyValueFactory<>("fromHour"));
        toHourColumn.setCellValueFactory(new PropertyValueFactory<>("toHour"));
        timeSlotsTable.getItems().setAll(timeSlots); // Populate the table with the retrieved data
    }

    @FXML
    private DatePicker scheduleDatePicker;

    @FXML
    private void initialize() {
        if (courseCodeColumn != null) {
            courseCodeColumn.setCellValueFactory(new PropertyValueFactory<>("courseCode"));
            courseNameColumn.setCellValueFactory(new PropertyValueFactory<>("courseName"));
            sectionNumberColumn.setCellValueFactory(new PropertyValueFactory<>("sectionNumber"));
        }

        if (scheduleDatePicker != null) {
            scheduleDatePicker.setValue(LocalDate.now()); // Set default date to 04/12/2025
        }
    }

    @FXML
    private void onViewCoursesButtonClick() {
        try {
            FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource("/s25/cs151/application/view/courseTable.fxml"));
            Scene scene = new Scene(fxmlLoader.load(), 600, 420); // Slightly larger than the table
            Stage stage = new Stage();
            stage.setTitle("Courses");
            stage.setScene(scene);
            MainController controller = fxmlLoader.getController();
            controller.loadCourses();
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void loadCourses() {
        List<Course> courses = new ArrayList<>();
        String sql = "SELECT courseCode, courseName, sectionNumber FROM courses ORDER BY courseCode DESC";

        try (Connection connection = DatabaseConnector.connect();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {

            while (resultSet.next()) {
                String courseCode = resultSet.getString("courseCode");
                String courseName = resultSet.getString("courseName");
                String sectionNumber = resultSet.getString("sectionNumber");
                courses.add(new Course(courseCode, courseName, sectionNumber));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        coursesTable.getItems().setAll(courses);
    }
    @FXML
    private void onDefineOfficeHoursButtonClick() {
        try {
            FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource("/s25/cs151/application/view/officeHoursSchedule.fxml"));
            Scene scene = new Scene(fxmlLoader.load(), 600, 400); // Adjust size as needed
            Stage stage = new Stage();
            stage.setTitle("Office Hours Schedule");
            stage.setScene(scene);
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @FXML
    private ComboBox<String> timeSlotScheduleComboBox;

    @FXML
    private ComboBox<String> courseScheduleComboBox;

    @FXML
    private void onDefineOfficeHoursScheduleButtonClick() {
        try {
            FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource("/s25/cs151/application/view/officeHoursSchedule.fxml"));
            Scene scene = new Scene(fxmlLoader.load(), 800, 400); // Adjust size as needed
            MainController controller = fxmlLoader.getController();
            controller.initializeOfficeHoursSchedulePage(); // Call the renamed method
            Stage stage = new Stage();
            stage.setTitle("Office Hours Schedule");
            stage.setScene(scene);
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void initializeOfficeHoursSchedulePage() {
        // Populate Time Slot ComboBox
        List<String> timeSlots = DatabaseConnector.getTimeSlots(); // Fetch from the database
        timeSlotScheduleComboBox.getItems().addAll(timeSlots);
        if (!timeSlots.isEmpty()) {
            timeSlotScheduleComboBox.setValue(timeSlots.get(0)); // Set default value to the first time slot
        }

        // Populate Course ComboBox
        List<Course> courses = DatabaseConnector.getCourses(); // Fetch from the database
        List<String> formattedCourses = courses.stream()
                .sorted((c1, c2) -> c2.getCourseCode().compareTo(c1.getCourseCode())) // Sort in descending order
                .map(course -> course.getCourseCode() + "-" + course.getSectionNumber()) // Format course code and section
                .collect(Collectors.toList());
        courseScheduleComboBox.getItems().addAll(formattedCourses);
        if (!formattedCourses.isEmpty()) {
            courseScheduleComboBox.setValue(formattedCourses.get(0)); // Set default value to the first course
        }
    }

    @FXML
    private void onSaveOfficeHoursSchedule() {
        String studentName = studentNameField.getText().trim();
        LocalDate scheduleDate = scheduleDatePicker.getValue();
        String timeSlot = timeSlotScheduleComboBox.getValue();
        String course = courseScheduleComboBox.getValue();
        String reason = reasonField.getText().trim();
        String comment = commentField.getText().trim();

        // Validate required fields
        if (studentName.isEmpty() || scheduleDate == null || timeSlot == null || course == null) {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setContentText("Please fill in all required fields.");
            alert.showAndWait();
            return;
        }

        // Save to database
        DatabaseConnector.saveOfficeHoursSchedule(
                studentName,
                scheduleDate.toString(),
                timeSlot,
                course,
                reason.isEmpty() ? null : reason,
                comment.isEmpty() ? null : comment
        );

        // Show success message
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setContentText("Office Hours Schedule saved successfully!");
        alert.showAndWait();
    }

    @FXML
    private void onViewOfficeHoursScheduleButtonClick() {
        try {
            FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource("/s25/cs151/application/view/officeHoursTable.fxml"));
            Scene scene = new Scene(fxmlLoader.load(), 800, 600);
            Stage stage = new Stage();
            stage.setTitle("Office Hours Schedule");
            stage.setScene(scene);
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    // Loads Search Office Hour Schedules Page
    // Loads scene with search and results on the same page - danna
    @FXML
    private void onSearchOfficeHoursButtonClick() {
        try {
            FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource("/s25/cs151/application/view/searchScheduleStyle1.fxml"));
            Scene scene = new Scene(fxmlLoader.load());
            Stage stage = new Stage();
            stage.setTitle("");
            stage.setScene(scene);
            stage.showAndWait();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    // Loads Edit Office Hour Schedules Page - danna
    @FXML
    private void onEditOfficeHoursButtonClick() {
        try {
            FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource("/s25/cs151/application/view/editSchedule.fxml"));
            Scene scene = new Scene(fxmlLoader.load());
            Stage stage = new Stage();
            stage.setTitle("");
            stage.setScene(scene);
            stage.showAndWait();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
