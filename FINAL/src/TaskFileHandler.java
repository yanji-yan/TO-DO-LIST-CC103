import java.io.*;
import java.util.ArrayList;

public class TaskFileHandler {
    private static final String FILE_NAME = "data/tasks.txt";

    // Save tasks to file
    public static void save(ArrayList<String> tasks, ArrayList<Boolean> status) {
        try {
            PrintWriter writer = new PrintWriter(new FileWriter(FILE_NAME));
            
            for (int i = 0; i < tasks.size(); i++) {
                writer.println(tasks.get(i) + "|" + status.get(i));
            }
            
            writer.close();
            
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    // Load tasks from file
    public static ArrayList<String[]> load() {
        ArrayList<String[]> data = new ArrayList<>();
        
        try {
            BufferedReader reader = new BufferedReader(new FileReader(FILE_NAME));
            String line;
            
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split("\\|");
                data.add(parts);
            }
            
            reader.close();
            
        } catch (IOException e) {
            // File doesn't exist - return empty list
        }
        
        return data;
    }
}