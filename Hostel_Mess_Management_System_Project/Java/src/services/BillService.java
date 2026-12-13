
package services;

import model.Student;
import java.io.*;
import java.util.ArrayList;

public class BillService {

    private final String mealFile = "data/meals.txt";
    private final String billFile = "data/bills.txt";

    // Generate bills for all registered students
    public void generateMonthlyBills(String monthYear,
                                     StudentService studentService) {

        ArrayList<Student> students = studentService.getAllStudents();

        if (students.isEmpty()) {
            System.out.println("No students registered.");
            return;
        }

        try {
            File folder = new File("data");
            if (!folder.exists()) {
                folder.mkdir();
            }

            ArrayList<String> records = new ArrayList<>();

            File file = new File(billFile);

            if (file.exists()) {

                BufferedReader br = new BufferedReader(
                    new FileReader(file)
                );

                String line;

                while ((line = br.readLine()) != null) {
                    records.add(line);
                }

                br.close();
            }

            for (Student student : students) {

                int breakfast = 0;
                int lunch = 0;
                int dinner = 0;

                File meals = new File(mealFile);

                if (meals.exists()) {

                    BufferedReader br = new BufferedReader(
                        new FileReader(meals)
                    );

                    String line;

                    while ((line = br.readLine()) != null) {

                        String[] data = line.split("\\|");

                        int id = Integer.parseInt(data[0]);

                        String[] dateParts = data[2].split("-");

                        if (dateParts.length != 3) {
                            continue;
                        }

                        String recordMonthYear =
                            dateParts[1] + "-" + dateParts[2];

                        if (id == student.getStudentId() &&
                            recordMonthYear.equals(monthYear)) {

                            if (data[1].equalsIgnoreCase("Breakfast")) {
                                breakfast++;
                            }
                            else if (data[1].equalsIgnoreCase("Lunch")) {
                                lunch++;
                            }
                            else if (data[1].equalsIgnoreCase("Dinner")) {
                                dinner++;
                            }
                        }
                    }

                    br.close();
                }

                double total = calculateBill(
                    breakfast, lunch, dinner
                );

                String newRecord =
                    student.getStudentId() + "|" +
                    monthYear + "|" +
                    breakfast + "|" +
                    lunch + "|" +
                    dinner + "|" +
                    total;

                // Replace previous bill for this student and month
                records.removeIf(record ->
                    record.startsWith(student.getStudentId() + "|" +
                                      monthYear + "|")
                );

                records.add(newRecord);
            }

            BufferedWriter bw = new BufferedWriter(
                new FileWriter(billFile)
            );

            for (String record : records) {
                bw.write(record);
                bw.newLine();
            }

            bw.close();

            System.out.println("Monthly bills generated successfully!");

        } catch (IOException | NumberFormatException e) {
            System.out.println("Error generating monthly bills!");
        }
    }

    // Calculate bill
    public double calculateBill(int breakfast,
                                int lunch,
                                int dinner) {

        return (breakfast * 50) +
               (lunch * 80) +
               (dinner * 80);
    }

    // Get bill amount
    public double getBillAmount(int studentId, String monthYear) {

        try {
            File file = new File(billFile);

            if (!file.exists()) {
                return -1;
            }

            BufferedReader br = new BufferedReader(
                new FileReader(file)
            );

            String line;

            while ((line = br.readLine()) != null) {

                String[] data = line.split("\\|");

                if (Integer.parseInt(data[0]) == studentId &&
                    data[1].equals(monthYear)) {

                    br.close();
                    return Double.parseDouble(data[5]);
                }
            }

            br.close();

        } catch (IOException | NumberFormatException e) {
            System.out.println("Error reading bill!");
        }

        return -1;
    }

