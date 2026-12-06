import javax.swing.*;
import javax.swing.border.LineBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import java.util.List;
import java.util.ArrayList;
import java.util.regex.Pattern;

/**
 * Represents the screen for entering player names.
 */
public class NameInputScreen extends JPanel {
    private final ArrayList<String> playerNames;

    /**
     * Constructor for the name input screen.
     *
     * @param f The game window
     * @param playerNum The number of players playing
     */
    public NameInputScreen(Frame f, int playerNum){
        this.setLayout(new GridBagLayout());
        JPanel screen = new JPanel();
        screen.setMaximumSize(new Dimension(500, 1080));
        playerNames = new ArrayList<>();
        screen.setAlignmentX(Component.CENTER_ALIGNMENT);
        screen.setAlignmentY(Component.CENTER_ALIGNMENT);
        screen.setLayout(new BoxLayout(screen, BoxLayout.Y_AXIS));

        // give user a prompt
        JLabel prompt = new JLabel("Player 1, please enter your name:");
        prompt.setFont(Frame.DEFAULT_HEADING_FONT);
        prompt.setAlignmentX(Component.CENTER_ALIGNMENT);
        screen.add(prompt);
        screen.add(Box.createRigidArea(new Dimension(0, 40)));
        // get user input
        JTextField inputField = new JTextField();
        inputField.setFont(Frame.DEFAULT_FONT);
        inputField.setAlignmentX(Component.CENTER_ALIGNMENT);
        screen.add(inputField);
        // place mouse cursor into input field as soon as the screen is visible
        EventQueue.invokeLater(inputField::requestFocusInWindow);
        // output any input errors
        CardLayout errorManager = new CardLayout();
        JPanel errorContainer = new JPanel(errorManager);
        errorContainer.add(new JPanel(), "noError");
        JPanel inputErrorsContainer = new JPanel();
        inputErrorsContainer.setLayout(new BoxLayout(inputErrorsContainer, BoxLayout.X_AXIS));
        JLabel inputErrors = new JLabel("DEFAULT ERROR");
        inputErrors.setFont(Frame.DEFAULT_FONT);
        inputErrors.setForeground(Color.RED);
        inputErrorsContainer.add(inputErrors);
        inputErrorsContainer.add(Box.createHorizontalGlue());
        errorContainer.add(inputErrors, "error");
        screen.add(errorContainer);
        screen.add(Box.createRigidArea(new Dimension(0, 20)));

        // add back and confirm buttons
        JPanel buttons = new JPanel();
        buttons.setLayout(new BoxLayout(buttons, BoxLayout.X_AXIS));
        JButton backButton = new JButton("Back");
        backButton.setFont(Frame.DEFAULT_FONT);
        backButton.setBackground(Frame.BUTTON_COLOUR);
        backButton.addActionListener(e -> {
            inputField.requestFocusInWindow();
            if (playerNames.isEmpty()){
                f.run_game_size_screen(); // go back to change the number of players
            } else{
                // remove the last player name added and let them go back to change it
                String lastName = playerNames.remove(playerNames.size()-1);
                prompt.setText("Player " + (playerNames.size() + 1) + ", please enter your name:");
                inputField.setText(lastName);
            }
        });
        buttons.add(backButton);
        buttons.add(Box.createHorizontalGlue());
        // save name when confirm button is clicked
        Action confirmAction = new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                String strippedName = inputField.getText().strip();
                // add valid name as a player name
                playerNames.add(strippedName);
                // if there's more names to enter
                if (playerNames.size() != playerNum){
                    // ask the next player for their name
                    prompt.setText("Player " + (playerNames.size() + 1) + ", please enter your name:");
                    inputField.setText("");
                } else{
                    f.run_game(playerNames);
                }
            }
        };
        // add button to confirm
        JButton confirmButton = new JButton("Confirm");
        confirmButton.setFont(Frame.DEFAULT_FONT);
        confirmButton.setBackground(Frame.BUTTON_COLOUR);
        confirmButton.setEnabled(false);
        confirmButton.addActionListener(confirmAction); // listens for button clicks
        confirmButton.getInputMap(WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke(KeyEvent.VK_ENTER, 0), "pressed");
        confirmButton.getActionMap().put("pressed", confirmAction); // listens for keyboard shortcut
        buttons.add(confirmButton);
        screen.add(buttons);

        // everytime the name input is changed, validate and update errors accordingly
        inputField.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                validate();
            }
            @Override
            public void removeUpdate(DocumentEvent e) {
                validate();
            }
            @Override
            public void changedUpdate(DocumentEvent e) {
                validate();
            }
            private void validate(){
                String input = inputField.getText().strip();
                String validationError = validateName(input, playerNames);
                // if no validation errors
                if (validationError == null) {
                    confirmButton.setEnabled(true);
                    inputField.setBorder(new LineBorder(Color.BLACK, 1));
                    errorManager.show(errorContainer, "noError");
                } else {
                    confirmButton.setEnabled(false); // cannot confirm
                    if (input.isEmpty()){ // only display error messages if there is actually input
                        inputField.setBorder(new LineBorder(Color.BLACK, 1));
                        errorManager.show(errorContainer, "noError");
                    } else{ // communicate any error messages
                        // use red for errors
                        inputField.setBorder(new LineBorder(Color.RED, 1));
                        inputErrors.setText(validationError);
                        errorManager.show(errorContainer, "error");
                    }
                }
            }
        });
        this.add(screen);
    }

    /**
     * Validates a player name, returning true if the name is between 2-20
     * alphabetic Unicode characters.
     *
     * @param name The name to be validated
     * @return Any validation rules broken. If none, the result will be null
     */
    public static String validateName(String name, List<String> excludedNames){
        if (name == null || name.length() < 2){
            return "Name is too short";
        }
        if (name.length() > 20){
            return "Name is too long";
        }
        // if pattern consists of 2-20 Unicode characters, it is valid
        if (!Pattern.matches("\\p{L}{2,20}", name)){
            return "Name must only contain letters";
        }
        if (excludedNames != null && excludedNames.contains(name)){
            return "Name is already taken";
        }
        return null;
    }
}
