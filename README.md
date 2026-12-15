CS2430-01 - ForksNSpoons ReadMe
# TITLE:
ForksNSpoons
# PURPOSE:
 * Final Project
 * I want to create a task tracking app that lists both spoons and forks levels of tasks, based off of the comon understanding meme of how neurodivergent brains tend to work with their executive functions.
 * Spoons are regularly occurring tasks that consume energy to complete
 * Forks are urgent tasks that tend to get in the way of being able to complete other items until they are resolved.
# Description of Program variables, and design choices:

 * Original thoughts were to have forks collected via stack and spoons collected via queue, but I was unsure on how to merge the two.
 * Rather than this, and to satisfy more of the grading rubric, this idea was converted into Tasks being an abstracted class,
 * and having Forks and Spoons be child classes that extend it.
 * We're starting with something that prints on the console, as we need something to deliver.
 * Tasks start as an abstract class, as all types of tasks have common identifying traits:
 * Names, Descriptions, Id's, Due dates, energy level needed to complete
 * For each Spoon task - resolution should include a depletion of your daily Spoon Budget
 * For each Fork Task - resolution both depletes the cost expected and should provide a level of relief and momentum so you can add to the daily spoon budget with their completion.
 * Technically, all tasks can register as both Spoons and Forks 
 * All energy costs are measured in Spoon units, including recovery and Impact of forks being completed.
 * (meme understanding of forks are commonly left in place until there is either a task breakdown (other possible improvement)
 *
 * Next steps after that would be storage of tasks using JSON - for the additional points included in the project rubric
 * 
 * Next steps after that would be pregenerated lists for tasks that a user can rank as a fork or a spoon (~ some of this is complete with overloading present in the SpoonTasks subsidiary class.)
 * Next steps after that would be to have recurring tasks either populate in a calendar-type format and/or check if still present in the list to only allow one task of each name to be present in the list.

# Dependencies: 
* JUNIT files for testing:
*   apiguardian-api-1.1.2.jar
*   junit-jupiter-5.13.4.jar
*   junit-jupiter-api-5.13.4.jar
*   junit-jupiter-engine-5.13.4.jar
*   junit-jupiter-params-5.13.4.jar
*   junit-platform-commons-1.13.4.jar
*   junit-platform-engine-1.13.4.jar
*   opentest4j-1.3.0.jar
* import java.util.InputMismatchException;
* import java.time.LocalDate;

Further references:
https://media.pearsoncmg.com/ph/esm/ecs_liang_ijp_11/cw/content/web-chapters/Liang_Java_Comp11e_Ch34.pdf
