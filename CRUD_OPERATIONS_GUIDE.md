# CRUD Operations Quick Reference

## Database Layer (DatabaseService.java)

### CREATE (INSERT)
```java
DatabaseService dbService = DatabaseService.getInstance();
Course course = new Course("Database Systems", "CSE301", 3, "Dr. Smith", "Prof. Jones", "A");
int generatedId = dbService.insertCourse(course);
if (generatedId != -1) {
    course.setId(generatedId);
    System.out.println("Course inserted with ID: " + generatedId);
}
```

### READ (SELECT)
```java
// Get all courses
List<Course> allCourses = dbService.getAllCourses();
for (Course c : allCourses) {
    System.out.println(c.getCourseName() + " - " + c.getGrade());
}

// Get course by ID
Course course = dbService.getCourseById(1);
if (course != null) {
    System.out.println("Found: " + course.getCourseName());
}
```

### UPDATE
```java
// Assuming we have a course object with id already set
course.setGrade("A+");
course.setTeacher1Name("Dr. Anderson");
boolean success = dbService.updateCourse(course);
if (success) {
    System.out.println("Course updated successfully");
}
```

### DELETE
```java
// Delete single course
boolean success = dbService.deleteCourse(courseId);
if (success) {
    System.out.println("Course deleted successfully");
}

// Delete all courses
boolean success = dbService.deleteAllCourses();
if (success) {
    System.out.println("All courses deleted");
}
```

---

## Data Manager Layer (CourseDataManager.java)

### CREATE (INSERT) with Observable
```java
CourseDataManager dataManager = CourseDataManager.getInstance();
Course course = new Course("Software Engineering", "CSE401", 4, "Dr. Brown", "Prof. White", "A-");
boolean success = dataManager.addCourse(course);
// Automatically notifies all observers and updates UI
```

### READ (FETCH)
```java
// Get observable list (automatically updates UI)
ObservableList<Course> courses = dataManager.getCourses();

// Reload from database
dataManager.reloadFromDatabase();
```

### UPDATE with Observable
```java
// Get the course to update
Course course = dataManager.getCourses().get(0);
course.setGrade("A+");
boolean success = dataManager.updateCourse(course);
// Automatically notifies all observers and updates UI
```

### DELETE with Observable
```java
// Delete single course
Course selectedCourse = tableView.getSelectionModel().getSelectedItem();
boolean success = dataManager.deleteCourse(selectedCourse);
// Automatically notifies all observers and updates UI

// Delete all courses
boolean success = dataManager.deleteAllCourses();
// Automatically notifies all observers and updates UI
```

---

## Observable Pattern Usage

### Implementing an Observer
```java
public class MyController implements CourseDataObserver {
    @Override
    public void onDataChanged(DataChangeType changeType, Course affectedCourse) {
        switch (changeType) {
            case INSERT:
                System.out.println("Course added: " + affectedCourse.getCourseName());
                break;
            case UPDATE:
                System.out.println("Course updated: " + affectedCourse.getCourseName());
                break;
            case DELETE:
                System.out.println("Course deleted: " + affectedCourse.getCourseName());
                break;
            case DELETE_ALL:
                System.out.println("All courses deleted");
                break;
            case RELOAD:
                System.out.println("Data reloaded from database");
                break;
        }
    }
}
```

### Registering/Unregistering Observers
```java
CourseDataManager dataManager = CourseDataManager.getInstance();

// Register observer
dataManager.addObserver(this);

// Unregister observer
dataManager.removeObserver(this);
```

---

## JSON Operations (JSONUtil.java)

### Export to JSON File
```java
List<Course> courses = dataManager.getCourses();
boolean success = JSONUtil.exportToJSON(courses, "courses_backup.json");
if (success) {
    System.out.println("Exported successfully");
}
```

### Import from JSON File
```java
List<Course> importedCourses = JSONUtil.importFromJSON("courses_backup.json");
if (importedCourses != null) {
    for (Course course : importedCourses) {
        dataManager.addCourse(course);
    }
}
```

### Convert to JSON String
```java
List<Course> courses = dataManager.getCourses();
String json = JSONUtil.toJSON(courses);
System.out.println(json);
```

### Parse from JSON String
```java
String json = "[{\"courseName\":\"Math\",\"courseCode\":\"MATH101\",\"courseCredit\":3,...}]";
List<Course> courses = JSONUtil.fromJSON(json);
```

