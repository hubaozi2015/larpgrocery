import javax.swing.*;
import java.awt.*;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.IdentityHashMap;
import java.util.Map;

/**
 * Fits the game's fixed-coordinate Swing scenes into a large, normal desktop window.
 * The title bar and native window controls remain visible, so dialogs and pop-up screens
 * cannot get trapped behind a borderless full-screen window.
 */
public final class FullscreenSupport {
    private static final double SCREEN_WIDTH_FRACTION = 0.90;
    private static final double SCREEN_HEIGHT_FRACTION = 0.88;
    // Approximate standard desktop frame decorations. The live resize listener corrects
    // the content scaling as soon as the native window has been realized.
    private static final int FRAME_DECORATION_WIDTH = 18;
    private static final int FRAME_DECORATION_HEIGHT = 44;

    private FullscreenSupport() { }

    public static void apply(JFrame frame, int designWidth, int designHeight) {
        if (frame == null || GraphicsEnvironment.isHeadless()
                || designWidth <= 0 || designHeight <= 0) {
            return;
        }

        // Use an ordinary decorated, resizable window instead of true fullscreen.
        if (!frame.isDisplayable()) {
            frame.setUndecorated(false);
        }
        frame.setResizable(true);
        frame.setAlwaysOnTop(false);

        Dimension screen = Toolkit.getDefaultToolkit().getScreenSize();
        int maxOuterWidth = Math.max(560, (int)Math.round(screen.width * SCREEN_WIDTH_FRACTION));
        int maxOuterHeight = Math.max(420, (int)Math.round(screen.height * SCREEN_HEIGHT_FRACTION));
        int maxContentWidth = Math.max(1, maxOuterWidth - FRAME_DECORATION_WIDTH);
        int maxContentHeight = Math.max(1, maxOuterHeight - FRAME_DECORATION_HEIGHT);

        // Preserve the scene's aspect ratio while using most of the available desktop.
        double initialScale = Math.min(maxContentWidth / (double)designWidth,
                maxContentHeight / (double)designHeight);
        initialScale = Math.max(0.45, initialScale);
        int contentWidth = Math.max(1, (int)Math.round(designWidth * initialScale));
        int contentHeight = Math.max(1, (int)Math.round(designHeight * initialScale));

        frame.setSize(contentWidth + FRAME_DECORATION_WIDTH,
                contentHeight + FRAME_DECORATION_HEIGHT);
        frame.setLocationRelativeTo(null);

        Container content = frame.getContentPane();
        Map<Component, Rectangle> originalBounds = new IdentityHashMap<>();
        Map<Component, Font> originalFonts = new IdentityHashMap<>();
        captureOriginalLayout(content, originalBounds, originalFonts);
        applyScale(content, originalBounds, originalFonts, initialScale, initialScale);

        // Keep controls and artwork aligned if the player resizes the window or uses
        // the title-bar maximize button. Scale from saved design coordinates to avoid
        // cumulative rounding drift after repeated resizes.
        content.addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent event) {
                int width = Math.max(1, content.getWidth());
                int height = Math.max(1, content.getHeight());
                double sx = width / (double)designWidth;
                double sy = height / (double)designHeight;
                applyScale(content, originalBounds, originalFonts, sx, sy);
                content.revalidate();
                content.repaint();
            }
        });

        frame.getRootPane().putClientProperty("game.windowed", Boolean.TRUE);
        frame.getRootPane().putClientProperty("game.designSize",
                new Dimension(designWidth, designHeight));
        frame.addWindowListener(new WindowAdapter() {
            @Override
            public void windowOpened(WindowEvent event) {
                // Newly opened inventory / shelf / office windows should come forward
                // rather than appearing behind the scene that launched them.
                SwingUtilities.invokeLater(() -> {
                    if (frame.isDisplayable() && frame.isVisible()) {
                        frame.toFront();
                        frame.requestFocus();
                    }
                });
            }
        });
    }

    private static void captureOriginalLayout(Container parent,
                                              Map<Component, Rectangle> bounds,
                                              Map<Component, Font> fonts) {
        for (Component child : parent.getComponents()) {
            bounds.put(child, child.getBounds());
            fonts.put(child, child.getFont());
            if (child instanceof Container && ((Container)child).getLayout() == null) {
                captureOriginalLayout((Container)child, bounds, fonts);
            }
        }
    }

    private static void applyScale(Container parent,
                                   Map<Component, Rectangle> originalBounds,
                                   Map<Component, Font> originalFonts,
                                   double sx, double sy) {
        double fontScale = Math.max(0.65, Math.min(sx, sy));
        for (Component child : parent.getComponents()) {
            Rectangle original = originalBounds.get(child);
            if (original != null) {
                child.setBounds((int)Math.round(original.x * sx),
                        (int)Math.round(original.y * sy),
                        Math.max(1, (int)Math.round(original.width * sx)),
                        Math.max(1, (int)Math.round(original.height * sy)));
            }
            Font originalFont = originalFonts.get(child);
            if (originalFont != null) {
                child.setFont(originalFont.deriveFont((float)Math.max(8.0,
                        originalFont.getSize2D() * fontScale)));
            }
            if (child instanceof Container && ((Container)child).getLayout() == null) {
                applyScale((Container)child, originalBounds, originalFonts, sx, sy);
            }
        }
    }
}
