/**
 *
 * Child class of Square
 * Square that changes players resources when landed on.
 *
 * @author Hannah Dennis
 */
public class ResourceSquare extends Square {
    private String text; //text for square
    private ResourceType resourceType; //Type of Resource gained or lost
    private double resourceAmount;//Amount of resource gained or lost

    public ResourceSquare(Square square, String text, ResourceType type, double amount) {  // Constructor that copies Square attribute
        super(square.c);
        this.text = text;
        this.resourceType = type;
        this.resourceAmount = amount;
    }

    public String getText() {
        return text;
    }

    public void setText(String text) {
        this.text = text;
    }

    public double getResourceAmount() {
        return resourceAmount;
    }

    public void setResourceAmount(double resourceAmount) {
        this.resourceAmount = resourceAmount;
    }

    public ResourceType getResourceType() {
        return resourceType;
    }

    public void setResourceType(ResourceType resourceType) {
        this.resourceType = resourceType;
    }
}
