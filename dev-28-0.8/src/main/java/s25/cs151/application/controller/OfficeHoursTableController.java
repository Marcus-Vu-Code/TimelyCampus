package s25.cs151.application.controller;

import javafx.fxml.FXML;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import s25.cs151.application.model.DatabaseConnector;
import s25.cs151.application.model.OfficeHoursSchedule;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class OfficeHoursTableController {

    @FXML
    private TableView<OfficeHoursSchedule> officeHoursTable;
    @FXML
    private TableColumn<OfficeHoursSchedule, String> studentNameColumn;
    @FXML
    private TableColumn<OfficeHoursSchedule, String> dateColumn;
    @FXML
    private TableColumn<OfficeHoursSchedule, String> timeSlotColumn;
    @FXML
    private TableColumn<OfficeHoursSchedule, String> courseColumn;
    @FXML
    private TableColumn<OfficeHoursSchedule, String> reasonColumn;
    @FXML
    private TableColumn<OfficeHoursSchedule, String> commentColumn;


    @FXML
    public void initialize() {
        studentNameColumn.setCellValueFactory(new PropertyValueFactory<>("studentName"));
        dateColumn.setCellValueFactory(new PropertyValueFactory<>("scheduleDate"));
        timeSlotColumn.setCellValueFactory(new PropertyValueFactory<>("timeSlot"));
        courseColumn.setCellValueFactory(new PropertyValueFactory<>("course"));
        reasonColumn.setCellValueFactory(new PropertyValueFactory<>("reason"));
        commentColumn.setCellValueFactory(new PropertyValueFactory<>("comment"));

        loadOfficeHoursSchedule();
        officeHoursTable.setColumnResizePolicy(TableView.UNCONSTRAINED_RESIZE_POLICY);
    }

    public void loadOfficeHoursSchedule() {
        List<OfficeHoursSchedule> schedules = new ArrayList<>();
        String sql = "SELECT studentName, scheduleDate, timeSlot, course, reason, comment " +
                "FROM officeHoursSchedule " +
                "ORDER BY scheduleDate ASC, timeSlot ASC";

        try (Connection connection = DatabaseConnector.connect();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {

            while (resultSet.next()) {
                String studentName = resultSet.getString("studentName");
                String scheduleDate = resultSet.getString("scheduleDate");
                String timeSlot = resultSet.getString("timeSlot");
                String course = resultSet.getString("course");
                String reason = resultSet.getString("reason");
                String comment = resultSet.getString("comment");

                schedules.add(new OfficeHoursSchedule(studentName, scheduleDate, timeSlot, course, reason, comment));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        officeHoursTable.getItems().setAll(schedules);
    }
}