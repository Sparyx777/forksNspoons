/**
 * Teckla Holmes
 * CS2430-01
 * Child Class ForkTask subtype of Task
 * This type of task typically bothers the user until there is no more available energy to assist with other tasks.
 * Once this type of task is resolved, it usually is considered to provide the user with relief,
 * as though it is a fork that has been stabbed into you, such that with removal, you no longer have a fork stuck in your body.
 * This relief *can* be reflected in aditional available energy/availablity to complete other tasks.
 *
 * Forks also usually seem to resolve around the self-care side of Spoon tasks
 * * eating a meal
 * * using the restroom
 * * Sleep/rest
 * * Cleaning a room
 */

import java.time.LocalDate;

public class ForkTask extends Task{
    private int impact; // How many days this task has blocked the user

    public ForkTask(String name, String description, LocalDate dueDate, int energyCost, boolean isCompleted, int impact) {
        super(name, description, dueDate, energyCost, isCompleted);
        this.impact = impact;
    }
    //example of overloaded object constructor:
    public ForkTask(String name, String description, LocalDate dueDate, int energyCost, int impact){
        this(name, description, dueDate, energyCost, false, impact);
    }

    public int getImpact() {
        return impact;
    }

    public void setImpact(int impact) {
        this.impact = impact;
    }
    //OVERRIDES

    //overriding example - this allows for each instance of fork references to occur -
    // this was useful in establishing recovery costs available in all versions of code.
    @Override
    public String getTaskType() {
        return "FORK";
    }

    @Override //used to allow for each task to be printed and include Fork specific information
    public String toString() {
        return super.toString() + " | Days Task has impeded you: " + impact;
    }


    //code generated with google AI assistance to incorporate JSON.
    @Override
    public String toJson() {
        return String.format(
                "  {\"type\": \"FORK\", \"id\": %d, \"name\": \"%s\", \"description\": \"%s\", \"dueDate\": \"%s\", " +
                        "\"energyCost\": %d, \"isCompleted\": %b, \"Impact\": %d}",
                getId(),
                escapeJson(getName()),
                escapeJson(getDescription()),
                getDueDate(),
                getEnergyCost(),
                isCompleted(),
                impact);
    }


}



