package s25.cs151.application;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;
import s25.cs151.application.model.DatabaseConnector;

import java.io.IOException;

public class Main extends Application {
    @Override
    public void start(Stage stage) throws IOException {
        DatabaseConnector.createTable();         // Existing tables
        DatabaseConnector.createTimeslotTable(); // New time slots table
        DatabaseConnector.createCoursesTable(); // New courses table
        DatabaseConnector.createOfficeHoursScheduleTable();
        FXMLLoader fxmlLoader = new FXMLLoader(Main.class.getResource("/s25/cs151/application/view/home.fxml"));
        Scene scene = new Scene(fxmlLoader.load(), 433.0, 370.0);
        stage.setTitle("Hello!");
        stage.setScene(scene);
        stage.show();
        /*DatabaseConnector.clearTable("timeSlots");
        DatabaseConnector.clearTable("semOfficeHours");
        DatabaseConnector.clearTable("courses");*/
    }

    public static void main(String[] args) {
        launch();
    }
}