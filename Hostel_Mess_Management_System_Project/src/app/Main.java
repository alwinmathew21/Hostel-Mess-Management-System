package app;

import javax.swing.*;
import java.awt.*;
import java.io.*;
import model.*;
import services.*;

public class Main extends JFrame {
    private final StudentService students = new StudentService();
    private final MealService meals = new MealService();
    private final BillService bills = new BillService();
    private final PaymentService payments = new PaymentService(bills);

    private final CardLayout cards = new CardLayout();
    private final JPanel mainPanel = new JPanel(cards);
    private Student loggedInStudent;

    public Main() {
        setTitle("Hostel Mess Management System");
        setSize(850, 600);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        mainPanel.add(loginPanel(), "LOGIN");
        mainPanel.add(adminPanel(), "ADMIN");
        mainPanel.add(studentPanel(), "STUDENT");
        add(mainPanel, BorderLayout.CENTER);

    }

    // First screen: user chooses Admin or Student login.
    private JPanel loginPanel() {
        JPanel panel = new JPanel(new GridLayout(0, 1, 12, 12));
        panel.setBorder(BorderFactory.createEmptyBorder(70, 220, 70, 220));

        JLabel title = new JLabel("HOSTEL MESS MANAGEMENT SYSTEM", SwingConstants.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 21));
        panel.add(title);
        panel.add(new JLabel("Please select your login type", SwingConstants.CENTER));

        JButton adminLogin = new JButton("Admin Login");
        adminLogin.addActionListener(e -> doAdminLogin());
        panel.add(adminLogin);

        JButton studentLogin = new JButton("Student Login");
        studentLogin.addActionListener(e -> doStudentLogin());
        panel.add(studentLogin);

