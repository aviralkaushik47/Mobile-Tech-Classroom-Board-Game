/**
 * The square class represents a cell on the game board and
 * holds coordinate data for corners and also tasks and stuff
 *
 * @author Matthew Elkin
 */
/*
Removed task attributes and methods and put in TaskSquares class (Hannah)
 */
public class Square {
    // Coordinates of the vertices of the square, clockwise starting from top-left (a, b, c, d)
    public Coordinate[] c;
    private static final int OVAL_SIZE = 13; // Size of the oval, used for adjusting coordinates

    // Constructor that initializes the square with its vertices (coordinates)
    public Square(Coordinate[] coords) {
        this.c = coords; // Set the coordinates array to define the square
    }


    public Coordinate[] getCoords() {
        return c;
    }
    public void setCoords(Coordinate[] coords) {
        this.c = coords;
    }


    // Method to calculate and return the center of the square
    Coordinate getCentre() {//fixed typo
        int x1 = c[0].x; // X-coordinate of top-left vertex
        int y1 = c[0].y; // Y-coordinate of top-left vertex
        int x2 = c[2].x; // X-coordinate of bottom-right vertex
        int y2 = c[2].y; // Y-coordinate of bottom-right vertex

        // Calculate the average X and Y coordinates to find the center of the square
        int meanX = (x1 + x2) / 2;
        int meanY = (y1 + y2) / 2;

        // Return the center as a new Coordinate object
        return new Coordinate(meanX, meanY);
    }

    // Method to get the top-left corner of the square (with slight offset)
    public Coordinate topLeft() {
        return new Coordinate(c[0].x + 1, c[0].y + 1); // Return the top-left vertex with a slight offset
    }

    // Method to get the top-right corner of the square (with slight offset)
    public Coordinate topRight() {
        return new Coordinate(c[1].x - OVAL_SIZE - 1, c[1].y + 1); // Return the top-right vertex with a slight offset
    }

    // Method to get the bottom-left corner of the square (with slight offset)
    public Coordinate bottomLeft() {
        return new Coordinate(c[3].x + 1, c[3].y - OVAL_SIZE - 1); // Return the bottom-left vertex with a slight offset
    }

    // Method to get the bottom-right corner of the square (with slight offset)
    public Coordinate bottomRight() {
        return new Coordinate(c[2].x - OVAL_SIZE - 1, c[2].y - OVAL_SIZE - 1); // Return the bottom-right vertex with a slight offset
    }

    /**
     * Whether given coordinate intersect with the square.
     *
     * @param x The x coordinate
     * @param y The y coordinate
     * @return Whether the coordinates intersect
     */
    public boolean intersects(double x, double y){
        return (x >= topLeft().x && x <= topRight().x && y >= topLeft().y && y <= bottomLeft().y);
    }
}
