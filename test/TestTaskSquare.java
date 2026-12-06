import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class TestTaskSquare {

    @Test
    public void testTaskSquareConstructor() {
        Task testTask = new Task("Test",
                new Step("STEP ONE", ResourceType.MONEY, 10.0),
                new Step("STEP ONE", ResourceType.MONEY, 20.0));
        TaskSquare constructedTSquare = new TaskSquare((new Square(new Coordinate[0])), testTask);

        assertEquals(testTask, constructedTSquare.getTask());
    }

    @Test
    public void testTaskSquareSetTask() {
        TaskSquare taskSquare = new TaskSquare((new Square(new Coordinate[0])), null);
        Task testTask = new Task("Test",
                new Step("STEP ONE", ResourceType.MONEY, 10.0),
                new Step("STEP ONE", ResourceType.MONEY, 20.0));

        taskSquare.setTask(testTask);

        assertEquals(testTask, taskSquare.getTask());
    }

    @Test
    public void testTaskSquareHasTask() {
        TaskSquare taskSquare = new TaskSquare((new Square(new Coordinate[0])), null);
        assertFalse(taskSquare.hasTask());

        Task testTask = new Task("Test",
                new Step("STEP ONE", ResourceType.MONEY, 10.0),
                new Step("STEP ONE", ResourceType.MONEY, 20.0));

        taskSquare.setTask(testTask);
        assertTrue(taskSquare.hasTask());

    }


}