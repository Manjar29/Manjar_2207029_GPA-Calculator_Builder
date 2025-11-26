package controller;

import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import model.Course;
import model.CourseDataManager;
import model.CourseDataManager.CourseDataObserver;
import model.CourseDataManager.DataChangeType;
import util.JSONUtil;
import java.io.File;
import java.util.ArrayList;
import java.util.List;

public class CourseEntryController implements CourseDataObserver {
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
    @FXML private Button exportJSONButton;
    @FXML private Button importJSONButton;
    @FXML private Button reloadButton;
    @FXML private Label dbStatusLabel;

    private CourseDataManager dataManager;

    @FXML
    public void initialize() {
        // Initialize data manager and register as observer
        dataManager = CourseDataManager.getInstance();
        dataManager.addObserver(this);
        
        gradeComboBox.setItems(FXCollections.observableArrayList("A+", "A", "A-", "B+", "B", "B-", "C+", "C", "C-", "D+", "D", "F"));
        
        // Bind table to observable list from data manager
        courseTable.setItems(dataManager.getCourses());
        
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
        
        // Add listener to target credits field
        targetCreditsField.textProperty().addListener((observable, oldValue, newValue) -> {
            updateCalculateButtonState();
        });
        
        // Add listener to current session courses list to update button state
        dataManager.getCurrentSessionCourses().addListener((javafx.collections.ListChangeListener.Change<? extends Course> c) -> {
            updateCalculateButtonState();
        });
        
        updateCalculateButtonState();
        updateDatabaseStatus();
        
        // Show loaded courses count
        int loadedCount = dataManager.getCourses().size();
        if (loadedCount > 0) {
            showAlert("Loaded " + loadedCount + " course(s) from database");
        }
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
        Course newCourse = new Course(name, code, credit, teacher1, teacher2, grade);
        if (dataManager.addCourse(newCourse)) {
            showAlert("✓ Course saved to database!\nID: " + newCourse.getId() + "\nTotal courses: " + dataManager.getCourses().size());
            clearFields();
            updateDatabaseStatus();
        } else {
            showAlert("✗ Failed to add course to database.");
        }
    }

    @FXML
    private void handleDeleteCourse(ActionEvent event) {
        Course selectedCourse = courseTable.getSelectionModel().getSelectedItem();
        if (selectedCourse != null) {
            int deletedId = selectedCourse.getId();
            if (dataManager.deleteCourse(selectedCourse)) {
                showAlert("✓ Course deleted from database!\nDeleted ID: " + deletedId + "\nRemaining: " + dataManager.getCourses().size());
                updateDatabaseStatus();
            } else {
                showAlert("✗ Failed to delete course from database.");
            }
        } else {
            showAlert("Please select a course to delete.");
        }
    }

    @FXML
    private void handleReset(ActionEvent event) {
        int courseCount = dataManager.getCourses().size();
        if (courseCount == 0) {
            showAlert("Database is already empty!");
            return;
        }
        if (dataManager.deleteAllCourses()) {
            clearFields();
            showAlert("✓ Database cleared!\nDeleted " + courseCount + " course(s)");
            updateDatabaseStatus();
        } else {
            showAlert("✗ Failed to clear courses from database.");
        }
    }

    @FXML
    private void handleReload(ActionEvent event) {
        int beforeCount = dataManager.getCourses().size();
        dataManager.reloadFromDatabase();
        int afterCount = dataManager.getCourses().size();
        showAlert("✓ Reloaded from database!\nBefore: " + beforeCount + " courses\nAfter: " + afterCount + " courses");
        updateDatabaseStatus();
    }

    @FXML
    private void handleCalculateGPA(ActionEvent event) {
        try {
            Stage stage = (Stage) calculateGPAButton.getScene().getWindow();
            Parent root = FXMLLoader.load(getClass().getResource("/view/GPAResult.fxml"));
            stage.setScene(new Scene(root, 800, 600));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void handleExportJSON(ActionEvent event) {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Export Courses to JSON");
        fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("JSON Files", "*.json"));
        fileChooser.setInitialFileName("courses.json");
        Stage stage = (Stage) exportJSONButton.getScene().getWindow();
        File file = fileChooser.showSaveDialog(stage);
        if (file != null) {
            if (JSONUtil.exportToJSON(new ArrayList<>(dataManager.getCourses()), file.getAbsolutePath())) {
                showAlert("Courses exported successfully!");
            } else {
                showAlert("Failed to export courses.");
            }
        }
    }

    @FXML
    private void handleImportJSON(ActionEvent event) {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Import Courses from JSON");
        fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("JSON Files", "*.json"));
        Stage stage = (Stage) importJSONButton.getScene().getWindow();
        File file = fileChooser.showOpenDialog(stage);
        if (file != null) {
            List<Course> importedCourses = JSONUtil.importFromJSON(file.getAbsolutePath());
            if (importedCourses != null) {
                int successCount = 0;
                for (Course course : importedCourses) {
                    if (dataManager.addCourse(course)) {
                        successCount++;
                    }
                }
                showAlert("Imported " + successCount + " of " + importedCourses.size() + " courses successfully!");
            } else {
                showAlert("Failed to import courses from JSON.");
            }
        }
    }

    private void updateCalculateButtonState() {
        // Only count courses added in current session
        int totalCredits = dataManager.getCurrentSessionCourses().stream().mapToInt(Course::getCourseCredit).sum();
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

    private void updateDatabaseStatus() {
        int totalCount = dataManager.getCourses().size();
        int sessionCount = dataManager.getCurrentSessionCourses().size();
        dbStatusLabel.setText("Database: " + totalCount + " total | Session: " + sessionCount + " for GPA");
        dbStatusLabel.setStyle("-fx-font-size: 12px; -fx-text-fill: " + (totalCount > 0 ? "green" : "orange") + ";");
    }

    // Implement CourseDataObserver interface
    @Override
    public void onDataChanged(DataChangeType changeType, Course affectedCourse) {
        // Update UI when data changes (already handled by ObservableList binding)
        javafx.application.Platform.runLater(() -> {
            updateCalculateButtonState();
            updateDatabaseStatus();
        });
        
        // Log the change for debugging
        System.out.println("Data changed: " + changeType + 
            (affectedCourse != null ? " - Course: " + affectedCourse.getCourseName() : ""));
    }
}
