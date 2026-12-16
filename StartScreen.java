import javax.imageio.ImageIO;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.net.URL;

/** Opening screen: artwork plus the "name your store" box, then hands over to the game. */
public class StartScreen {
    public static void show(Runnable onStart) {
        JFrame frame = new JFrame("Dad's Grocery — New Beginning");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setResizable(false);

        JPanel scene = new JPanel(null);
        scene.setPreferredSize(new Dimension(800, 600));
        scene.setBackground(new Color(24, 31, 36));

        JLabel art = createBackgroundLabel("StartPicture.png");
        art.setBounds(0, 0, 800, 440);

        JLabel title = new JLabel("A NEW CHAPTER BEGINS", SwingConstants.CENTER);
        title.setBounds(45, 445, 710, 34);
        title.setForeground(new Color(255, 239, 198));
        title.setFont(new Font("Serif", Font.BOLD, 25));
        scene.add(title);

        JLabel nameLabel = new JLabel("NAME YOUR STORE");
        nameLabel.setBounds(120, 492, 180, 34);
        nameLabel.setForeground(Color.WHITE);
        nameLabel.setFont(new Font("SansSerif", Font.BOLD, 14));
        scene.add(nameLabel);

        JTextField nameField = new JTextField("Dad's Grocery");
        nameField.setBounds(285, 489, 360, 40);
        nameField.setFont(new Font("SansSerif", Font.BOLD, 18));
        nameField.setHorizontalAlignment(SwingConstants.CENTER);
        nameField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(191, 155, 99), 2),
                new EmptyBorder(4, 10, 4, 10)));
        scene.add(nameField);

        JButton startButton = new JButton("START GAME");
        Color green = new Color(64, 127, 74);
        startButton.setBackground(green);
        startButton.setForeground(Color.WHITE);
        startButton.setFont(new Font("SansSerif", Font.BOLD, 16));
        startButton.setFocusPainted(false);
        startButton.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(green.brighter(), 2),
                new EmptyBorder(8, 12, 8, 12)));
        startButton.setBounds(285, 540, 230, 46);
        startButton.addActionListener(event -> {
            GUI.setStoreName(nameField.getText());
            frame.dispose();
            if (onStart != null) onStart.run();
        });
        scene.add(startButton);
        scene.add(art); // Lowest z-order: keep artwork behind the title and controls.

        frame.setContentPane(scene);
        FullscreenSupport.apply(frame, 800, 600);
        frame.setVisible(true);
    }

    /** Label that paints the picture stretched to its own size (plain colour if the file is missing). */
    private static JLabel createBackgroundLabel(String fileName) {
        BufferedImage loaded = null;
        try {
            URL resource = StartScreen.class.getResource("/" + fileName);
            if (resource != null) {
                loaded = ImageIO.read(resource);
            } else if (new File(fileName).isFile()) {
                loaded = ImageIO.read(new File(fileName));
            }
        } catch (IOException ignored) { }
        final BufferedImage image = loaded;
        return new JLabel() {
            @Override protected void paintComponent(Graphics graphics) {
                super.paintComponent(graphics);
                Graphics2D g = (Graphics2D) graphics.create();
                g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
                if (image != null) {
                    g.drawImage(image, 0, 0, getWidth(), getHeight(), this);
                } else {
                    g.setColor(new Color(60, 90, 70));
                    g.fillRect(0, 0, getWidth(), getHeight());
                }
                g.dispose();
            }
        };
    }
}
