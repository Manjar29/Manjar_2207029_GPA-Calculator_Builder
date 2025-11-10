package controller;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Stage;
import model.Course;
import controller.GPAResultController;
import java.util.ArrayList;
import java.util.List;

public class CourseEntryController {
    @FXML private TextField courseNameField;
    @FXML private TextField courseCodeField;
    @FXML private TextField courseCreditField;
    @FXML private TextField teacher1Field;
    @FXML private TextField teacher2Field;
    @FXML private TextField targetCreditsField;
    @FXML private ComboBox<String> gradeComboBox;
    @FXML private TableView<Course> courseTable;
    @FXML private Button calculateGPAButton;
    @FXML private Button addCourseButton;
    @FXML private Button deleteButton;
    @FXML private Button resetButton;

    private ObservableList<Course> courseList = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        gradeComboBox.setItems(FXCollections.observableArrayList("A+", "A", "A-", "B+", "B", "B-", "C+", "C", "C-", "D+", "D", "F"));
        courseTable.setItems(courseList);
        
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
        
        courseTable.getColumns().addAll(nameCol, codeCol, creditCol, teacher1Col, teacher2Col, gradeCol);
        
        updateCalculateButtonState();
    }

    @FXML
    private void handleAddCourse(ActionEvent event) {
        String name = courseNameField.getText();
        String code = courseCodeField.getText();
        String creditStr = courseCreditField.getText();
        String teacher1 = teacher1Field.getText();
        String teacher2 = teacher2Field.getText();
        String grade = gradeComboBox.getValue();
        if (name.isEmpty() || code.isEmpty() || creditStr.isEmpty() || teacher1.isEmpty() || teacher2.isEmpty() || grade == null) {
            showAlert("Please fill all fields.");
            return;
        }
        int credit;
        try {
            credit = Integer.parseInt(creditStr);
        } catch (NumberFormatException e) {
            showAlert("Course credit must be a number.");
            return;
        }
        courseList.add(new Course(name, code, credit, teacher1, teacher2, grade));
        showAlert("Course added successfully!");
        updateCalculateButtonState();
        clearFields();
    }

    @FXML
    private void handleDeleteCourse(ActionEvent event) {
        Course selectedCourse = courseTable.getSelectionModel().getSelectedItem();
        if (selectedCourse != null) {
            courseList.remove(selectedCourse);
            updateCalculateButtonState();
        } else {
            showAlert("Please select a course to delete.");
        }
    }

    @FXML
    private void handleReset(ActionEvent event) {
        courseList.clear();
        clearFields();
        updateCalculateButtonState();
    }

    @FXML
    private void handleCalculateGPA(ActionEvent event) {
        try {
            Stage stage = (Stage) calculateGPAButton.getScene().getWindow();
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/GPAResult.fxml"));
            Parent root = loader.load();
            GPAResultController resultController = loader.getController();
            resultController.setCourses(new ArrayList<>(courseList));
            stage.setScene(new Scene(root, 800, 600));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void updateCalculateButtonState() {
        int totalCredits = courseList.stream().mapToInt(Course::getCourseCredit).sum();
        int targetCredits = 15; // default
        try {
            targetCredits = Integer.parseInt(targetCreditsField.getText());
        } catch (NumberFormatException e) {
            // Keep default if invalid
        }
        calculateGPAButton.setDisable(totalCredits < targetCredits);
    }

    private void clearFields() {
        courseNameField.clear();
        courseCodeField.clear();
        courseCreditField.clear();
        teacher1Field.clear();
        teacher2Field.clear();
        gradeComboBox.getSelectionModel().clearSelection();
    }

    private void showAlert(String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
