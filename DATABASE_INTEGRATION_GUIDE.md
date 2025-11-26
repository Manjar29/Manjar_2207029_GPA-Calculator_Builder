# GPA Calculator - Database Integration Documentation

## Overview
This application has been enhanced with database persistence, Observable pattern implementation, and JSON import/export functionality while maintaining the original UI design.

## New Features

### 1. Database Integration (SQLite)
The application now uses SQLite for persistent data storage with full CRUD operations.

#### DatabaseService Class
Located in `src/main/java/database/DatabaseService.java`

**Features:**
- Singleton pattern for single database connection
- Automatic table creation on first run
- Full CRUD operations:
  - **INSERT**: `insertCourse(Course)` - Adds a new course to database
  - **SELECT**: `getAllCourses()` - Fetches all courses
  - **SELECT BY ID**: `getCourseById(int)` - Fetches a specific course
  - **UPDATE**: `updateCourse(Course)` - Updates an existing course
  - **DELETE**: `deleteCourse(int)` - Deletes a specific course
  - **DELETE ALL**: `deleteAllCourses()` - Clears all courses

**Database Schema:**
```sql
CREATE TABLE courses (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    course_name TEXT NOT NULL,
    course_code TEXT NOT NULL,
    course_credit INTEGER NOT NULL,
    teacher1_name TEXT NOT NULL,
    teacher2_name TEXT NOT NULL,
    grade TEXT NOT NULL
)
```

**Database File:** `gpa_calculator.db` (created in the application root directory)

### 2. Observable Pattern Implementation
The application implements the Observer pattern for reactive data management.

#### CourseDataManager Class
Located in `src/main/java/model/CourseDataManager.java`

**Features:**
- Singleton pattern for centralized data management
- ObservableList for automatic UI updates
- Observer pattern for data change notifications
- Automatic synchronization between database and UI

**Observer Interface:**
```java
public interface CourseDataObserver {
    void onDataChanged(DataChangeType changeType, Course affectedCourse);
}
```

**Data Change Types:**
- `INSERT` - Course added
- `UPDATE` - Course modified
- `DELETE` - Course removed
- `DELETE_ALL` - All courses cleared
- `RELOAD` - Data reloaded from database

**Usage Example:**
```java
CourseDataManager dataManager = CourseDataManager.getInstance();
dataManager.addObserver(this); // Register as observer
dataManager.addCourse(newCourse); // Automatically notifies observers
```

### 3. JSON Import/Export
The application supports JSON format for data portability.

#### JSONUtil Class
Located in `src/main/java/util/JSONUtil.java`

**Features:**
- Export courses to JSON file
- Import courses from JSON file
- Convert courses to/from JSON strings
- Pretty-printed JSON output

**Methods:**
- `exportToJSON(List<Course>, String filePath)` - Export to file
- `importFromJSON(String filePath)` - Import from file
- `toJSON(List<Course>)` - Convert to JSON string
- `fromJSON(String json)` - Parse JSON string

**JSON Format Example:**
```json
[
  {
    "id": 1,
    "courseName": "Data Structures",
    "courseCode": "CSE201",
    "courseCredit": 3,
    "teacher1Name": "Dr. Smith",
    "teacher2Name": "Prof. Johnson",
    "grade": "A"
  }
]
```

### 4. Updated Course Model
The `Course` class has been enhanced with an `id` field for database operations.

**New Field:**
- `private int id` - Primary key for database records

**New Methods:**
- `getId()` - Returns the course ID
- `setId(int)` - Sets the course ID

### 5. Enhanced Controller
The `CourseEntryController` has been updated to integrate all new features.

**Key Changes:**
- Implements `CourseDataObserver` interface
- Uses `CourseDataManager` instead of local list
- All operations persist to database automatically
- Added JSON export/import handlers
- Real-time UI updates through Observable pattern

**New Buttons:**
- **Export JSON** - Save courses to JSON file
- **Import JSON** - Load courses from JSON file

