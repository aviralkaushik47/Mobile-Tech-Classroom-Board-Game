import javax.imageio.ImageIO;
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.Ellipse2D;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.*;
import java.util.List;


/**
 * Represents the main game board with squares, tasks, and players.
 * Handles the game mechanics, including rolling dice, assigning and creating task and resource tiles,
 * and player interactions.
 * The board is rendered as a grid of squares with dynamic buttons for specific actions.
 *
 * @author Matthew Elkin
 * @author Hannah Dennis
 */
public class Board extends JPanel {

    // Fields for managing game elements
    private Game g;
    private Task[] allTasks;            // Array to hold all tasks in the game
    private TaskSquare[] taskSquares;         //Array representing all Task Squares on board
    private Square[] gameSquares;       // Array representing all squares on the board
    private JButton rollDice;          // Button for rolling the dice
    private JButton endTurn;
    private JButton switchScreen;
    private ArrayList<Player> players; // List of players in the game
    private int playerNumber;          // Index to track the current player's turn
    private Objective[] allObjectives; //used to pass objective indo to info screen
    private int numberRolled;
    private boolean inDedicationPhase = false;

    // resources that don't change
    private final BufferedImage TICK = Frame.loadImage("tick.png");

    /**
     * Constructor for the Game class.
     * Initializes tasks, players, squares, and adds user interface elements.
     */
    public Board(Game g, List<String> player_names) {
        this.g = g;
        this.allObjectives = new Objective[8];
        this.allTasks = new Task[24]; // Initialize an array for 8 tasks
        createTasks(allTasks);    // Generate tasks for the game
        for (Task task : allTasks) {
            System.out.print(task.getName() + " ");
        }

        this.setLayout(null); // Use absolute positioning for components
        this.playerNumber = 0; // Start with the first player
        this.setPreferredSize(Frame.PREFERRED_SIZE); // Set the size of the game panel

        this.taskSquares = new TaskSquare[24]; // Initialize an array for the 24 task squares
        this.gameSquares = new Square[32]; // Initialize an array for 32 squares
        initializeSquares();           // Define the layout and positions of squares
        assignTaskSquares(allTasks, taskSquares); // Assign tasks to random squares
        assignResourceSquares(); //Assign ResourceSquares to random Squares

        this.rollDice = new JButton("Roll Dice", loadImageIcon("DiceNoBG.png")); // Create the roll dice button
        this.add(rollDice);
        this.rollDice.setBorderPainted(false); // Remove border from button
        this.rollDice.setOpaque(false); // Remove background from button
        this.rollDice.setContentAreaFilled(false);// Make button see-through
        this.rollDice.setBounds(450, 350, 231, 231); // Set its position and size
        //Action Listener to move dice up when hovered over
        rollDice.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                if (!inDedicationPhase){
                    rollDice.setBounds(450, 320, 231, 231); // Move up by 30 pixels
                }
            }

