package app;

import database.DatabaseService;
import model.CourseDataManager;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class Main extends Application {
    @Override
    public void start(Stage primaryStage) throws Exception {
        // Initialize database and data manager
        DatabaseService.getInstance();
        CourseDataManager.getInstance();
        
        Parent root = FXMLLoader.load(getClass().getResource("/view/Home.fxml"));
        primaryStage.setTitle("GPA Calculator Builder");
        primaryStage.setScene(new Scene(root, 600, 400));
        primaryStage.show();
        
        // Cleanup on exit
        primaryStage.setOnCloseRequest(event -> {
            DatabaseService.getInstance().close();
        });
    }

    public static void main(String[] args) {
        launch(args);
    }
}
