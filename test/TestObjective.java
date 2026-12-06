import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.awt.Color;

import static org.junit.jupiter.api.Assertions.*;

public class TestObjective {

    private Objective objective;
    private Task task1;
    private Task task2;
    private Player player;
    private Square[] squares;

    @BeforeEach
    public void setUp() {
        squares = initializeSquares();
        player = new Player(1, "Test Player", Color.RED, squares); // Fixed: Added playerNumber

        // Create Steps for the Tasks
        Step step1a = new Step("Step 1A", ResourceType.HOURS, 100.0);
        Step step1b = new Step("Step 1B", ResourceType.MONEY, 50.0);
        task1 = new Task("Task 1", step1a, step1b); // Fixed: Used Step objects

        Step step2a = new Step("Step 2A", ResourceType.HOURS, 200.0);
        Step step2b = new Step("Step 2B", ResourceType.MONEY, 100.0);
        task2 = new Task("Task 2", step2a, step2b); // Fixed: Used Step objects

        Task[] tasks = {task1, task2};
        objective = new Objective(tasks, Color.BLUE, "Test Objective");
    }

    private Square[] initializeSquares() {
        int tileWidth = 120;
        int tileHeight = 110;
        int xStart = 20;
        int yStart = 0;
        Square[] gameSquares = new Square[32];
        int index = 0;

        for (int i = 0; i < 9; i++) {
            gameSquares[index++] = createSquare(xStart + i * tileWidth, yStart, tileWidth, tileHeight);
        }
        for (int i = 0; i < 7; i++) {
            gameSquares[index++] = createSquare(xStart + 8 * tileWidth, (i + 1) * tileHeight, tileWidth, tileHeight);
        }
        for (int i = 8; i >= 0; i--) {
            gameSquares[index++] = createSquare(xStart + i * tileWidth, 8 * tileHeight, tileWidth, tileHeight);
        }
        for (int i = 7; i > 0; i--) {
            gameSquares[index++] = createSquare(xStart, i * tileHeight, tileWidth, tileHeight);
        }
        return gameSquares;
    }

    private Square createSquare(int x, int y, int width, int height) {
        Coordinate a = new Coordinate(x, y);
        Coordinate b = new Coordinate(x + width, y);
        Coordinate c = new Coordinate(x + width, y + height);
        Coordinate d = new Coordinate(x, y + height);
        return new Square(new Coordinate[]{a, b, c, d});
    }

    @Test
    public void testObjectiveConstructor() {
        assertEquals("Test Objective", objective.getDescription());
        assertEquals(2, objective.getTasks().length);
        assertNull(objective.getOwner());
    }

    @Test
    public void testCompleted() {
        assertFalse(objective.completed());
        task1.setCompleted(true);
        task2.setCompleted(true);
        assertTrue(objective.completed());
    }

    @Test
    public void testSetOwner() {
        objective.setOwner(player);
        assertEquals(player, objective.getOwner());
        assertEquals(player, task1.getObjectiveOwner());
        assertEquals(player, task2.getObjectiveOwner());
        assertTrue(task1.locked());
        assertTrue(task2.locked());
    }

    @Test
    public void testGetDescription() {
        assertEquals("Test Objective", objective.getDescription());
    }

    @Test
    public void testGetTasks() {
        Task[] tasks = objective.getTasks();
        assertEquals(2, tasks.length);
        assertEquals(task1, tasks[0]);
        assertEquals(task2, tasks[1]);
    }
}
