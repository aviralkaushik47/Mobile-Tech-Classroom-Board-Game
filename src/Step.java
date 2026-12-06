/**
 * Represents a step in a task.
 *
 * @author Calum Fitzpatrick
 */
public class Step {
    private String description;
    private ResourceType resourceType;
    private double cost;
    private boolean completed;

    /**
     * Constructor for a step.
     * @param description The description for a step
     * @param resourceType The type of resource used to complete a step
     * @param cost The cost associated with a step
     */
    public Step(String description, ResourceType resourceType, double cost){
        this.description = description;
        this.resourceType = resourceType;
        this.cost = cost;
    }

    public String getDescription(){
        return description;
    }

    public void complete(){
        completed = true;
    }

    public boolean completed(){
        return completed;
    }

    public String getStatus(){
        if (completed){
            return "Complete";
        }
        return "Incomplete";
    }

    public String getCostFormatted(){
        return ResourceType.format(resourceType, cost);
    }

    public ResourceType getResourceType(){
        return resourceType;
    }

    public double getCost(){
        return cost;
    }

    @Override
    public String toString(){
        return description + " [" + getStatus() + "] < " + getCostFormatted() + ">";
    }
}
