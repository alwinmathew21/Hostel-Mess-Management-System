
package services;

import interfaces.Payment;
import java.io.*;
import java.time.LocalDate;

public class PaymentService implements Payment {

    private final String fileName = "data/payments.txt";

    private BillService billService;

    public PaymentService(BillService billService) {
        this.billService = billService;
    }

    // Make a payment towards the student's complete outstanding balance.
    @Override
    public void pay(int studentId, double amount) {
        double billAmount = billService.getOverallBillAmount(studentId);
        double alreadyPaid = getOverallTotalPaid(studentId);
        double dueAmount = billAmount - alreadyPaid;

        if (dueAmount <= 0) {
            System.out.println("Your overall bill is already fully paid!");
            return;
        }
        if (amount <= 0) {
            System.out.println("Enter a valid payment amount!");
            return;
        }
        if (amount > dueAmount) {
            System.out.println("Payment exceeds your due amount!");
            System.out.println("Maximum payable amount: Rs. " + dueAmount);
            return;
        }

        try {
            File folder = new File("data");
            if (!folder.exists()) folder.mkdir();
            try (BufferedWriter bw = new BufferedWriter(new FileWriter(fileName, true))) {
                String paymentDate = LocalDate.now().toString();
                // OVERALL is retained in the second column for compatibility with existing records.
                bw.write(studentId + "|OVERALL|" + amount + "|" + paymentDate);
                bw.newLine();
            }
            double newDue = dueAmount - amount;
            System.out.println("Payment successful!");
            System.out.println("Amount Paid: Rs. " + amount);
            System.out.println("Remaining Overall Due: Rs. " + newDue);
            System.out.println(newDue <= 0 ? "Payment Status: PAID" : "Payment Status: PARTIALLY PAID");
        } catch (IOException e) {
            System.out.println("Error saving payment!");
        }
    }

    // Calculate total amount paid by a student for a month
    public double getTotalPaid(int studentId, String monthYear) {

        double totalPaid = 0;

        try {
            File file = new File(fileName);

            if (!file.exists()) {
                return 0;
            }

            BufferedReader br = new BufferedReader(
                new FileReader(file)
            );

            String line;

            while ((line = br.readLine()) != null) {

                String[] data = line.split("\\|");

                if (Integer.parseInt(data[0]) == studentId &&
                    data[1].equals(monthYear)) {

                    totalPaid += Double.parseDouble(data[2]);
                }
            }

            br.close();

        } catch (IOException | NumberFormatException e) {
            System.out.println("Error reading payment records!");
        }

        return totalPaid;
    }

    // View all payment records (Admin)
    public void viewAllPayments() {

        displayPayments(0);
    }

    // View payment history for one student
    public void viewStudentPayments(int studentId) {

        displayPayments(studentId);
    }

    private void displayPayments(int studentId) {

        try {
            File file = new File(fileName);

            if (!file.exists()) {
                System.out.println("No payment records found.");
                return;
            }

            BufferedReader br = new BufferedReader(
                new FileReader(file)
            );

            String line;
            boolean found = false;

            System.out.println("\n========== PAYMENT HISTORY ==========");

            while ((line = br.readLine()) != null) {

                String[] data = line.split("\\|");

                int id = Integer.parseInt(data[0]);

                if (studentId == 0 || id == studentId) {

                    found = true;

                    System.out.println("----------------------------");
                    System.out.println("Student ID: " + data[0]);
                    System.out.println("Payment For: " + data[1]);
                    System.out.println("Amount Paid: Rs. " + data[2]);
                    System.out.println("Payment Date: " + data[3]);
                }
            }

            br.close();

            if (!found) {
                System.out.println("No payment records found.");
            }

        } catch (IOException | NumberFormatException e) {
            System.out.println("Error reading payment history!");
        }
    }

    // Calculate all payments made by a student, across every month.
    public double getOverallTotalPaid(int studentId) {
        double totalPaid = 0;
        try {
            File file = new File(fileName);
            if (!file.exists()) return 0;

            BufferedReader br = new BufferedReader(new FileReader(file));
            String line;
            while ((line = br.readLine()) != null) {
                String[] data = line.split("\\|");
                if (data.length >= 3 && Integer.parseInt(data[0]) == studentId) {
                    totalPaid += Double.parseDouble(data[2]);
                }
            }
            br.close();
        } catch (IOException | NumberFormatException e) {
            System.out.println("Error reading payment records!");
        }
        return totalPaid;
    }


}
