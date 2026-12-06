import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.awt.Color;
import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.*;

public class TestPlayer {

    private Square[] squares;
    private Player player1;
    private Player player2;
    private Player player3;  // New player added
    private Task task1;
    private Task task2;
    private Task task3;
    private Objective objective;

    @BeforeEach
    public void setUp() {
        squares = initializeSquares();
        player1 = new Player(1, "Quandale Dingle", Color.RED, squares);
        player2 = new Player(2, "Vegito Blue", Color.BLUE, squares);
        player3 = new Player(3, "Goku Black", Color.BLACK, squares);  // New player initialization

        // Creating valid Step objects for each Task
        Step step1a = new Step("Find members", ResourceType.HOURS, 5);
        Step step1b = new Step("Confirm availability", ResourceType.MONEY, 5);
        task1 = new Task("Gather focus group members", step1a, step1b);

        Step step2a = new Step("Create questions", ResourceType.HOURS, 5);
        Step step2b = new Step("Distribute survey", ResourceType.MONEY, 5);
        task2 = new Task("Carry out Survey", step2a, step2b);

        Step step3a = new Step("Analyze responses", ResourceType.HOURS, 5);
        Step step3b = new Step("Adapt lesson plan", ResourceType.MONEY, 5);
        task3 = new Task("Use Feedback for Lesson Plan", step3a, step3b);

        Task[] tasks = {task1, task2, task3};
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
    public void testPlayerConstructor() {
        assertEquals("Quandale Dingle", player1.getName());
        assertEquals(Color.RED, player1.getColor());
        assertEquals(1, player1.getPlayerNumber());
        assertEquals(10000.0, player1.getPlayerFunds(), 0.0);
        assertEquals(0, player1.getTilePosition());
    }

    @Test
    public void testMoveSquares() {
        player1.moveSquares(5);
        assertEquals(5, player1.getTilePosition());
        player1.moveSquares(30);
        assertEquals(3, player1.getTilePosition());
    }

    @Test
    public void testNumberOfTasks() {
        assertEquals(0, player1.getAllTasks().size());
        player1.claimTask(task1);
        assertEquals(1, player1.getAllTasks().size());
    }

    @Test
    public void testGetPosition() {
        assertNotNull(player1.getPosition());
    }

    @Test
    public void testClaimTask() {
        assertTrue(player1.claimTask(task1));
        assertFalse(player1.claimTask(null));
        assertEquals(1, player1.getAllTasks().size());
    }

    @Test
    public void testGetTasks() {
        ArrayList<Task> tasks = (ArrayList<Task>) player1.getAllTasks();
        assertNotNull(tasks);
        assertTrue(tasks.isEmpty());
        player1.claimTask(task1);
        tasks = (ArrayList<Task>) player1.getAllTasks();
        assertEquals(1, tasks.size());
        assertEquals(task1, tasks.get(0));
    }

    @Test
    public void testGetTasksPretty() {
        assertEquals("< Tasks >: N/A", player1.getTasksPretty());
        player1.claimTask(task1);
        System.out.println(player1.getTasksPretty().length());
        assertEquals("< Tasks >: Gather focus group members", player1.getTasksPretty());
        player1.claimTask(task2);
        assertEquals("< Tasks >: Gather focus group members | Carry out Survey", player1.getTasksPretty());
    }

    @Test
    public void testCanContributeToTask() {
        // Set up task ownership
        player1.claimTask(task1);
        player1.claimTask(task2);

        // Test player2 contributing funds to player1's task
        assertTrue(player2.canContributeToTask(task1, player2, 5000.0, true));
        assertEquals(5000.0, player2.getPlayerFunds(), 0.0);  // 10000 - 5000
        assertEquals(15000.0, player1.getPlayerFunds(), 0.0);  // 10000 + 5000
        assertEquals(5000.0, player2.getTotalFundsContributed(), 0.0);

        // Test player3 contributing hours to player1's task
        player3.setPlayerHours(100.0);  // Give player3 some hours to contribute
        assertTrue(player3.canContributeToTask(task2, player3, 50.0, false));
        assertEquals(50.0, player3.getPlayerHours(), 0.0);    // 100 - 50
        assertEquals(50.0, player1.getPlayerHours(), 0.0);    // 0 + 50
        assertEquals(50.0, player3.getTotalHoursContributed(), 0.0);

        // Test insufficient resources
        assertFalse(player2.canContributeToTask(task1, player2, 10000.0, true));  // Only has 5000 left
        assertFalse(player3.canContributeToTask(task2, player3, 75.0, false));    // Only has 50 left

        // Test invalid cases
        assertFalse(player2.canContributeToTask(null, player2, 5000.0, true));
        assertFalse(player2.canContributeToTask(task1, null, 5000.0, true));
        assertFalse(player1.canContributeToTask(task1, player1, 5000.0, true));  // Can't contribute to self
        assertFalse(player2.canContributeToTask(task1, player2, -100, true));

        // Test contribution tracking
        assertEquals(5000.0, player2.getTotalFundsContributed(), 0.0);
        assertEquals(0.0, player2.getTotalHoursContributed(), 0.0);
        assertEquals(50.0, player3.getTotalHoursContributed(), 0.0);
        assertEquals(0.0, player3.getTotalFundsContributed(), 0.0);
    }
}