/**
 * Teckla Holmes
 * CS2430-01
 * Child Class SpoonTask subtype of Task
 * This type of task is a typical recurring task that takes energy to complete.
 * Each user would find different tasks onerous, so currently depend on user entry, but possible improvements include
 * having pregenerated lists that the user then just rates.
 * The more annoying or boring a task is to a user, the more energy in Spoons it costs the user to do is the premise.
 *
 * *
 */

import java.time.LocalDate;

public class SpoonTask extends Task {
    private String recurrence; // this is how often a task is expected to appear on a list (improvements)

    public SpoonTask(String name, String description, LocalDate dueDate, int energyCost, boolean isCompleted, String recurrence) {
        super(name, description, dueDate, energyCost, isCompleted); //inherited variables from Task class
        this.recurrence = recurrence;
    }

    // 2. Overloaded constructor: Name + custom energy cost (defaults to Due Today & Daily)
    public SpoonTask(String name, int energyCost) {
        this(name, getDefaultDescFor(name), LocalDate.now(), energyCost, "Daily");
    }

    // 3. Overloaded constructor: Preset defaults by name only (e.g., "Dishes", "Laundry")
    public SpoonTask(String name) {
        this(name, getDefaultDescFor(name), LocalDate.now(), getDefaultCostFor(name), getDefaultRecurrenceFor(name));
    }

    public SpoonTask(String name, String description, LocalDate dueDate, int energyCost, String recurrence){
        this(name, description, dueDate, energyCost, false, recurrence);
    }

    private static int getDefaultCostFor(String name) {
        return switch (name.trim().toLowerCase()) {
            case "check emails"-> 1;
            case "dishes", "shower", "morning prep" -> 2;
            case "laundry", "setup doctor's appointment" -> 4;
            case "groceries", "oil change" -> 5;
            default -> 3; // Standard fallback energy cost
        };
    }

    private static String getDefaultRecurrenceFor(String name) {
        return switch (name.trim().toLowerCase()) {
            case "laundry", "groceries" -> "Weekly";
            case "setup doctor's appointment", "oil change" -> "as needed";
            default -> "Daily";
        };
    }

    private static String getDefaultDescFor(String name) {
        return switch (name.trim().toLowerCase()) {
            case "dishes" -> "Collect, Wash, Rinse, Dry, & Put away dishes";
            case "laundry" -> "Collect, Sort, Wash, Dry, Fold & put away laundry";
            case "shower", "morning prep" -> "Collect towel, set water, wash hair, wash body, dry off";
            case "groceries" ->
                    "Prepare meal plan, needed items list, plan store trip, purchase items, return home & put items away";
            default -> name; // Standard fallback description as the name of the task
        };
    }

    // Getters and Setters established - intended for v4 or v5 of code with the data resiliency/log in and
    // log out available and auto generation of recurring tasks.
    public String getRecurrence() {
        return recurrence;
    }

    public void setRecurrence(String recurrence) {
        this.recurrence = recurrence;
    }


    //OVERRIDES

    //overriding example - this allows for each instance of spoon references to occur -
    // mostly copied from Fork sub-class code, but still could be useful, particularly around recurrence.


    @Override
    public String getTaskType() {
        return "SPOON";
    }

    @Override //used to allow for each task to be printed and include Spoon specific information
    public String toString() {
        return super.toString() + " | Frequency of occurrence " + recurrence;
    }


    //code generated with google AI assistance to incorporate JSON.
    @Override
    public String toJson() {
        return String.format(
                "  {\"type\": \"SPOON\", \"id\": %d, \"name\": \"%s\", \"description\": \"%s\", \"dueDate\": \"%s\", " +
                        "\"energyCost\": %d, \"isCompleted\": %b, \"recurrence\": \"%s\"}",
                getId(),
                escapeJson(getName()),
                escapeJson(getDescription()),
                getDueDate(),
                getEnergyCost(),
                isCompleted(),
                escapeJson(recurrence));
    }


}



