/**
 CS2430-01 - ForksNSpoons ReadMe
 * Final Project
 * I want to create a task tracking app that lists both spoons and forks levels of tasks, based off of the comon understanding meme of how neurodivergent brains tend to work with their executive functions.
 * Spoons are regularly occurring tasks that consume energy to complete
 * Forks are urgent tasks that tend to get in the way of being able to complete other items until they are resolved.
 *
 * Original thoughts were to have forks collected via stack and spoons collected via queue, but I was unsure on how to merge the two.
 * Rather than this, and to satisfy more of the grading rubric, this idea was converted into Tasks being an abstracted class,
 * and having Forks and Spoons be child classes that extend it.
 *
 * We're starting with something that prints on the console, as we need something to deliver.
 * Tasks start as an abstract class, as all types of tasks have common identifying traits:
 * Names, Descriptions, Id's, Due dates, energy level needed to complete
 * For each Spoon task - resolution should include a depletion of your daily Spoon Budget
 * For each Fork Task - resolution both depletes the cost expected and should provide a level of relief and momentum so you can add to the daily spoon budget with their completion.
 * Technically, all tasks can register as both Spoons and Forks
 * All energy costs are measured in Spoon units, including recovery and Impact of forks being completed.
 * (meme understanding of forks are commonly left in place until there is either a task breakdown (other possible improvement)
 *
 * Next steps after that would be storage of tasks using JSON - for the additional points included in the project rubric (code completed, testing required)
 * Next steps after that would be pregenerated lists for tasks that a user can rank as a fork or a spoon (~ some of this is complete with overloading present in the SpoonTasks subsidiary class; completing with v2 of code.)
 * Next steps after that would be to have recurring tasks either populate in a calendar-type format and/or check if
 * still present in the list to only allow one task of each name to be present in the list.
 * After this would be to make into a Desktop GUI and make cute!, like a little bongoCat style window of a silverware drawer with text boxes that can cross off and a overall menu in the utility item slot beneath or above like a real drawer.
 * Knives would be an unlockable format.
 * */


import java.time.LocalDate; //needed for dueDates to use timestamps rather than rely on the user.
import java.util.ArrayList;
import java.util.InputMismatchException;
import java.util.List;
import java.util.Scanner;
import java.nio.file.Files; //needed these to allow JSON File creation and calls to reload.
import java.nio.file.Path;
import java.nio.file.Paths;

public class forksspoons implements SpoonsEvaluator{
    private static List<Task> tasks = new ArrayList<>(); //collect task lists
    private static int dailySpoonBudget; //default value originally assigned to 12 spoons - could be upgraded to user self assessment.
    private static int currentSpoons = dailySpoonBudget; //allows for daily budget and current amount to be different
    //polymorphic call for interface
    private static final SpoonsEvaluator evaluator = new forksspoons();

    //File initialization and declarations for JSON data storage
    private static final Path SAVE_FILE = Paths.get("silverware_data.json");
    private static final SilverwareStorage storage = new SilverwareStorage();

    // Predefined tasks for quick selection
    private static final String[] PRESET_TASKS = {
            "Check emails",
            "Dishes",
            "Laundry",
            "Setup Doctor's appointment",
            "Oil Change"};

    //assessing the current number of maximum tasks that the user assesses they can complete.
    public static int promptDailySpoonBudget(Scanner scanner, int dailySpoonBudget) {
        int allotment = getValidSpoons(scanner, "How many spoons do you feel like you can handle today?: " );
        return Math.max(1, allotment); // Ensure at least 1 spoon so relief scoring never divides/multiplies by 0
    }

    //assessing current spoons based on user's energy level prompt.
    public static int assessCurrentSpoons(Scanner scanner, int dailySpoonBudget) {
        //validating entry, otherwise app will crash out
        int energyPercent = getValidPercentage(scanner, "Enter your current energy level (0-100%): " );
        int maxPercent = Math.max(0, Math.min(100, energyPercent));
        //as everything is derived from a user entry that has been validated, we can complete assessment.
        int convertedSpoons = (int) Math.round(dailySpoonBudget * (maxPercent / 100.0));
        System.out.printf("-> Converted %d%% energy into %d / %d spoons.%n",
                maxPercent, convertedSpoons, dailySpoonBudget);
        return convertedSpoons;
    }

