import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
/**
 * Represents the game rule panel at the very beginning.
 * Underlines the gameplay and rules of the game.
 * Has a start game button to skip to name enter panel.
 *
 * @author Aviral Kaushik
 */
public class RulePanel extends JPanel {

    public RulePanel(Frame frame) {
        //set layout and background color
        setLayout(new BorderLayout());
        setBackground(Color.WHITE);
        setPreferredSize(Frame.PREFERRED_SIZE);

        //title label with styling
        JLabel titleLabel = new JLabel("Game Rules", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 50));
        titleLabel.setForeground(Color.BLACK);
        titleLabel.setBorder(BorderFactory.createEmptyBorder(20, 0, 20, 0));

        //text area with the game rules
        JTextArea rulesText = new JTextArea(
                "\nOBJECTIVE\n" +
                        "   - In Makers Valley, Johannesburg there is a significant digital divide.\n" +
                        "   - This is due to the cost and accessibility of Digital Literacy Programs.\n" +
                        "   - To tackle this your objective is to design, gain funding and establish a Mobile Tech Classroom.\n" +
                        "   - This classroom will travel around Maker's Valley to bring digital literacy to all areas.\n" +
                        "   - You must work together to complete objectives and tasks to achieve this goal while keeping track of your Money and Time\n" +
                        "\n\n" +
                        "The game ends when all objectives are met (win) or a player runs out of resources (game over).\n" +
                        "\n\n" +
                        "PLAYERS AND SETUP\n" +
                        "  1.Up to 4 players enter their names before starting.\n" +
                        "  2.Players begin at the Resource Collection Square with initial resources (time, money, expertise, people).\n" +
                        "\n" +
                        "GAMEPLAY\n" +
                        "  1.Roll the dice to move across the board.\n" +
                        "  2.Land on squares that represent tasks.\n" +
                        "  3.Claim tasks as you move; related tasks form an objective.\n" +
                        "  4.Once you have claimed a whole objective, complete tasks by taking steps, using resources.\n" +
                        "\n" +
                        "INTERACTION WITH OTHER PLAYERS\n" +
                        "  1.If landing on another persons task, you can contribute some of your resources to help them on their mission.\n" +
                        "  2.If you land on a task you do not want or need, you can offer it to other players.\n" +
                        "  3.Collaborate to prevent resource depletion and complete all objectives.\n" +
                        "\n" +
                        "REQUIREMENTS TO WIN\n" +
                        "✅ Win: All objectives are met, solving the problem.\n" +
                        "❌ Lose: A player runs out of resources or quits (game over for all).\n" +
                        "\n" +
                        "Endgame\n" +
                        "Final report: Who controlled what, task completion status, and remaining resources.\n" +
                        "Epilogue: A summary of the game’s impact."
        );
        rulesText.setFont(new Font("Arial", Font.PLAIN, 24));
        rulesText.setBackground(Color.WHITE);
        rulesText.setForeground(Color.BLACK);
        rulesText.setEditable(false);
        rulesText.setWrapStyleWord(true);
        rulesText.setLineWrap(true);
        rulesText.setCaretColor(Color.WHITE);

        // Create a JScrollPane to contain the text area
        JScrollPane scrollPane = new JScrollPane(rulesText);
        scrollPane.setBackground(Color.WHITE);
        scrollPane.getViewport().setBackground(Color.WHITE);
        scrollPane.setPreferredSize(new Dimension(800, 400)); // Limit scroll pane height

        // the start game button
        JButton startButton = new JButton("Start Game");
        startButton.setFont(new Font("Arial", Font.BOLD, 30));
        startButton.setBackground(Frame.BUTTON_COLOUR);
        startButton.setForeground(Color.BLACK);
        startButton.setFocusPainted(false);
        startButton.setPreferredSize(new Dimension(300, 70));

        // Action when the button is clicked
        startButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                frame.run_game_size_screen();
            }
        });

        // Panel to contain text area and prevent it from expanding too much
        JPanel textContainer = new JPanel();
        textContainer.setLayout(new BorderLayout());
        textContainer.add(scrollPane, BorderLayout.CENTER);
        textContainer.setPreferredSize(new Dimension(900, 450)); // Limit text area height

        // Panel to contain the button, ensuring it stays visible
        JPanel buttonPanel = new JPanel();
        buttonPanel.setBackground(Color.gray);
        buttonPanel.add(startButton);

        // Add components to the main panel
        add(titleLabel, BorderLayout.NORTH);
        add(textContainer, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);
    }
}