### Single Course JSON Operations
```java
// Course to JSON
Course course = new Course("Physics", "PHY101", 3, "Dr. Einstein", "Prof. Newton", "A");
String json = JSONUtil.courseToJSON(course);

// JSON to Course
String json = "{\"courseName\":\"Chemistry\",\"courseCode\":\"CHEM101\",\"courseCredit\":4,...}";
Course course = JSONUtil.courseFromJSON(json);
```

---

## Controller Integration Example

### Complete CRUD Flow in Controller
```java
public class CourseEntryController implements CourseDataObserver {
    private CourseDataManager dataManager;
    
    @FXML
    public void initialize() {
        dataManager = CourseDataManager.getInstance();
        dataManager.addObserver(this);
        
        // Bind table to observable list
        courseTable.setItems(dataManager.getCourses());
    }
    
    // CREATE
    @FXML
    private void handleAddCourse() {
        Course course = new Course(
            courseNameField.getText(),
            courseCodeField.getText(),
            Integer.parseInt(courseCreditField.getText()),
            teacher1Field.getText(),
            teacher2Field.getText(),
            gradeComboBox.getValue()
        );
        dataManager.addCourse(course);
    }
    
    // READ - already handled by binding to dataManager.getCourses()
    
    // UPDATE (example method)
    @FXML
    private void handleUpdateCourse() {
        Course selected = courseTable.getSelectionModel().getSelectedItem();
        if (selected != null) {
            selected.setGrade(gradeComboBox.getValue());
            dataManager.updateCourse(selected);
        }
    }
    
    // DELETE
    @FXML
    private void handleDeleteCourse() {
        Course selected = courseTable.getSelectionModel().getSelectedItem();
        if (selected != null) {
            dataManager.deleteCourse(selected);
        }
    }
    
    // Observer callback
    @Override
    public void onDataChanged(DataChangeType changeType, Course affectedCourse) {
        // UI updates automatically via ObservableList
        // Add any additional logic here
    }
}
```

---

## Testing Checklist

### Database Operations
- [ ] Add course - verify in database file
- [ ] Restart app - verify courses persist
- [ ] Update course - verify changes saved
- [ ] Delete course - verify removed from database
- [ ] Reset all - verify database cleared

### Observable Pattern
- [ ] Add course - table updates immediately
- [ ] Delete course - table updates immediately
- [ ] Reset - table clears immediately
- [ ] Multiple observers receive notifications

### JSON Operations
- [ ] Export courses to JSON file
- [ ] Verify JSON format is correct
- [ ] Import courses from JSON file
- [ ] Verify imported courses appear in table
- [ ] Verify imported courses saved to database

---

## Common Patterns

### Pattern 1: Add Course with Validation
```java
private void addCourse() {
    if (validateInput()) {
        Course course = createCourseFromInput();
        if (dataManager.addCourse(course)) {
            showSuccessMessage("Course added successfully");
            clearInputFields();
        } else {
            showErrorMessage("Failed to add course");
        }
    }
}
```

### Pattern 2: Batch Import with Progress
```java
private void importCourses(List<Course> courses) {
    int successCount = 0;
    for (Course course : courses) {
        if (dataManager.addCourse(course)) {
            successCount++;
        }
    }
    showMessage("Imported " + successCount + " of " + courses.size() + " courses");
}
```

### Pattern 3: Backup Before Delete All
```java
private void resetWithBackup() {
    // Export before clearing
    JSONUtil.exportToJSON(
        new ArrayList<>(dataManager.getCourses()), 
        "backup_" + System.currentTimeMillis() + ".json"
    );
    dataManager.deleteAllCourses();
}
```

---

## Troubleshooting

### Database Issues
- **Database locked**: Close all connections properly
- **Table not found**: Ensure DatabaseService.getInstance() called at startup
- **Insert fails**: Check all required fields are set

### Observable Issues
- **UI not updating**: Verify using dataManager.getCourses() not a copy
- **Multiple updates**: Check observer not registered multiple times
- **No notifications**: Ensure observer is registered before operations

### JSON Issues
- **Export fails**: Check file permissions and path
- **Import fails**: Validate JSON structure matches Course fields
- **Parse errors**: Check JSON format and field types

---

## Best Practices

1. **Always use CourseDataManager** for CRUD operations (not DatabaseService directly)
2. **Register observers in initialize()** method of controllers
3. **Unregister observers** when controller is destroyed (if applicable)
4. **Bind UI to ObservableList** for automatic updates
5. **Validate input** before creating Course objects
6. **Handle errors gracefully** with user-friendly messages
7. **Backup data** before destructive operations
8. **Close database connection** on application exit
