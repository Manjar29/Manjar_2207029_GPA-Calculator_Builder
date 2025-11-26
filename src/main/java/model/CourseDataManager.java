package model;

import database.DatabaseService;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import java.util.ArrayList;
import java.util.List;

/**
 * CourseDataManager implements the Observable pattern.
 * It manages course data with database persistence and notifies observers of changes.
 */
public class CourseDataManager {
    private static CourseDataManager instance;
    private ObservableList<Course> courses;
    private ObservableList<Course> currentSessionCourses; // Courses added in current session
    private DatabaseService databaseService;
    private List<CourseDataObserver> observers;

    private CourseDataManager() {
        databaseService = DatabaseService.getInstance();
        observers = new ArrayList<>();
        currentSessionCourses = FXCollections.observableArrayList();
        loadCoursesFromDatabase();
    }

    public static CourseDataManager getInstance() {
        if (instance == null) {
            instance = new CourseDataManager();
        }
        return instance;
    }

    private void loadCoursesFromDatabase() {
        List<Course> dbCourses = databaseService.getAllCourses();
        courses = FXCollections.observableArrayList(dbCourses);
    }

    public ObservableList<Course> getCourses() {
        return courses;
    }

    public ObservableList<Course> getCurrentSessionCourses() {
        return currentSessionCourses;
    }

    public void clearCurrentSession() {
        currentSessionCourses.clear();
    }

    // INSERT operation with Observable notification
    public boolean addCourse(Course course) {
        int id = databaseService.insertCourse(course);
        if (id != -1) {
            course.setId(id);
            courses.add(course);
            currentSessionCourses.add(course); // Track as current session course
            notifyObservers(DataChangeType.INSERT, course);
            return true;
        }
        return false;
    }

    // UPDATE operation with Observable notification
    public boolean updateCourse(Course course) {
        boolean success = databaseService.updateCourse(course);
        if (success) {
            // Update the course in the observable list
            for (int i = 0; i < courses.size(); i++) {
                if (courses.get(i).getId() == course.getId()) {
                    courses.set(i, course);
                    break;
                }
            }
            notifyObservers(DataChangeType.UPDATE, course);
            return true;
        }
        return false;
    }

    // DELETE operation with Observable notification
    public boolean deleteCourse(Course course) {
        boolean success = databaseService.deleteCourse(course.getId());
        if (success) {
            courses.remove(course);
            currentSessionCourses.remove(course); // Remove from current session too
            notifyObservers(DataChangeType.DELETE, course);
            return true;
        }
        return false;
    }

    // DELETE ALL operation with Observable notification
    public boolean deleteAllCourses() {
        boolean success = databaseService.deleteAllCourses();
        if (success) {
            courses.clear();
            currentSessionCourses.clear(); // Clear current session too
            notifyObservers(DataChangeType.DELETE_ALL, null);
            return true;
        }
        return false;
    }

    // FETCH/RELOAD operation
    public void reloadFromDatabase() {
        loadCoursesFromDatabase();
        notifyObservers(DataChangeType.RELOAD, null);
    }

    // Observer pattern methods
    public void addObserver(CourseDataObserver observer) {
        if (!observers.contains(observer)) {
            observers.add(observer);
        }
    }

    public void removeObserver(CourseDataObserver observer) {
        observers.remove(observer);
    }

    private void notifyObservers(DataChangeType changeType, Course affectedCourse) {
        for (CourseDataObserver observer : observers) {
            observer.onDataChanged(changeType, affectedCourse);
        }
    }

    // Enum for data change types
    public enum DataChangeType {
        INSERT, UPDATE, DELETE, DELETE_ALL, RELOAD
    }

    // Observer interface
    public interface CourseDataObserver {
        void onDataChanged(DataChangeType changeType, Course affectedCourse);
    }
}
