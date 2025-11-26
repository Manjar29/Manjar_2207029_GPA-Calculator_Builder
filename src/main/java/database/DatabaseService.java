package database;

import model.Course;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class DatabaseService {
    private static final String DB_URL = "jdbc:sqlite:gpa_calculator.db";
    private static DatabaseService instance;
    private Connection connection;

    private DatabaseService() {
        try {
            connection = DriverManager.getConnection(DB_URL);
            createTables();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public static DatabaseService getInstance() {
        if (instance == null) {
            instance = new DatabaseService();
        }
        return instance;
    }

    private void createTables() {
        String createTableSQL = "CREATE TABLE IF NOT EXISTS courses (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "course_name TEXT NOT NULL, " +
                "course_code TEXT NOT NULL, " +
                "course_credit INTEGER NOT NULL, " +
                "teacher1_name TEXT NOT NULL, " +
                "teacher2_name TEXT NOT NULL, " +
                "grade TEXT NOT NULL)";
        try (Statement stmt = connection.createStatement()) {
            stmt.execute(createTableSQL);
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // INSERT operation
    public int insertCourse(Course course) {
        String sql = "INSERT INTO courses(course_name, course_code, course_credit, teacher1_name, teacher2_name, grade) VALUES(?, ?, ?, ?, ?, ?)";
        try (PreparedStatement pstmt = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            pstmt.setString(1, course.getCourseName());
            pstmt.setString(2, course.getCourseCode());
            pstmt.setInt(3, course.getCourseCredit());
            pstmt.setString(4, course.getTeacher1Name());
            pstmt.setString(5, course.getTeacher2Name());
            pstmt.setString(6, course.getGrade());
            pstmt.executeUpdate();
            
            ResultSet rs = pstmt.getGeneratedKeys();
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return -1;
    }

    // SELECT ALL operation
    public List<Course> getAllCourses() {
        List<Course> courses = new ArrayList<>();
        String sql = "SELECT * FROM courses";
        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                Course course = new Course(
                    rs.getString("course_name"),
                    rs.getString("course_code"),
                    rs.getInt("course_credit"),
                    rs.getString("teacher1_name"),
                    rs.getString("teacher2_name"),
                    rs.getString("grade")
                );
                course.setId(rs.getInt("id"));
                courses.add(course);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return courses;
    }

    // SELECT BY ID operation
    public Course getCourseById(int id) {
        String sql = "SELECT * FROM courses WHERE id = ?";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                Course course = new Course(
                    rs.getString("course_name"),
                    rs.getString("course_code"),
                    rs.getInt("course_credit"),
                    rs.getString("teacher1_name"),
                    rs.getString("teacher2_name"),
                    rs.getString("grade")
                );
                course.setId(rs.getInt("id"));
                return course;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    // UPDATE operation
    public boolean updateCourse(Course course) {
        String sql = "UPDATE courses SET course_name = ?, course_code = ?, course_credit = ?, teacher1_name = ?, teacher2_name = ?, grade = ? WHERE id = ?";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, course.getCourseName());
            pstmt.setString(2, course.getCourseCode());
            pstmt.setInt(3, course.getCourseCredit());
            pstmt.setString(4, course.getTeacher1Name());
            pstmt.setString(5, course.getTeacher2Name());
            pstmt.setString(6, course.getGrade());
            pstmt.setInt(7, course.getId());
            int rowsAffected = pstmt.executeUpdate();
            return rowsAffected > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    // DELETE operation
    public boolean deleteCourse(int id) {
        String sql = "DELETE FROM courses WHERE id = ?";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            int rowsAffected = pstmt.executeUpdate();
            return rowsAffected > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    // DELETE ALL operation
    public boolean deleteAllCourses() {
        String sql = "DELETE FROM courses";
        try (Statement stmt = connection.createStatement()) {
            stmt.executeUpdate(sql);
            return true;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public void close() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
