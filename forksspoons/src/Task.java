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

public abstract class Task {
    private static int idCounter = 1;

    protected int id;
    protected String name;
    protected String description;
    protected LocalDate dueDate;
    protected int energyCost;
    protected boolean isCompleted;



    public Task(String name, String description, LocalDate dueDate, int energyCost) {
        this.id = idCounter++; //provides a uniqueID number for each newly created task
        this.name = name;
        this.dueDate = dueDate;
        this.energyCost = energyCost;
        this.isCompleted = false;
        this.description = description;
    }

    public abstract String getTaskType();

    public static int getIdCounter() {
        return idCounter;
    }

    public static void setIdCounter(int idCounter) {
        Task.idCounter = idCounter;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public LocalDate getDueDate() {
        return dueDate;
    }

    public void setDueDate(LocalDate dueDate) {
        this.dueDate = dueDate;
    }

    public int getEnergyCost() {
        return energyCost;
    }

    public void setEnergyCost(int energyCost) {
        this.energyCost = energyCost;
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

    public void setDescription(String description) {
        this.description = description;
    }


    @Override
    public String toString() {
        String status = isCompleted ? "[X]" : "[ ]";
        return String.format("%s #%d [%s] %s | Due: %s | Energy: %d",
                status, id, getTaskType(), name, dueDate, energyCost);
    }
}

