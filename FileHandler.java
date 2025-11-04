package onlineportal;
import java.io.*;

public class FileHandler {
    public static synchronized void save(Student s) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter("registrations.txt", true))) {
            writer.write(s.toString());
            writer.newLine();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
