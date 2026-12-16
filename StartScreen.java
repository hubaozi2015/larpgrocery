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
    private static final String[] SPEAKERS = {"GRANDPA", "YOU", "GRANDPA", "GRANDPA", "YOU"};
    private static final String[] DIALOGUE = {
            "Your grandmother and I built this little store from the ground up. I need you to look after it.",
            "I will, Grandpa. But I don't even know where to start.",
            "Start by giving it a name. Keep the shelves stocked and treat your people well.",
            "And remember: customers only come when the shop is open. This place is yours now, kid.",
            "I won't let you down. Let's make this store the best in town."
    };

    /** Grandpa's conversation first, then the "name your store" screen, then the game. */
    public static void show(Runnable onStart) {
        showGrandpa(() -> showNameScreen(onStart));
    }

    private static void showGrandpa(Runnable next) {
        JFrame frame = new JFrame("A Word From Grandpa");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setResizable(false);

        JPanel scene = new JPanel(null);
        scene.setPreferredSize(new Dimension(800, 600));
        scene.setBackground(new Color(32, 40, 34));

        JLabel art = createBackgroundLabel("GrandpaCutscene.png");
        art.setBounds(0, 12, 800, 440);

        JLabel speaker = new JLabel(SPEAKERS[0], SwingConstants.CENTER);
        speaker.setBounds(180, 274, 440, 22);
        speaker.setForeground(new Color(112, 68, 39));
        speaker.setFont(new Font("SansSerif", Font.BOLD, 12));
        scene.add(speaker);

        JLabel speech = new JLabel("<html><div style='text-align:center;'>" + DIALOGUE[0] + "</div></html>",
                SwingConstants.CENTER);
        speech.setBounds(178, 297, 444, 82);
        speech.setForeground(new Color(66, 49, 38));
        speech.setFont(new Font("SansSerif", Font.BOLD, 14));
        scene.add(speech);

        JLabel counter = new JLabel("1 / " + DIALOGUE.length, SwingConstants.CENTER);
        counter.setBounds(20, 540, 110, 25);
        counter.setForeground(new Color(238, 228, 199));
        counter.setFont(new Font("SansSerif", Font.PLAIN, 13));
        scene.add(counter);

        JButton nextButton = new JButton("NEXT  \u25B6");
        styleButton(nextButton, new Color(99, 77, 53));
        nextButton.setBounds(590, 525, 170, 46);
        final int[] line = {0};
        nextButton.addActionListener(event -> {
            line[0]++;
            if (line[0] >= DIALOGUE.length) {
                frame.dispose();
                if (next != null) next.run();
                return;
            }
            speaker.setText(SPEAKERS[line[0]]);
            speech.setText("<html><div style='text-align:center;'>" + DIALOGUE[line[0]] + "</div></html>");
            counter.setText((line[0] + 1) + " / " + DIALOGUE.length);
            if (line[0] == DIALOGUE.length - 1) nextButton.setText("LET'S GO  \u25B6");
        });
        scene.add(nextButton);
        scene.add(art); // Keep the artwork below the dialogue and button.

        frame.setContentPane(scene);
        FullscreenSupport.apply(frame, 800, 600);
        frame.setVisible(true);
    }

    private static void showNameScreen(Runnable onStart) {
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
        styleButton(startButton, new Color(64, 127, 74));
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

    private static void styleButton(JButton button, Color color) {
        button.setBackground(color);
        button.setForeground(Color.WHITE);
        button.setFont(new Font("SansSerif", Font.BOLD, 16));
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(color.brighter(), 2),
                new EmptyBorder(8, 12, 8, 12)));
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
