package model;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class GPACalculator {
    private static final Map<String, Double> gradePoints;
    static {
        gradePoints = new HashMap<>();
        gradePoints.put("A+", 4.0);
        gradePoints.put("A", 4.0);
        gradePoints.put("A-", 3.7);
        gradePoints.put("B+", 3.3);
        gradePoints.put("B", 3.0);
        gradePoints.put("B-", 2.7);
        gradePoints.put("C+", 2.3);
        gradePoints.put("C", 2.0);
        gradePoints.put("C-", 1.7);
        gradePoints.put("D+", 1.3);
        gradePoints.put("D", 1.0);
        gradePoints.put("F", 0.0);
    }

    public static double calculateGPA(List<Course> courses) {
        double totalPoints = 0;
        int totalCredits = 0;
        for (Course course : courses) {
            Double points = gradePoints.get(course.getGrade());
            if (points != null) {
                totalPoints += points * course.getCourseCredit();
                totalCredits += course.getCourseCredit();
            }
        }
        return totalCredits == 0 ? 0 : totalPoints / totalCredits;
    }
}