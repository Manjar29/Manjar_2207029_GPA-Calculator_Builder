package model;

public class Course {
    private int id;
    private String courseName;
    private String courseCode;
    private int courseCredit;
    private String teacher1Name;
    private String teacher2Name;
    private String grade;

    public Course(String courseName, String courseCode, int courseCredit, String teacher1Name, String teacher2Name, String grade) {
        this.courseName = courseName;
        this.courseCode = courseCode;
        this.courseCredit = courseCredit;
        this.teacher1Name = teacher1Name;
        this.teacher2Name = teacher2Name;
        this.grade = grade;
    }

    public int getId() { return id; }
    public String getCourseName() { return courseName; }
    public String getCourseCode() { return courseCode; }
    public int getCourseCredit() { return courseCredit; }
    public String getTeacher1Name() { return teacher1Name; }
    public String getTeacher2Name() { return teacher2Name; }
    public String getGrade() { return grade; }

    public void setId(int id) { this.id = id; }
    public void setCourseName(String courseName) { this.courseName = courseName; }
    public void setCourseCode(String courseCode) { this.courseCode = courseCode; }
    public void setCourseCredit(int courseCredit) { this.courseCredit = courseCredit; }
    public void setTeacher1Name(String teacher1Name) { this.teacher1Name = teacher1Name; }
    public void setTeacher2Name(String teacher2Name) { this.teacher2Name = teacher2Name; }
    public void setGrade(String grade) { this.grade = grade; }
}