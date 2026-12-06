import javax.imageio.ImageIO;
import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.List;

/**
 * Frame class extends JFrame to create a window for displaying the game.
 * This class initializes and configures the main application window and allows
 * for screen switching.
 */
public class Frame extends JFrame {

    // The window's preferred size, can be used when creating panels to sync sizes across all screens
    public static final Dimension PREFERRED_SIZE = new Dimension(1920, 1080);
    public static final Color BACKGROUND = UIManager.getColor("Panel.background");
    public static final Font DEFAULT_HEADING_FONT = new Font("TimesRoman", Font.BOLD, 25);
    public static final Font DEFAULT_FONT = new Font("TimesRoman", Font.PLAIN, 20);
    public static final Color BUTTON_COLOUR = new Color(225,237,255);
    private JPanel currentScreen;


    public Frame() {
        this.setPreferredSize(PREFERRED_SIZE);
        this.setBackground(Frame.BACKGROUND);
        // Ensure the program exits when the frame is closed
        this.setDefaultCloseOperation(EXIT_ON_CLOSE);
        // Disable resizing of the frame to maintain consistent game layout
        this.setResizable(false);
    }

    /**
     * Starting point of application
     */
    public void start(){
        // Create and display the GameRulesPanel
        RulePanel rulesPanel = new RulePanel(this);
        switch_to_screen(rulesPanel); // Switch to the GameRulesPanel
    }


    /**
     * Runs the game itself.
     *
     * @param player_names
     * The names of each player
     *
     * @return
     * Whether the game finished with an error or not
     */
    public void run_game(List<String> player_names){
        if (player_names == null){
            return;
        }
        switch_to_screen(new Game(this, player_names));
        Game game = (Game) this.currentScreen;
        game.start();
    }

    /**
     * Loads the screen asking to select the number of players.
     */
    public void run_game_size_screen(){
        switch_to_screen(new PlayerAmountInputScreen(this));
    }

    /**
     * Loads the name input screen
     *
     * @param playerNum The number of players
     */
    public void run_name_input_menu(int playerNum){
        switch_to_screen(new NameInputScreen(this, playerNum));
    }

    /**
     * Plays the epilogue.
     */
    public void run_epilogue(){
        EpilogueScreen e = new EpilogueScreen(this);
        switch_to_screen(e);
        e.setVisible(false);
        e.play(); // play whilst not visible to avoid seeing jump cut at the start of the epilogue
        e.setVisible(true);
    }


    /**
     * Closes the current screen and switches to another screen.
     *
     * @param screen
     * The screen which is being switched to. Creating the screen beforehand
     * and then passing it ensures the screen is ready to load instantly.
     */
    private void switch_to_screen(JPanel screen){
        if (this.currentScreen != null){
            this.remove(this.currentScreen);
        }
        this.add(screen);
        this.pack();
        // if the screen is not yet visible (i.e. the starting screen is being switched in)
        if (!this.isVisible()){
            this.setVisible(true);
        }
        this.currentScreen = screen;
    }

    /**
     * Loads an image.
     * @param fileName The relative file path
     * @return The loaded image
     */
    public static BufferedImage loadImage(String fileName){
        try {
            String srcPath = System.getProperty("user.dir") + "/src";
            File imgFile = new File(srcPath, fileName);
            return ImageIO.read(imgFile);
        } catch (IOException e) {
            return null;
        }
    }
}