## How It Works

### Application Flow

1. **Startup (Main.java)**
   - DatabaseService initializes and creates tables if needed
   - CourseDataManager loads existing courses from database
   - UI displays all persisted courses

2. **Adding a Course**
   - User fills form and clicks "Add Course"
   - CourseEntryController calls `dataManager.addCourse()`
   - CourseDataManager inserts into database
   - Course added to ObservableList (UI updates automatically)
   - All observers notified of INSERT operation

3. **Deleting a Course**
   - User selects course and clicks "Delete Selected"
   - CourseEntryController calls `dataManager.deleteCourse()`
   - CourseDataManager deletes from database
   - Course removed from ObservableList (UI updates automatically)
   - All observers notified of DELETE operation

4. **Exporting to JSON**
   - User clicks "Export JSON" button
   - File chooser dialog appears
   - All courses exported to selected JSON file
   - Success message displayed

5. **Importing from JSON**
   - User clicks "Import JSON" button
   - File chooser dialog appears
   - Courses read from JSON file
   - Each course inserted into database
   - UI updates automatically with imported courses

### Data Persistence
All data is automatically saved to the SQLite database (`gpa_calculator.db`). The database file persists between application runs, ensuring no data loss.

## Dependencies Added

### pom.xml Updates
```xml
<!-- SQLite JDBC Driver -->
<dependency>
    <groupId>org.xerial</groupId>
    <artifactId>sqlite-jdbc</artifactId>
    <version>3.42.0.0</version>
</dependency>

<!-- Gson for JSON -->
<dependency>
    <groupId>com.google.code.gson</groupId>
    <artifactId>gson</artifactId>
    <version>2.10.1</version>
</dependency>
```

## Building and Running

### Compile the Project
```bash
mvn clean compile
```

### Run the Application
```bash
mvn javafx:run
```

### Create Executable JAR
```bash
mvn clean package
java -jar target/gpa-calculator-1.0-SNAPSHOT.jar
```

## File Structure

```
src/main/java/
├── app/
│   ├── Launcher.java
│   └── Main.java                    # Updated: DB initialization
├── controller/
│   ├── CourseEntryController.java   # Updated: DB + Observable + JSON
│   ├── GPAResultController.java
│   └── HomeController.java
├── database/
│   └── DatabaseService.java         # New: SQLite operations
├── model/
│   ├── Course.java                  # Updated: Added id field
│   ├── CourseDataManager.java       # New: Observable pattern
│   └── GPACalculator.java
└── util/
    └── JSONUtil.java                # New: JSON utilities
```

## UI Changes
Minimal UI changes were made to preserve the original design:
- Added "Export JSON" and "Import JSON" buttons below the course table
- All other UI elements remain unchanged
- Layout and styling preserved

## Testing the Features

### Test Database Operations
1. Add several courses using the form
2. Close the application
3. Reopen the application
4. Verify all courses are still present (loaded from database)

### Test Observable Pattern
1. Add a course - observe immediate table update
2. Delete a course - observe immediate table update
3. Reset all - observe table clearing immediately

### Test JSON Export
1. Add some courses
2. Click "Export JSON"
3. Choose location and save
4. Open the JSON file to verify structure

### Test JSON Import
1. Click "Import JSON"
2. Select a valid JSON file
3. Observe courses being added to database and table

## Error Handling
- Database connection errors are logged to console
- JSON import/export failures display user-friendly alerts
- Invalid input is validated before database operations
- All database operations return success/failure status

## Notes
- The database file is created automatically on first run
- Database connection is properly closed on application exit
- ObservableList ensures UI is always in sync with data
- JSON export includes all course data including database IDs
- JSON import creates new database records (new IDs assigned)

## Future Enhancements
Potential improvements:
- Add course update/edit functionality
- Implement search and filter features
- Add data backup/restore functionality
- Export to other formats (CSV, Excel)
- Add data validation rules
- Implement transaction management for bulk operations