            @Override
            public void mouseExited(java.awt.event.MouseEvent evt) {
                rollDice.setBounds(450, 350, 231, 231); // Move back to original position
            }
        });

        this.players = new ArrayList<>(); // Initialize the list of players
        // Add n players with their names
        Color[] colours = {Color.BLUE, Color.GREEN, Color.RED, Color.YELLOW};
        for (int n = 0; n < player_names.size(); n++) {
            this.players.add(new Player(n+1, player_names.get(n), colours[n], gameSquares));
        }

        // Add an action listener to the roll dice button using anon inner class
        //roll dice also makes it next players turn rn
        this.rollDice.addActionListener(e -> takeTurn());

        this.switchScreen = new JButton("View Info Screen"); // Create the roll dice button
        this.add(switchScreen);
        //this.switchScreen.setBorderPainted(false); // Remove border from button
        //this.switchScreen.setOpaque(false); // Remove background from button
        this.switchScreen.setBackground(Frame.BUTTON_COLOUR);
        this.switchScreen.setBounds(465, 250, 200, 60); // Set its position and size
        this.switchScreen.setFont(new Font("TimesRoman", Font.BOLD, 18));
        switchScreen.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                g.switchToInfoScreen();
            }
        });

        this.endTurn = new JButton("End turn");
        this.add(endTurn);
        this.endTurn.setBackground(Frame.BUTTON_COLOUR);
        this.endTurn.setBounds(490, 750, 140, 65); // Set its position and size
        this.endTurn.setFont(new Font("TimesRoman", Font.BOLD, 18));
        this.endTurn.setVisible(false);
        this.endTurn.addActionListener(e -> endTurn(false));

        addExitButton();// Adding exit button method to the constructor

        setupMouseListener();
    }

    public List<Player> getPlayers(){
        return players;
    }

    public boolean allObjectivesCompleted(){
        // check to see if all objectives are complete
        for (Objective o: allObjectives){
            if (!o.completed()){
                return false;
            }
        }
        return true;
    }

    /**
     * Setup the mouse listener for detecting clicks during dedication phase.
     */
    private void setupMouseListener(){
        this.addMouseListener(new MouseListener() {
            @Override
            public void mouseClicked(MouseEvent e) {}

            @Override
            public void mousePressed(MouseEvent e) {
                Player currentPlayer = players.get(playerNumber);
                if (inDedicationPhase) {
                    // check if mouse position was over a highlighted task
                    for (Square gameSquare : gameSquares) {
                        if (gameSquare.intersects(e.getX(), e.getY()) &&
                                gameSquare instanceof TaskSquare taskSquare
                                && currentPlayer.canDedicate(taskSquare.getTask())) {
                            // if so, show it
                            showTask(currentPlayer, taskSquare.getTask());
                        }
                    }
                }
            }

            @Override
            public void mouseReleased(MouseEvent e) {}

            @Override
            public void mouseEntered(MouseEvent e) {}

            @Override
            public void mouseExited(MouseEvent e) {}
        });
    }


    /*
   create 24 tasks
    */
    private void createTasks(Task[] tasks){
        // tasks now have steps which can be altered as needed :)

        //FOCUS GROUP
        Task task1 = new Task("Gather focus group members",
                new Step("Fund a 30-person focus group session", ResourceType.MONEY, 7500),
                new Step("Advertise to local community groups", ResourceType.HOURS, 10));
        Task task2 = new Task("Carry out Survey",
                new Step("Create online survey", ResourceType.HOURS, 10),
                new Step("Compile survey responses", ResourceType.HOURS, 5));
        Task task3 = new Task("Use Feedback for Lesson Plan",
                new Step("Create lessons based on feedback", ResourceType.HOURS, 32),
                new Step("Purchase software licenses", ResourceType.MONEY, 28000));
        Color ob1Colour = new Color(202,233,206);
        Task[] ob1Tasks = {task1,task2,task3};
        Objective obj1 = new Objective(ob1Tasks,ob1Colour,"FOCUS GROUP");
        allObjectives[0] = obj1;

        //FIND LOCATIONS
        Task task4 = new Task("Assess areas which need training",
                new Step("Conduct a needs assessment survey", ResourceType.HOURS, 10),
                new Step("Analyse survey data and compile report", ResourceType.HOURS, 5));
        Task task5 = new Task("Reach out to local schools and community centers",
                new Step("Research potential partners", ResourceType.HOURS, 10),
                new Step("Schedule meetings and form an agreement", ResourceType.HOURS, 20));
        Task task6 = new Task("Secure locations for parking the truck",
                new Step("Find legal parking locations", ResourceType.HOURS, 10),
                new Step("Assess the safety and accessibility of locations", ResourceType.HOURS, 15));
        Color ob2Colour = new Color(195,207,229);
        Task[] ob2Tasks = {task4,task5,task6};
        Objective obj2 = new Objective(ob2Tasks,ob2Colour,"FIND LOCATIONS");
        allObjectives[1] = obj2;

        //RENEWABLE ENERGY
        Task task7 = new Task("Purchase Solar Panels",
                new Step("Calculate energy requirements", ResourceType.HOURS, 5),
                new Step("Purchase solar panels", ResourceType.MONEY, 30000));
        Task task8 = new Task("Equip Truck with Panels",
                new Step("Hire local engineers", ResourceType.MONEY, 10000),
                new Step("Tamper-resistant screws and wiring", ResourceType.MONEY, 5000));
        Task task9 = new Task("Purchase Battery for Excess Energy",
                new Step("Research suitable types of batteries", ResourceType.HOURS, 10),
                new Step("Purchase most reliable battery", ResourceType.MONEY, 14000));
        Color ob3Colour = new Color(200,176,214);
        Task[] ob3Tasks = {task7,task8,task9};
        Objective obj3 = new Objective(ob3Tasks,ob3Colour,"RENEWABLE ENERGY");
        allObjectives[2] = obj3;

        //BEGINNER SESSIONS
        Task task10 = new Task("Travel to newest location",
                new Step("Advertise for truck drivers", ResourceType.HOURS, 5),
                new Step("Safely store equipment and drive", ResourceType.HOURS, 10));
        Task task11 = new Task("Publish Class Schedule",
                new Step("Fund social media ads", ResourceType.MONEY, 5000),
                new Step("Create and distribute posters", ResourceType.HOURS, 10));
        Task task12 = new Task("Teach the local community digital skills",
                new Step("Carry out lesson plan", ResourceType.HOURS, 20),
                new Step("Final research task", ResourceType.HOURS, 5));
        Color ob4Colour = new Color(241,189,156);
        Task[] ob4Tasks = {task10,task11,task12};
        Objective obj4 = new Objective(ob4Tasks,ob4Colour,"BEGINNER SESSIONS");
        allObjectives[3] = obj4;

        //RENOVATE TRUCK
        Task task13 = new Task("Purchase Truck and Container",
                new Step("Purchase shipping container", ResourceType.MONEY, 50000),
                new Step("Purchase truck", ResourceType.MONEY, 60000));
        Task task14 = new Task("Insulate Container",
                new Step("Purchase insulation materials", ResourceType.MONEY, 15000),
                new Step("Install insulation", ResourceType.HOURS, 25));
        Task task15 = new Task("Furnish with tables, chairs and a whiteboard",
                new Step("Purchase second-hand furniture from online marketplaces", ResourceType.MONEY, 10750),
                new Step("Create seating layout and setup whiteboard", ResourceType.HOURS, 5));
        Color ob5Colour = new Color(229,195,211);
        Task[] ob5Tasks = {task13,task14,task15};
        Objective obj5 = new Objective(ob5Tasks,ob5Colour,"RENOVATE TRUCK");
        allObjectives[4] = obj5;

        //SOURCE TECHNOLOGY
        Task task16 = new Task("Contact Tech Companies",
                new Step("Research tech companies operating in Johannesburg", ResourceType.HOURS, 24),
                new Step("Email proposal enquiries", ResourceType.HOURS, 10));
        Task task17 = new Task("Discuss Sponsorship of Technology",
                new Step("Negotiate with company to secure a deal", ResourceType.HOURS, 48),
                new Step("Construct and sign a sponsorship contract", ResourceType.HOURS, 10));
        Task task18 = new Task("Setup Technology",
                new Step("Wait for the arrival of technology", ResourceType.HOURS, 72),
                new Step("Setup technology", ResourceType.HOURS, 5));
        Color ob6Colour = new Color(244,231,174);
        Task[] ob6Tasks = {task16,task17,task18};
        Objective obj6 = new Objective(ob6Tasks,ob6Colour,"SOURCE TECHNOLOGY");
        allObjectives[5] = obj6;

        //TRAIN VOLUNTEERS
        Task task19 = new Task("Partner with American Corner Teachers",
                new Step("Schedule meetings with teachers", ResourceType.HOURS, 48),
                new Step("Negotiate timetables", ResourceType.HOURS, 24));
        Task task20 = new Task("Gather Locals with High Digital Literacy",
                new Step("Advertise for skilled volunteers", ResourceType.HOURS, 48),
                new Step("Conduct interviews", ResourceType.HOURS, 72));
        Task task21 = new Task("Train Volunteers to teach classes",
                new Step("Train volunteers on hardware", ResourceType.HOURS, 10),
                new Step("Train volunteers on software", ResourceType.HOURS, 30));
        Color ob7Colour = new Color(240,159,159);
        Task[] ob7Tasks = {task19,task20,task21};
        Objective obj7 = new Objective(ob7Tasks,ob7Colour,"TRAIN VOLUNTEERS");
        allObjectives[6] = obj7;

        //GATHER FEEDBACK
        Task task22 = new Task("Give students survey",
                new Step("Create questions on lessons, staff and timetabling", ResourceType.HOURS, 10),
                new Step("Ask open-ended questions for general feedback", ResourceType.HOURS, 5));
        Task task23 = new Task("Gather feedback of suggested improvements",
                new Step("Include online survey as a requirement for course certificate", ResourceType.HOURS, 10),
                new Step("Calculate reading scores and compile key points", ResourceType.HOURS, 5));
        Task task24 = new Task("Implement Feedback",
                new Step("Purchase new learning materials", ResourceType.MONEY, 1000),
                new Step("Retrain staff on new curriculum", ResourceType.HOURS, 15));
        Color ob8Colour = new Color(211,211,211);
        Task[] ob8Tasks = {task22,task23,task24};
        Objective obj8 = new Objective(ob8Tasks,ob8Colour,"GATHER FEEDBACK");
        allObjectives[7] = obj8;

        Task[] tasksFinal = {task1,task2,task3,task4,task5,task6,task7,task8,task9,task10,task11,task12,task13,task14,task15,task16,task17,task18,task19,task20,task21,task22,task23,task24};
        //this.allTasks = tasksFinal;
        System.arraycopy(tasksFinal, 0, tasks, 0, tasksFinal.length);
    }
