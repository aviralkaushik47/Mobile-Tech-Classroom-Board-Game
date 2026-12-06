import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

public class TestResourceType {

    @Test
    public void formatNullResourceType(){
        assertNull(ResourceType.format(null, 36.4));
    }

    @Test
    public void formatDecimalMoney(){
        assertEquals(ResourceType.format(ResourceType.MONEY, 25.5), "+R25.50");
    }

    @Test
    public void formatIntegerMoney(){
        assertEquals(ResourceType.format(ResourceType.MONEY, 25), "+R25");
    }

    @Test
    public void formatNegativeMoney(){
        assertEquals(ResourceType.format(ResourceType.MONEY, -15.25), "-R15.25");
    }

    @Test
    public void formatIntegerHours(){
        assertEquals(ResourceType.format(ResourceType.HOURS, 150.0), "+150Hrs");
    }

    @Test
    public void formatDecimalHours(){
        assertEquals(ResourceType.format(ResourceType.HOURS, 125.5), "+125.50Hrs");
    }

    @Test
    public void formatNegativeHours(){
        assertEquals(ResourceType.format(ResourceType.HOURS, -10.0), "-10Hrs");
    }
}
