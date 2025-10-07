package s25.cs151.application.model;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.ResultSet;
import java.util.List;
import java.util.ArrayList;
import java.sql.PreparedStatement;


public class DatabaseConnector {
    private static final String DB_URL = "jdbc:sqlite:./appDatabase.db";

    public static Connection connect() throws SQLException {
        Connection conn = null;
        try {
            conn = DriverManager.getConnection(DB_URL);
            System.out.println("Successful connection to database");
        } catch (SQLException e) {
            System.out.println("Failed to connect to database");
        }
        return conn;
    }

    public static void closeConnection(Connection conn) {
        if (conn != null) {
            try {
                conn.close();
                System.out.println("Database connection closed.");
            } catch (SQLException e) {
                System.out.println("Failed to close database connection.");
                e.printStackTrace();
            }
        }
    }

    public static void createTable() {
        String sqlOfficeHours = "CREATE TABLE IF NOT EXISTS semOfficeHours (" +
                "semester TEXT NOT NULL, " +
                "year INTEGER NOT NULL, " +
                "days TEXT NOT NULL," +
                "PRIMARY KEY (semester, year))";

        String sqlCourses = "CREATE TABLE IF NOT EXISTS courses (" +
                "courseCode TEXT NOT NULL, " +
                "courseName TEXT NOT NULL, " +
                "sectionNumber TEXT NOT NULL, " +
                "PRIMARY KEY (courseCode, courseName, sectionNumber))";

        try (Connection connection = connect();
             Statement statement = connection.createStatement()) {
            statement.execute(sqlOfficeHours);
            statement.execute(sqlCourses);
            System.out.println("Office hours and courses tables created or already exist.");
        } catch (SQLException e) {
            System.out.println("Failed to create table.");
            e.printStackTrace();
        }
    }

    public static void createTimeslotTable() {
        String sqlTimeSlots = "CREATE TABLE IF NOT EXISTS timeSlots (" +
                "fromHour TEXT NOT NULL, " +
                "toHour TEXT NOT NULL, " +
                "PRIMARY KEY (fromHour, toHour))";

        try (Connection connection = connect();
             Statement statement = connection.createStatement()) {
            statement.execute(sqlTimeSlots);
            System.out.println("Time slots table created or already exists.");
        } catch (SQLException e) {
            System.out.println("Failed to create time slots table.");
            e.printStackTrace();
        }
    }

    public static void createCoursesTable() {
        String sqlCourses = "CREATE TABLE IF NOT EXISTS courses (" +
                "courseCode TEXT NOT NULL, " +
                "courseName TEXT NOT NULL, " +
                "sectionNumber TEXT NOT NULL, " +
                "PRIMARY KEY (courseCode, courseName, sectionNumber))";

        try (Connection connection = connect();
             Statement statement = connection.createStatement()) {
            statement.execute(sqlCourses);
            System.out.println("Courses table created or already exists.");
        } catch (SQLException e) {
            System.out.println("Failed to create table.");
            e.printStackTrace();
        }
    }

    public static void clearTable(String tableName) {
        String sql = "DELETE FROM " + tableName;

        try (Connection connection = connect();
             Statement statement = connection.createStatement()) {
            statement.executeUpdate(sql);
            System.out.println("Table " + tableName + " has been cleared.");
        } catch (SQLException e) {
            System.out.println("Failed to clear table " + tableName);
            e.printStackTrace();
        }
    }

    public static List<Course> getCourses() {
        String sql = "SELECT courseCode, courseName, sectionNumber FROM courses";
        List<Course> courses = new ArrayList<>();

        try (Connection connection = connect();
             Statement statement = connection.createStatement();
             ResultSet resultSet = statement.executeQuery(sql)) {

            while (resultSet.next()) {
                String courseCode = resultSet.getString("courseCode");
                String courseName = resultSet.getString("courseName");
                String sectionNumber = resultSet.getString("sectionNumber");
                courses.add(new Course(courseCode, courseName, sectionNumber));
            }
        } catch (SQLException e) {
            System.out.println("Failed to fetch courses.");
            e.printStackTrace();
        }

        return courses;
    }

    public static List<String> getTimeSlots() {
        String sql = "SELECT fromHour, toHour FROM timeSlots";
        List<String> timeSlots = new ArrayList<>();

        try (Connection connection = connect();
             Statement statement = connection.createStatement();
             ResultSet resultSet = statement.executeQuery(sql)) {

            while (resultSet.next()) {
                String fromHour = resultSet.getString("fromHour");
                String toHour = resultSet.getString("toHour");
                timeSlots.add(fromHour + " - " + toHour);
            }
        } catch (SQLException e) {
            System.out.println("Failed to fetch time slots.");
            e.printStackTrace();
        }

        return timeSlots;
    }

    public static void createOfficeHoursScheduleTable() {
        String sql = "CREATE TABLE IF NOT EXISTS officeHoursSchedule (" +
                "studentName TEXT NOT NULL, " +
                "scheduleDate TEXT NOT NULL, " +
                "timeSlot TEXT NOT NULL, " +
                "course TEXT NOT NULL, " +
                "reason TEXT, " +
                "comment TEXT)";

        try (Connection connection = connect();
             Statement statement = connection.createStatement()) {
            statement.execute(sql);
            System.out.println("Office Hours Schedule table created or already exists.");
        } catch (SQLException e) {
            System.out.println("Failed to create Office Hours Schedule table.");
            e.printStackTrace();
        }
    }

    public static void saveOfficeHoursSchedule(String studentName, String scheduleDate, String timeSlot, String course, String reason, String comment) {
        String sql = "INSERT INTO officeHoursSchedule (studentName, scheduleDate, timeSlot, course, reason, comment) VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection connection = connect();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, studentName);
            statement.setString(2, scheduleDate);
            statement.setString(3, timeSlot);
            statement.setString(4, course);
            statement.setString(5, reason);
            statement.setString(6, comment);
            statement.executeUpdate();
            System.out.println("Office Hours Schedule saved successfully.");
        } catch (SQLException e) {
            System.out.println("Failed to save Office Hours Schedule.");
            e.printStackTrace();
        }
    }

}