        JButton register = new JButton("New Student? Register Here");
        register.addActionListener(e -> runWithDialog(this::registerStudent));
        panel.add(register);
        return panel;
    }

    private JPanel adminPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));
        JLabel heading = new JLabel("ADMIN DASHBOARD", SwingConstants.CENTER);
        heading.setFont(new Font("Arial", Font.BOLD, 20));
        panel.add(heading, BorderLayout.NORTH);

        JPanel buttons = new JPanel(new GridLayout(0, 3, 10, 10));
        addButton(buttons, "Register Student", this::registerStudent);
        addButton(buttons, "View All Students", () -> students.viewStudents());
        addButton(buttons, "Search Student", () -> {
            Integer id = number("Student ID");
            if (id != null) students.searchStudent(id);
        });
        addButton(buttons, "Update Student", this::updateStudent);
        addButton(buttons, "Delete Student", () -> {
            Integer id = number("Student ID");
            if (id != null && confirm("Delete student " + id + "?")) students.deleteStudent(id);
        });
        addButton(buttons, "View All Meals", () -> meals.viewMeals());
        addButton(buttons, "View All Payments", () -> payments.viewAllPayments());
        addButton(buttons, "View Overall Student Bill", () -> {
            Integer id = number("Student ID");
            if (id != null)
                bills.viewOverallStudentBill(id, payments.getOverallTotalPaid(id));
        });
        panel.add(buttons, BorderLayout.CENTER);

        JButton logout = new JButton("Logout");
        logout.addActionListener(e -> showLogin());
        JPanel bottom = new JPanel();
        bottom.add(logout);
        panel.add(bottom, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel studentPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(15, 30, 15, 30));
        JLabel heading = new JLabel("STUDENT DASHBOARD", SwingConstants.CENTER);
        heading.setFont(new Font("Arial", Font.BOLD, 20));
        panel.add(heading, BorderLayout.NORTH);

        JPanel buttons = new JPanel(new GridLayout(0, 2, 10, 10));
        addButton(buttons, "View My Profile", this::viewProfile);
        addButton(buttons, "Book Meal", () -> bookMeal(loggedInStudent));
        addButton(buttons, "View My Meals", () -> meals.viewStudentMeals(loggedInStudent.getStudentId()));
        addButton(buttons, "View Overall Bill", this::viewMyBill);
        addButton(buttons, "Make Payment", this::makePayment);
        addButton(buttons, "Payment History", () -> payments.viewStudentPayments(loggedInStudent.getStudentId()));
        panel.add(buttons, BorderLayout.CENTER);

        JButton logout = new JButton("Logout");
        logout.addActionListener(e -> {
            loggedInStudent = null;
            showLogin();
        });
        JPanel bottom = new JPanel();
        bottom.add(logout);
        panel.add(bottom, BorderLayout.SOUTH);
        return panel;
    }

    private void doAdminLogin() {
        String id = ask("Admin ID");
        if (id == null) return;
        JPasswordField passwordField = new JPasswordField();
        int result = JOptionPane.showConfirmDialog(this, passwordField, "Admin Password", JOptionPane.OK_CANCEL_OPTION);
        if (result != JOptionPane.OK_OPTION) return;
        String password = new String(passwordField.getPassword());
        if ("admin".equals(id) && "admin123".equals(password)) {
            cards.show(mainPanel, "ADMIN");
        } else {
            message("Invalid Admin ID or Password!");
        }
    }

    private void doStudentLogin() {
        Integer id = number("Student ID");
        if (id == null) return;
        JPasswordField passwordField = new JPasswordField();
        int result = JOptionPane.showConfirmDialog(this, passwordField, "Student Password", JOptionPane.OK_CANCEL_OPTION);
        if (result != JOptionPane.OK_OPTION) return;
        loggedInStudent = students.authenticateStudent(id, new String(passwordField.getPassword()));
        if (loggedInStudent == null) {
            message("Invalid Student ID or Password!");
            return;
        }
        cards.show(mainPanel, "STUDENT");
    }

    private void registerStudent() {
        try {
            String idText = ask("Student ID"); if (idText == null) return;
            int id = Integer.parseInt(idText);
            String name = ask("Name"); if (name == null) return;
            int age = Integer.parseInt(ask("Age"));
            String phone = ask("Phone");
            String room = ask("Room Number");
            String course = ask("Course");
            String password = ask("Create Password");
            if (phone == null || room == null || course == null || password == null) return;
            students.addStudent(new Student(name, age, phone, id, room, course, password));
            message("Student registration completed.");
        } catch (Exception ex) { message("Please enter valid student details."); }
    }

    private void viewProfile() {
        Student s = loggedInStudent;
        message("Name: " + s.getName() + "\nAge: " + s.getAge() + "\nPhone: " + s.getPhone()
            + "\nStudent ID: " + s.getStudentId() + "\nRoom: " + s.getRoomNumber() + "\nCourse: " + s.getCourse());
    }

    private void viewMyBill() {
        int id = loggedInStudent.getStudentId();
        bills.viewOverallStudentBill(id, payments.getOverallTotalPaid(id));
    }

    private void makePayment() {
        int studentId = loggedInStudent.getStudentId();
        double totalBill = bills.getOverallBillAmount(studentId);
        double totalPaid = payments.getOverallTotalPaid(studentId);
        double dueAmount = totalBill - totalPaid;

        if (dueAmount <= 0) {
            message("You have no pending amount. Your overall bill is fully paid.");
            return;
        }

        String input = JOptionPane.showInputDialog(this,
            "Your total due amount is: Rs. " + String.format("%.2f", dueAmount) +
            "\nEnter amount to pay:", "Make Payment", JOptionPane.QUESTION_MESSAGE);
        if (input == null) return;
        try {
            double amount = Double.parseDouble(input);
            payments.pay(studentId, amount);
        } catch (NumberFormatException ex) {
            message("Please enter a valid amount.");
        }
    }

    // Admin can update every student field except the Student ID.
    private void updateStudent() {
        Integer id = number("Enter Student ID to update");
        if (id == null) return;
        Student current = students.getStudentById(id);
        if (current == null) {
            message("Student not found!");
            return;
        }

        JTextField name = new JTextField(current.getName());
        JTextField age = new JTextField(String.valueOf(current.getAge()));
        JTextField phone = new JTextField(current.getPhone());
        JTextField room = new JTextField(current.getRoomNumber());
        JTextField course = new JTextField(current.getCourse());
        JPasswordField password = new JPasswordField(current.getPassword());
        JPanel form = new JPanel(new GridLayout(0, 2, 8, 8));
        form.add(new JLabel("Student ID (cannot change)"));
        JTextField fixedId = new JTextField(String.valueOf(id));
        fixedId.setEditable(false);
        form.add(fixedId);
        form.add(new JLabel("Name")); form.add(name);
        form.add(new JLabel("Age")); form.add(age);
        form.add(new JLabel("Phone")); form.add(phone);
        form.add(new JLabel("Room Number")); form.add(room);
        form.add(new JLabel("Course")); form.add(course);
        form.add(new JLabel("Password")); form.add(password);

        int result = JOptionPane.showConfirmDialog(this, form, "Update Student Details",
            JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (result != JOptionPane.OK_OPTION) return;
        try {
            students.updateStudent(id, name.getText().trim(), Integer.parseInt(age.getText().trim()),
                phone.getText().trim(), room.getText().trim(), course.getText().trim(),
                new String(password.getPassword()));
        } catch (NumberFormatException ex) {
            message("Please enter a valid age.");
        }
    }

    private void bookMeal(Student student) {
        if (student == null) return;
        String[] types = {"Breakfast - Rs. 50", "Lunch - Rs. 80", "Dinner - Rs. 80"};
        String selected = (String) JOptionPane.showInputDialog(this, "Select meal", "Book Meal",
            JOptionPane.PLAIN_MESSAGE, null, types, types[0]);
        if (selected == null) return;
        String type = selected.startsWith("Breakfast") ? "Breakfast" : selected.startsWith("Lunch") ? "Lunch" : "Dinner";
        double price = type.equals("Breakfast") ? 50 : 80;
        String date = ask("Date (DD-MM-YYYY)");
        if (date == null || date.length() != 10) { message("Enter date as DD-MM-YYYY."); return; }
        meals.bookMeal(new Meal(student.getStudentId(), type, date, price));
        bills.generateMonthlyBills(date.substring(3, 10), students);
    }

    private void showLogin() { cards.show(mainPanel, "LOGIN"); }

    private void addButton(JPanel panel, String text, Runnable action) {
        JButton button = new JButton(text);
        button.addActionListener(e -> {
            runWithDialog(action);
        });
        panel.add(button);
    }
    private String ask(String label) { return JOptionPane.showInputDialog(this, label); }
    private Integer number(String label) {
        try { String s = ask(label); return s == null ? null : Integer.parseInt(s); }
        catch (Exception e) { message("Enter a valid number."); return null; }
    }
    private Double decimal(String label) {
        try { String s = ask(label); return s == null ? null : Double.parseDouble(s); }
        catch (Exception e) { message("Enter a valid amount."); return null; }
    }
    private boolean confirm(String text) {
        return JOptionPane.showConfirmDialog(this, text, "Confirm", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION;
    }
    private void message(String text) { JOptionPane.showMessageDialog(this, text); }

    // Runs an existing service method and displays its printed result in a dialog box.
    private void runWithDialog(Runnable action) {
        PrintStream oldOut = System.out;
        ByteArrayOutputStream result = new ByteArrayOutputStream();
        try (PrintStream capture = new PrintStream(result)) {
            System.setOut(capture);
            action.run();
        } catch (Exception ex) {
            message("Something went wrong. Please check the entered values.");
        } finally {
            System.setOut(oldOut);
        }

        String text = result.toString().trim();
        if (!text.isEmpty()) {
            JTextArea area = new JTextArea(text, 14, 38);
            area.setEditable(false);
            area.setFont(new Font("Monospaced", Font.PLAIN, 13));
            area.setCaretPosition(0);
            JOptionPane.showMessageDialog(this, new JScrollPane(area),
                "Result", JOptionPane.INFORMATION_MESSAGE);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new Main().setVisible(true));
    }
}
