package onlineportal;
public class Student {
    private String name;
    private String email;
    private String course;
    private String department;

    public Student(String name, String email, String course, String department) {
        this.name = name;
        this.email = email;
        this.course = course;
        this.department = department;
    }

    @Override
    public String toString() {
        return name + "," + email + "," + course + "," + department;
    }
}
