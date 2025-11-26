package controller;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableView;
import javafx.scene.control.TableColumn;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Stage;
import model.Course;
import model.CourseDataManager;
import model.GPACalculator;
import javafx.collections.FXCollections;
import java.util.List;

public class GPAResultController {
    @FXML private TableView<Course> resultTable;
    @FXML private Label gpaLabel;
    @FXML private Button backButton;
    
    private CourseDataManager dataManager;

    @FXML
    public void initialize() {
        dataManager = CourseDataManager.getInstance();
        // Setup table columns
        TableColumn<Course, String> nameCol = new TableColumn<>("Course Name");
        nameCol.setCellValueFactory(new PropertyValueFactory<>("courseName"));
        nameCol.setPrefWidth(150);
        
        TableColumn<Course, String> codeCol = new TableColumn<>("Course Code");
        codeCol.setCellValueFactory(new PropertyValueFactory<>("courseCode"));
        codeCol.setPrefWidth(100);
        
        TableColumn<Course, Integer> creditCol = new TableColumn<>("Credit");
        creditCol.setCellValueFactory(new PropertyValueFactory<>("courseCredit"));
        creditCol.setPrefWidth(60);
        
        TableColumn<Course, String> teacher1Col = new TableColumn<>("Teacher 1");
        teacher1Col.setCellValueFactory(new PropertyValueFactory<>("teacher1Name"));
        teacher1Col.setPrefWidth(120);
        
        TableColumn<Course, String> teacher2Col = new TableColumn<>("Teacher 2");
        teacher2Col.setCellValueFactory(new PropertyValueFactory<>("teacher2Name"));
        teacher2Col.setPrefWidth(120);
        
        TableColumn<Course, String> gradeCol = new TableColumn<>("Grade");
        gradeCol.setCellValueFactory(new PropertyValueFactory<>("grade"));
        gradeCol.setPrefWidth(60);
        
        resultTable.getColumns().addAll(nameCol, codeCol, creditCol, teacher1Col, teacher2Col, gradeCol);
        
        // Load courses from database
        loadCoursesFromDatabase();
    }

    private void loadCoursesFromDatabase() {
        // Use only current session courses for GPA calculation
        List<Course> sessionCourses = dataManager.getCurrentSessionCourses();
        resultTable.setItems(FXCollections.observableArrayList(sessionCourses));
        double gpa = GPACalculator.calculateGPA(sessionCourses);
        gpaLabel.setText(String.format("GPA: %.2f (Based on " + sessionCourses.size() + " current session courses)", gpa));
    }

    public void setCourses(List<Course> courses) {
        // This method is kept for backward compatibility but now loads from database
        loadCoursesFromDatabase();
    }
    
    @FXML
    private void handleBack(ActionEvent event) {
        try {
            Stage stage = (Stage) backButton.getScene().getWindow();
            Parent root = FXMLLoader.load(getClass().getResource("/view/CourseEntry.fxml"));
            stage.setScene(new Scene(root, 800, 600));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