public Objective[] getAllObjectives(){
        return allObjectives;
}

    /*
    Creates 8 resource tiles and assigns them to the coprners and middles
     */
    private void assignResourceSquares(){
        //Money squares
        ResourceSquare resourceSquare1 = new ResourceSquare(gameSquares[0],"STARTER FUND", ResourceType.MONEY, 10000);
        gameSquares[0] = resourceSquare1;
        ResourceSquare resourceSquare2 = new ResourceSquare(gameSquares[8],"CHARITY DONATION", ResourceType.MONEY, 1000);
        gameSquares[8] = resourceSquare2;
        ResourceSquare resourceSquare3 = new ResourceSquare(gameSquares[16],"OBTAINED GOVERNMENT GRANT", ResourceType.MONEY, 10000);
        gameSquares[16] = resourceSquare3;
        ResourceSquare resourceSquare4 = new ResourceSquare(gameSquares[24],"SOLAR PANELS STOLEN", ResourceType.MONEY, -1500);
        gameSquares[24] = resourceSquare4;

        //Time squares
        ResourceSquare resourceSquare5 = new ResourceSquare(gameSquares[4],"DEADLINE PUSHED", ResourceType.HOURS, 72);
        gameSquares[4] = resourceSquare5;
        ResourceSquare resourceSquare6 = new ResourceSquare(gameSquares[12],"FINISHED AHEAD OF SCHEDULE", ResourceType.HOURS, 48);
        gameSquares[12] = resourceSquare6;
        ResourceSquare resourceSquare7 = new ResourceSquare(gameSquares[20],"VOLUNTEER JOINS", ResourceType.HOURS, 100);
        gameSquares[20] = resourceSquare7;
        ResourceSquare resourceSquare8 = new ResourceSquare(gameSquares[28],"TEACHER IS SICK", ResourceType.HOURS, -24);
        gameSquares[28] = resourceSquare8;

    }

    private void assignTaskSquares(Task[] tasks, TaskSquare[] taskSquares){
        int j = 0;
        for (int i = 0; i < 24; i++) {
            j++;
            if ((j % 4) == 0) {
                j++;
            }
            taskSquares[i] = new TaskSquare(gameSquares[j], tasks[i]);
            gameSquares[j] = taskSquares[i];
        }

    }

    private ImageIcon loadImageIcon(String fileName) {
        BufferedImage img = Frame.loadImage(fileName);
        if (img == null) {
            return null;
        }
        return new ImageIcon(img);
    }

    private void initializeSquares() { //(Edited tile size and amount -Hannah)
        int tileWidth = 120; // Tile width
        int tileHeight = 110; // Tile height
        int xStart = 20;    // Gap from the left side
        int yStart = 0;      // Top of the panel
        int index = 0;

        // Top row (11 tiles)
        for (int i = 0; i < 9; i++) {
            gameSquares[index++] = createSquare(xStart + i * tileWidth, yStart, tileWidth, tileHeight);
        }

        // Right column (11 tiles)
        for (int i = 0; i < 7; i++) {
            gameSquares[index++] = createSquare(xStart + 8 * tileWidth, (i+1) * tileHeight, tileWidth, tileHeight);
        }

        // Bottom row (11 tiles, starting from the bottom-left, moving to the right)
        for (int i = 8; i >= 0; i--) {
            gameSquares[index++] = createSquare(xStart + i * tileWidth, 8* tileHeight, tileWidth, tileHeight);
        }

        // Left column (11 tiles, starting from the bottom-left, moving upwards)
        for (int i = 7; i > 0; i--) {
            gameSquares[index++] = createSquare(xStart, i * tileHeight, tileWidth, tileHeight);
        }
    }

    private Square createSquare(int x, int y, int width, int height) {
        // Define four vertices for the tile
        Coordinate a = new Coordinate(x, y);                   // Top-left
        Coordinate b = new Coordinate(x + width, y);           // Top-right
        Coordinate c = new Coordinate(x + width, y + height);  // Bottom-right
        Coordinate d = new Coordinate(x, y + height);          // Bottom-left
        return new Square(new Coordinate[]{a, b, c, d});
    }

    /**
     * Controls the flow of a moving and landing on a square.
     */
    private void takeTurn(){
        // roll dice
        Random rand = new Random();
        Player currentPlayer = players.get(playerNumber);
        numberRolled = rand.nextInt(6)+1;
        // move player
        currentPlayer.moveSquares(numberRolled);
        Square currentSquare = gameSquares[currentPlayer.getTilePosition()];
        // if landed on a resource square
        if (!(currentSquare instanceof TaskSquare)){
            ResourceSquare resourceSquare = (ResourceSquare) currentSquare;
            double amount = resourceSquare.getResourceAmount();

            // Adds functionality to resource squares, adding when landed on a resources and deducting on penatly squares.
            if (resourceSquare.getResourceType() == ResourceType.MONEY) {
                currentPlayer.setPlayerFunds(currentPlayer.getPlayerFunds() + amount);
            } else if (resourceSquare.getResourceType() == ResourceType.HOURS) {
                currentPlayer.setPlayerHours(currentPlayer.getPlayerHours() + amount);
            }
            if (amount > 0){
                Game.showChangesInResource(currentPlayer, resourceSquare.getResourceType(), amount, "landed on a resource square");
            } else{
                Game.showChangesInResource(currentPlayer, resourceSquare.getResourceType(), amount, "landed on a penalty square");
            }
            enterDedicationPhase();
        } else{
            // if on a task, show it to the player
            Task task = ((TaskSquare) currentSquare).getTask();
            showTask(currentPlayer, task);
        }
    }

    /**
     * Show task details on screen.
     *
     * @param player The player
     * @param task The task to show
     */
    private void showTask(Player player, Task task) {
        TaskPopupDialog dialog = new TaskPopupDialog(null, task, players, player); //creates the popup dialog
        dialog.setVisible(true); //shows the popup dialog
        // decide what to do when the popup is closed
        dialog.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosed(WindowEvent e) {
                enterDedicationPhase();
            }
        });
    }

    /**
     * Activates the dedication phase of a turn.
     */
    private void enterDedicationPhase(){
        if (!players.get(playerNumber).canCompleteSteps()){
            endTurn(true);
            return;
        }
        // if not in the dedication phase
        if (!inDedicationPhase){
            this.rollDice.setEnabled(false);
            this.endTurn.setVisible(true); // can now end turn whenever suits
            JOptionPane.showMessageDialog(null, "Click any highlighted task to dedicate resources, or skip dedication by ending your turn.");
            inDedicationPhase = true;
        }
    }

    /**
     * Ends a turn.
     *
     * @param forced If the user was forced to end their turn
     */
    private void endTurn(boolean forced){
        if (allObjectivesCompleted()){ // if all objectives are completed
            JOptionPane.showMessageDialog(null, "All objectives were completed. The game is now over.");
            endGame();
        }else if (!players.get(playerNumber).hasResources()){ // if the current player has no resources
            JOptionPane.showMessageDialog(null, players.get(playerNumber).getName() + " has run out of resources. The game is now over.");
            endGame();
        }else{ // move to the next turn
            if (forced){
                JOptionPane.showMessageDialog(null, "You cannot complete any steps. Your turn is now over.");
            }
            playerNumber = (playerNumber + 1) % players.size(); // Cycle to the next player's turn
            numberRolled = -1; // reset roll number
            inDedicationPhase = false;
            this.endTurn.setVisible(false);
            this.rollDice.setEnabled(true);
        }
    }

    /**
     * End the game.
     * This method will display the final game summary when end conditions are met.
     */
    private void endGame(){
        g.displayOverview();
    }


    /*
    code to wrap text inside square
     */
    private void drawWrappedText(Graphics g, String text, int x, int y, int width) {
        FontMetrics fm = g.getFontMetrics();
        int lineHeight = fm.getHeight();
        int curY = y;
        String[] words = text.split(" ");
        StringBuilder line = new StringBuilder();

        for (String word : words) {
            String testLine = line + (line.length() == 0 ? "" : " ") + word;
            if (fm.stringWidth(testLine) > width) {
                g.drawString(line.toString(), x, curY);
                curY += lineHeight;
                line = new StringBuilder(word);
            } else {
                line.append((line.length() == 0 ? "" : " ") + word);
            }
        }

        if (!line.isEmpty()) {
            g.drawString(line.toString(), x, curY);
        }
    }

    private void addExitButton() {
        JButton exitButton = new JButton("Exit Game");
        exitButton.setBackground(Color.RED);
        exitButton.setForeground(Color.WHITE);
        exitButton.setFont(new Font("TimesRoman", Font.BOLD, 16));
        exitButton.setBounds(1720, 950, 150, 40);

        exitButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                int confirm = JOptionPane.showConfirmDialog(null,
                        "Are you sure you want to exit the game?",
                        "Confirm Exit",
                        JOptionPane.YES_NO_OPTION);
                if (confirm == JOptionPane.YES_OPTION) {
                    endGame();
                }
            }


        });
        // ensuring the button is rendered on the screen
        this.setLayout(null);
        this.add(exitButton);
        //Implementing keyboard shortcut "CTRL + E" as an alternative to the exit button
        exitButton.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke("control E"), "exitGameShortcut");
        exitButton.getActionMap().put("exitGameShortcut", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                int confirm = JOptionPane.showConfirmDialog(null,
                        "Are you sure you want to exit the game?",
                        "Confirm Exit",
                        JOptionPane.YES_NO_OPTION);
                if (confirm == JOptionPane.YES_OPTION) {
                    endGame();
                }
            }
        });
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        g.setColor(Color.BLACK);
        int currentPlayer=playerNumber+1;

        g.setFont(new Font("TimesRoman", Font.BOLD, 20));
        int textLength = ((players.get(currentPlayer-1)).getName()).length();
        int xPosition = 485-((textLength)/2);
        g.drawString((players.get(currentPlayer-1)).getName()+" roll the dice!",xPosition,600);
        if (numberRolled > 0){
            g.drawString("You rolled a "+ numberRolled,490,650);
        }

        for (int i = 0; i < gameSquares.length; i++) {
            if (gameSquares[i] == null) {
                continue; // Skip null tiles
            }
            //all logic for drawing tiles
            //Square square = gameSquares[i];
            Coordinate topLeft = gameSquares[i].c[0]; // Get the top-left coordinate


            int width = gameSquares[i].c[1].x - gameSquares[i].c[0].x; // Width from top-left to top-right
            int height = gameSquares[i].c[2].y - gameSquares[i].c[0].y; // Height from top-left to bottom-left

            Coordinate topRight = new Coordinate(topLeft.x+width,topLeft.y);
            Coordinate bottomLeft = new Coordinate(topLeft.x,topLeft.y+height);
            Coordinate bottomRight = new Coordinate(topLeft.x+width,topLeft.y+height);
            Coordinate centre= gameSquares[i].getCentre();

            // Draw the tile
            if (gameSquares[i] instanceof TaskSquare taskSquare) {
                g.setColor(taskSquare.getTask().getColor());
                g.fillRect(topLeft.x, topLeft.y, width, height);
                g.setColor(Color.WHITE);
                g.fillRect(topLeft.x+5, topLeft.y+45, width-10, height-55);

                //DRAW OWNERSHIP BOXES AROUND INSIDE EDGE
                g.setColor(Color.GRAY);
                int boxDimension = 20;

                if (!(i==0 || i==8 || i==16 || i==24)) {//not corners
                    int xPos = 0, yPos = 0, boxW = 0, boxH = 0;

                    //top
                    if (i == 1) {
                        xPos = bottomLeft.x + (boxDimension);
                        yPos = bottomLeft.y;
                        boxW = (width-boxDimension);
                        boxH = boxDimension;
                    }
                    if (i > 1 && i < 7) {
                        xPos = bottomLeft.x;
                        yPos = bottomLeft.y;
                        boxW = width;
                        boxH = boxDimension;
                    }
                    if (i == 7) {
                        xPos = bottomLeft.x;
                        yPos = bottomLeft.y;
                        boxW = (width-boxDimension);
                        boxH = boxDimension;
                    }

                    //right side
                    if (i > 8 && i < 16) {
                        xPos = topLeft.x - boxDimension;
                        yPos = topLeft.y;
                        boxW = boxDimension;
                        boxH = height;
                    }

                    //bottom side
                    if (i == 17) {
                        xPos = topLeft.x;
                        yPos = topLeft.y - boxDimension;
                        boxW = width-boxDimension;
                        boxH = boxDimension;
                    }
                    if (i > 17 && i < 23) {
                        xPos = topLeft.x;
                        yPos = topLeft.y - boxDimension;
                        boxW = width;
                        boxH = boxDimension;
                    }
                    if (i == 23) {
                        xPos = topLeft.x + (boxDimension);
                        yPos = topLeft.y - boxDimension;
                        boxW = width-boxDimension;
                        boxH = boxDimension;
                    }

                    //left side
                    if (i > 24 && i < 32) {
                        xPos = topRight.x;
                        yPos = topRight.y;
                        boxW = boxDimension;
                        boxH = height;
                    }
                    //set colour owners colour if owned
                    if (taskSquare.getTask().getOwner()!=null) {
                        g.setColor(taskSquare.getTask().getOwner().getColor());
                    } else {
                        g.setColor(Color.LIGHT_GRAY);
                    }
                    g.fillRect(xPos, yPos, boxW, boxH);
                    g.setColor(Color.BLACK);
                    g.drawRect(xPos, yPos, boxW, boxH);

                }
                // task details
                String title = taskSquare.getTask().getParentObjective().getDescription();
                String text = taskSquare.getTask().getName();
                g.setColor(Color.BLACK);  // Set text color
                g.setFont(new Font("TimesRoman", Font.BOLD, 16));
                drawWrappedText(g, title, topLeft.x + 5, topLeft.y + 20, width - 10);
                g.setFont(new Font("TimesRoman", Font.BOLD, 12));
                drawWrappedText(g, text, topLeft.x + 5, topLeft.y + 60, width - 10);

                // draw tick on tasks which are completed
                if (taskSquare.getTask().completed()){
                    g.drawImage(TICK, centre.x-24, centre.y-24, 48, 48, null);
                }

                // grey out tasks that cannot be progressed during the dedication phase
                if (inDedicationPhase && !players.get(playerNumber).canDedicate(taskSquare.getTask())){
                    g.setColor(new Color(0, 0, 0, 100));
                    g.fillRect(topLeft.x, topLeft.y, width, height);
                }
            }
            else if (gameSquares[i] instanceof ResourceSquare resourceSquare) {
                g.setColor(Color.WHITE);
                g.fillRect(topLeft.x, topLeft.y, width, height);


                g.setColor(Color.BLACK);
                if( i==0){
                    g.setFont(new Font("TimesRoman", Font.BOLD, 20));
                } else {
                    g.setFont(new Font("TimesRoman", Font.BOLD, 16));
                }

                drawWrappedText(g, resourceSquare.getText(), topLeft.x + 5, topLeft.y+20, width - 10);

                g.setFont(new Font("TimesRoman", Font.BOLD, 20));
                double amount = resourceSquare.getResourceAmount();
                ResourceType type = resourceSquare.getResourceType();
                String text = ResourceType.format(type, amount);

                int textWidth = g.getFontMetrics().stringWidth(text);
                g.drawString(text,topLeft.x+5,centre.y+40);

                // grey out resources during dedication phase
                if (inDedicationPhase){
                    g.setColor(new Color(0, 0, 0, 100));
                    g.fillRect(topLeft.x, topLeft.y, width, height);
                }
            }
            // Draw the tile border
            g.setColor(Color.BLACK);
            g.drawRect(topLeft.x, topLeft.y, width, height);
        }
        for (Player p : players) {
            Coordinate c = p.getPosition();
            int iconSize = 13; // Diameter of the player icon circle

            try {
                BufferedImage playerImage = ImageIO.read(new File(p.getImagePath())); // to get the players icons loaded

                // Resize image to fit inside the circle
                Image scaledImage = playerImage.getScaledInstance(iconSize, iconSize, Image.SCALE_SMOOTH);

                // Convert to BufferedImage for drawing
                BufferedImage finalImage = new BufferedImage(iconSize, iconSize, BufferedImage.TYPE_INT_ARGB);
                Graphics2D g2d = finalImage.createGraphics();

                // Enable anti-aliasing for smoother edges
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                // Create a circular mask
                g2d.setClip(new Ellipse2D.Float(0, 0, iconSize, iconSize));
                g2d.drawImage(scaledImage, 0, 0, null);
                g2d.dispose();

                // Draw the circular player image
                g.drawImage(finalImage, c.x, c.y, null);

                // Draw Border Around Player Icon
                g.setColor(Color.BLACK);
                g.drawOval(c.x, c.y, iconSize, iconSize);
            } catch (IOException e) {
                e.printStackTrace(); // Print error if image loading fails
            }
        }
        g.setColor(Color.BLACK);
        //draws lines for player data box score board things
        int playerIndex = 0;
        for (int i = 0; i <= 234 * players.size() - 1; i += 234) {
            g.setColor(Color.BLACK);

            // Draw separator line
            if (i == 936) {
                g.drawLine(1125, i - 1, 1920, i - 1);
                continue;
            }
            g.drawLine(1125, i, 1920, i);

            // Draw Player Color (Optional, if still needed)
            g.setColor(players.get(playerIndex).getColor());
            g.fillOval(1120, i + 15, 70, 70);

            // Draw Player Image
            try {
                BufferedImage playerImage = ImageIO.read(new File(players.get(playerIndex).getImagePath()));
                int iconSize = 50;  // Size of the icon in the scoreboard
                int imageX = 1130;  // X-position of the image
                int imageY = i + 25; // Y-position of the image

                // Resize Image
                Image scaledImage = playerImage.getScaledInstance(iconSize, iconSize, Image.SCALE_SMOOTH);
                BufferedImage finalImage = new BufferedImage(iconSize, iconSize, BufferedImage.TYPE_INT_ARGB);
                Graphics2D g2d = finalImage.createGraphics();

                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2d.setClip(new Ellipse2D.Float(0, 0, iconSize, iconSize));
                g2d.drawImage(scaledImage, 0, 0, null);
                g2d.dispose();

                // Draw the Player Image
                g.drawImage(finalImage, imageX, imageY, null);

                // Draw Border Around Image
                g.setColor(Color.BLACK);
                g.drawOval(imageX, imageY, iconSize, iconSize);

            } catch (IOException e) {
                e.printStackTrace();
            }

            // Draw player details
            g.setColor(Color.BLACK);
            g.setFont(Frame.DEFAULT_FONT);
            int v_sep = 30;
            g.drawString("[Player " + players.get(playerIndex).getPlayerNumber() + "] " + players.get(playerIndex).getName(), 1230, i + 50);
            g.drawString("< Resources >: " + players.get(playerIndex).getResourcesPretty(), 1230, i + 50 + v_sep);
            drawWrappedText(g, players.get(playerIndex).getObjectivesPretty(), 1230, i + 50 + (2 * v_sep), 600);

            playerIndex++;
        }
    }
}
