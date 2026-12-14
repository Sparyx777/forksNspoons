/**
 * Teckla Holmes
 * CS2430-01
 * Final Project
 * I want to create a task tracking app that lists both spoons and forks levels of tasks.
 * Spoons are regularly occurring tasks that consume energy to complete
 * Forks are urgent tasks that tend to get in the way of being able to complete other items until they are resolved.
 *
 * Original thoughts were to have forks collected via stack and spoons collected via queue, but was unsure on how to merge the two.
 * Rather than this, and to satisfy more of the grading rubric, this idea was converted into Tasks being an abstracted class,
 * and having Forks and Spoons be child classes that extend it.
 *
 * We're starting with something that prints on the console, as we need something to deliver.
 * Tasks would likely start as an abstract class, as all types of tasks have common identifying traits:
 * Names, Descriptions, Id's, Due dates, energy level needed to complete
 * For each Spoon task - resolution should include a depletion of your daily Spoon Budget
 * For each Fork Task - resolution should provide a level of relief and momentum so can add to the daily spoon budget
 * All energy costs are measured in Spoon units, including recovery and Impact of forks being completed.
 * (meme understanding of forks are commonly left in place until there is either a task break down (other possible improvement)
 *
 * Next steps after that would be storage of tasks using JSON
 * Next steps after that would be pregenerated lists for tasks that a user can rank as a fork or a spoon (~ some of this is complete)
 * Next steps after that would be to have reccurring tasks either populate in a calendar type format and/or check if
 * still present in the list to only allow one task of each name to be present in the list.
 */


import java.time.LocalDate; //needed for dueDates to use timestamps rather than rely on the user.
import java.util.ArrayList;
import java.util.InputMismatchException;
import java.util.List;
import java.util.Scanner;

public class forksspoons implements SpoonsEvaluator{
    private static List<Task> tasks = new ArrayList<>(); //collect task lists
    private static int dailySpoonBudget; //default value originally assigned to 12 spoons - could be upgraded to user self assessment.
    private static int currentSpoons = dailySpoonBudget; //allows for daily budget and current amount to be different
    // Predefined tasks for quick selection
    private static final String[] PRESET_TASKS = {
            "Check emails",
            "Dishes",
            "Laundry",
            "Setup Doctor's appointment",
            "Oil Change"};

    //assessing the current number of maximum tasks that the user assesses they can complete.
    public static int promptDailySpoonBudget(Scanner scanner, int dailySpoonBudget) {
        int allotment = getValidInt(scanner, "How many spoons do you feel like you can handle today?: " );
        return Math.max(1, allotment); // Ensure at least 1 spoon so relief scoring never divides/multiplies by 0
    }

    //assessing current spoons based on user's energy level prompt.
    public static int assessCurrentSpoons(Scanner scanner, int dailySpoonBudget) {
        //validating entry, otherwise app will crash out
        int energyPercent = getValidInt(scanner, "Enter your current energy level (0-100%): " );
        int maxPercent = Math.max(0, Math.min(100, energyPercent));
        //as everything is derived from a user entry that has been validated, we can complete assessment.
        int convertedSpoons = (int) Math.round(dailySpoonBudget * (maxPercent / 100.0));
        System.out.printf("-> Converted %d%% energy into %d / %d spoons.%n",
                maxPercent, convertedSpoons, dailySpoonBudget);
        return convertedSpoons;
    }

