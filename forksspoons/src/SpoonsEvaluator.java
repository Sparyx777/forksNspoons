/**
 * Teckla Holmes
 * 2430-01 Final Project
 * This was added to v1 of the code after reviewing the rubric and noticing this would be required.
 * As there were several calculations for energy level required for all classes of Tasks,
 * I figured this would be the best application of this style of interface.
 * This interface works with the user to help determine their dailySpoonBudget, and what each task typically costs them
 * in Energy Management/Executive Functioning.
 */

import java.util.Scanner;

public interface SpoonsEvaluator{


    // Rate the energy cost of a task
    int rateTaskEnergyCost(Scanner scanner, String taskName);

    // Calculate relief using ONLY the Fork's impact rating and the user's dailySpoonBudget
    default int calculateImpactRelief(int impactRating, int dailySpoonBudget) {
        double reliefRatio = Math.max(0, Math.min(10, impactRating)) / 10.0;
        return (int) Math.round(dailySpoonBudget * reliefRatio);
    }
}

