package util;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import model.Course;
import java.io.*;
import java.lang.reflect.Type;
import java.util.List;

/**
 * JSONUtil provides JSON import/export functionality for Course data
 */
public class JSONUtil {
    private static final Gson gson = new GsonBuilder().setPrettyPrinting().create();

    /**
     * Export courses to JSON file
     */
    public static boolean exportToJSON(List<Course> courses, String filePath) {
        try (Writer writer = new FileWriter(filePath)) {
            gson.toJson(courses, writer);
            return true;
        } catch (IOException e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Import courses from JSON file
     */
    public static List<Course> importFromJSON(String filePath) {
        try (Reader reader = new FileReader(filePath)) {
            Type courseListType = new TypeToken<List<Course>>(){}.getType();
            return gson.fromJson(reader, courseListType);
        } catch (IOException e) {
            e.printStackTrace();
            return null;
        }
    }

    /**
     * Convert courses to JSON string
     */
    public static String toJSON(List<Course> courses) {
        return gson.toJson(courses);
    }

    /**
     * Convert JSON string to courses list
     */
    public static List<Course> fromJSON(String json) {
        Type courseListType = new TypeToken<List<Course>>(){}.getType();
        return gson.fromJson(json, courseListType);
    }

    /**
     * Export single course to JSON string
     */
    public static String courseToJSON(Course course) {
        return gson.toJson(course);
    }

    /**
     * Convert JSON string to single course
     */
    public static Course courseFromJSON(String json) {
        return gson.fromJson(json, Course.class);
    }
}
