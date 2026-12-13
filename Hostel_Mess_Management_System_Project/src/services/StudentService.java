
package services;

import model.Student;
import java.io.*;
import java.util.ArrayList;

public class StudentService {

    private final String fileName = "data/students.txt";

    // Register a student
    public void addStudent(Student student) {

        try {
            File folder = new File("data");
            if (!folder.exists()) {
                folder.mkdir();
            }

            if (getStudentById(student.getStudentId()) != null) {
                System.out.println("Student ID already exists!");
                return;
            }

            BufferedWriter bw = new BufferedWriter(
                new FileWriter(fileName, true)
            );

            bw.write(student.getStudentId() + "|" +
                     student.getName() + "|" +
                     student.getAge() + "|" +
                     student.getPhone() + "|" +
                     student.getRoomNumber() + "|" +
                     student.getCourse() + "|" +
                     student.getPassword());

            bw.newLine();
            bw.close();

            System.out.println("Student registered successfully!");

        } catch (IOException e) {
            System.out.println("Error saving student record!");
        }
    }

    // Get all students
    public ArrayList<Student> getAllStudents() {

        ArrayList<Student> students = new ArrayList<>();

        try {
            File file = new File(fileName);

            if (!file.exists()) {
                return students;
            }

            BufferedReader br = new BufferedReader(
                new FileReader(file)
            );

            String line;

            while ((line = br.readLine()) != null) {

                String[] data = line.split("\\|", -1);

                Student student = new Student(
                    data[1],
                    Integer.parseInt(data[2]),
                    data[3],
                    Integer.parseInt(data[0]),
                    data[4],
                    data[5],
                    data[6]
                );

                students.add(student);
            }

            br.close();

        } catch (IOException | NumberFormatException e) {
            System.out.println("Error reading student records!");
        }

        return students;
    }

    // Find student using ID
    public Student getStudentById(int studentId) {

        ArrayList<Student> students = getAllStudents();

        for (Student student : students) {

            if (student.getStudentId() == studentId) {
                return student;
            }
        }

        return null;
    }

    // Student login authentication
    public Student authenticateStudent(int studentId, String password) {

        Student student = getStudentById(studentId);

        if (student != null &&
            student.getPassword().equals(password)) {

            return student;
        }

        return null;
    }

    // Display all students
    public void viewStudents() {

        ArrayList<Student> students = getAllStudents();

        if (students.isEmpty()) {
            System.out.println("No student records found.");
            return;
        }

        for (Student student : students) {

            System.out.println("----------------------------");
            student.displayDetails();
        }
    }

    // Search student
    public void searchStudent(int studentId) {

        Student student = getStudentById(studentId);

        if (student == null) {
            System.out.println("Student not found!");
        } else {
            System.out.println("Student Found!");
            student.displayDetails();
        }
    }

    // Update all student details except the Student ID.
    public void updateStudent(int studentId, String newName, int newAge,
                              String newPhone, String newRoomNumber,
                              String newCourse, String newPassword) {

        ArrayList<Student> students = getAllStudents();
        boolean found = false;
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(fileName))) {
            for (Student student : students) {
                if (student.getStudentId() == studentId) found = true;
                String name = student.getName();
                int age = student.getAge();
                String phone = student.getPhone();
                String room = student.getRoomNumber();
                String course = student.getCourse();
                String password = student.getPassword();

                if (student.getStudentId() == studentId) {
                    name = newName;
                    age = newAge;
                    phone = newPhone;
                    room = newRoomNumber;
                    course = newCourse;
                    password = newPassword;
                }
                bw.write(student.getStudentId() + "|" + name + "|" + age + "|" +
                         phone + "|" + room + "|" + course + "|" + password);
                bw.newLine();
            }
        } catch (IOException e) {
            System.out.println("Error updating student!");
            return;
        }
        System.out.println(found ? "Student updated successfully!" : "Student not found!");
    }

    // Delete student
    public void deleteStudent(int studentId) {

        ArrayList<Student> students = getAllStudents();

        boolean found = false;

        try {
            BufferedWriter bw = new BufferedWriter(
                new FileWriter(fileName)
            );

            for (Student student : students) {

                if (student.getStudentId() == studentId) {
                    found = true;
                    continue;
                }

                bw.write(student.getStudentId() + "|" +
                         student.getName() + "|" +
                         student.getAge() + "|" +
                         student.getPhone() + "|" +
                         student.getRoomNumber() + "|" +
                         student.getCourse() + "|" +
                         student.getPassword());

                bw.newLine();
            }

            bw.close();

            if (found) {
                System.out.println("Student deleted successfully!");
            } else {
                System.out.println("Student not found!");
            }

        } catch (IOException e) {
            System.out.println("Error deleting student!");
        }
    }
}
