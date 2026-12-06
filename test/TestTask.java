import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.awt.Color;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertFalse;

public class TestTask {

    private Task task;
    private Player player;
    private Objective objective;
    private Square[] squares;

    @BeforeEach
    public void setUp() {
        squares = initializeSquares();
        task = new Task("Test Task", new Step("1",ResourceType.MONEY,12), new Step("1",ResourceType.MONEY,12));
        player = new Player(1,"Test Player", Color.RED, squares);
        Task[] tasks = {task};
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
    public void testTaskConstructor() {
        assertEquals("Test Task", task.getName());
        assertFalse(task.completed());
        assertFalse(task.locked());
    }

    @Test
    public void testComplete() {
        assertFalse(task.completed());
        task.setCompleted(true);
        assertTrue(task.completed());
    }

    @Test
    public void testSetOwner() {
        task.setOwner(player);
        assertEquals(player, task.getOwner());
    }

    @Test
    public void testSetObjectiveOwner() {
        task.setObjectiveOwner(player);
        assertEquals(player, task.getObjectiveOwner());
    }

    @Test
    public void testLock() {
        assertFalse(task.locked());
        task.lock();
        assertTrue(task.locked());
    }

    @Test
    public void testSetColor() {
        task.setColor(Color.BLUE);
        assertEquals(Color.BLUE, task.getColor());
    }

    @Test
    public void testSetParentObjective() {
        task.setParentObjective(objective);
        assertEquals(objective, task.getParentObjective());
    }

    @Test
    public void testGetName() {
        assertEquals("Test Task", task.getName());
    }



}