    //Validation of all Int entries for spoons  - without this putting in a letter would crash the menu selection
    public static int getValidSpoons(Scanner scanner, String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                int input = scanner.nextInt();
                if (input < 0 ) {input = input * -1; System.out.println("You entered a negative number, fixed it for you! Entered: "+ input + " Spoons.");}
                if (input > 10) {input = 10; System.out.println("You entered a number greater than 10, we just rounded that to 10 for you.");}
                scanner.nextLine(); // Clears the leftover newline character
                return input;
            } catch (InputMismatchException e) {
                System.out.println("Invalid input. Please enter a whole number.");
                scanner.nextLine(); // Discards the invalid input so it doesn't loop infinitely
            }
        }
    }
    // get valid entries for Days
    public static int getValidDays(Scanner scanner, String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                int input = scanner.nextInt();
                if (input < 0 ) {input = input * -1; System.out.println("You entered a negative number, fixed it for you! Entered: "+ input + " impact.");}
                if (input > 30) {input = 30; System.out.println("You entered over 30 days. We commend you for thinking that far in advance, but this task might be better to be broken apart into affiliated pieces, don't you agree?");}
                scanner.nextLine(); // Clears the leftover newline character
                return input;
            } catch (InputMismatchException e) {
                System.out.println("Invalid input. Please enter a whole number.");
                scanner.nextLine(); // Discards the invalid input so it doesn't loop infinitely
            }
        }
    }
    public static int getValidPercentage(Scanner scanner, String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                int input = scanner.nextInt();
                if (input < 0 ) {input = 0; System.out.println("You entered a negative number, fixed it for you! Entered: "+ input + " Percent Energy. Please take a rest!");}
                if (input > 100) {input = 100; System.out.println("You entered a number greater than 100, we just rounded that to 100 for you.");}
                scanner.nextLine(); // Clears the leftover newline character
                return input;
            } catch (InputMismatchException e) {
                System.out.println("Invalid input. Please enter a whole number.");
                scanner.nextLine(); // Discards the invalid input so it doesn't loop infinitely
            }
        }
    }
    public static void loadTasks() {
        if (Files.exists(SAVE_FILE) && Files.isRegularFile(SAVE_FILE)) {
            System.out.println("Save file found! Loading existing tasks...");
            tasks = storage.loadTasks();
            Task.syncIdCounter(tasks);
        } else {
            System.out.println("No save file found. Starting fresh with new tasks...");
        }
    }

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        boolean running = true;

        //Check for file, if present.
        loadTasks();

        //Assess user's daily budget and current energy calls
        dailySpoonBudget = promptDailySpoonBudget(scanner, dailySpoonBudget);
        currentSpoons = assessCurrentSpoons(scanner, dailySpoonBudget);

        //Menu introduction
        System.out.println("=== Welcome to the Silverware Drawer(v1): your Forks & Spoons Tracker ===");

        while (running) {
            printDashboard(); //prints selection menu from method found below main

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
                    removeCompleted();
                    break;
                case "5":
                    storage.saveTasks(tasks);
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
        System.out.println("4. Remove Completed Tasks");
        System.out.println("5. Exit");
        System.out.print("> ");
    }
    //New method to allow quick selection for commonly recurring tasks

    private static void addPresetTask(Scanner scanner) {
        System.out.println("\nSelect a preset task:");
        for (int i = 0; i < PRESET_TASKS.length; i++) {
            System.out.printf("%d. %s%n", i + 1, PRESET_TASKS[i]);
        }
        System.out.printf("%d. Cancel%n", PRESET_TASKS.length + 1);

        int selection = getValidPercentage(scanner, "Enter choice: ");

        if (selection >= 1 && selection <= PRESET_TASKS.length) {
            String chosenName = PRESET_TASKS[selection - 1];

            // Uses your 1-argument overloaded constructor in SpoonTask!
            SpoonTask preset = new SpoonTask(chosenName);
            tasks.add(preset);

            System.out.printf("-> Added '%s' (%s | Cost: %d spoons | Recurs: %s)%n",
                    preset.getName(), preset.getDescription(), preset.getEnergyCost(), preset.getRecurrence());
        } else {
            System.out.println("Cancelled preset selection.");
        }
    }

    //We're adding user defined tasks.
    private static void addTask(Scanner scanner) {
        System.out.println("\n--- Add a New Task ---");
        System.out.println("1. Quick-select from Preset Tasks");
        System.out.println("2. Create a Custom Task");
        System.out.print("> ");
        String mode = scanner.nextLine().trim();

        if (mode.equals("1")) {
            addPresetTask(scanner);
            return;
        }

        //declaration of new tasks occurs within the list

        System.out.print("Task Name: ");
        String name = scanner.nextLine().trim();

        System.out.print("Enter task description: ");
        String description = scanner.nextLine().trim();

        int cost = evaluator.rateTaskEnergyCost(scanner,"Spoon Cost (1-10): " ); //Spoon cost in energy it would take to complete tasks.

        int daysUntilDue = getValidDays(scanner, "Days until due (0 for today): " );//data validation to prevent
        // negative days. Do not want "overdue" tasks to show up, just acknowledging that they have yet to be done on the list is enough
        LocalDate due = LocalDate.now().plusDays(daysUntilDue);

        // Classification Prompts between Forks and Spoons
        System.out.print("Does this task get in the way of completing other things? (y/n): ");
        boolean isFork = scanner.nextLine().trim().equalsIgnoreCase("y"); //we want ignore case to prevent
        // crashes. Validation still needed against invalid (nontext) entries.

        if (isFork) {
            int impact = getValidDays(scanner, "How many days has this task been in your way?: ");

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
        System.out.println("Current Spoons (Energy) Remaining: " + currentSpoons);
        System.out.println("==========================================");


        if (tasks.isEmpty()) {
            System.out.println("No tasks found.");
            return;
        }

        for (Task task : tasks) {
            System.out.println(task);
        }
    }

    //Completing a Task and indicating it is complete.

    private static void completeTask(Scanner scanner) {
        viewTasks();
        if (tasks.isEmpty()) return;

        //Used to be getValidInt, but changed to getValidPercentage as it then allows up to 100 tasks, and the 100th will be overwritten until that is dealt with.
        //Unsure at this time how to validate the different types of numbers without repeating code
        //could be a switch sorter? but not sure on indicators as id's are generally the first item in the list?
        int id = getValidPercentage(scanner, "Enter the ID of the task to complete: "); //ID is shorter than name generally

        for (Task task: tasks) {
            //if the ID # matches a task in the list and the list is not already done...
            if (task.getId() == id && !task.isCompleted()) {
                task.markCompleted();// then mark the task as being completed.
                currentSpoons -= task.getEnergyCost();
                //Using the number of days that user has been held up is the impact of the task, and the relief
                // experienced by the user can regenerate a small number of spoons.
                // This should increase with the number of days that the fork has been outstanding.
                if(task instanceof ForkTask fork){
                    int recovered = SpoonsEvaluator.calculateImpactRelief(fork.getImpact(), dailySpoonBudget);
                    currentSpoons += recovered;
                    System.out.println("Way to go! You cleared that forking task, "+ task.getName() + " and recovered "
                            + recovered + " spoons! Remember: Even Resting is needed, so take your time & rest as " +
                            "needed to feel your best!"); //rewarding the user with a funny message.
                }
                else {System.out.println("Task marked as completed! \n Thank you  for taking the time to reset that cycle!");
                }
                return;
            }
        }
        System.out.println("Task Name not found or already completed.");
    }

    private static void removeCompleted(){
        tasks.removeIf(Task::isCompleted); //running into ConcurrentModificationException with regular for loop, replaced with removeIf once looked up in IntelliJ's help deck.
        System.out.println("Completed tasks removed.");
    }

// overriding from interface SpoonsEvaluator
    @Override
    public int rateTaskEnergyCost(Scanner scanner, String taskName) {
        String prompt = String.format("Rate the energy cost for '%s' (in spoons): ", taskName);
        int cost = getValidSpoons(scanner, prompt);
        return Math.max(1,cost);
    }
}
