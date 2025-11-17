package controller;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TableView;
import javafx.scene.control.TableColumn;
import javafx.scene.control.cell.PropertyValueFactory;
import model.Course;
import model.GPACalculator;
import javafx.collections.FXCollections;
import java.util.List;

public class GPAResultController {
    @FXML private TableView<Course> resultTable;
    @FXML private Label gpaLabel;

    @FXML
    public void initialize() {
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
    }

    public void setCourses(List<Course> courses) {
        resultTable.setItems(FXCollections.observableArrayList(courses));
        double gpa = GPACalculator.calculateGPA(courses);
        gpaLabel.setText(String.format("GPA: %.2f", gpa));
    }
}
