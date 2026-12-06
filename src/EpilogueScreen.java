import javax.swing.*;
import javax.swing.text.BadLocationException;
import javax.swing.text.SimpleAttributeSet;
import javax.swing.text.StyleConstants;
import javax.swing.text.StyledDocument;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

/**
 * Represents the epilogue.
 *
 * @author Calum Fitzpatrick
 */
public class EpilogueScreen extends JPanel implements ActionListener {

    private static final int SCROLL_OFFSET = 1; // amount scrolled per frame
    private static final int FRAME_DELAY = 1; // delay between frames (ms)
    private static final Integer[] SPEED_OPTIONS = {1, 2, 5}; // 1x, 2x, and 5x speed
    private int speedIndex;
    private final Timer timer; // fires actions to change frames
    private int locationY; // where the top of the animation is vertically
    private final JScrollPane contentContainer; // holds the epilogue content
    private final Frame f;

    /**
     * Default constructor for the epilogue screen.
     */
    public EpilogueScreen(Frame f){
        this.f = f;
        // layout and timing
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setBackground(Frame.BACKGROUND);
        timer = new Timer(FRAME_DELAY, this);
        timer.setDelay(FRAME_DELAY);
        // title
        add(Box.createRigidArea(new Dimension(0, 30)));
        JLabel title = new JLabel("The Future of The Mobile Tech Classroom");
        title.setFont(Frame.DEFAULT_HEADING_FONT);
        title.setAlignmentX(CENTER_ALIGNMENT);
        add(title);
        add(Box.createRigidArea(new Dimension(0, 30)));
        // scrolling animation
        contentContainer = createScrollAnimation();
        add(contentContainer);
        // Button panes
        add(Box.createRigidArea(new Dimension(0, 30)));
        JPanel buttons = createButtons();
        add(buttons);
        add(Box.createRigidArea(new Dimension(0, 30)));
    }

    /**
     * Creates the buttons used to control the speed and skip the epilogue
     * @return The control buttons
     */
    private JPanel createButtons(){
        JPanel buttons = new JPanel();
        buttons.setBackground(Frame.BACKGROUND);
        buttons.setAlignmentX(CENTER_ALIGNMENT);
        buttons.setLayout(new BoxLayout(buttons, BoxLayout.X_AXIS));
        // Speed controller
        buttons.add(Box.createRigidArea(new Dimension(30, 0)));
        buttons.add(createSpeedController());
        // Pause button
        buttons.add(Box.createRigidArea(new Dimension(30, 0)));
        JButton pauseButton = new JButton("Pause");
        pauseButton.setFont(Frame.DEFAULT_FONT);
        pauseButton.setAlignmentX(CENTER_ALIGNMENT);
        pauseButton.addActionListener(e -> {
            if (timer.isRunning()){ // if not paused
                pauseButton.setText("Play");
                timer.stop();
            } else{ // if paused already
                pauseButton.setText("Pause");
                timer.start();
            }
        });
        buttons.add(pauseButton);
        // Acknowledge button
        buttons.add(Box.createRigidArea(new Dimension(30, 0)));
        JButton acknowledgeButton = new JButton("Acknowledge");
        acknowledgeButton.setFont(Frame.DEFAULT_FONT);
        acknowledgeButton.setAlignmentX(CENTER_ALIGNMENT);
        acknowledgeButton.addActionListener(e -> end(true));
        buttons.add(acknowledgeButton);
        return buttons;
    }

    /**
     * Creates a component that controls the speed of the epilogue.
     * @return The speed controller
     */
    private JPanel createSpeedController(){
        JPanel speedController = new JPanel();
        speedController.setBackground(Frame.BACKGROUND);
        speedController.setAlignmentX(CENTER_ALIGNMENT);
        speedController.setLayout(new BoxLayout(speedController, BoxLayout.X_AXIS));
        // create labels and speed buttons
        JLabel controllerLabel = new JLabel("Speed:");
        controllerLabel.setFont(Frame.DEFAULT_FONT);
        JLabel speedLabel = new JLabel(String.valueOf(SPEED_OPTIONS[speedIndex]));
        speedLabel.setFont(Frame.DEFAULT_FONT);
        JButton decrease = new JButton("<");
        decrease.setFont(Frame.DEFAULT_FONT);
        JButton increase = new JButton(">");
        increase.setFont(Frame.DEFAULT_FONT);
        // add logic for decreasing speed by one increment
        decrease.addActionListener(e -> {
            if (speedIndex > 0){ // if not at slowest speed
                speedIndex--;
                speedLabel.setText(String.valueOf(SPEED_OPTIONS[speedIndex]));
            }
            if (speedIndex <= 0){ // if now at the slowest speed
                decrease.setEnabled(false);
            }
            if (!increase.isEnabled()){ // if it was at the highest speed, but is no longer
                increase.setEnabled(true);
            }
        });
        // add logic for increasing speed by one increment
        increase.addActionListener(e -> {
            if (speedIndex < SPEED_OPTIONS.length-1){ // if not at max speed
                speedIndex++;
                speedLabel.setText(String.valueOf(SPEED_OPTIONS[speedIndex]));
            }
            if (speedIndex >= SPEED_OPTIONS.length-1){ // if it is now at max speed
                increase.setEnabled(false);
            }
            if (!decrease.isEnabled()){ // if it was at slowest speed, but is no longer
                decrease.setEnabled(true);
            }
        });
        // add all components
        speedController.add(controllerLabel);
        speedController.add(Box.createRigidArea(new Dimension(10, 0)));
        speedController.add(decrease);
        speedController.add(Box.createRigidArea(new Dimension(10, 0)));
        speedController.add(speedLabel);
        speedController.add(Box.createRigidArea(new Dimension(10, 0)));
        speedController.add(increase);
        return speedController;
    }

