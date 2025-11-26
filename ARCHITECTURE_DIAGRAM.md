# GPA Calculator - Architecture Diagram

## System Architecture

```
┌─────────────────────────────────────────────────────────────┐
│                        USER INTERFACE                        │
│  ┌────────────────────────────────────────────────────┐     │
│  │           CourseEntry.fxml (UI Layout)             │     │
│  │  ┌──────────┐ ┌──────────┐ ┌──────────┐          │     │
│  │  │Add Course│ │  Delete  │ │  Reset   │          │     │
│  │  └──────────┘ └──────────┘ └──────────┘          │     │
│  │  ┌────────────────────────────────────┐          │     │
│  │  │      Course Table (TableView)      │          │     │
│  │  └────────────────────────────────────┘          │     │
│  │  ┌───────────┐ ┌───────────┐                    │     │
│  │  │Export JSON│ │Import JSON│  (NEW)              │     │
│  │  └───────────┘ └───────────┘                    │     │
│  └────────────────────────────────────────────────────┘     │
└─────────────────────────────────────────────────────────────┘
                             │
                             ▼
┌─────────────────────────────────────────────────────────────┐
│                     CONTROLLER LAYER                         │
│  ┌────────────────────────────────────────────────────┐     │
│  │        CourseEntryController.java                  │     │
│  │  implements CourseDataObserver                     │     │
│  │                                                     │     │
│  │  • handleAddCourse()                              │     │
│  │  • handleDeleteCourse()                           │     │
│  │  • handleReset()                                  │     │
│  │  • handleExportJSON()  (NEW)                      │     │
│  │  • handleImportJSON()  (NEW)                      │     │
│  │  • onDataChanged()     (NEW - Observer method)    │     │
│  └────────────────────────────────────────────────────┘     │
└─────────────────────────────────────────────────────────────┘
                             │
                             ▼
┌─────────────────────────────────────────────────────────────┐
│                  OBSERVABLE PATTERN LAYER                    │
│  ┌────────────────────────────────────────────────────┐     │
│  │        CourseDataManager.java (NEW)                │     │
│  │        Singleton + Observer Pattern                │     │
│  │                                                     │     │
│  │  • ObservableList<Course> courses                 │     │
│  │  • addCourse(Course)        → Notifies observers  │     │
│  │  • updateCourse(Course)     → Notifies observers  │     │
│  │  • deleteCourse(Course)     → Notifies observers  │     │
│  │  • deleteAllCourses()       → Notifies observers  │     │
│  │  • getCourses()             → Returns ObservableList│    │
│  │  • reloadFromDatabase()     → Notifies observers  │     │
│  │                                                     │     │
│  │  Observer Management:                              │     │
│  │  • addObserver(CourseDataObserver)                │     │
│  │  • removeObserver(CourseDataObserver)             │     │
│  │  • notifyObservers(DataChangeType, Course)       │     │
│  └────────────────────────────────────────────────────┘     │
└─────────────────────────────────────────────────────────────┘
                    │                    │
                    ▼                    ▼
    ┌───────────────────────┐  ┌──────────────────────┐
    │  DATABASE LAYER       │  │  JSON UTILITY        │
    │  (NEW)                │  │  (NEW)               │
    └───────────────────────┘  └──────────────────────┘
                    │                    │
                    ▼                    ▼
┌─────────────────────────────┐  ┌─────────────────────────┐
│  DatabaseService.java       │  │  JSONUtil.java          │
│  Singleton Pattern          │  │                         │
│                             │  │  • exportToJSON()       │
│  CRUD Operations:           │  │  • importFromJSON()     │
│  • insertCourse()    ──────────→  • toJSON()            │
│  • getAllCourses()   ←──────────  • fromJSON()          │
│  • getCourseById()          │  │  • courseToJSON()       │
│  • updateCourse()           │  │  • courseFromJSON()     │
│  • deleteCourse()           │  │                         │
│  • deleteAllCourses()       │  │  Uses: Gson Library     │
└─────────────────────────────┘  └─────────────────────────┘
                    │
                    ▼
┌─────────────────────────────────────────────────────────────┐
│                    PERSISTENCE LAYER                         │
│  ┌────────────────────────────────────────────────────┐     │
│  │        gpa_calculator.db (SQLite Database)         │     │
│  │                                                     │     │
│  │  Table: courses                                    │     │
│  │  ┌────────────────────────────────────────┐       │     │
│  │  │ id (INTEGER PRIMARY KEY AUTOINCREMENT) │       │     │
│  │  │ course_name (TEXT NOT NULL)            │       │     │
│  │  │ course_code (TEXT NOT NULL)            │       │     │
│  │  │ course_credit (INTEGER NOT NULL)       │       │     │
│  │  │ teacher1_name (TEXT NOT NULL)          │       │     │
│  │  │ teacher2_name (TEXT NOT NULL)          │       │     │
│  │  │ grade (TEXT NOT NULL)                  │       │     │
│  │  └────────────────────────────────────────┘       │     │
│  └────────────────────────────────────────────────────┘     │
└─────────────────────────────────────────────────────────────┘
```

