import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.List;

/**
 * Creates a new JPanel that will output the final game Summary
 * Shows the statistics of each player
 * Includes clear visuals and presentations.
 *
 * @author Szymon Prabucki
 **/
public class GameSummaryScreen extends JPanel {
    private Game g;

    public GameSummaryScreen(Game g, List<Player> players) {
        this.g = g;
        // Use BorderLayout to easily manage sections
        setLayout(new BorderLayout()); // Main panel using BorderLayout
        setBackground(Frame.BACKGROUND); // Set background color to white
        // Added final game summary title to jpanel
        JLabel titleLabel = new JLabel("Final Game Summary");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        titleLabel.setForeground(Color.BLACK);
        titleLabel.setHorizontalAlignment(SwingConstants.CENTER);
        titleLabel.setBorder(BorderFactory.createEmptyBorder(20, 0, 20, 0));
        this.add(titleLabel, BorderLayout.NORTH);
        // Container added to store the stat boxes for each player
        JPanel playerPanelContainer = new JPanel();
        playerPanelContainer.setLayout(new FlowLayout(FlowLayout.CENTER, 20, 20));
        playerPanelContainer.setBackground(Frame.BACKGROUND);
        // Add each player's stats to the container
        for (Player player : players) {
            PlayerStatsPanel playerStatsPanel = new PlayerStatsPanel(player);
            playerPanelContainer.add(playerStatsPanel);
        }
        // Add the player panel container to the main panel
        this.add(playerPanelContainer, BorderLayout.CENTER);
        // Added a close game button to exit game after the summary
        this.add(createCloseGameButton(), BorderLayout.SOUTH);
    }

    private JButton createCloseGameButton() {
        JButton closeGameButton = new JButton("Exit Game");
        closeGameButton.setFont(Frame.DEFAULT_FONT);
        closeGameButton.setBackground(new Color(70, 130, 180));
        closeGameButton.setBorder(BorderFactory.createEmptyBorder(10, 0, 10, 0));
        closeGameButton.setOpaque(true);
        closeGameButton.setPreferredSize(new Dimension(160, 50));
        closeGameButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                // Close the game
                g.acknowledgeOverview();
            }
        });
        return closeGameButton;
    }

    // Class that show each of the players stats in their box alongside the player icon
    class PlayerStatsPanel extends JPanel {
        /* Method that displays each of the players stats formatted in a horizontal manner showing player icons and key
           stats. Player icons scaled to fit inside of the containers for presentation.
         */
        public PlayerStatsPanel(Player player) {
            setLayout(new BorderLayout());
            setBackground(Frame.BACKGROUND);
            setBorder(BorderFactory.createLineBorder(Color.BLACK, 2));
            setPreferredSize(new Dimension(400, 800));
            String imagePath = player.getImagePath();
            ImageIcon playerIcon = new ImageIcon(imagePath);
            Image img = playerIcon.getImage();
            Image scaledImg = img.getScaledInstance(280, 280, Image.SCALE_SMOOTH);
            playerIcon = new ImageIcon(scaledImg);
            JLabel iconLabel = new JLabel(playerIcon);
            iconLabel.setAlignmentX(CENTER_ALIGNMENT);
            add(iconLabel, BorderLayout.NORTH);
            JPanel statsPanel = new JPanel();
            statsPanel.setLayout(new BoxLayout(statsPanel, BoxLayout.Y_AXIS));
            statsPanel.setBackground(Frame.BACKGROUND);
            Font statFont = new Font("Arial", Font.PLAIN, 14);
            statsPanel.add(createStatLabel("Name: " + player.getName(), statFont));
            statsPanel.add(createStatLabel("Funds: " + ResourceType.format(ResourceType.MONEY, player.getPlayerFunds()), statFont));
            statsPanel.add(createStatLabel("Hours: " + ResourceType.format(ResourceType.HOURS, player.getPlayerHours()), statFont));
            statsPanel.add(createStatLabel("Contributed Funds: " + ResourceType.format(ResourceType.MONEY, player.getTotalFundsContributed()), statFont));
            statsPanel.add(createStatLabel("Contributed Hours: " + ResourceType.format(ResourceType.HOURS, player.getTotalHoursContributed()), statFont));
            statsPanel.add(createStatLabel("Objectives Claimed: " + player.getObjectivesPretty(), statFont));
            statsPanel.add(createStatLabel("Tasks Claimed: " + player.getTasksPretty(), statFont));
            statsPanel.add(createStatLabel("Steps Completed: " + calculateCompletedSteps(player), statFont));
            add(statsPanel, BorderLayout.CENTER);
        }

        // Method that helps in calculating the amount of steps that have been completed by each player
        private int calculateCompletedSteps(Player player) {
            int completedSteps = 0;
            List<Task> tasks = player.getAllTasks();
            for (Task task : tasks) {
                for (Step step : task.getSteps()) {
                    if (step.completed()) {
                        completedSteps++;
                    }
                }
            }
            return completedSteps;
        }

        /*
         This method allows to create centered JLabels with the Arial font making sure that the text is wrapped
         rather than cutting off. Ensures consisting formatting throughout the JPanel.
         */
        private JLabel createStatLabel(String text, Font font) {
            JLabel label = new JLabel("<html><body style='width: 200px'>" + text + "</body></html>");
            label.setFont(font);
            label.setAlignmentX(Component.CENTER_ALIGNMENT);
            label.setBorder(BorderFactory.createEmptyBorder(1, 0, 1, 0));
            label.setPreferredSize(new Dimension(350, 25));
            label.setMaximumSize(new Dimension(350, Short.MAX_VALUE));
            return label;
        }
    }
}