    // Display individual student bill
    public void viewStudentBill(int studentId,
                                String monthYear,
                                double paidAmount) {

        try {
            File file = new File(billFile);

            if (!file.exists()) {
                System.out.println("No bills generated yet.");
                return;
            }

            BufferedReader br = new BufferedReader(
                new FileReader(file)
            );

            String line;
            boolean found = false;

            while ((line = br.readLine()) != null) {

                String[] data = line.split("\\|");

                if (Integer.parseInt(data[0]) == studentId &&
                    data[1].equals(monthYear)) {

                    found = true;

                    double total = Double.parseDouble(data[5]);
                    double due = total - paidAmount;

                    System.out.println("\n========== MONTHLY MESS BILL ==========");
                    System.out.println("Student ID: " + studentId);
                    System.out.println("Month: " + monthYear);

                    System.out.println("Breakfast: " + data[2] +
                                       " x Rs. 50");

                    System.out.println("Lunch: " + data[3] +
                                       " x Rs. 80");

                    System.out.println("Dinner: " + data[4] +
                                       " x Rs. 80");

                    System.out.println("---------------------------------------");
                    System.out.println("Total Bill: Rs. " + total);
                    System.out.println("Amount Paid: Rs. " + paidAmount);
                    System.out.println("Due Amount: Rs. " + due);

                    if (due <= 0) {
                        System.out.println("Status: PAID");
                    }
                    else if (paidAmount > 0) {
                        System.out.println("Status: PARTIALLY PAID");
                    }
                    else {
                        System.out.println("Status: UNPAID");
                    }

                    System.out.println("=======================================");

                    break;
                }
            }

            br.close();

            if (!found) {
                System.out.println("Bill not generated for this month.");
            }

        } catch (IOException | NumberFormatException e) {
            System.out.println("Error displaying bill!");
        }
    }

    // Calculate the complete bill from all meal records, regardless of month.
    public double getOverallBillAmount(int studentId) {
        int breakfast = 0, lunch = 0, dinner = 0;
        try {
            File file = new File(mealFile);
            if (!file.exists()) return 0;
            try (BufferedReader br = new BufferedReader(new FileReader(file))) {
                String line;
                while ((line = br.readLine()) != null) {
                    String[] data = line.split("\\|");
                    if (data.length < 2 || Integer.parseInt(data[0]) != studentId) continue;
                    if (data[1].equalsIgnoreCase("Breakfast")) breakfast++;
                    else if (data[1].equalsIgnoreCase("Lunch")) lunch++;
                    else if (data[1].equalsIgnoreCase("Dinner")) dinner++;
                }
            }
        } catch (IOException | NumberFormatException e) {
            System.out.println("Error calculating overall bill!");
        }
        return calculateBill(breakfast, lunch, dinner);
    }

    // Display the overall bill of a student using all meal records.
    public void viewOverallStudentBill(int studentId, double paidAmount) {
        int breakfast = 0;
        int lunch = 0;
        int dinner = 0;

        try {
            File file = new File(mealFile);
            if (file.exists()) {
                BufferedReader br = new BufferedReader(new FileReader(file));
                String line;
                while ((line = br.readLine()) != null) {
                    String[] data = line.split("\\|");
                    if (data.length < 3 || Integer.parseInt(data[0]) != studentId) {
                        continue;
                    }
                    if (data[1].equalsIgnoreCase("Breakfast")) breakfast++;
                    else if (data[1].equalsIgnoreCase("Lunch")) lunch++;
                    else if (data[1].equalsIgnoreCase("Dinner")) dinner++;
                }
                br.close();
            }

            double total = calculateBill(breakfast, lunch, dinner);
            double due = total - paidAmount;

            System.out.println("========== OVERALL STUDENT MESS BILL ==========");
            System.out.println("Student ID: " + studentId);
            System.out.println("Breakfast: " + breakfast + " x Rs. 50 = Rs. " + (breakfast * 50));
            System.out.println("Lunch: " + lunch + " x Rs. 80 = Rs. " + (lunch * 80));
            System.out.println("Dinner: " + dinner + " x Rs. 80 = Rs. " + (dinner * 80));
            System.out.println("-----------------------------------------------");
            System.out.println("Overall Bill: Rs. " + total);
            System.out.println("Total Amount Paid: Rs. " + paidAmount);
            System.out.println("Remaining Due: Rs. " + due);
            if (due <= 0) System.out.println("Status: PAID");
            else if (paidAmount > 0) System.out.println("Status: PARTIALLY PAID");
            else System.out.println("Status: UNPAID");
            System.out.println("===============================================");
        } catch (IOException | NumberFormatException e) {
            System.out.println("Error displaying overall student bill!");
        }
    }


}
