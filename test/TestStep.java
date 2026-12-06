import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class TestStep {

    @Test
    public void getStatusComplete(){
        Step step = new Step("Description", ResourceType.MONEY, 150);
        step.complete();
        assertEquals(step.getStatus(), "Complete");
    }

    @Test
    public void getStatusIncomplete(){
        Step step = new Step("Description", ResourceType.MONEY, 150);
        assertEquals(step.getStatus(), "Incomplete");
    }

    @Test
    public void complete(){
        Step step = new Step("Description", ResourceType.MONEY, 150);
        step.complete();
        assertTrue(step.completed());
    }

    @Test
    public void getDescription(){
        Step step = new Step("Description", ResourceType.MONEY, 150);
        assertEquals(step.getDescription(), "Description");
    }

    @Test
    public void getCost(){
        Step step = new Step("Description", ResourceType.MONEY, 150);
        assertEquals(step.getCost(), 150);
    }

    @Test
    public void getResourceType(){
        Step step = new Step("Description", ResourceType.MONEY, 150);
        assertEquals(step.getResourceType(), ResourceType.MONEY);
    }

    @Test
    public void getCostFormatted(){
        Step step = new Step("Description", ResourceType.MONEY, 150);
        assertEquals(step.getCostFormatted(), "+R150");
    }
}
