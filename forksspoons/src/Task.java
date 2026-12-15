/**
 * Teckla Holmes
 * CS2430-01
 * Final Project
 * I want to create a task tracking app that lists both spoons and forks levels of tasks.
 * Spoons are regularly occurring tasks that consume energy to complete
 * Forks are urgent tasks that tend to get in the way of being able to complete other items until they are resolved.
 *
 *  * We're starting with something that prints and stores progress on the console, as we need something to deliver.
 *  * Tasks would likely start as an abstract class, as all types of tasks have common identifying traits:
 *  * Names, Id's, Due dates, energy level needed to complete
 *  *
 *  */

import java.time.LocalDate;  // needed to be able to bring in time stamps and dates for both recurrence and due dates
import java.util.List;

public abstract class Task {
    private static int idCounter = 1;
    //protected means that package and child class files will be able to access all variables.
    //private excludes this only to child class files and requires getters and setters which are already established.
    private int id;
    private String name;
    private String description;
    private LocalDate dueDate;
    private int energyCost;
    private boolean isCompleted;



    public Task(String name, String description, LocalDate dueDate, int energyCost, boolean isCompleted) {
        this.id = idCounter++; //provides a uniqueID number f
        // or each newly created task
        this.name = name;
        this.dueDate = dueDate;
        this.energyCost = energyCost;
        this.isCompleted = isCompleted;
        this.description = description;
    }
    //***This code was developed with assistance from a Google AI inquiry set of
    //Intor to Java was initially checked, including Chapters 31 through 37 from the online pdf's, but no chapter
    //included JSON, nor the syntax on how to incorporate it.
    // * "How do I setup JSON in a Java app?", followed with "how do I setup JSON without GSON?"
    public abstract String toJson();

    //Converts strings to plain text to be able to stored more efficiently and saved as a CSV - each single line is one task entry.
    protected String escapeJson(String text) {
        if (text == null) {
            return "";
        }
        return text
                .replace("\\", "\\\\") // Escape backslashes first
                .replace("\"", "\\\"") // Escape double quotes so JSON doesn't break
                .replace("\n", "\\n")  // Escape newlines so each task stays on 1 line
                .replace("\r", "\\r"); // Escape carriage returns
    }


    //
    public static void syncIdCounter(List<Task> loadedTasks) {
        int maxId = 0;
        for (Task t : loadedTasks) {
        try {
            if(t!=null && t.getId() > maxId){maxId = t.getId();}
        } catch (NumberFormatException ignored) {// Ignore custom non-numeric IDs
        }
        }
        idCounter = maxId + 1;
    }

    //*** Each of these below getters and setters were generated via IntelliJ Code Generation for getters and setters.
    public abstract String getTaskType();

    public static int getIdCounter() {
        return idCounter;
    }

    public static void setIdCounter(int idCounter) {
        Task.idCounter = idCounter;
    }

    public Integer getId() {return id;}

    public void setId(int id) {
        if(id > 0) {
            this.id = id;
        }
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        if(name == null || name.trim().isEmpty()){
            this.name = "Untitled Task";
        } else{
            this.name = name.trim();
        }
    }

    public LocalDate getDueDate() {
        return dueDate;
    }

    public void setDueDate(LocalDate dueDate) {
        this.dueDate = (dueDate == null) ? LocalDate.now() : dueDate;
    }

    public int getEnergyCost() {
        return energyCost;
    }

    public void setEnergyCost(int energyCost) {

        this.energyCost = Math.max(1,Math.min(10,energyCost));
    }

    public boolean isCompleted() {
        return isCompleted;
    }

    public void setCompleted(boolean completed) {
        isCompleted = completed;
    }

    public void markCompleted() {
        this.isCompleted = true;
    }

    public String getDescription() {
        return description;
    }
    //validating setter as generated code does not validate these entries.
    public void setDescription(String description) {
        this.description = (description == null) ? "" : description.trim();
    }


    @Override
    public String toString() {
        String status = isCompleted ? "[X]" : "[ ]";
        return String.format("%s #%d [%s] %s | Due: %s | Energy: %d",
                status, id, getTaskType(), name, dueDate, energyCost);
    }
}

