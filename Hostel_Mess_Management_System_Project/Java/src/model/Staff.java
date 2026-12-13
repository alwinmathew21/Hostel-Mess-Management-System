package model;

public class Staff extends Person {

    private int staffId;
    private String role;
    private double salary;

    // Constructor
    public Staff(String name, int age, String phone,
                 int staffId, String role, double salary) {

        super(name, age, phone);

        this.staffId = staffId;
        this.role = role;
        this.salary = salary;
    }

    // Getter methods
    public int getStaffId() {
        return staffId;
    }

    public String getRole() {
        return role;
    }

    public double getSalary() {
        return salary;
    }

    // Display staff details
    @Override
    public void displayDetails() {

        super.displayDetails();

        System.out.println("Staff ID: " + staffId);
        System.out.println("Role: " + role);
        System.out.println("Salary: " + salary);
    }
}