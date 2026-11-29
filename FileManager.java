import java.io.*;
import java.util.ArrayList;
import java.util.List;

// Saves and loads employees in a plain text file (employees.txt) in the project folder.
public class FileManager {

    private static final String FILE_NAME = "employees.txt";

    public static List<Employee> load() {
        List<Employee> list = new ArrayList<>();
        File file = new File(FILE_NAME);

        if (!file.exists()) {                      // first run: create some sample data
            list.add(new FullTimeEmployee(1, "Rahim Uddin", "IT", "Developer", 60000, 8000));
            list.add(new AdministrativeStaff(2, "Karim Hossain", "HR", "HR Officer", 40000, 5000));
            list.add(new PartTimeEmployee(3, "Tanvir Ahmed", "Marketing", "Writer", 20000, 1000));
            try {
                save(list);
            } catch (IOException e) {
                System.out.println("Could not create sample file: " + e.getMessage());
            }
            return list;
        }

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty()) continue;
                try {
                    list.add(Employee.fromFileLine(line));
                } catch (Exception e) {
                    System.out.println("Skipping bad line: " + line);
                }
            }
        } catch (IOException e) {
            System.out.println("Could not read file: " + e.getMessage());
        }
        return list;
    }

    public static void save(List<Employee> list) throws IOException {
        try (PrintWriter writer = new PrintWriter(new FileWriter(FILE_NAME))) {
            for (Employee e : list) {
                writer.println(e.toFileLine());
            }
        }
    }
}
