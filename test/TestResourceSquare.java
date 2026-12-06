import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class TestResourceSquare {

    @Test
    public void testResourceSquareConstructor(){
        ResourceSquare constructedRSquare = new ResourceSquare( (new Square(new Coordinate[0])),"test"
                                                                ,ResourceType.HOURS
                                                                ,10.00);

        assertEquals(ResourceType.HOURS, constructedRSquare.getResourceType());
        assertEquals(10.00, constructedRSquare.getResourceAmount(), 0.0);
    }

    @Test
    public void testResourceSquareSetText(){
        ResourceSquare resourceSquare = new ResourceSquare( (new Square(new Coordinate[0])),"test"
                ,ResourceType.HOURS
                ,10.00);
        resourceSquare.setText("NEW");

        assertEquals("NEW", resourceSquare.getText());
    }

    @Test
    public void testResourceSquareSetResourceType(){
        ResourceSquare resourceSquare = new ResourceSquare( (new Square(new Coordinate[0])),"test"
                                                            ,ResourceType.HOURS
                                                            ,10.00);
        resourceSquare.setResourceType(ResourceType.MONEY);

        assertEquals(ResourceType.MONEY, resourceSquare.getResourceType());
    }


    @Test
    public void testResourceSquareSetResourceAmount(){
        ResourceSquare resourceSquare = new ResourceSquare( (new Square(new Coordinate[0])),"test"
                                                            ,ResourceType.HOURS
                                                            ,10.00);
        resourceSquare.setResourceAmount(50.00);

        assertEquals(50.00, resourceSquare.getResourceAmount(), 0.0);
    }




}
