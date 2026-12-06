import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.image.BufferedImage;
import java.util.List;

public class InfoScreen extends JPanel {
    private Objective[] allObjectives;
    private Board board; // Pointer to main board
    private BufferedImage tick;
    private BufferedImage mark;

    public InfoScreen(Objective[] objectives) {
        setLayout(null);
        setPreferredSize(new Dimension(1920, 1080));
        setBackground(new Color(240, 240, 240)); // Light gray background
        setVisible(true);
        setAllObjectives(objectives);
        setSwitchScreen();
        tick = Frame.loadImage("tick.png");
        mark = Frame.loadImage("wrong.png");
    }

    private void setSwitchScreen() {
        JButton switchScreen = new JButton("View Main Screen");
        this.add(switchScreen);
        switchScreen.setFont(new Font("Arial", Font.PLAIN, 12));
        switchScreen.setForeground(Color.WHITE);
        switchScreen.setBackground(new Color(70, 130, 180)); // Steel blue
        switchScreen.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        switchScreen.setOpaque(true);
        switchScreen.setBounds(880, 965, 160, 50); // Moved lower to stay in bounds
        switchScreen.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                setVisible(false);
                board.setVisible(true);
            }
        });
    }

    public void setAllObjectives(Objective[] objectives) {
        this.allObjectives = objectives;
    }

    public void setBoard(Board b) {
        this.board = b;
    }

    // Helper method to draw wrapped text
    private int drawWrappedText(Graphics2D g2d, String text, int x, int y, int maxWidth, int lineHeight) {
        FontMetrics fm = g2d.getFontMetrics();
        String[] words = text.split(" ");
        StringBuilder line = new StringBuilder();
        int currentY = y;

        for (String word : words) {
            String testLine = line.length() > 0 ? line + " " + word : word;
            if (fm.stringWidth(testLine) <= maxWidth) {
                line.append(line.length() > 0 ? " " : "").append(word);
            } else {
                g2d.drawString(line.toString(), x, currentY);
                line = new StringBuilder(word);
                currentY += lineHeight;
            }
        }
        if (line.length() > 0) {
            g2d.drawString(line.toString(), x, currentY);
        }
        // updated to return the number of vertical lines used
        return ((currentY - y) / lineHeight) + 1;
    }

    @Override
    public void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        if (allObjectives == null) { return; }

        // Header
        int headerHeight = 60;
        g2d.setColor(new Color(70, 130, 180)); // Steel blue header
        g2d.fillRect(0, 0, getWidth(), headerHeight);
        g2d.setColor(Color.WHITE);
        g2d.setFont(new Font("Arial", Font.BOLD, 24));
        g2d.drawString("Objectives Overview", 20, 40);

        // Calculate dynamic row height
        int xOffset = 20;
        int textXPadding = 10;
        int buttonHeight = 70; // Button height + padding
        int availableHeight = getHeight() - headerHeight - buttonHeight; // 1080 - 60 - 70 = 950px
        int rowHeight = availableHeight/2;
        int yOffset = headerHeight + 10; // Start just below header
        int maxWidth = getWidth() - 2 * xOffset; // Full usable width
        int rowWidth = maxWidth / 4;

        // Vertical partitions (rows)
        for (int i = 0; i < allObjectives.length; i++) {
            if (allObjectives[i] == null) { continue; }

            Objective obj = allObjectives[i];
            // draw tasks in a 4x2 grid
            int rowX = xOffset + (maxWidth / 4) * (i % 4);
            int rowY = yOffset +  rowHeight * (i/4);

            // Row background and border
            g2d.setColor(Color.WHITE);
            g2d.fillRect(rowX, rowY, maxWidth/4, rowHeight - 5); // Small gap between rows
            g2d.setColor(new Color(200, 200, 200));
            g2d.drawRect(rowX, rowY, maxWidth, rowHeight - 5);

            // Objective Description
            g2d.setColor(Color.BLACK);
            g2d.setFont(new Font("Arial", Font.BOLD, 14));
            drawWrappedText(g2d, obj.getDescription(), rowX + textXPadding, rowY + 20, rowWidth, 18);

            // Owner
            String owner = obj.getOwner() != null ? obj.getOwner().getName() : "None";
            g2d.setFont(new Font("Arial", Font.ITALIC, 12));
            g2d.setColor(new Color(80, 80, 80));
            drawWrappedText(g2d, "Owner: " + owner, rowX + textXPadding, rowY + 40, rowWidth, 18);

            // Tasks
            Task[] tasks = obj.getTasks();
            int taskY = rowY + 60;
            if (tasks != null && tasks.length >= 3) {
                for (int t = 0; t < 3; t++) {
                    boolean completed = tasks[t].completed();
                    g2d.setFont(new Font("Arial", Font.BOLD, 12));
                    g2d.setColor(completed ? new Color(42, 147, 15) : new Color(0, 0, 0));
                    List<Step> steps = tasks[t].getSteps();
                    String taskText = tasks[t].getName() + ": " + (completed ? "[Complete]" : "[Incomplete]");
                    int linesUsed = drawWrappedText(g2d, taskText, rowX + textXPadding, taskY, (rowWidth*3)/4, 18);
                    // print each step on a new line, ensuring they don't overlap
                    g2d.setFont(new Font("Arial", Font.PLAIN, 12));
                    taskY += linesUsed * 20;
                    for (int s = 0; s < steps.size(); s++){
                        Step step = steps.get(s);
                        String output = (s + 1) + ". " + step.getDescription() + " < " + step.getCostFormatted() + " >";
                        linesUsed = drawWrappedText(g2d, output, rowX + textXPadding + 20, taskY, rowWidth, 18);
                        // place ticks and crosses as indication for steps
                        if (step.completed()){
                            g.drawImage(tick, rowX + textXPadding, taskY - 12, 16, 16, null);
                        } else{
                            g.drawImage(mark, rowX + textXPadding, taskY - 12, 16, 16, null);
                        }
                        taskY += linesUsed * 20;
                    }
                    taskY += 90; // separate tasks
                    if (taskY > rowY + rowHeight - 5) { break; } // Stay within row
                }
            }
        }
    }
}