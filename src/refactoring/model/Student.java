package refactoring.model;

public class Student {
    private String id;
    private String name;

    public Student(String id, String name) {
        this.id = id;
        this.name = name;
    }

    public void addAccess(String courseId) {
        System.out.println("Student " + name + " granted access to course " + courseId);
    }
}
