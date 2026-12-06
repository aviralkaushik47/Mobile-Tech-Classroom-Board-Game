import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * A dialog that appears when a player lands on a TaskSquare.
 * It displays task details including:
 * - Objective title (from the parent objective)
 * - Cost to claim the task
 * - Current task owner ("Unclaimed" if none)
 * - Two steps: Step 1 and Step 2 with descriptive info and resource requirements
 *
 * The dialog also provides context-sensitive buttons:
 * - If unclaimed: "Claim Task" and "Skip Go"
 * - If claimed by another player: "Contribute Resources" and "Skip Go"
 * - If claimed by the current player (and if enough resources have been invested),
 *   then "Progress to Next Step" and "Skip Go"
 */
public class TaskPopupDialog extends JDialog {
    private List<Player> players;
    private Task task;
    private Player currentPlayer;

    public TaskPopupDialog(Frame parent, Task task, List<Player> players, Player currentPlayer) {
        super(parent, "Task Details", true);
        this.task = task;
        this.currentPlayer = currentPlayer;
        this.players = players;
        this.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
        this.setResizable(false);
        // Setting the background color to match the task square's color.
        getContentPane().setBackground(task.getColor());

        setSize(500, 400);
        setLocationRelativeTo(parent);
        setLayout(new BorderLayout());

        // Top panel which displays the objective, cost, and task owner
        JPanel topPanel = new JPanel();
        topPanel.setBackground(task.getColor());
        topPanel.setLayout(new BoxLayout(topPanel, BoxLayout.Y_AXIS));
        topPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        String objectiveTitle = (task.getParentObjective() != null) ? task.getParentObjective().getDescription() : "N/A";
        JLabel objectiveLabel = new JLabel("Objective: " + objectiveTitle);
        objectiveLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        topPanel.add(objectiveLabel);

        String ownerName = task.hasOwner() ? task.getOwner().getName() : "Unclaimed";
        JLabel ownerLabel = new JLabel("Task Owner: " + ownerName);
        ownerLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        topPanel.add(ownerLabel);

        add(topPanel, BorderLayout.NORTH);

        // Center panel which displays the two step details
        JPanel centerPanel = new JPanel();
        centerPanel.setBackground(task.getColor());
        centerPanel.setLayout(new BoxLayout(centerPanel, BoxLayout.Y_AXIS));
        centerPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // replaced hard coded values for steps in each task
        JTextArea taskInfoArea = new JTextArea(task.toString());
        taskInfoArea.setEditable(false);
        taskInfoArea.setLineWrap(true);
        taskInfoArea.setWrapStyleWord(true);
        taskInfoArea.setBackground(task.getColor());
        centerPanel.add(taskInfoArea);

        add(centerPanel, BorderLayout.CENTER);

        //bottom panel for the action buttons.
        JPanel buttonsPanel = new JPanel();
        buttonsPanel.setBackground(task.getColor());

        //if the task is unclaimed, this will allow players who land on it to claim it.
        if (!task.hasOwner() && (!task.locked() || currentPlayer == task.getObjectiveOwner())) {
            JButton claimButton = new JButton("Claim Task");
            claimButton.addActionListener(new ActionListener() {
                public void actionPerformed(ActionEvent e) {
                    claimTask(currentPlayer, task);
                    dispose();
                }
            });
            buttonsPanel.add(claimButton);
        }
        if (!task.hasOwner() && task.getObjectiveOwner() != currentPlayer){ // if the task can be offered
            buttonsPanel.add(createOfferButton());
        } else if (task.hasOwner() && task.getOwner() != currentPlayer) {
            // If the task is claimed by another player, this will allow contributions.
            JButton contributeButton = new JButton("Contribute Resources");
            contributeButton.addActionListener(e -> {
                // Create a dialog to select contribution type
                JDialog contributionDialog = new JDialog(TaskPopupDialog.this, "Select Contribution Type", true);
                contributionDialog.setSize(300, 150);
                contributionDialog.setLayout(new FlowLayout());
                contributionDialog.setLocationRelativeTo(TaskPopupDialog.this);

                // Buttons for funds and hours contribution
                JButton fundsButton = new JButton("Contribute Funds");
                JButton hoursButton = new JButton("Contribute Hours");

                // Contribute Funds button action
                fundsButton.addActionListener(e1 -> {
                    contributionDialog.dispose();
                    // Prompt user for amount to contribute
                    String input = JOptionPane.showInputDialog(TaskPopupDialog.this, "Enter amount of funds to contribute:");
                    if (input != null && !input.isEmpty()) {
                        try {
                            double amount = Double.parseDouble(input);
                            // Call method to contribute funds
                            boolean success = currentPlayer.canContributeToTask(task, currentPlayer, amount, true); // Pass true for funds
                            if (success) {
                                JOptionPane.showMessageDialog(TaskPopupDialog.this, "Funds contribution successful!");
                                Game.showChangesInResource(currentPlayer, ResourceType.MONEY, amount * -1, "contributed towards the task");
                            } else {
                                JOptionPane.showMessageDialog(TaskPopupDialog.this, "Contribution failed. Check funds or task conditions.");
                            }
                        } catch (NumberFormatException ex) {
                            JOptionPane.showMessageDialog(TaskPopupDialog.this, "Invalid input. Please enter a valid number.");
                        }
                    }
                });

                // Contribute Hours button action
                hoursButton.addActionListener(e2 -> {
                    contributionDialog.dispose();
                    // Prompt user for amount of hours to contribute
                    String input = JOptionPane.showInputDialog(TaskPopupDialog.this, "Enter amount of hours to contribute:");
                    if (input != null && !input.isEmpty()) {
                        try {
                            double amount = Double.parseDouble(input);
                            // Call method to contribute hours
                            boolean success = currentPlayer.canContributeToTask(task, currentPlayer, amount, false); // Pass false for hours
                            if (success) {
                                JOptionPane.showMessageDialog(TaskPopupDialog.this, "Hours contribution successful!");
                                Game.showChangesInResource(currentPlayer, ResourceType.HOURS, amount * -1, "contributed towards the task");
                            } else {
                                JOptionPane.showMessageDialog(TaskPopupDialog.this, "Contribution failed. Check available hours or task conditions.");
                            }
                        } catch (NumberFormatException ex) {
                            JOptionPane.showMessageDialog(TaskPopupDialog.this, "Invalid input. Please enter a valid number.");
                        }
                    }
                });

                // Add the options and show the dialog
                contributionDialog.add(new JLabel("Choose how to contribute:"));
                contributionDialog.add(fundsButton);
                contributionDialog.add(hoursButton);
                contributionDialog.setVisible(true);
            });

            buttonsPanel.add(contributeButton);


            // if the player could dedicate resources
        } else if (currentPlayer.canDedicate(task)) {
            // This ensures that if the current player is the owner, it will allow progression between steps.
            JButton progressButton = new JButton("Dedicate Resources");
            progressButton.addActionListener(e -> {
                Map<ResourceType, Double> resourcesUsed = currentPlayer.dedicate(task);
                if (resourcesUsed != null && resourcesUsed.containsKey(ResourceType.MONEY)) {
                    Game.showChangesInResource(currentPlayer,
                            ResourceType.MONEY,
                            resourcesUsed.get(ResourceType.MONEY) * -1,
                            "dedicated towards a step");
                } else if(resourcesUsed != null && resourcesUsed.containsKey(ResourceType.HOURS)){
                    Game.showChangesInResource(currentPlayer,
                            ResourceType.HOURS,
                            resourcesUsed.get(ResourceType.HOURS) * -1,
                            "dedicated towards a step");
                } else {
                    JOptionPane.showMessageDialog(TaskPopupDialog.this, "Task could not be progressed");
                }
                dispose();
            });
            buttonsPanel.add(progressButton);
        }
        buttonsPanel.add(createSkipButton());
        add(buttonsPanel, BorderLayout.SOUTH);
    }

