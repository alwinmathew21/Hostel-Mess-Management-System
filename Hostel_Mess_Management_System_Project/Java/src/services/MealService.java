
package services;

import model.Meal;
import java.io.*;

public class MealService {

    private final String fileName = "data/meals.txt";

    // Book meal
    public void bookMeal(Meal meal) {

        try {
            File folder = new File("data");

            if (!folder.exists()) {
                folder.mkdir();
            }

            BufferedWriter bw = new BufferedWriter(
                new FileWriter(fileName, true)
            );

            bw.write(meal.getStudentId() + "|" +
                     meal.getMealType() + "|" +
                     meal.getDate() + "|" +
                     meal.getPrice());

            bw.newLine();
            bw.close();

            System.out.println("Meal booked successfully!");

        } catch (IOException e) {
            System.out.println("Error saving meal record!");
        }
    }

    // View all meals
    public void viewMeals() {

        displayMeals(0);
    }

    // View meals for a particular student
    public void viewStudentMeals(int studentId) {

        displayMeals(studentId);
    }

    private void displayMeals(int studentId) {

        try {
            File file = new File(fileName);

            if (!file.exists()) {
                System.out.println("No meal records found.");
                return;
            }

            BufferedReader br = new BufferedReader(
                new FileReader(file)
            );

            String line;
            boolean found = false;

            while ((line = br.readLine()) != null) {

                String[] data = line.split("\\|");

                int id = Integer.parseInt(data[0]);

                if (studentId == 0 || id == studentId) {

                    found = true;

                    System.out.println("----------------------------");
                    System.out.println("Student ID: " + data[0]);
                    System.out.println("Meal Type: " + data[1]);
                    System.out.println("Date: " + data[2]);
                    System.out.println("Price: Rs. " + data[3]);
                }
            }

            br.close();

            if (!found) {
                System.out.println("No meal records found.");
            }

        } catch (IOException | NumberFormatException e) {
            System.out.println("Error reading meal records!");
        }
    }
}
