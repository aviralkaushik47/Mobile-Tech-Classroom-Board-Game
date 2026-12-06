import javax.swing.*;

/**
 * Enum for types of resources in the game.
 * Holds units for easier displaying
 *
 * @author Hannah Dennis
 */
public enum ResourceType {
    HOURS("Hrs"),
    MONEY("R");

    private final String unit;

    // Constructor to assign unit value
    ResourceType(String unit) {
        this.unit = unit;
    }

    /**
     * Formats the output for an amount of resource.
     *
     * @param resourceType The type of resource used
     * @param amount The amount of resource used
     * @return The formatted output for the resource
     */
    public static String format(ResourceType resourceType, double amount){
        if (resourceType == null) {
            return null;
        }
        String formatted;
        // deal with integer and decimal formats
        if ((amount % 1) == 0){
            formatted = String.format("%.0f", Math.abs(amount));
        } else{
            formatted = String.format("%.2f", Math.abs(amount));
        }
        // deal with money and hour format
        if (resourceType == MONEY) {
            formatted = ResourceType.MONEY.unit + formatted;
        } else {
            formatted = formatted + ResourceType.HOURS.unit;
        }
        // deal with negative and positive units
        if (amount < 0){
            return "-" + formatted;
        }
        return "+" + formatted;
    }
}

