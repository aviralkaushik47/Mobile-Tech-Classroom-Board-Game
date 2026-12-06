import javax.swing.*;
import java.awt.*;

/**
 * Represents the screen for choosing how many players are playing
 */
public class PlayerAmountInputScreen extends JPanel {
    /**
     * Constructor for the player amount input screen.
     *
     * @param f The game window
     */
    public PlayerAmountInputScreen(Frame f){
        this.setLayout(new GridBagLayout());
        // buttons are placed one after another vertically
        JPanel screen = new JPanel();
        screen.setLayout(new BoxLayout(screen, BoxLayout.Y_AXIS));
        JLabel prompt = new JLabel("Please select the number of players:");
        prompt.setFont(Frame.DEFAULT_HEADING_FONT);
        prompt.setAlignmentX(Component.CENTER_ALIGNMENT);
        screen.add(prompt);
        screen.add(Box.createRigidArea(new Dimension(0, 10)));
        for (int i = 2; i <= 4; i++){ // display 2, 3 and 4 player options
            int playerNum = i;
            screen.add(Box.createRigidArea(new Dimension(0, 10)));
            JButton button = new JButton(playerNum + "-Player Game");
            button.setFont(Frame.DEFAULT_FONT);
            button.setBackground(Frame.BUTTON_COLOUR);
            button.setFocusPainted(false);
            button.setAlignmentX(Component.CENTER_ALIGNMENT);
            button.addActionListener(e -> {
                // show name entry screen
                f.run_name_input_menu(playerNum);
            });
            screen.add(button);
        }
        this.add(screen);
    }
}
