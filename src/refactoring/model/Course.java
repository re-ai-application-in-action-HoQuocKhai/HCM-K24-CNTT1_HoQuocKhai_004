package refactoring.model;

public class Course {
    private String id;
    private double price;

    public Course(String id, double price) {
        this.id = id;
        this.price = price;
    }

    public String getId() {
        return id;
    }

    public double getPrice() {
        return price;
    }
}
