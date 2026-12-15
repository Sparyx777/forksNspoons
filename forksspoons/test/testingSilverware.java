/**
 * Teckla Holmes
 * Testing file for CS2430-01 OOP Final Project
 * Testing inputs and validations for each datatype
 * Testing methods to ensure logic works as expected
 *
 */
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.AfterAll;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;


import static org.junit.jupiter.api.Assertions.*;

public class testingSilverware {

    private static final Path TEST_SAVE_FILE = Paths.get("silverware_data.json");

    @BeforeAll
    static void printSilverwareHeader() {
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        System.out.println("==========================================================");
        System.out.println("  SILVERWARE TRACKER - TEST REPORT");
        System.out.println("  Started at: " + timestamp);
        System.out.println("==========================================================");
    }
    @AfterAll
    static void printSuiteFooter() {
        System.out.println("==========================================================");
        System.out.println("  ALL SILVERWARE UNIT: TESTS COMPLETED");
        System.out.println("==========================================================");
    }

    @BeforeEach
    void setUp() throws IOException {
        System.out.println("==========================================================");
        System.out.println("  SILVERWARE TRACKER - TEST REPORT & RESET");
        // Reset static ID counter and clean up any leftover save file before each test
        Task.setIdCounter(1);
        Files.deleteIfExists(TEST_SAVE_FILE);
    }

    @AfterEach
    void tearDown() throws IOException {
        // Clean up the JSON file after each test so tests don't affect your real app data
        Files.deleteIfExists(TEST_SAVE_FILE);

        System.out.println("  SILVERWARE TRACKER - END OF TEST - DATA CLEARED");
        System.out.println("==========================================================");
    }

    // --- 1. Constructor & Inheritance Tests ---

    @Test
    void testSpoonTaskPresetConstructor() {
        System.out.println(" TESTING PRESET SPOON TASKS ");
        System.out.println("==========================================================");

        SpoonTask dishes = new SpoonTask("Dishes");

        assertEquals("Dishes", dishes.getName());
        assertEquals("SPOON", dishes.getTaskType());
        assertEquals(2, dishes.getEnergyCost());
        assertEquals("Daily", dishes.getRecurrence());
        assertEquals(LocalDate.now(), dishes.getDueDate());
        assertFalse(dishes.isCompleted());
    }

    @Test
    void testSpoonTaskCustomCostConstructor() {
        System.out.println(" TESTING SPOON CUSTOM COST ");
        System.out.println("==========================================================");
        SpoonTask customLaundry = new SpoonTask("Laundry", 6);

        assertEquals("Laundry", customLaundry.getName());
        assertEquals(6, customLaundry.getEnergyCost());
        assertEquals("Daily", customLaundry.getRecurrence());
    }

    @Test
    void testForkTaskConstructorAndInheritance() {
        System.out.println(" TESTING FORK TASK CONSTRUCTION AND TASK INHERITANCE");
        System.out.println("==========================================================");
        LocalDate due = LocalDate.now().plusDays(1);
        ForkTask rent = new ForkTask("Pay Rent", "Submit online", due, 4, 5);

        assertInstanceOf(Task.class, rent);
        assertEquals("FORK", rent.getTaskType());
        assertEquals(4, rent.getEnergyCost());
        assertEquals(5, rent.getImpact());
        assertFalse(rent.isCompleted());
    }

    // --- 2. Interface Calculation Tests ---

    @Test
    void testCalculateImpactRelief() {
        System.out.println(" TESTING IMPACT RELIEF CALCULATIONS - 100% ENERGY ");
        System.out.println("==========================================================");
        // Impact 5 out of 10 with a 10-spoon budget should recover 5 spoons
        assertEquals(5, SpoonsEvaluator.calculateImpactRelief(5, 10));

        // Impact 10 out of 10 with an 8-spoon budget should recover 8 spoons
        assertEquals(8, SpoonsEvaluator.calculateImpactRelief(10, 8));

        // Clamping check: impact > 10 should cap at 100% of daily budget
        assertEquals(12, SpoonsEvaluator.calculateImpactRelief(25, 12));

        // Clamping check: negative impact should clamp to 0
        assertEquals(0, SpoonsEvaluator.calculateImpactRelief(-3, 10));
    }

    // --- 3. Task State & ID Counter Tests ---

    @Test
    void testTaskCompletionAndIdIncrement() {
        System.out.println(" TESTING TASK COMPLETION AND TASK ID INCREMENTATION ");
        System.out.println("==========================================================");
        SpoonTask t1 = new SpoonTask("Task 1");
        ForkTask t2 = new ForkTask("Task 2", "Desc", LocalDate.now(), 3, 2);

        assertEquals(1, t1.getId());
        assertEquals(2, t2.getId());

        t1.markCompleted();
        assertTrue(t1.isCompleted());
        assertTrue(t1.toString().startsWith("[X]"));
        assertTrue(t2.toString().startsWith("[ ]"));
    }

    @Test
    void testSyncIdCounterPreventsDuplicates() {
        System.out.println(" TESTING FILE LOADING PREVENTS TASK ID DUPLICATE NUMBERS ");
        System.out.println("==========================================================");
        List<Task> loaded = new ArrayList<>();
        SpoonTask t1 = new SpoonTask("Old Task");
        t1.setId(14);
        loaded.add(t1);

        Task.syncIdCounter(loaded);

        SpoonTask nextTask = new SpoonTask("New Task");
        assertEquals(15, nextTask.getId(), "Next task ID should be max loaded ID + 1");
    }

    // --- 4. JSON Save & Load Persistence Tests ---

    @Test
    void testJsonSaveAndLoadRoundTrip() {
        System.out.println(" TESTING SAVED FILE AND RELOADING DATA INTO LISTS ");
        System.out.println("==========================================================");
        SilverwareStorage storage = new SilverwareStorage();
        List<Task> originalTasks = new ArrayList<>();

        // Include quotes in name/description to verify escapeJson() works
        SpoonTask spoon = new SpoonTask("Clean \"messy\" kitchen", "Put away pantry items, and wipe counters", LocalDate.now(), 3, "Weekly");
        ForkTask fork = new ForkTask("Fix Sink", "Leaking pipe", LocalDate.now().plusDays(2), 5, 4);
        fork.markCompleted();

        originalTasks.add(spoon);
        originalTasks.add(fork);

        // Save to disk
        storage.saveTasks(originalTasks);
        assertTrue(Files.exists(TEST_SAVE_FILE), "JSON save file should be created");

        // Load back from disk
        List<Task> loadedTasks = storage.loadTasks();
        assertEquals(2, loadedTasks.size());

        // Verify SpoonTask fields
        assertInstanceOf(SpoonTask.class, loadedTasks.get(0));
        SpoonTask loadedSpoon = (SpoonTask) loadedTasks.get(0);
        assertEquals("Clean \"messy\" kitchen", loadedSpoon.getName());
        assertEquals("Weekly", loadedSpoon.getRecurrence());
        assertEquals(3, loadedSpoon.getEnergyCost());
        assertFalse(loadedSpoon.isCompleted());

        // Verify ForkTask fields
        assertInstanceOf(ForkTask.class, loadedTasks.get(1));
        ForkTask loadedFork = (ForkTask) loadedTasks.get(1);
        assertEquals("Fix Sink", loadedFork.getName());
        assertEquals(4, loadedFork.getImpact());
        assertTrue(loadedFork.isCompleted());
    }
}