    /**
     * Create the scrolling wall of text.
     * Inspired by <a href="https://stackoverflow.com/questions/65605268/animating-or-scrolling-text-upward-within-a-jframe">
     *     camickr's solution.</a>
     *
     * @return The scrolling wall of text
     */
    private JScrollPane createScrollAnimation(){
        try{
            JTextPane epilogueContent = createContent();
            JScrollPane contentContainer = new JScrollPane(epilogueContent);
            contentContainer.setAlignmentX(CENTER_ALIGNMENT);
            // disable scrolling
            contentContainer.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
            contentContainer.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_NEVER);
            contentContainer.getViewport().setLayout(null);
            // set to be flush against the background
            contentContainer.getViewport().setBackground(Frame.BACKGROUND);
            contentContainer.setBorder(BorderFactory.createEmptyBorder());
            add(contentContainer);
            return contentContainer;
        } catch (BadLocationException e){
            return new JScrollPane(); // return blank screen if an error occurs
        }
    }

    /**
     * Create the text content for the epilogue.
     * @return The epilogue content
     * @throws BadLocationException
     */
    public JTextPane createContent() throws BadLocationException {
        JTextPane textPane = new JTextPane();
        textPane.setBackground(Frame.BACKGROUND);
        textPane.setEditable(false);
        StyledDocument doc = textPane.getStyledDocument();

        // set default text settings to center and size 48
        SimpleAttributeSet center = new SimpleAttributeSet();
        StyleConstants.setAlignment(center, StyleConstants.ALIGN_CENTER);
        StyleConstants.setFontSize(center, 48);
        doc.setParagraphAttributes(0, 0, center, false);
        doc.insertString(0, "Over the next 4 or 5 years, the Mobile Tech Classroom visits every street of Maker's Valley, increasing digital literacy across the community.\n\n"+
                "An increase in digital literacy enables thousands of graduates to upskill, using online job platforms to access better paid employment " +
                        "in emerging tertiary sectors such as IT and business.\n\n"+
                "The Mobile Tech Classroom continues to tackle the digital divide between social classes, enabling more and more " +
                        "families to afford basic access to healthcare and education.\n\n"+
                "Due to its success, the Mobile Tech Classroom gains funding from the South African government to expand its network.\n\n"+
                "The initiative expands to 10 trucks, reaching all underdeveloped areas in Johannesburg.\n\n"+
                "The story of success spreads throughout Africa, inspiring members of communities in countries such as Kenya and Ethiopia to set up their own initiatives.",
                null);
        return textPane;
    }

    /**
     * Plays the epilogue.
     */
    public void play()
    {
        // set text to be at bottom of screen
        locationY = contentContainer.getViewport().getExtentSize().height;
        JComponent content = (JComponent)contentContainer.getViewport().getView();
        content.setSize(content.getPreferredSize());
        content.setVisible(true);
        content.setLocation(0, locationY);
        timer.start();
    }

    public void end(boolean forced){
        timer.stop();
        if (!forced){
            JOptionPane.showMessageDialog(null, "The epilogue has concluded. Thank you for playing!");
        }
        f.start();
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        // scroll upwards and adjust for current speed
        JComponent content = (JComponent)contentContainer.getViewport().getView();
        locationY -= (SCROLL_OFFSET * SPEED_OPTIONS[speedIndex]);
        Dimension d = contentContainer.getViewport().getExtentSize();
        content.setBounds(0, locationY, d.width, content.getPreferredSize().height);
        // if text has fully scrolled off-screen
        if (Math.min(content.getPreferredSize().height + locationY, Frame.HEIGHT) < 0) {
            end(false);
        }
    }
}
