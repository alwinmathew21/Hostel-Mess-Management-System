
package model;

public class Student extends Person {

    private int studentId;
    private String roomNumber;
    private String course;
    private String password;

    public Student(String name, int age, String phone,
                   int studentId, String roomNumber,
                   String course, String password) {

        super(name, age, phone);

        this.studentId = studentId;
        this.roomNumber = roomNumber;
        this.course = course;
        this.password = password;
    }

    public int getStudentId() {
        return studentId;
    }

    public String getRoomNumber() {
        return roomNumber;
    }

    public String getCourse() {
        return course;
    }

    public String getPassword() {
        return password;
    }

    @Override
    public void displayDetails() {

        super.displayDetails();

        System.out.println("Student ID: " + studentId);
        System.out.println("Room Number: " + roomNumber);
        System.out.println("Course: " + course);
    }
}