## Data Flow Diagram

### Adding a Course
```
User clicks "Add Course"
         ↓
CourseEntryController.handleAddCourse()
         ↓
Creates Course object from form inputs
         ↓
CourseDataManager.addCourse(course)
         ↓
DatabaseService.insertCourse(course)
         ↓
SQLite Database (INSERT operation)
         ↓
Returns generated ID
         ↓
Course.setId(generatedId)
         ↓
ObservableList.add(course)  ←──── UI Auto-Updates
         ↓
notifyObservers(INSERT, course)
         ↓
CourseEntryController.onDataChanged()
         ↓
updateCalculateButtonState()
```

### Deleting a Course
```
User selects course and clicks "Delete"
         ↓
CourseEntryController.handleDeleteCourse()
         ↓
Get selected course from table
         ↓
CourseDataManager.deleteCourse(course)
         ↓
DatabaseService.deleteCourse(course.getId())
         ↓
SQLite Database (DELETE operation)
         ↓
Returns success boolean
         ↓
ObservableList.remove(course)  ←──── UI Auto-Updates
         ↓
notifyObservers(DELETE, course)
         ↓
CourseEntryController.onDataChanged()
         ↓
updateCalculateButtonState()
```

### Exporting to JSON
```
User clicks "Export JSON"
         ↓
CourseEntryController.handleExportJSON()
         ↓
FileChooser shows save dialog
         ↓
User selects file location
         ↓
CourseDataManager.getCourses()
         ↓
Convert ObservableList to ArrayList
         ↓
JSONUtil.exportToJSON(courses, filePath)
         ↓
Gson serializes courses to JSON
         ↓
Write JSON to file
         ↓
Show success/failure message
```

### Importing from JSON
```
User clicks "Import JSON"
         ↓
CourseEntryController.handleImportJSON()
         ↓
FileChooser shows open dialog
         ↓
User selects JSON file
         ↓
JSONUtil.importFromJSON(filePath)
         ↓
Read JSON from file
         ↓
Gson deserializes JSON to List<Course>
         ↓
For each course in list:
    CourseDataManager.addCourse(course)
         ↓
    DatabaseService.insertCourse(course)
         ↓
    SQLite Database (INSERT operation)
         ↓
    ObservableList.add(course)  ←──── UI Auto-Updates
         ↓
    notifyObservers(INSERT, course)
         ↓
Show import summary message
```

### Application Startup
```
main() launches JavaFX Application
         ↓
Main.start()
         ↓
DatabaseService.getInstance()
         ↓
Create/Open gpa_calculator.db
         ↓
Create tables if not exist
         ↓
CourseDataManager.getInstance()
         ↓
DatabaseService.getAllCourses()
         ↓
Load all courses from database
         ↓
Create ObservableList from courses
         ↓
Load Home.fxml
         ↓
User clicks "Start"
         ↓
Load CourseEntry.fxml
         ↓
CourseEntryController.initialize()
         ↓
Register controller as observer
         ↓
Bind table to dataManager.getCourses()
         ↓
UI displays all persisted courses
```

## Observer Pattern Details

```
┌─────────────────────────────────────────────────┐
│         CourseDataObserver Interface            │
│  ┌───────────────────────────────────────┐     │
│  │  onDataChanged(                       │     │
│  │    DataChangeType changeType,         │     │
│  │    Course affectedCourse              │     │
│  │  )                                    │     │
│  └───────────────────────────────────────┘     │
└─────────────────────────────────────────────────┘
                        ▲
                        │ implements
                        │
┌─────────────────────────────────────────────────┐
│       CourseEntryController                     │
│  • Registered as observer during initialize()   │
│  • Receives notifications on all data changes   │
│  • Updates UI state based on change type        │
└─────────────────────────────────────────────────┘

DataChangeType Enum:
• INSERT      - New course added
• UPDATE      - Existing course modified
• DELETE      - Course removed
• DELETE_ALL  - All courses cleared
• RELOAD      - Data reloaded from database
```