    //Validation of all Int entries - without this putting in a letter would crash the menu selection
    public static int getValidInt(Scanner scanner, String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                int input = scanner.nextInt();
                scanner.nextLine(); // Clears the leftover newline character
                return input;
            } catch (InputMismatchException e) {
                System.out.println("Invalid input. Please enter a whole number.");
                scanner.nextLine(); // Discards the invalid input so it doesn't loop infinitely
            }
        }
    }

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        boolean running = true;

        dailySpoonBudget = promptDailySpoonBudget(scanner, dailySpoonBudget);
        currentSpoons = assessCurrentSpoons(scanner, dailySpoonBudget);

        System.out.println("=== Welcome to the Silverware Drawer(v1): your Forks & Spoons Tracker ===");

        while (running) {
            printDashboard(); //prints selection menu from method below

            String choice = scanner.nextLine().trim();

            switch (choice) {  //switch selection menu to operate console
                case "1":
                    addTask(scanner); //takes user to methods
                    break;
                case "2":
                    viewTasks();
                    break;
                case "3":
                    completeTask(scanner);
                    break;
                case "4":
                    running = false;
                    System.out.println("Exiting Forks & Spoons Tracker. Goodbye!");
                    break;
                default:
                    System.out.println("Invalid option. Please enter a number from 1 to 5.");
            }
        }

        scanner.close();
    }

    private static void printDashboard() {
        System.out.println("\n==========================================");
        System.out.println("CURRENT ENERGY (SPOONS) REMAINING: " + currentSpoons);
        System.out.println("==========================================");

        System.out.println("\nChoose an option:");
        System.out.println("1. Add Task");
        System.out.println("2. View Tasks");
        System.out.println("3. Mark Task as Completed");
        System.out.println("4. Exit");
        System.out.print("> ");
    }

    private static void addTask(Scanner scanner) {
        //Declare a new task
        Task newTask;

        System.out.print("Task Name: ");
        String name = scanner.nextLine().trim();

        System.out.print("Enter task description: ");
        String description = scanner.nextLine().trim();

        int cost = getValidInt(scanner,"Energy Cost (1-10): " );

        int daysuntildue = getValidInt(scanner, "Days until due (0 for today): " );
        LocalDate due = LocalDate.now().plusDays(daysuntildue);

        // Classification Prompts
        System.out.print("Does this task get in the way of completing other things? (y/n): ");
        boolean isFork = scanner.nextLine().trim().equalsIgnoreCase("y");

        if (isFork) {
            int impact = getValidInt(scanner, "How many days has this task been in your way?: ");

            tasks.add(new ForkTask(name, description, due, cost, impact));
            System.out.println("-> Assigned FORK status.");
            return;
        }

        System.out.print("Is this a recurring task? (y/n): ");
        boolean isRecurring = scanner.nextLine().trim().equalsIgnoreCase("y");

        if (isRecurring) {
            System.out.print("How often does it recur? (e.g., Daily, Weekly): ");
            String rec = scanner.nextLine();
            tasks.add(new SpoonTask(name, description, due, cost, rec));
            System.out.println("-> Assigned SPOON status.");
        } else {
            // Fallback if it is neither fork nor spoon
            tasks.add(new SpoonTask(name, description, due, cost, "One-time"));
            System.out.println("-> Assigned one-time SPOON status.");
        }
    }

    private static void viewTasks() {
        System.out.println("\n--- Your Silverware Drawer ---");
        System.out.println("\n==========================================");
        System.out.println("CURRENT ENERGY (SPOONS) REMAINING: " + currentSpoons);
        System.out.println("==========================================");


        if (tasks.isEmpty()) {
            System.out.println("No tasks found.");
            return;
        }

        for (Task task : tasks) {
            System.out.println(task);
        }
    }

    //Completing a Task

    private static void completeTask(Scanner scanner) {
        viewTasks();
        if (tasks.isEmpty()) return;

        int id = getValidInt(scanner, "Enter the ID of the task to complete: ");

        for (Task task: tasks) {
            //if the ID # matches a task in the list and the list is not already done...
            if (task.getId() == id && !task.isCompleted ) {
                task.markCompleted();
                currentSpoons -= task.getEnergyCost();
                if(task instanceof ForkTask fork){
                    int recovered = (int) Math.round(fork.getImpact()/dailySpoonBudget + 1);
                    currentSpoons += recovered;
                    System.out.println("Way to go! You cleared that forking task, "+ task.getName() + " and recovered "
                            + recovered + " spoons! Remember: Even Resting is needed, so take your time & rest as " +
                            "needed to feel your best!");
                }
                else {System.out.println("Task marked as completed! \n Thank you  for taking the time to reset that cycle!");
                }
                return;
            }
        }
        System.out.println("Task Name not found or already completed.");
    }

// overriding from interface level of program to use method.
    @Override
    public int rateTaskEnergyCost(Scanner scanner, String taskName) {
        System.out.printf("Rate the energy cost for '%s' (in spoons): ", taskName);
        return Integer.parseInt(scanner.nextLine());
    }
}
