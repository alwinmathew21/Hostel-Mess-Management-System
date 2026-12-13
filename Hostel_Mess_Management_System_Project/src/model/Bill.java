package model;

public class Bill {

    private int studentId;
    private int breakfastCount;
    private int lunchCount;
    private int dinnerCount;

    // Constructor
    public Bill(int studentId, int breakfastCount,
                int lunchCount, int dinnerCount) {

        this.studentId = studentId;
        this.breakfastCount = breakfastCount;
        this.lunchCount = lunchCount;
        this.dinnerCount = dinnerCount;
    }

    // Calculate total bill
    public double calculateBill() {

        double total = (breakfastCount * 50)
                     + (lunchCount * 80)
                     + (dinnerCount * 80);

        return total;
    }

    // Display bill
    public void displayBill() {

        System.out.println("Student ID: " + studentId);
        System.out.println("Breakfast: " + breakfastCount);
        System.out.println("Lunch: " + lunchCount);
        System.out.println("Dinner: " + dinnerCount);

        System.out.println("Total Bill: Rs. " + calculateBill());
    }
}