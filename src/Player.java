import java.awt.Color;
import java.util.*;

/**
 * The Player class represents a player in the game, with properties such as name, color, position,
 * funds, tasks, and the tiles they are interacting with.
 * @Author Matthew Elkin
 */
public class Player {
    private Map<Objective, List<Task>> obligations; // map each objective to a list of tasks
    private int playerNumber; // Unique identifier for the player
    private String name; // Name of the player
    private Coordinate position; // Current position of the player on the board
    private Color color; // Player's associated color
    private int tilePosition; // The index of the current tile the player is on
    private double playerFunds; // Funds available to the player
    private double playerHours; // hours available to the player
    private final Square[] squares; // Reference to the array of all game tiles
    private double totalFundsContributed = 0; // Total amount of resources that a player has contributed to other tasks
    private double totalHoursContributed = 0; // Total amount of hours that a player has contributed to other tasks

    // Constructor
    // Initializes a new player with a name, color, and reference to the board tiles
    public Player(int playerNumber, String name, Color color, Square[] squares) {
        this.playerNumber = playerNumber; // Assign a unique player number
        this.tilePosition = 0; // Start at the first tile
        this.squares = squares; // Store the reference to all tiles
        this.name = name; // Set the player's name
        this.color = color; // Set the player's color
        this.obligations = new LinkedHashMap<>(); // map objectives and tasks owned
        this.playerFunds = 10000; // Initial funds for the player
        this.playerHours = 0; // initial hours for the player

        // Set the initial position based on the player's number
        switch (this.playerNumber) {
            case 1:
                position = squares[tilePosition].topLeft(); // Top-left corner for player 1
                break;
            case 2:
                position = squares[tilePosition].topRight(); // Top-right corner for player 2
                break;
            case 3:
                position = squares[tilePosition].bottomRight(); // Bottom-right corner for player 3
                break;
            case 4:
                position = squares[tilePosition].bottomLeft(); // Bottom-left corner for player 4
                break;
            default:
                break; // No action for invalid player numbers
        }
    }

    public String getImagePath() {
        return "src/player" + playerNumber + ".png"; // Example: player1.png, player2.png
    }

    // Method to move the player a certain number of tiles
    public void moveSquares(int n) {
        tilePosition = (tilePosition + n) % 32; // Update the tile position and wrap around if necessary
        // Update the position based on the player's number
        switch (this.playerNumber) {
            case 1:
                position = squares[tilePosition].topLeft();
                break;
            case 2:
                position = squares[tilePosition].topRight();
                break;
            case 3:
                position = squares[tilePosition].bottomRight();
                break;
            case 4:
                position = squares[tilePosition].bottomLeft();
                break;
            default:
                break;
        }
        System.out.println(tilePosition); // Print the new tile position to the console
    }

    // Getter method to retrieve the player's position on the board
    public Coordinate getPosition() {
        return position;
    }

    // Getter method to retrieve the player's name
    public String getName() {
        return name;
    }

    public String getResourcesPretty(){
        return ResourceType.format(ResourceType.MONEY, playerFunds) + ", " + ResourceType.format(ResourceType.HOURS, playerHours);
    }

    public String getObjectivesPretty(){
        Set<Objective> objectives = obligations.keySet();
        if (objectives.isEmpty()){
            return "< Objectives >: N/A";
        }
        StringBuilder output = new StringBuilder();
        for (Objective objective: objectives){
            output.append(objective.getDescription()).append(" | ");
        }
        return "< Objectives >: " + output.substring(0, output.length()-2);
    }

    public List<Task> getAllTasks(){
        List<Task> allTasks = new ArrayList<>();
        for (List<Task> tasks: obligations.values()){
            allTasks.addAll(tasks);
        }
        return allTasks;
    }

    public String getTasksPretty(){
        List<Task> tasks = getAllTasks();
        if (tasks.isEmpty()){
            return "< Tasks >: N/A";
        }
        StringBuilder output = new StringBuilder();
        for (Task task: tasks){
            output.append(task.getName()).append(" | ");
        }
        return "< Tasks >: " + output.substring(0, output.length()-3);
    }

    // Getter method to retrieve the player's unique number
    public int getPlayerNumber() {
        return playerNumber;
    }

    // Getter method to retrieve the player's funds
    public double getPlayerFunds() {
        return playerFunds;
    }

