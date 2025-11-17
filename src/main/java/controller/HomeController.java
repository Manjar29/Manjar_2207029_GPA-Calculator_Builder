package controller;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import javafx.scene.control.Button;

public class HomeController {
    @FXML
    private Button startButton;

    @FXML
    private void handleStart(ActionEvent event) {
        try {
            Stage stage = (Stage) startButton.getScene().getWindow();
            Parent root = FXMLLoader.load(getClass().getResource("/view/CourseEntry.fxml"));
            stage.setScene(new Scene(root, 800, 600));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
