/**
 * Child class of Square
 * Square with a Task assigned to it
 *
 * @Author Hannah Dennis
 * @Author Matthew Elkin
 */
public class TaskSquare extends Square {
    private Task task; // A task that may be associated with this square

    public TaskSquare(Square square, Task task) {  // Constructor that copies Square attribute
        super(square.c);
        this.task = task;
    }

    // Getter method to retrieve the task associated with this square
    public Task getTask() {
        return task; // Return the task object (can be null if no task is assigned)
    }

    // Method to check if the square has an associated task
    public boolean hasTask() {
        return task != null; // Return true if a task exists, otherwise false
    }

    // Setter method to assign a task to this square
    public void setTask(Task task) {
        this.task = task; // Assign the task to the square
    }
}

