import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class TestSquare {

    @Test
    public void testSquareConstructor(){
        Coordinate[] testCoords = {new Coordinate(0,0),
                                    new Coordinate(100,0),
                                    new Coordinate(0,100),
                                    new Coordinate(100,100)};
        Square constructedSquare = new Square(testCoords);

        assertEquals(testCoords, constructedSquare.getCoords());
    }

    @Test
    public void testSquareSetCoords(){
        Coordinate[] testCoords = {new Coordinate(0,0),
                new Coordinate(100,0),
                new Coordinate(0,100),
                new Coordinate(100,100)};
        Square testSquare = new Square(null);

        testSquare.setCoords(testCoords);

        assertEquals(testCoords, testSquare.getCoords());
    }

    @Test
    public void testSquareGetCenter(){
        Coordinate[] testCoords = {new Coordinate(0,0),
                new Coordinate(100,0),
                new Coordinate(0,100),
                new Coordinate(100,100)};
        Square testSquare = new Square(testCoords);

        Coordinate expectedCenter = new Coordinate(0,50);

        assertEquals(expectedCenter.x, testSquare.getCentre().x);
        assertEquals(expectedCenter.y, testSquare.getCentre().y);
    }

    @Test
    public void testSquareTopLeft(){
        Coordinate[] testCoords = {new Coordinate(0,0), new Coordinate(100,0), new Coordinate(0,100), new Coordinate(100,100)};
        Square testSquare = new Square(testCoords);

        Coordinate expectedTopLeft = new Coordinate(1,1);
        assertEquals(expectedTopLeft.y, testSquare.topLeft().y);
        assertEquals(expectedTopLeft.x, testSquare.topLeft().x);
    }
    @Test
    public void testSquareBottomLeft(){
        Coordinate[] testCoords = {new Coordinate(0,0), new Coordinate(100,0), new Coordinate(0,100), new Coordinate(100,100)};
        Square testSquare = new Square(testCoords);

        Coordinate expectedBottomLeft = new Coordinate(101,86);
        assertEquals(expectedBottomLeft.x, testSquare.bottomLeft().x);
        assertEquals(expectedBottomLeft.y, testSquare.bottomLeft().y);
    }
    @Test
    public void testSquareTopRight(){
        Coordinate[] testCoords = {new Coordinate(0,0), new Coordinate(100,0), new Coordinate(0,100), new Coordinate(100,100)};
        Square testSquare = new Square(testCoords);

        Coordinate expectedTopRight = new Coordinate(86,1);
        assertEquals(expectedTopRight.x, testSquare.topRight().x);
        assertEquals(expectedTopRight.y, testSquare.topRight().y);
    }
    @Test
    public void testSquareBottomRight(){
        Coordinate[] testCoords = {new Coordinate(0,0), new Coordinate(100,0), new Coordinate(0,100), new Coordinate(100,100)};
        Square testSquare = new Square(testCoords);

        Coordinate expectedBottomLeft = new Coordinate(101,86);
        assertEquals(expectedBottomLeft.x, testSquare.bottomLeft().x);
        assertEquals(expectedBottomLeft.y, testSquare.bottomLeft().y);
    }

    @Test
    public void testSquareIntersects(){
        Coordinate[] testCoords = {new Coordinate(0,0), new Coordinate(100,0), new Coordinate(0,100), new Coordinate(100,100)};
        Square testSquare = new Square(testCoords);

        assertFalse(testSquare.intersects(200,200));
        assertTrue(testSquare.intersects(50, 50));

    }

}
