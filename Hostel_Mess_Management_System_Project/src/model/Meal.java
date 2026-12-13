package model;

public class Meal {

    private int studentId;
    private String mealType;
    private String date;
    private double price;

    // Constructor
    public Meal(int studentId, String mealType, String date, double price) {

        this.studentId = studentId;
        this.mealType = mealType;
        this.date = date;
        this.price = price;
    }

    // Getter methods
    public int getStudentId() {
        return studentId;
    }

    public String getMealType() {
        return mealType;
    }

    public String getDate() {
        return date;
    }

    public double getPrice() {
        return price;
    }

    // Display meal details
    public void displayMeal() {

        System.out.println("Student ID: " + studentId);
        System.out.println("Meal Type: " + mealType);
        System.out.println("Date: " + date);
        System.out.println("Price: Rs. " + price);
    }
}