    public double getPlayerHours(){
        return playerHours;
    }

    public int getTilePosition() {return tilePosition;}

    // Getter method to retrieve the player's color
    public Color getColor() {
        return color;
    }

    public boolean hasResources(){
        return playerFunds > 0 || playerHours > 0;
    }

    // Setter methods to retrieve the player's resources
    public void setPlayerFunds(double funds) {
        this.playerFunds = Math.max(0, funds);
    }

    public void setPlayerHours(double hours) {
        this.playerHours = Math.max(0, hours);
    }

    // Getter methods for the total funds and hours contributed by this player
    public double getTotalFundsContributed() {
        return totalFundsContributed;
    }
    public double getTotalHoursContributed() { return totalHoursContributed; }


    /**
     * Claims a task
     * @param task The task
     * @return Whether the task was claimed
     */
    public boolean claimTask(Task task) {
        // Check if the task is valid
        if (task == null) {
            return false; // Task cannot be claimed
        }
        Objective o = task.getParentObjective();
        // if the player already owns a task in the same objective
        if (obligations.containsKey(o)){
            obligations.get(o).add(task);
        } else{
            // add both objective and task in
            List<Task> tasks = new ArrayList<>();
            tasks.add(task);
            obligations.put(task.getParentObjective(), tasks);
        }
        task.setOwner(this);
        return true; // Task successfully claimed
    }

    /**
     * Checks to see if a player can dedicate resources towards a step. This function
     * does not dedicate resources towards a step.
     *
     * @param task The task to progress
     * @return Whether the task can be progressed
     */
    public boolean canDedicate(Task task){
        Objective o = task.getParentObjective();
        boolean hasAllTasks = obligations.containsKey(o) && obligations.get(o).size() == o.getTasks().length;
        return !o.completed()
                && hasAllTasks
                && (task.hasOwner() && task.getOwner() == this)
                && task.canCompleteNextStep(playerFunds, playerHours);
    }

    /**
     * Dedicate resources towards a task.
     *
     * @param task The task
     * @return The resources used
     */
    public Map<ResourceType, Double> dedicate(Task task){
        Map<ResourceType, Double> resourcesUsed = task.completeNextStep(playerFunds, playerHours);
        if (resourcesUsed == null || resourcesUsed.isEmpty()) {
            return null;
        }
        if (resourcesUsed.containsKey(ResourceType.MONEY)) { // deduct money used
            playerFunds -= resourcesUsed.get(ResourceType.MONEY);
        } else if (resourcesUsed.containsKey(ResourceType.HOURS)){ // deduct hours used
            playerHours -= resourcesUsed.get(ResourceType.HOURS);
        }
        return resourcesUsed;
    }

    /**
     * Checks whether the player can complete any steps from any task. This function
     * does not complete any steps that are available to complete.
     * @return Whether the player can complete any steps
     */
    public boolean canCompleteSteps(){
        for (Objective o: obligations.keySet()){
            for (Task t: obligations.get(o)){
                if (canDedicate(t)){
                    return true;
                }
            }
        }
        return false;
    }

    /**
     * Allows the player to contribute resources to another task owned by another player
     * checks the players resources and contribute amount entered
     */
    public boolean canContributeToTask(Task task, Player contributor, double amount, boolean isFunds) {
        // checks if there is a task, a contributor, and that the amount is valid
        if (task == null || contributor == null || amount <= 0) {
            return false;   // return false if either is invalid
        }
        Player owner = task.getOwner(); // check if the task has an owner
        if (owner == null || owner == contributor) {
            return false; // return false if contributor is owner or there is no owner
        }

        if (isFunds) {
            // Check if player has enough funds
            if (contributor.playerFunds < amount) {
                return false;
            }
            contributor.playerFunds -= amount; // Deduct funds from contributor
            owner.playerFunds += amount; // Add funds to the owner
            this.totalFundsContributed += amount; // Update total funds contributed
        } else {
            // Check if player has enough hours
            if (contributor.playerHours < amount) {
                return false;
            }
            contributor.playerHours -= amount; // Deduct hours from contributor
            owner.playerHours += amount; // Add hours to the owner
            this.totalHoursContributed += amount; // Update total hours contributed
        }

        return true; // return true if the contribution was successful
    }


}