## Class Relationships

```
┌──────────────────┐
│      Main        │
│                  │
│  • Initializes   │
│    DatabaseService│
│  • Initializes   │
│    CourseDataManager│
│  • Loads UI      │
└──────────────────┘
         │
         ▼
┌──────────────────────────────────────────┐
│        Course (Model)                     │
│  ┌────────────────────────────────┐     │
│  │  • id: int          (NEW)       │     │
│  │  • courseName: String           │     │
│  │  • courseCode: String           │     │
│  │  • courseCredit: int            │     │
│  │  • teacher1Name: String         │     │
│  │  • teacher2Name: String         │     │
│  │  • grade: String                │     │
│  │                                 │     │
│  │  + Getters and Setters          │     │
│  └────────────────────────────────┘     │
└──────────────────────────────────────────┘
         ▲
         │ manages
         │
┌────────────────────────────────────────────┐
│     CourseDataManager (Singleton)          │
│  • ObservableList<Course>                  │
│  • List<CourseDataObserver>                │
│  • DatabaseService instance                │
│                                            │
│  + addCourse(), updateCourse()            │
│  + deleteCourse(), deleteAllCourses()     │
│  + getCourses(), reloadFromDatabase()     │
│  + addObserver(), removeObserver()        │
└────────────────────────────────────────────┘
         │
         ▼
┌────────────────────────────────────────────┐
│      DatabaseService (Singleton)           │
│  • Connection: SQLite                      │
│                                            │
│  + insertCourse()                         │
│  + getAllCourses(), getCourseById()       │
│  + updateCourse()                         │
│  + deleteCourse(), deleteAllCourses()     │
│  + close()                                │
└────────────────────────────────────────────┘
         │
         ▼
┌────────────────────────────────────────────┐
│    gpa_calculator.db (SQLite File)         │
│              courses table                 │
└────────────────────────────────────────────┘
```

## Technology Stack

```
┌─────────────────────────────────────────┐
│          Application Layer              │
│  • JavaFX 17.0.2                        │
│  • Java 11                              │
└─────────────────────────────────────────┘
                 │
                 ▼
┌─────────────────────────────────────────┐
│         Persistence Layer               │
│  • SQLite JDBC 3.42.0.0                 │
│  • SQLite Database Engine               │
└─────────────────────────────────────────┘
                 │
                 ▼
┌─────────────────────────────────────────┐
│         Serialization Layer             │
│  • Google Gson 2.10.1                   │
│  • JSON Format                          │
└─────────────────────────────────────────┘
                 │
                 ▼
┌─────────────────────────────────────────┐
│           Build Tools                   │
│  • Apache Maven 3.x                     │
│  • Maven Shade Plugin                   │
└─────────────────────────────────────────┘
```

## Design Patterns Used

1. **Singleton Pattern**
   - DatabaseService (single DB connection)
   - CourseDataManager (single data manager)

2. **Observer Pattern**
   - CourseDataManager as Subject
   - CourseEntryController as Observer
   - Automatic notifications on data changes

3. **MVC Pattern**
   - Model: Course, CourseDataManager, GPACalculator
   - View: FXML files
   - Controller: CourseEntryController, HomeController, GPAResultController

4. **Repository Pattern**
   - DatabaseService acts as repository
   - Abstracts data access layer

5. **Facade Pattern**
   - CourseDataManager provides simple interface
   - Hides complexity of database and observers

## Key Features Summary

✅ **Database Persistence** - All data saved to SQLite
✅ **Observable Pattern** - Reactive data management
✅ **JSON Support** - Import/Export functionality
✅ **CRUD Operations** - Full Create, Read, Update, Delete
✅ **Auto UI Updates** - JavaFX ObservableList binding
✅ **Observer Notifications** - Custom event handling
✅ **Singleton Management** - Centralized instances
✅ **Error Handling** - User-friendly messages
✅ **Resource Cleanup** - Proper DB connection closing
✅ **UI Preservation** - Original design maintained
