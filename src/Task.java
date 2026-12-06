import java.awt.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Task {
    private String name; // Name of the task
    private List<Step> steps;
    private Step currentStep;
    private Player owner; // ptr to the player who owns the task
    private Player objectiveOwner;
    private Color col;
    private boolean completed;
    private boolean locked;
    private Objective parentObjective;//obj containing this task

    // Constructor to initialize a task with its name, initial cost, investment on land, and total cost to complete
    public Task(String name, Step stepOne, Step stepTwo) {
        this.name = name; // Set the name of the task
        this.steps = new ArrayList<>();
        this.steps.add(stepOne);
        this.steps.add(stepTwo);
        this.currentStep = steps.get(0);
    }

    public boolean completed() {
        return completed;
    }
    public void setCompleted(boolean completed) { this.completed = completed; }
    public void setObjectiveOwner(Player owner) {
        this.objectiveOwner = owner;
    }
    public Player getObjectiveOwner() {
        return objectiveOwner;
    }
    public void lock() {
        this.locked = true;
    }
    public boolean locked(){
        return this.locked;
    }
    public Color getColor(){
        return this.col;
    }
    public void setColor(Color color){
        this.col = color;
    }
    // Method to assign an owner to the task
    public void setOwner(Player owner) {
        this.owner = owner; // Set the owner of the task
        this.parentObjective.setOwner(owner);//set owner of parent objective called
        //called every time to avoid extra logic as variables always set to the same.
    }
    public void setParentObjective(Objective o){
        this.parentObjective = o;
    }
    public Objective getParentObjective(){
        return this.parentObjective;
    }

    // Method to check if the task has an owner
    public boolean hasOwner() {
        return owner != null; // Return true if the task has an owner, false otherwise
    }

    // Getter method to retrieve the owner of the task
    public Player getOwner() {
        return owner; // Return the player who owns the task, or null if no owner
    }

    // Getter method to retrieve the name of the task
    public String getName() {
        return name; // Return the name of the task
    }

    /**
     * Checks to see if a player could complete the next step in a task. This function does
     * not complete the next step in a task.
     *
     * @param funds The player's amount of money
     * @param hours The player's amount of time
     * @return Whether the player could complete the next step
     */
    public boolean canCompleteNextStep(double funds, double hours){
        if (completed){
            return false;
        }
        System.out.println(currentStep.getResourceType() == ResourceType.MONEY && funds >= currentStep.getCost());
        System.out.println(currentStep.getResourceType() == ResourceType.HOURS && hours >= currentStep.getCost());
        return (currentStep.getResourceType() == ResourceType.MONEY && funds >= currentStep.getCost())
                || (currentStep.getResourceType() == ResourceType.HOURS && hours >= currentStep.getCost());
    }

    /**
     * Uses the player's resources to complete the next step of a task.
     *
     * @param funds The player's amount of money
     * @param hours The player's amount of time
     * @return Which resources, if any, were used and how much was used
     */
    public Map<ResourceType, Double> completeNextStep(double funds, double hours){
        Map<ResourceType, Double> resourcesUsed = new HashMap<>();
        if (completed){
            return resourcesUsed;
        }
        if (canCompleteNextStep(funds, hours)){
            currentStep.complete();
            resourcesUsed.put(currentStep.getResourceType(), currentStep.getCost());
            if (steps.indexOf(currentStep) == steps.size()-1){
                completed = true;
            } else{
                currentStep = steps.get(steps.indexOf(currentStep)+1);
            }
        }
        return resourcesUsed;
    }

    public List<Step> getSteps(){
        return steps;
    }

    @Override
    public String toString(){
        // formatting used in Kevin's task detail dialog
        StringBuilder output = new StringBuilder();
        for (int s = 0; s < steps.size(); s++){
            Step step = steps.get(s);
            output.append("Step ").append(s + 1).append(": [").append(step.getStatus()).append("]\n").append(step.getDescription())
                    .append("\n< Costs ").append(step.getCostFormatted()).append(" >\n\n");
        }
        return output.toString();
    }
}
