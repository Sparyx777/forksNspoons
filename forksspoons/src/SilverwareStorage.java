/**
 * Teckla Holmes
 * CS2430-01 OOP Final Project
 * Incorporation of Data Resilency and Storage
 * Tasks are moved to storage in a JSON file via this class code
 * This code was developed with assistance from a Google AI inquiry set of
 * "How do I setup JSON in a Java app?", followed with "how do I setup JSON without GSON?"
 */

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;


public class SilverwareStorage {

    private static final String FILE_PATH = "silverware_data.json";

    public void saveTasks(List<Task> tasks) {
        List<String> jsonObjects = new ArrayList<>();
        for (Task task : tasks) {
            jsonObjects.add(task.toJson());
        }

        String jsonOutput = "[\n" + String.join(",\n", jsonObjects) + "\n]";
        try {
            Files.writeString(Paths.get(FILE_PATH), jsonOutput);
            System.out.println("-> Saved " + tasks.size() + " tasks to " + FILE_PATH);
        } catch (IOException e) {
            System.out.println("Error saving JSON: " + e.getMessage());
        }
    }

    public List<Task> loadTasks() {
        List<Task> loadedTasks = new ArrayList<>();
        Path path = Paths.get(FILE_PATH);

        if (!Files.exists(path)) {
            return loadedTasks;
        }

        try {
            List<String> lines = Files.readAllLines(path);
            for (String line : lines) {
                String trimmed = line.trim();
                if (!trimmed.startsWith("{")) continue; // Skip '[' and ']' lines from keys
                String type = extractString(trimmed, "type");
                //This line was tricky, as there was conflicting calls and recalls during adding the data storage process about
                //whether or not id should register on withdrawl as an int or a string.
                // As I wanted this to remain a number, we finally got integer datatype to comply across all files.
                int id = extractInt(trimmed,"id");
                String name = extractString(trimmed, "name");
                String description = extractString(trimmed, "description");
                LocalDate dueDate = LocalDate.parse(extractString(trimmed, "dueDate"));
                int energyCost = extractInt(trimmed, "energyCost");
                boolean isCompleted = extractBoolean(trimmed, "isCompleted");

                Task task;
                if ("FORK".equals(type)) {
                    int impact = extractInt(trimmed, "Impact");
                    task = new ForkTask(name, description, dueDate, energyCost, impact);
                }
                else {
                    String recurrence = extractString(trimmed, "recurrence");
                    task = new SpoonTask(name, description, dueDate, energyCost, recurrence);
                }
                if (id > 0) {
                    task.setId(id);//restores saved ID
                }

                if (isCompleted) {
                    task.markCompleted();
                }
                loadedTasks.add(task);
            }
            System.out.println("-> Loaded " + loadedTasks.size() + " tasks from " + FILE_PATH);
        } catch (IOException e) {
            System.out.println("Error loading JSON: " + e.getMessage());
        }

        return loadedTasks;
    }

    /* Regex Helpers to Parse Key-Value Pairs

    // Google AI search was used to help refine this method after test 6 in the testingSilverware file did not pass.
    // this was reconfigured to allow for the passage of more slashes to prevent inter-nested quotes in what is
    intended to be a string pass through, as though a user is adding quotes to a custom string to indicate sarcasm, or
    the intonation of "whatever" in the task description.
    This test had failed, and google offerred this as a workaround for the interior quotes, which amounts to more slashies.
    //
    */
    private String extractString(String json, String key) {
        Pattern pattern = Pattern.compile("\"" + key + "\":\\s*\"((?:\\\\.|[^\"\\\\])*)\"");
        Matcher matcher = pattern.matcher(json);
        if (matcher.find()) {
            return matcher.group(1)
                    .replace("\\\"", "\"")
                    .replace("\\\\", "\\")
                    .replace("\\n", "\n")
                    .replace("\\r", "\r");
        }
        return "";
    }

    private int extractInt(String json, String key) {
        Pattern pattern = Pattern.compile("\"" + key + "\":\\s*(-?\\d+)");
        Matcher matcher = pattern.matcher(json);
        return matcher.find() ? Integer.parseInt(matcher.group(1)) : 0;
    }

    private boolean extractBoolean(String json, String key) {
        Pattern pattern = Pattern.compile("\"" + key + "\":\\s*(true|false)");
        Matcher matcher = pattern.matcher(json);
        return matcher.find() && Boolean.parseBoolean(matcher.group(1));
    }
}