    private void claimTask(Player player, Task task){
        boolean claimed = player.claimTask(task);
        if (claimed) {
            JOptionPane.showMessageDialog(TaskPopupDialog.this, player.getName() + " claimed the task!");
        } else {
            JOptionPane.showMessageDialog(TaskPopupDialog.this, "Unable to claim task.");
        }
    }

    private JButton createSkipButton(){
        // Ensuring the "Pass" button is always available
        JButton skipButton = new JButton("Pass");
        skipButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                dispose();
            }
        });
        return skipButton;
    }

    /**
     * Creates the button for offering tasks to others
     * @return The offering button
     */
    private JButton createOfferButton(){
        JButton offerButton = new JButton("Offer Task");
        if (task.getObjectiveOwner() != null){
            offerButton.setText("Offer Task to Owner");
        }
        offerButton.addActionListener(e -> {
            int startingIndex = players.indexOf(currentPlayer);
            List<Player> playersToOffer = new ArrayList<>();
            for (int i = 1; i < players.size(); i++){
                Player player = players.get((startingIndex + i) % players.size());
                if (task.getObjectiveOwner() == null || (task.getObjectiveOwner() == player)){
                    playersToOffer.add(player);
                }
            }
            boolean wasClaimed = false;
            // loop through every other player
            for (Player player: playersToOffer){
                int reply = JOptionPane.showConfirmDialog(null, player.getName()
                        + ", you have been offered the task on screen. Would you like to accept?", "Task Offer",
                        JOptionPane.YES_NO_OPTION);
                // once claimed, we can exit
                if (reply == JOptionPane.YES_OPTION){
                    wasClaimed = true;
                    claimTask(player, task);
                    break;
                }
            }
            if (!wasClaimed){
                JOptionPane.showMessageDialog(null, "No player claimed the task.");
            }
            dispose();
        });
        return offerButton;
    }
}