import javax.swing.*;
import java.awt.*;
import java.util.List;

/**
 * Represents the game, including the board, info screen and overview
 */
public class Game extends JPanel implements Runnable {
    private final int FPS_SET = 60; // Target FPS (frames per second) for the game loop
    private Frame f;
    private Thread mainThread; // The thread that will run the game loop
    private CardLayout cards;
    private Board board;
    private InfoScreen info;

    /**
     * Constructor for a game.
     *
     * @param f The window
     * @param playerNames The player names
     */
    public Game(Frame f, List<String> playerNames){
        this.f = f;
        this.setPreferredSize(Frame.PREFERRED_SIZE);
        board = new Board(this, playerNames);
        this.add(board);
        info = new InfoScreen(board.getAllObjectives());
        this.add(info);
        info.setBoard(board);
    }

    /**
     * Starts the game.
     */
    public void start(){
        this.requestFocus(); // Request focus for the game so it can receive input
        mainThread = new Thread(this);
        mainThread.start();
    }

    /**
     * Switches to the info screen.
     */
    public void switchToInfoScreen(){
        board.setVisible(false);
        info.setVisible(true);
    }

    /**
     * Displays the overview.
     */
    public void displayOverview(){
        GameSummaryScreen gameSummaryScreen = new GameSummaryScreen(this, board.getPlayers());
        this.add(gameSummaryScreen);
        board.setVisible(false);
        info.setVisible(false);
        gameSummaryScreen.setVisible(true);
    }

    /**
     * Acknowledges the overview, from which the epilogue should then be displayed.
     */
    public void acknowledgeOverview(){
        f.run_epilogue();
    }

    public static void showChangesInResource(Player player, ResourceType resourceType, double amount, String reason){
        if (amount > 0){
            JOptionPane.showMessageDialog(null,
                    player.getName() + " " + reason + " and gained " +
                            ResourceType.format(resourceType, amount).substring(1) +
                            ". Their resources have changed to: " + player.getResourcesPretty());
        } else{
            JOptionPane.showMessageDialog(null,
                    player.getName() + " " + reason + " and lost " +
                            ResourceType.format(resourceType, amount).substring(1) +
                            ". Their resources have changed to: " + player.getResourcesPretty());
        }
    }


    /**
     * The main game loop that runs continuously. It updates the game state and
     * repaints the screen at a fixed frame rate (FPS_SET).
     */
    @Override
    public void run() {
        double timePerFrame = 1000000000 / FPS_SET; // Time (in nanoseconds) to wait between frames to maintain FPS
        long lastFrame = System.nanoTime(); // Record the time of the last frame
        long currentTime; // Current time (in nanoseconds)

        while (true) {
            currentTime = System.nanoTime(); // Get the current time in nanoseconds

            // If the time passed since the last frame is greater than the target time per frame, repaint the game
            if (currentTime - lastFrame >= timePerFrame) {
                if (board.isVisible()){
                    board.repaint(); // Repaint the board, refreshing the view
                } else{
                    info.repaint();
                }
                lastFrame = currentTime; // Update the last frame time
            }
        }
    }
}
