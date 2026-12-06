import java.awt.Color;
import java.util.HexFormat;

public class Objective {
    private Task[] tasks;
    private String description;
    private Player owner;
    public Objective(Task[] tasks, Color col, String description) {
        if (description != null) {this.description = description;}
        if (tasks != null||tasks.length==3) {this.tasks = tasks;}
        for (Task task : tasks) {
            task.setColor(col);
            task.setParentObjective(this);
        }
        this.owner = null;
    }

    public boolean completed(){
        for (Task t: tasks){
            if (!t.completed()){
                return false;
            }
        }
        return true;
    }

    public void setOwner(Player owner) {
        this.owner = owner;
        for (Task task : tasks) {
            task.setObjectiveOwner(owner);
            task.lock();
        }

    }
    public Player getOwner(){return owner;}

    public String getDescription() {
        return description;
    }
    public Task[] getTasks(){return tasks;}
}

