import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.text.DecimalFormat;
import java.util.Random;

public class StudentDataGenerator {
    private static final int TOTAL_STUDENTS = 5000;

    private static final String[] FIRST_NAMES = {
        "John", "Emma", "Michael", "Olivia", "James", "Sophia",
        "Daniel", "Ava", "David", "Isabella", "Chris", "Mia",
        "Liam", "Noah", "Ethan", "Lucas", "Ella", "Amelia"
    };

    private static final String[] LAST_NAMES = {
        "Smith", "Johnson", "Williams", "Brown", "Jones", "Garcia",
        "Miller", "Davis", "Martinez", "Taylor", "Anderson", "Lee",
        "Walker", "Moore", "Clark", "Hall", "Allen", "Young"
    };

    public static void main(String[] args) {
        String fileName = "students.csv";
        Random random = new Random();
        DecimalFormat df = new DecimalFormat("#.##");

        try (PrintWriter writer = new PrintWriter(new FileWriter(fileName))) {
            // Header
            writer.println("RollNo,Name,Marks");

            for (int i = 1; i <= TOTAL_STUDENTS; i++) {
                String rollNo = String.format("R%05d", i);

                String firstName = FIRST_NAMES[random.nextInt(FIRST_NAMES.length)];
                String lastName = LAST_NAMES[random.nextInt(LAST_NAMES.length)];
                String fullName = firstName + " " + lastName;

                double rawMark = 40 + (random.nextDouble() * 60); // Marks between 40.00 to 100.00
                String marks = df.format(rawMark); // Rounded to 2 decimal digits

                writer.println(rollNo + "," + fullName + "," + marks);
            }

            System.out.println("✅ students.csv generated with " + TOTAL_STUDENTS + " students.");

        } catch (IOException e) {
            System.err.println("❌ Error writing file: " + e.getMessage());
        }
    }
}