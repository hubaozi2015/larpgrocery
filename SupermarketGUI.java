import javax.swing.*;
import javax.swing.border.*;
import javax.swing.plaf.basic.BasicScrollBarUI;
import javax.swing.table.*;
import javax.swing.text.*;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.List;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.regex.*;


/**
 * GUI version of the Grocery Store game. Run with:  java SupermarketGUI
 * All the game rules live in Supermarket.java / Market.java / Inventory.java / Customer.java,
 * this class only shows them in a window. (The console version still runs with: java Supermarket)
 */
public class SupermarketGUI {
    // ---------- colours ----------
    static final Color BG = new Color(0x10, 0x14, 0x1b);
    static final Color PANEL = new Color(0x18, 0x1e, 0x27);
    static final Color PANEL2 = new Color(0x22, 0x2b, 0x37);
    static final Color LINE = new Color(0x34, 0x40, 0x50);
    static final Color TEXT = new Color(0xe8, 0xec, 0xf1);
    static final Color MUTED = new Color(0x8f, 0x9b, 0xad);
    static final Color GREEN = new Color(0x3d, 0xdc, 0x84);
    static final Color AMBER = new Color(0xff, 0xb7, 0x4d);
    static final Color RED = new Color(0xff, 0x6b, 0x6b);
    static final Color BLUE = new Color(0x4a, 0xa3, 0xff);
    static final Color DARKTEXT = new Color(0x0b, 0x12, 0x18);


    // ---------- items ----------
    static final String[] ITEMS = Inventory.getItems();   // apple, banana, beef, milk, orange, tomato, bread, eggs, potato
    static final String[] TAGS = {"Ap", "Ba", "Be", "Mi", "Or", "To", "Br", "Eg", "Po"};
    static final Color[] ITEM_COLORS = {
            new Color(0xd3, 0x2f, 0x2f), new Color(0xfd, 0xd8, 0x35), new Color(0x7b, 0x3f, 0x33),
            new Color(0xdd, 0xee, 0xfb), new Color(0xfb, 0x8c, 0x00), new Color(0xff, 0x70, 0x43),
            new Color(0xd2, 0xa6, 0x6a), new Color(0xff, 0xf1, 0xcf), new Color(0x8d, 0x6e, 0x4a)};
    static final boolean[] LIGHT_CELL = {false, true, false, true, true, true, true, true, false};
    static final Color[] NAME_COLORS = {   // item names in the market table (readable on a dark background)
            new Color(0xff, 0x7b, 0x7b), new Color(0xfd, 0xd8, 0x35), new Color(0xd9, 0x8a, 0x78),
            new Color(0xdd, 0xee, 0xfb), new Color(0xff, 0xa7, 0x26), new Color(0xff, 0x8a, 0x65),
            new Color(0xd2, 0xa6, 0x6a), new Color(0xff, 0xf1, 0xcf), new Color(0xc2, 0xa0, 0x70)};


    // ---------- the game and the window ----------
    static SupermarketGUI gui;
    final GameFX game = new GameFX();
    final LogOut out = LogOut.make();
    JFrame frame;
    final CardLayout cards = new CardLayout();
    final JPanel root = new JPanel(cards);
    Tabs tabs;
    JTextPane log;
    JTextField nameField;
    Btn startBtn;
    final Map<String, Btn> buttons = new LinkedHashMap<>();
    JLabel storeName, dayVal, fundsVal, debtVal, cleanVal, rivalsVal, nextVal, specialLbl, dayStatus, cleanWarn;
    JProgressBar dayBar, cleanBar;
    JComboBox<String> speedBox;
    DefaultTableModel marketModel;
    JTable marketTable;
    JSpinner qtySpinner;
    JLabel marketInfo, marketMsg, shelfInfo, shelfMsg;
    JPanel shelfCards;
    final List<ShelfCard> cardList = new ArrayList<>();
    int selectedShelf = -1;
    JComboBox<String> foodBox;
    boolean running = false;
    boolean ended = false;
    String endText = "";
    final Map<Color, SimpleAttributeSet> styles = new HashMap<>();


    /** The game, but questions (events, emergency loan) pop up as dialogs instead of waiting for the keyboard. */
    static class GameFX extends Supermarket {
        @Override
        public int readUserInput() {
            return gui.ask();
        }
    }


    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            gui = new SupermarketGUI();
            gui.show();
        });
    }


    SupermarketGUI() {
        gui = this;
        System.setOut(out);                // everything the game prints goes to the log in the window
        UIManager.put("Button.disabledText", MUTED);
        UIManager.put("Button.background", PANEL2);
        UIManager.put("Button.foreground", TEXT);
        UIManager.put("Button.select", LINE);
        UIManager.put("Button.focus", PANEL2);
        UIManager.put("OptionPane.background", PANEL);
        UIManager.put("Panel.background", PANEL);
        UIManager.put("OptionPane.messageForeground", TEXT);
        UIManager.put("Label.foreground", TEXT);
        UIManager.put("TextField.background", PANEL2);
        UIManager.put("TextField.foreground", TEXT);
        UIManager.put("TextField.caretForeground", TEXT);
        UIManager.put("ComboBox.background", PANEL2);
        UIManager.put("ComboBox.foreground", TEXT);
        UIManager.put("ComboBox.selectionBackground", BLUE);
        UIManager.put("ComboBox.selectionForeground", DARKTEXT);
        UIManager.put("Spinner.background", PANEL2);
        UIManager.put("Spinner.foreground", TEXT);
        UIManager.put("FormattedTextField.background", PANEL2);
        UIManager.put("FormattedTextField.foreground", TEXT);


        frame = new JFrame("Dad's Grocery");
        frame.setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        frame.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                quit();
            }
        });
        root.setBackground(BG);
        root.add(buildIntro(), "intro");
        root.add(buildGame(), "game");
        frame.setContentPane(root);
        frame.setSize(1200, 780);
        frame.setMinimumSize(new Dimension(1050, 680));
        frame.setLocationRelativeTo(null);


        // refresh the numbers a few times a second (also while a day is running)
        new javax.swing.Timer(200, e -> refresh()).start();
        // hidden cheat, same as option 9 in the console: Ctrl+Shift+C gives +$2000
        frame.getRootPane().registerKeyboardAction(e -> {
            Supermarket.setMoney(Supermarket.getMoney() + 2000);
            note("(Cheats) +$2000", MUTED);
            refresh();
        }, KeyStroke.getKeyStroke(KeyEvent.VK_C, InputEvent.CTRL_DOWN_MASK | InputEvent.SHIFT_DOWN_MASK),
                JComponent.WHEN_IN_FOCUSED_WINDOW);
        // hidden zoom for presentations: press P anywhere (not while typing in a text box) to zoom in / out
        KeyboardFocusManager.getCurrentKeyboardFocusManager().addKeyEventDispatcher(e -> {
            if (e.getID() == KeyEvent.KEY_TYPED && (e.getKeyChar() == 'p' || e.getKeyChar() == 'P')) {
                Component fo = KeyboardFocusManager.getCurrentKeyboardFocusManager().getFocusOwner();
                if (fo instanceof javax.swing.text.JTextComponent && ((javax.swing.text.JTextComponent) fo).isEditable()) {
                    return false;
                }
                if (fo instanceof JComboBox && ((JComboBox<?>) fo).isEditable()) {
                    return false;
                }
                toggleZoom();
                return true;
            }
            return false;
        });
        // windows that open while zoomed in (pop-ups, message boxes) get zoomed too
        Toolkit.getDefaultToolkit().addAWTEventListener(ev -> {
            if (ev.getID() == WindowEvent.WINDOW_OPENED && ZOOM != 1f) {
                Window w = ((WindowEvent) ev).getWindow();
                applyZoom(w);
                if (w instanceof JDialog) {
                    w.pack();
                    w.setLocationRelativeTo(w.getOwner());
                }
            }
        }, AWTEvent.WINDOW_EVENT_MASK);
    }


    // =====================================================================
    //  hidden zoom (press P)
    // =====================================================================
    static final float ZOOM_IN = 1.4f;
    static float ZOOM = 1f;
    boolean zoomed = false;
    Rectangle normalBounds = null;


    static int zf(int size) {
        return Math.round(size * ZOOM);
    }


    /** What we remember about a component so the zoom can be undone exactly. */
    static class ZState {
        Font fontOrig, fontApplied;
        Dimension prefOrig, prefApplied, maxOrig, maxApplied;
    }


    static Dimension scaled(Dimension d) {
        return new Dimension(d.width >= 100000 ? d.width : Math.round(d.width * ZOOM),
                d.height >= 100000 ? d.height : Math.round(d.height * ZOOM));
    }


    static void applyZoom(Component c) {
        if (c instanceof JComponent) {
            JComponent jc = (JComponent) c;
            ZState st = (ZState) jc.getClientProperty("zoom.state");
            if (st == null && ZOOM != 1f) {
                st = new ZState();
                jc.putClientProperty("zoom.state", st);
            }
            if (st != null) {
                Font f = jc.getFont();
                if (f != null) {
                    if (st.fontApplied == null || !f.equals(st.fontApplied)) {
                        st.fontOrig = f;          // somebody gave it a new font: that is the new "normal"
                    }
                    Font nf = st.fontOrig.deriveFont(st.fontOrig.getSize2D() * ZOOM);
                    if (!nf.equals(f)) {
                        jc.setFont(nf);
                    }
                    st.fontApplied = nf;
                }
                if (jc.isPreferredSizeSet()) {
                    Dimension d = jc.getPreferredSize();
                    if (st.prefApplied == null || !d.equals(st.prefApplied)) {
                        st.prefOrig = d;
                    }
                    Dimension nd = scaled(st.prefOrig);
                    if (!nd.equals(d)) {
                        jc.setPreferredSize(nd);
                    }
                    st.prefApplied = nd;
                }
                if (jc.isMaximumSizeSet()) {
                    Dimension d = jc.getMaximumSize();
                    if (st.maxApplied == null || !d.equals(st.maxApplied)) {
                        st.maxOrig = d;
                    }
                    Dimension nd = scaled(st.maxOrig);
                    if (!nd.equals(d)) {
                        jc.setMaximumSize(nd);
                    }
                    st.maxApplied = nd;
                }
            }
        }
        if (c instanceof Container) {
            for (Component k : ((Container) c).getComponents()) {
                applyZoom(k);
            }
        }
    }


    void toggleZoom() {
        zoomed = !zoomed;
        ZOOM = zoomed ? ZOOM_IN : 1f;
        if (zoomed) {
            normalBounds = frame.getBounds();
            frame.setBounds(GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds());
        } else if (normalBounds != null) {
            frame.setBounds(normalBounds);
        }
        // the log text and the market table size themselves
        StyledDocument doc = log.getStyledDocument();
        Style def = doc.getStyle(StyleContext.DEFAULT_STYLE);
        StyleConstants.setFontFamily(def, Font.MONOSPACED);
        StyleConstants.setFontSize(def, zf(14));
        marketTable.setRowHeight(zf(32));
        for (Window w : Window.getWindows()) {
            if (w.isDisplayable()) {
                applyZoom(w);
                w.revalidate();
                if (w instanceof JDialog) {
                    w.pack();
                    w.setLocationRelativeTo(w.getOwner());
                }
                w.repaint();
            }
        }
    }


    void show() {
        frame.setVisible(true);
    }


    // =====================================================================
    //  small building blocks
    // =====================================================================
    static JLabel label(String text, int size, boolean bold, Color c) {
        JLabel l = new JLabel(text);
        l.setFont(new Font("SansSerif", bold ? Font.BOLD : Font.PLAIN, size));
        l.setForeground(c);
        return l;
    }


    static JLabel html(String text, int size, Color c, int width) {
        JLabel l = new JLabel("<html><body style='width:" + width + "px'>" + text + "</body></html>");
        l.setFont(new Font("SansSerif", Font.PLAIN, size));
        l.setForeground(c);
        return l;
    }


    static String esc(String s) {
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }


    static String plain(String s) {
        return LogOut.ANSI.matcher(s).replaceAll("").trim();
    }


    /** Flat rounded button. */
    static class Btn extends JButton {
        Color base;
        Color fg;
        boolean hover = false;


        Btn(String text, Color base, Color fg) {
            super(text);
            this.base = base;
            this.fg = fg;
            setForeground(fg);
            setFont(new Font("SansSerif", Font.BOLD, 14));
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setOpaque(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setBorder(BorderFactory.createEmptyBorder(9, 14, 9, 14));
            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    hover = true;
                    repaint();
                }


                @Override
                public void mouseExited(MouseEvent e) {
                    hover = false;
                    repaint();
                }
            });
        }


        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            Color c = !isEnabled() ? PANEL2 : (hover ? base.brighter() : base);
            g2.setColor(c);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
            g2.dispose();
            setForeground(isEnabled() ? fg : MUTED);
            super.paintComponent(g);
        }
    }


    static Btn button(String text, Color base) {
        boolean dark = base.getRed() + base.getGreen() + base.getBlue() > 380;
        return new Btn(text, base, dark ? DARKTEXT : TEXT);
    }


    static JPanel panel(LayoutManager lm, Color bg) {
        JPanel p = new JPanel(lm);
        p.setBackground(bg);
        return p;
    }


    static Border pad(int t, int l, int b, int r) {
        return BorderFactory.createEmptyBorder(t, l, b, r);
    }


    /** Dark, flat scrollbar. */
    static class DarkScroll extends BasicScrollBarUI {
        @Override
        protected void configureScrollBarColors() {
            thumbColor = LINE;
            trackColor = PANEL;
        }


        @Override
        protected JButton createDecreaseButton(int o) {
            return zero();
        }


        @Override
        protected JButton createIncreaseButton(int o) {
            return zero();
        }


        private JButton zero() {
            JButton b = new JButton();
            b.setPreferredSize(new Dimension(0, 0));
            return b;
        }


        @Override
        protected void paintThumb(Graphics g, JComponent c, Rectangle r) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(thumbColor);
            g2.fillRoundRect(r.x + 2, r.y + 2, r.width - 4, r.height - 4, 8, 8);
            g2.dispose();
        }
    }


    static JScrollPane scroll(Component c) {
        JScrollPane sp = new JScrollPane(c);
        sp.setBorder(BorderFactory.createLineBorder(LINE));
        sp.getViewport().setBackground(PANEL);
        sp.getVerticalScrollBar().setUI(new DarkScroll());
        sp.getHorizontalScrollBar().setUI(new DarkScroll());
        sp.getVerticalScrollBar().setPreferredSize(new Dimension(12, 0));
        sp.getHorizontalScrollBar().setPreferredSize(new Dimension(0, 12));
        return sp;
    }


    // =====================================================================
    //  turns everything the game prints into coloured text in the window
    // =====================================================================
    static class LogOut extends PrintStream {
        static final Pattern ANSI = Pattern.compile("\u001B\\[([0-9;]*)m");
        static final Pattern EMOJI = Pattern.compile("[\\x{1F000}-\\x{1FAFF}\\x{FE0F}\\x{200D}][ ]?");
        static final Pattern PROGRESS = Pattern.compile("^(\\d+)/(\\d+)\\s.*");
        final StringBuilder lineBuf = new StringBuilder();
        final Deque<String> recent = new ArrayDeque<>();
        StringBuilder capture = null;
        Color cur = TEXT;
        final ConcurrentLinkedQueue<Object[]> queue = new ConcurrentLinkedQueue<>();
        final AtomicBoolean scheduled = new AtomicBoolean(false);
        volatile int progCur = 0, progTotal = 0;
        volatile String special = "";


        LogOut() throws UnsupportedEncodingException {
            super(new ByteArrayOutputStream(), true, "UTF-8");   // UTF-8 on every computer (emoji, curly quotes)
        }


        static LogOut make() {
            try {
                return new LogOut();
            } catch (UnsupportedEncodingException e) {
                throw new RuntimeException(e);
            }
        }


        @Override
        public void write(byte[] b, int off, int len) {
            handle(new String(b, off, len, StandardCharsets.UTF_8));
        }


        @Override
        public void write(int b) {
            handle(new String(new byte[]{(byte) b}, StandardCharsets.UTF_8));
        }


        @Override
        public void flush() {
        }


        synchronized void handle(String s) {
            Matcher m = ANSI.matcher(s);
            int pos = 0;
            while (m.find()) {
                emit(s.substring(pos, m.start()));
                cur = colorFor(m.group(1));
                pos = m.end();
            }
            emit(s.substring(pos));
        }


        static Color colorFor(String code) {
            switch (code) {
                case "91": return new Color(0xff, 0x7b, 0x7b);
                case "31": return new Color(0xe5, 0x5b, 0x5b);
                case "33": return new Color(0xf2, 0xcc, 0x5f);
                case "92": return new Color(0x6b, 0xe6, 0x7a);
                case "97": return new Color(0xf7, 0xf7, 0xf7);
                case "36": return new Color(0x4d, 0xd0, 0xe1);
                case "38;5;130": return new Color(0xc7, 0x7a, 0x3a);
                case "38;5;208": return new Color(0xff, 0x9f, 0x40);
                case "38;5;160": return new Color(0xe0, 0x55, 0x55);
                default: return TEXT;
            }
        }


        void emit(String text) {
            text = EMOJI.matcher(text).replaceAll("");
            if (text.isEmpty()) {
                return;
            }
            for (int i = 0; i < text.length(); i++) {
                char c = text.charAt(i);
                if (c == '\n') {
                    endLine();
                } else {
                    lineBuf.append(c);
                }
            }
            if (capture != null) {
                capture.append(text);
            }
            queue.add(new Object[]{text, cur});
            if (scheduled.compareAndSet(false, true)) {
                SwingUtilities.invokeLater(this::drain);
            }
        }


        void endLine() {
            String line = lineBuf.toString().trim();
            lineBuf.setLength(0);
            if (line.isEmpty()) {
                return;
            }
            recent.addLast(line);
            while (recent.size() > 5) {
                recent.removeFirst();
            }
            Matcher m = PROGRESS.matcher(line);
            if (m.matches()) {
                progCur = Integer.parseInt(m.group(1));
                progTotal = Integer.parseInt(m.group(2));
            } else if (line.startsWith("Today's special:")) {
                special = line.substring("Today's special:".length()).trim();
            } else if (line.startsWith("=== Day ") && line.contains("the doors open")) {
                progCur = 0;
                progTotal = 0;
            }
        }


        void drain() {
            scheduled.set(false);
            Object[] item;
            while ((item = queue.poll()) != null) {
                gui.appendLog((String) item[0], (Color) item[1]);
            }
        }


        synchronized List<String> recentLines() {
            return new ArrayList<>(recent);
        }


        synchronized void startCapture() {
            capture = new StringBuilder();
        }


        synchronized String stopCapture() {
            String s = capture == null ? "" : capture.toString();
            capture = null;
            return s;
        }
    }


    void appendLog(String text, Color c) {
        SimpleAttributeSet st = styles.computeIfAbsent(c, k -> {
            SimpleAttributeSet a = new SimpleAttributeSet();
            StyleConstants.setForeground(a, k);
            return a;
        });
        StyledDocument doc = log.getStyledDocument();
        try {
            doc.insertString(doc.getLength(), text, st);
            if (doc.getLength() > 150000) {
                doc.remove(0, 50000);
            }
        } catch (BadLocationException ignored) {
        }
    }


    /** a line written by the window itself (not by the game) */
    void note(String text, Color c) {
        appendLog(text + "\n", c);
    }


    /** runs something and returns what the game printed meanwhile (it also lands in the log) */
    String capture(Runnable r) {
        out.startCapture();
        try {
            r.run();
        } catch (RuntimeException e) {
            out.stopCapture();
            throw e;
        }
        return plain(out.stopCapture());
    }


    static String lastLine(String s) {
        String[] parts = s.split("\n");
        for (int i = parts.length - 1; i >= 0; i--) {
            if (!parts[i].trim().isEmpty()) {
                return parts[i].trim();
            }
        }
        return "";
    }


    // =====================================================================
    //  questions from the game (random events, emergency loan) become dialogs
    // =====================================================================
    static final Pattern PROMPT = Pattern.compile("^(.*?)\\s*1\\.\\s*(.+?)\\s{2,}0\\.\\s*(.+?)\\s*$");


    int ask() {
        final int[] res = {0};
        Runnable r = () -> res[0] = askNow();
        if (SwingUtilities.isEventDispatchThread()) {
            r.run();
        } else {
            try {
                SwingUtilities.invokeAndWait(r);
            } catch (Exception e) {
                return 0;
            }
        }
        return res[0];
    }


    int askNow() {
        List<String> lines = out.recentLines();
        int at = -1;
        Matcher pm = null;
        for (int i = lines.size() - 1; i >= 0; i--) {
            Matcher m = PROMPT.matcher(lines.get(i));
            if (m.matches()) {
                at = i;
                pm = m;
                break;
            }
        }
        if (pm == null) {
            String in = JOptionPane.showInputDialog(frame, "The game is asking for a number:");
            try {
                return in == null ? 0 : Integer.parseInt(in.trim());
            } catch (NumberFormatException e) {
                return 0;
            }
        }
        // the line right before the question is the event text ("[Event] A supplier is clearing out stock ...")
        String about = at >= 1 ? lines.get(at - 1) : "";
        StringBuilder msg = new StringBuilder();
        msg.append("<p style='margin:0 0 6px 0'>").append(esc(about.replace("[Event] ", ""))).append("</p>");
        if (!pm.group(1).trim().isEmpty()) {
            msg.append("<p style='margin:6px 0 0 0;color:#8f9bad'>").append(esc(pm.group(1).trim())).append("</p>");
        }
        String title = about.contains("[Event]") ? "Random event" : (about.contains("out of money") ? "Out of money!" : "Question");
        Object[] options = {pm.group(2), pm.group(3)};
        int pick = JOptionPane.showOptionDialog(frame,
                html(msg.toString(), 15, TEXT, 420), title, JOptionPane.DEFAULT_OPTION,
                JOptionPane.QUESTION_MESSAGE, null, options, options[1]);
        return pick == 0 ? 1 : 0;
    }


    // =====================================================================
    //  intro screen
    // =====================================================================
    JPanel buildIntro() {
        JPanel p = panel(new GridBagLayout(), BG);
        JPanel box = panel(new BorderLayout(0, 14), PANEL);
        box.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(LINE), pad(30, 40, 30, 40)));
        JLabel title = label("DAD'S GROCERY", 40, true, AMBER);
        title.setHorizontalAlignment(SwingConstants.CENTER);
        box.add(title, BorderLayout.NORTH);


        JPanel story = panel(new GridLayout(0, 1, 0, 10), PANEL);
        String[] lines = {
                "Your dad has left you his grocery store.",
                "Dad: \"Take care of it, kid. This store is all I have left.\"",
                "Warning: if your money ever hits $0, the store closes for good.",
                "Across the street, \"George's Garbage Supermarket\" has just opened.",
                "Goal: buy out all the other stores in town."};
        Color[] colors = {TEXT, new Color(0xc7, 0x7a, 0x3a), RED, TEXT, GREEN};
        JLabel[] labels = new JLabel[lines.length];
        for (int i = 0; i < lines.length; i++) {
            labels[i] = label(lines[i], 16, false, colors[i]);
            labels[i].setHorizontalAlignment(SwingConstants.CENTER);
            labels[i].setVisible(false);
            story.add(labels[i]);
        }
        box.add(story, BorderLayout.CENTER);
        int[] shown = {0};
        javax.swing.Timer t = new javax.swing.Timer(900, null);
        t.addActionListener(e -> {
            if (shown[0] < labels.length) {
                labels[shown[0]++].setVisible(true);
            } else {
                t.stop();
            }
        });
        t.setInitialDelay(300);
        t.start();


        JPanel south = panel(new GridLayout(0, 1, 0, 10), PANEL);
        JLabel ask = label("Name your store:", 15, true, TEXT);
        ask.setHorizontalAlignment(SwingConstants.CENTER);
        nameField = new JTextField(18);
        nameField.setFont(new Font("SansSerif", Font.PLAIN, 18));
        nameField.setHorizontalAlignment(SwingConstants.CENTER);
        nameField.setBackground(PANEL2);
        nameField.setForeground(TEXT);
        nameField.setCaretColor(TEXT);
        nameField.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(LINE), pad(6, 8, 6, 8)));
        startBtn = button("Open for business", GREEN);
        startBtn.setFont(new Font("SansSerif", Font.BOLD, 17));
        startBtn.addActionListener(e -> startGame());
        nameField.addActionListener(e -> startGame());
        south.add(ask);
        south.add(nameField);
        south.add(startBtn);
        box.add(south, BorderLayout.SOUTH);
        p.add(box);
        return p;
    }


    void startGame() {
        String name = nameField.getText().trim();
        String notice = "";
        if (name.length() == 0) {
            name = "Dad's Grocery";      // BEST NAME FOR STORE IN THE WORLD!!
            notice = "(Name set to \"" + name + "\" as it was empty.)";
        }
        if (name.length() > 13) {
            name = name.substring(0, 13).trim();   // keep only the first 13 characters
            notice = "(Name shortened to \"" + name + "\" as it was too long.)";
        }
        game.setName(name);
        game.setBankID(1000 + (int) (Math.random() * 9000));   // random bank id for no particular reason
        frame.setTitle(name);
        storeName.setText(name);
        cards.show(root, "game");
        note("Welcome to " + name + "! Buy stock in the Market tab, put it on your shelves, then press OPEN STORE.", AMBER);
        if (!notice.isEmpty()) {
            note(notice, MUTED);
        }
        refresh();
    }


    /** Store / Market / Shelves tabs (flat buttons on top, one panel below) */
    static class Tabs extends JPanel {
        final JPanel bar = panel(new FlowLayout(FlowLayout.LEFT, 6, 0), BG);
        final CardLayout cl = new CardLayout();
        final JPanel body = new JPanel(cl);
        final List<Btn> heads = new ArrayList<>();
        int selected = 0;


        Tabs() {
            super(new BorderLayout(0, 8));
            setBackground(BG);
            body.setBackground(PANEL);
            body.setBorder(BorderFactory.createLineBorder(LINE));
            add(bar, BorderLayout.NORTH);
            add(body, BorderLayout.CENTER);
        }


        void addTab(String title, JComponent c) {
            int i = heads.size();
            Btn b = new Btn(title, PANEL, TEXT);
            b.setBorder(pad(8, 22, 8, 22));
            b.addActionListener(e -> setSelectedIndex(i));
            heads.add(b);
            bar.add(b);
            body.add(c, "tab" + i);
            setSelectedIndex(selected);
        }


        void setSelectedIndex(int i) {
            selected = i;
            cl.show(body, "tab" + i);
            for (int k = 0; k < heads.size(); k++) {
                heads.get(k).base = k == i ? BLUE : PANEL;
                heads.get(k).fg = k == i ? DARKTEXT : TEXT;
                heads.get(k).repaint();
            }
        }


        int getSelectedIndex() {
            return selected;
        }
    }


    // =====================================================================
    //  main game screen
    // =====================================================================
    JPanel buildGame() {
        JPanel p = panel(new BorderLayout(), BG);
        p.add(buildHeader(), BorderLayout.NORTH);
        p.add(buildSidebar(), BorderLayout.WEST);


        tabs = new Tabs();
        tabs.addTab("Store", buildStoreTab());
        tabs.addTab("Market", buildMarketTab());
        tabs.addTab("Shelves", buildShelvesTab());
        JPanel center = panel(new BorderLayout(), BG);
        center.setBorder(pad(8, 8, 10, 10));
        center.add(tabs);
        p.add(center, BorderLayout.CENTER);
        return p;
    }


    JPanel stat(String caption, JComponent value) {
        JPanel s = panel(new BorderLayout(), PANEL);
        s.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(LINE), pad(5, 12, 6, 12)));
        s.add(label(caption, 11, true, MUTED), BorderLayout.NORTH);
        s.add(value, BorderLayout.CENTER);
        return s;
    }


    JPanel buildHeader() {
        JPanel h = panel(new BorderLayout(12, 0), BG);
        h.setBorder(pad(12, 14, 4, 14));
        storeName = label("Dad's Grocery", 26, true, AMBER);
        h.add(storeName, BorderLayout.WEST);
        JPanel stats = panel(new FlowLayout(FlowLayout.RIGHT, 8, 0), BG);
        dayVal = label("Day 0", 17, true, TEXT);
        fundsVal = label("$1000", 17, true, GREEN);
        debtVal = label("$0", 17, true, TEXT);
        cleanVal = label("100", 17, true, TEXT);
        rivalsVal = label("0 / 3", 17, true, TEXT);
        nextVal = label("Monday", 17, true, TEXT);
        stats.add(stat("DAY", dayVal));
        stats.add(stat("FUNDS", fundsVal));
        stats.add(stat("DEBT", debtVal));
        JPanel clean = panel(new BorderLayout(8, 0), PANEL);
        cleanBar = new JProgressBar(0, 100);
        cleanBar.setPreferredSize(new Dimension(70, 10));
        cleanBar.setBorderPainted(false);
        cleanBar.setBackground(PANEL2);
        clean.add(cleanVal, BorderLayout.WEST);
        JPanel barBox = panel(new GridBagLayout(), PANEL);
        barBox.add(cleanBar);
        clean.add(barBox, BorderLayout.CENTER);
        stats.add(stat("CLEANLINESS", clean));
        stats.add(stat("RIVALS BOUGHT", rivalsVal));
        stats.add(stat("NEXT OPEN", nextVal));
        h.add(stats, BorderLayout.EAST);
        return h;
    }


    Btn addSide(JPanel side, String key, String text, Color color, ActionListener a) {
        Btn b = button(text, color);
        b.setAlignmentX(Component.LEFT_ALIGNMENT);
        b.setHorizontalAlignment(SwingConstants.LEFT);
        b.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        b.addActionListener(e -> {
            if (!key.equals("open") && !key.equals("quit") && !running) {
                game.guiActionDone();     // same as the console loop: every menu choice counts for the "open your store" reminder
            }
            a.actionPerformed(e);
        });
        buttons.put(key, b);
        side.add(b);
        side.add(Box.createVerticalStrut(7));
        return b;
    }


    JPanel buildSidebar() {
        JPanel side = panel(null, BG);
        side.setLayout(new BoxLayout(side, BoxLayout.Y_AXIS));
        side.setBorder(pad(10, 14, 10, 6));
        side.setPreferredSize(new Dimension(215, 0));
        Btn open = addSide(side, "open", "OPEN STORE", GREEN, e -> openStore());
        open.setFont(new Font("SansSerif", Font.BOLD, 16));
        open.setMaximumSize(new Dimension(Integer.MAX_VALUE, 50));
        side.add(Box.createVerticalStrut(6));
        addSide(side, "market", "Market & Inventory", PANEL2, e -> tabs.setSelectedIndex(1));
        addSide(side, "shelves", "Shelves", PANEL2, e -> tabs.setSelectedIndex(2));
        addSide(side, "employees", "Employees", PANEL2, e -> employeesDialog());
        addSide(side, "find", "Find Employees", PANEL2, e -> findEmployees());
        addSide(side, "mail", "Mailbox", PANEL2, e -> mailDialog());
        addSide(side, "bank", "Bank", PANEL2, e -> bankDialog());
        addSide(side, "rivals", "Buy Out Rivals", PANEL2, e -> rivalsDialog());
        addSide(side, "ads", "Advertising", PANEL2, e -> adDialog());
        side.add(Box.createVerticalGlue());
        JLabel sp = label("Customer speed", 12, true, MUTED);
        sp.setAlignmentX(Component.LEFT_ALIGNMENT);
        side.add(sp);
        side.add(Box.createVerticalStrut(4));
        speedBox = new JComboBox<>(new String[]{"Slow", "Normal", "Fast", "Instant"});
        speedBox.setSelectedIndex(1);
        speedBox.setAlignmentX(Component.LEFT_ALIGNMENT);
        speedBox.setMaximumSize(new Dimension(Integer.MAX_VALUE, 30));
        side.add(speedBox);
        side.add(Box.createVerticalStrut(12));
        addSide(side, "quit", "Quit", new Color(0x5a, 0x2b, 0x31), e -> quit());
        return side;
    }


    int speedMs() {
        switch (speedBox.getSelectedIndex()) {
            case 0: return 800;
            case 1: return 500;
            case 2: return 150;
            default: return 0;
        }
    }


    // ---------- Store tab: the live log ----------
    JPanel buildStoreTab() {
        JPanel p = panel(new BorderLayout(0, 8), PANEL);
        p.setBorder(pad(10, 10, 10, 10));
        JPanel top = panel(new BorderLayout(10, 0), PANEL);
        dayStatus = label("The store is closed. Stock your shelves, then open!", 14, true, MUTED);
        top.add(dayStatus, BorderLayout.WEST);
        specialLbl = label(" ", 14, true, AMBER);
        top.add(specialLbl, BorderLayout.EAST);
        dayBar = new JProgressBar(0, 1);
        dayBar.setPreferredSize(new Dimension(100, 10));
        dayBar.setBorderPainted(false);
        dayBar.setBackground(PANEL2);
        dayBar.setForeground(GREEN);
        JPanel north = panel(new BorderLayout(0, 6), PANEL);
        north.add(top, BorderLayout.NORTH);
        north.add(dayBar, BorderLayout.SOUTH);
        p.add(north, BorderLayout.NORTH);


        log = new JTextPane();
        log.setEditable(false);
        log.setBackground(new Color(0x0d, 0x11, 0x17));
        log.setForeground(TEXT);
        log.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 14));
        log.setBorder(pad(8, 10, 8, 10));
        ((DefaultCaret) log.getCaret()).setUpdatePolicy(DefaultCaret.ALWAYS_UPDATE);
        p.add(scroll(log), BorderLayout.CENTER);
        return p;
    }


    // ---------- Market tab ----------
    JPanel buildMarketTab() {
        JPanel p = panel(new BorderLayout(0, 10), PANEL);
        p.setBorder(pad(12, 12, 12, 12));
        marketInfo = label(" ", 15, true, TEXT);
        p.add(marketInfo, BorderLayout.NORTH);


        String[] cols = {"Item", "You pay (each)", "Shoppers pay", "You sell for", "In inventory", "On shelves"};
        marketModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
        for (int i = 0; i < ITEMS.length; i++) {
            marketModel.addRow(new Object[]{"", "", "", "", "", ""});
        }
        marketTable = new JTable(marketModel);
        marketTable.setRowHeight(32);
        marketTable.setFont(new Font("SansSerif", Font.PLAIN, 15));
        marketTable.setBackground(PANEL);
        marketTable.setForeground(TEXT);
        marketTable.setGridColor(LINE);
        marketTable.setSelectionBackground(new Color(0x2a, 0x4a, 0x6e));
        marketTable.setSelectionForeground(TEXT);
        marketTable.setShowVerticalLines(false);
        marketTable.setRowSelectionAllowed(true);
        marketTable.setFocusable(false);
        marketTable.setRowSelectionInterval(0, 0);
        DefaultTableCellRenderer cell = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean foc, int r, int c) {
                super.getTableCellRendererComponent(t, v, sel, foc, r, c);
                setBorder(pad(0, 12, 0, 12));
                setHorizontalAlignment(c == 0 ? SwingConstants.LEFT : SwingConstants.CENTER);
                if (!sel) {
                    setBackground(r % 2 == 0 ? PANEL : PANEL2);
                }
                setForeground(c == 0 ? NAME_COLORS[r] : TEXT);
                setFont(new Font("SansSerif", c == 0 ? Font.BOLD : Font.PLAIN, zf(15)));
                return this;
            }
        };
        for (int c = 0; c < cols.length; c++) {
            marketTable.getColumnModel().getColumn(c).setCellRenderer(cell);
        }
        JTableHeader header = marketTable.getTableHeader();
        header.setReorderingAllowed(false);
        header.setDefaultRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean foc, int r, int c) {
                super.getTableCellRendererComponent(t, v, sel, foc, r, c);
                setBackground(BG);
                setForeground(MUTED);
                setFont(new Font("SansSerif", Font.BOLD, zf(12)));
                setHorizontalAlignment(c == 0 ? SwingConstants.LEFT : SwingConstants.CENTER);
                setBorder(pad(8, 12, 8, 12));
                return this;
            }
        });
        p.add(scroll(marketTable), BorderLayout.CENTER);


        JPanel south = panel(new GridLayout(0, 1, 0, 8), PANEL);
        JPanel row = panel(new FlowLayout(FlowLayout.LEFT, 8, 0), PANEL);
        row.add(label("Selected item:", 14, true, MUTED));
        qtySpinner = new JSpinner(new SpinnerNumberModel(5, 1, 100, 1));
        qtySpinner.setFont(new Font("SansSerif", Font.PLAIN, 15));
        qtySpinner.setPreferredSize(new Dimension(80, 34));
        row.add(qtySpinner);
        Btn buy = button("Buy", GREEN);
        buy.addActionListener(e -> buySelected());
        Btn sell = button("Sell", AMBER);
        sell.addActionListener(e -> sellSelected());
        row.add(buy);
        row.add(sell);
        row.add(Box.createHorizontalStrut(18));
        Btn autoBuy = button("Auto-buy 5 of each", BLUE);
        autoBuy.addActionListener(e -> marketAction(Market::autoBuy));
        Btn autoStock = button("Auto-stock shelves", BLUE);
        autoStock.addActionListener(e -> marketAction(Market::autoStock));
        row.add(autoBuy);
        row.add(autoStock);
        buttons.put("buy", buy);
        buttons.put("sell", sell);
        buttons.put("autobuy", autoBuy);
        buttons.put("autostock", autoStock);
        south.add(row);
        marketMsg = html(" ", 14, MUTED, 800);
        south.add(marketMsg);
        p.add(south, BorderLayout.SOUTH);
        return p;
    }


    int invTotal() {
        int t = 0;
        for (int n : Inventory.getInventory()) {
            t += n;
        }
        return t;
    }


    int onShelves(int item) {
        int n = 0;
        String sym = game.getSymbol(item);
        for (Shelf s : Market.shelves) {
            if (s == null) {
                continue;
            }
            for (String[] row : s.getShelve()) {
                for (String c : row) {
                    if (sym.equals(c)) {
                        n++;
                    }
                }
            }
        }
        return n;
    }


    void marketMessage(String text, Color c) {
        marketMsg.setText("<html><body style='width:800px'>" + esc(text) + "</body></html>");
        marketMsg.setForeground(c);
    }


    void buySelected() {
        int row = marketTable.getSelectedRow();
        if (row < 0 || running) {
            return;
        }
        int qty = (Integer) qtySpinner.getValue();
        double price = Inventory.getPrices()[row];
        int money = Supermarket.getMoney();
        int room = Inventory.getMaxCapacity() - invTotal();
        if (room <= 0) {
            marketMessage("Your inventory is full (" + invTotal() + "/" + Inventory.getMaxCapacity()
                    + "). Put stock on your shelves first, then buy more.", RED);
            return;
        }
        int affordable = (int) ((money - 1) / price);      // always keep at least $1 so you can't bankrupt yourself
        int n = Math.min(qty, Math.min(room, affordable));
        if (n <= 0) {
            marketMessage("You can't afford any " + ITEMS[row] + " (you always keep at least $1).", RED);
            return;
        }
        Inventory.buyItem(ITEMS[row], n);
        int spent = money - Supermarket.getMoney();
        String extra = n < qty ? "  (You asked for " + qty + ": limited by "
                + (room < qty && room <= affordable ? "inventory space" : "your money") + ".)" : "";
        marketMessage("Bought " + n + " " + ITEMS[row] + " for $" + spent + "." + extra, n < qty ? AMBER : GREEN);
        acted();
    }


    void sellSelected() {
        int row = marketTable.getSelectedRow();
        if (row < 0 || running) {
            return;
        }
        int have = Inventory.getInventory()[row];
        if (have <= 0) {
            marketMessage("You have no " + ITEMS[row] + " in your inventory to sell.", RED);
            return;
        }
        int qty = Math.min((Integer) qtySpinner.getValue(), have);
        int money = Supermarket.getMoney();
        Inventory.sellInventory(ITEMS[row], qty);
        marketMessage("Sold " + qty + " " + ITEMS[row] + " for $" + (Supermarket.getMoney() - money) + " (80% of what you paid).", AMBER);
        acted();
    }


    void marketAction(Runnable action) {
        if (running) {
            return;
        }
        String printed = capture(action);
        marketMessage(lastLine(printed), TEXT);
        acted();
    }


    // ---------- Shelves tab ----------
    static class ScrollPanel extends JPanel implements Scrollable {
        ScrollPanel(LayoutManager lm) {
            super(lm);
        }


        public Dimension getPreferredScrollableViewportSize() {
            return getPreferredSize();
        }


        public int getScrollableUnitIncrement(Rectangle r, int o, int d) {
            return 24;
        }


        public int getScrollableBlockIncrement(Rectangle r, int o, int d) {
            return 120;
        }


        public boolean getScrollableTracksViewportWidth() {
            return true;
        }


        public boolean getScrollableTracksViewportHeight() {
            return false;
        }
    }


    static class WrapLayout extends FlowLayout {
        WrapLayout(int align, int hgap, int vgap) {
            super(align, hgap, vgap);
        }


        @Override
        public Dimension preferredLayoutSize(Container target) {
            return size(target);
        }


        @Override
        public Dimension minimumLayoutSize(Container target) {
            Dimension d = size(target);
            d.width = 20;
            return d;
        }


        private Dimension size(Container target) {
            synchronized (target.getTreeLock()) {
                int w = target.getParent() != null ? target.getParent().getWidth() : 0;
                if (w <= 0) {
                    w = Integer.MAX_VALUE / 2;
                }
                Insets in = target.getInsets();
                int maxW = w - in.left - in.right - getHgap() * 2;
                int x = 0, y = in.top + getVgap(), rowH = 0, widest = 0;
                for (Component c : target.getComponents()) {
                    if (!c.isVisible()) {
                        continue;
                    }
                    Dimension d = c.getPreferredSize();
                    if (x == 0 || x + getHgap() + d.width <= maxW) {
                        x += (x > 0 ? getHgap() : 0) + d.width;
                        rowH = Math.max(rowH, d.height);
                    } else {
                        y += rowH + getVgap();
                        x = d.width;
                        rowH = d.height;
                    }
                    widest = Math.max(widest, x);
                }
                y += rowH + getVgap() + in.bottom;
                return new Dimension(widest + in.left + in.right + getHgap() * 2, y);
            }
        }
    }


    /** one shelf drawn as a 4 x 15 grid of coloured cells */
    class ShelfCard extends JPanel {
        final int idx;


        ShelfCard(int idx) {
            this.idx = idx;
            setPreferredSize(new Dimension(134, 286));
            setOpaque(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            addMouseListener(new MouseAdapter() {
                @Override
                public void mousePressed(MouseEvent e) {
                    selectedShelf = ShelfCard.this.idx;
                    shelfCards.repaint();
                    refresh();
                }
            });
        }


        @Override
        protected void paintComponent(Graphics g) {
            Shelf s = Market.shelves[idx];
            if (s == null) {
                return;
            }
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.scale(ZOOM, ZOOM);                       // the card is drawn at 134 x 286 and zoomed with the rest
            int W = Math.round(getWidth() / ZOOM), H = Math.round(getHeight() / ZOOM);
            boolean sel = idx == selectedShelf;
            g2.setColor(PANEL2);
            g2.fillRoundRect(0, 0, W - 1, H - 1, 14, 14);
            g2.setColor(sel ? GREEN : LINE);
            g2.setStroke(new BasicStroke(sel ? 2.5f : 1f));
            g2.drawRoundRect(1, 1, W - 3, H - 3, 14, 14);
            g2.setFont(new Font("SansSerif", Font.BOLD, 13));
            g2.setColor(TEXT);
            String name = s.getShelfName();
            FontMetrics fm = g2.getFontMetrics();
            while (name.length() > 1 && fm.stringWidth(name) > W - 20) {
                name = name.substring(0, name.length() - 1);
            }
            g2.drawString(name, 10, 20);
            String[][] grid = s.getShelve();
            int cw = 26, ch = 14, gap = 3, x0 = 11, y0 = 46;
            int filled = 0;
            g2.setFont(new Font("SansSerif", Font.BOLD, 9));
            for (int r = 0; r < grid.length; r++) {
                for (int c = 0; c < grid[r].length; c++) {
                    int x = x0 + c * (cw + gap), y = y0 + r * (ch + gap - 1);
                    String v = grid[r][c];
                    int item = -1;
                    for (int i = 0; i < ITEMS.length && v != null; i++) {
                        if (v.equals(game.getSymbol(i))) {
                            item = i;
                        }
                    }
                    if (item < 0) {
                        g2.setColor(new Color(0x15, 0x1b, 0x23));
                        g2.fillRoundRect(x, y, cw, ch, 5, 5);
                    } else {
                        filled++;
                        g2.setColor(ITEM_COLORS[item]);
                        g2.fillRoundRect(x, y, cw, ch, 5, 5);
                        g2.setColor(LIGHT_CELL[item] ? DARKTEXT : Color.WHITE);
                        g2.drawString(TAGS[item], x + 6, y + 10);
                    }
                }
            }
            g2.setFont(new Font("SansSerif", Font.PLAIN, 12));
            g2.setColor(MUTED);
            int total = grid.length * grid[0].length;
            g2.drawString(filled + " / " + total + " items", 10, 36);
            g2.dispose();
        }
    }


    JPanel buildShelvesTab() {
        JPanel p = panel(new BorderLayout(10, 0), PANEL);
        p.setBorder(pad(12, 12, 12, 12));
        ScrollPanel holder = new ScrollPanel(new WrapLayout(FlowLayout.LEFT, 10, 10));
        holder.setBackground(PANEL);
        shelfCards = holder;
        p.add(scroll(holder), BorderLayout.CENTER);


        JPanel right = panel(null, PANEL);
        right.setLayout(new BoxLayout(right, BoxLayout.Y_AXIS));
        right.setPreferredSize(new Dimension(230, 0));
        shelfInfo = html(" ", 14, TEXT, 210);
        shelfInfo.setAlignmentX(Component.LEFT_ALIGNMENT);
        right.add(shelfInfo);
        right.add(Box.createVerticalStrut(12));
        right.add(sideBtn("buyshelf", "Buy a shelf ($100)", GREEN, e -> buyShelf()));
        right.add(sideBtn("rename", "Rename selected shelf", PANEL2, e -> renameShelf()));
        right.add(Box.createVerticalStrut(8));
        JLabel fl = label("Fill the selected shelf with:", 12, true, MUTED);
        fl.setAlignmentX(Component.LEFT_ALIGNMENT);
        right.add(fl);
        right.add(Box.createVerticalStrut(4));
        foodBox = new JComboBox<>(ITEMS);
        foodBox.setAlignmentX(Component.LEFT_ALIGNMENT);
        foodBox.setMaximumSize(new Dimension(Integer.MAX_VALUE, 30));
        right.add(foodBox);
        right.add(Box.createVerticalStrut(6));
        right.add(sideBtn("fill", "Fill shelf", BLUE, e -> fillShelf()));
        right.add(sideBtn("autostock2", "Auto-stock all shelves", BLUE, e -> shelfAction(Market::autoStock)));
        shelfMsg = html(" ", 13, MUTED, 210);
        shelfMsg.setAlignmentX(Component.LEFT_ALIGNMENT);
        right.add(Box.createVerticalStrut(8));
        right.add(shelfMsg);
        right.add(Box.createVerticalStrut(14));
        JLabel lg = label("Legend", 12, true, MUTED);
        lg.setAlignmentX(Component.LEFT_ALIGNMENT);
        right.add(lg);
        right.add(Box.createVerticalStrut(4));
        JPanel legend = panel(new GridLayout(0, 2, 6, 4), PANEL);
        legend.setAlignmentX(Component.LEFT_ALIGNMENT);
        for (int i = 0; i < ITEMS.length; i++) {
            JLabel l = new JLabel(TAGS[i] + " " + ITEMS[i]);
            l.setFont(new Font("SansSerif", Font.PLAIN, 12));
            l.setForeground(TEXT);
            l.setOpaque(true);
            l.setBackground(ITEM_COLORS[i]);
            l.setForeground(LIGHT_CELL[i] ? DARKTEXT : Color.WHITE);
            l.setBorder(pad(2, 6, 2, 6));
            legend.add(l);
        }
        right.add(legend);
        right.add(Box.createVerticalGlue());
        p.add(right, BorderLayout.EAST);
        return p;
    }


    Btn sideBtn(String key, String text, Color c, ActionListener a) {
        Btn b = button(text, c);
        b.setAlignmentX(Component.LEFT_ALIGNMENT);
        b.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        b.setHorizontalAlignment(SwingConstants.LEFT);
        b.addActionListener(a);
        buttons.put(key, b);
        return b;
    }


    void shelfMessage(String text, Color c) {
        shelfMsg.setText("<html><body style='width:210px'>" + esc(text) + "</body></html>");
        shelfMsg.setForeground(c);
    }


    void buyShelf() {
        if (running) {
            return;
        }
        if (Shelf.numShelves() >= 25) {
            shelfMessage("You already have the maximum amount of shelves (25)!", RED);
            return;
        }
        if (Supermarket.getMoney() <= 100) {
            shelfMessage("A shelf costs $100. Buying it would leave you with $0 and end the game.", RED);
            return;
        }
        String name = (String) JOptionPane.showInputDialog(frame,
                "A shelf costs $100 (plus $10 a day upkeep) and holds 60 items.\nWhat will be the name of your shelf?",
                "Buy a shelf", JOptionPane.QUESTION_MESSAGE, null, null, "Shelf " + (Shelf.numShelves() + 1));
        if (name == null) {
            return;
        }
        name = name.trim().isEmpty() ? "Shelf " + (Shelf.numShelves() + 1) : name.trim();
        int slot = -1;
        for (int i = 0; i < Market.shelves.length; i++) {
            if (Market.shelves[i] == null) {
                slot = i;
                break;
            }
        }
        Supermarket.setMoney(Supermarket.getMoney() - 100);
        Market.shelves[slot] = new Shelf(name);
        selectedShelf = slot;
        shelfMessage("You bought \"" + name + "\" for $100.", GREEN);
        acted();
    }


    void renameShelf() {
        Shelf s = selectedShelf >= 0 ? Market.shelves[selectedShelf] : null;
        if (s == null || running) {
            shelfMessage("Click a shelf first.", AMBER);
            return;
        }
        String name = (String) JOptionPane.showInputDialog(frame, "What would you like to rename \"" + s.getShelfName() + "\" to?",
                "Rename shelf", JOptionPane.QUESTION_MESSAGE, null, null, s.getShelfName());
        if (name != null && !name.trim().isEmpty()) {
            s.setShelfName(name.trim());
            shelfMessage("Shelf renamed to " + name.trim() + ".", GREEN);
            refresh();
        }
    }


    void fillShelf() {
        Shelf s = selectedShelf >= 0 ? Market.shelves[selectedShelf] : null;
        if (s == null || running) {
            shelfMessage("Click a shelf first.", AMBER);
            return;
        }
        int before = Market.numOnShelves();
        s.fillShelf((String) foodBox.getSelectedItem());
        int moved = Market.numOnShelves() - before;
        shelfMessage(moved > 0 ? "Put " + moved + " " + foodBox.getSelectedItem() + " on \"" + s.getShelfName() + "\"."
                : "Nothing moved: no " + foodBox.getSelectedItem() + " in your inventory, or the shelf is full.", moved > 0 ? GREEN : AMBER);
        acted();
    }


    void shelfAction(Runnable action) {
        if (running) {
            return;
        }
        String printed = capture(action);
        shelfMessage(lastLine(printed), TEXT);
        acted();
    }


    // =====================================================================
    //  refresh: puts the game's numbers on the screen
    // =====================================================================
    void refresh() {
        if (frame == null || storeName == null) {
            return;
        }
        if (ZOOM != 1f) {
            applyZoom(frame);        // things created since the last tick (shelf cards, rows ...)
        }
        int money = Supermarket.getMoney();
        int day = Supermarket.getDay();
        int clean = game.getCleanliness();
        dayVal.setText(day == 0 ? "Day 0" : "Day " + day + "  " + game.dayName(day).substring(0, 3));
        fundsVal.setText("$" + money + game.getBonusText());
        fundsVal.setForeground(money < 200 ? RED : GREEN);
        debtVal.setText("$" + Math.abs(game.getDebt()));
        debtVal.setForeground(game.getDebt() < 0 ? AMBER : TEXT);
        cleanVal.setText(String.valueOf(clean));
        cleanBar.setValue(clean);
        cleanBar.setForeground(clean >= 70 ? GREEN : (clean >= 50 ? AMBER : RED));
        cleanVal.setForeground(clean >= 70 ? TEXT : (clean >= 50 ? AMBER : RED));
        cleanBar.setToolTipText(clean < 50 ? "Below 50: only half as many customers come in!" : "Below 50 customers start staying away");
        rivalsVal.setText(game.rivalsBoughtOut() + " / " + game.getRivalCount());
        nextVal.setText(game.dayName(day + 1) + (game.isWeekend(day + 1) ? " (rush)" : ""));
        nextVal.setForeground(game.isWeekend(day + 1) ? AMBER : TEXT);


        int unread = Supermarket.getUnreadMail();
        buttons.get("mail").setText(unread > 0 ? "Mailbox  (" + unread + ")" : "Mailbox");


        // the day in progress
        if (running) {
            int total = out.progTotal;
            dayBar.setMaximum(Math.max(1, total));
            dayBar.setValue(out.progCur);
            dayStatus.setText(total == 0 ? "Opening the doors..." : "Customer " + out.progCur + " of " + total);
            dayStatus.setForeground(GREEN);
        } else if (day > 0) {
            dayBar.setMaximum(1);
            dayBar.setValue(1);
            dayStatus.setText("Day " + day + " is over. Restock and open again when you are ready.");
            dayStatus.setForeground(MUTED);
        }
        specialLbl.setText(out.special.isEmpty() ? " " : "Special: " + out.special);


        // market table
        double[] buy = Inventory.getPrices();
        int[] inv = Inventory.getInventory();
        for (int i = 0; i < ITEMS.length; i++) {
            marketModel.setValueAt(ITEMS[i], i, 0);
            marketModel.setValueAt("$" + trim(buy[i]), i, 1);
            marketModel.setValueAt("$" + game.getPrice(i), i, 2);
            marketModel.setValueAt("$" + trim(buy[i] * 0.8), i, 3);
            marketModel.setValueAt(inv[i], i, 4);
            marketModel.setValueAt(onShelves(i), i, 5);
        }
        int space = 0;
        for (Shelf s : Market.shelves) {
            if (s != null) {
                space += s.getShelve().length * s.getShelve()[0].length;
            }
        }
        marketInfo.setText("Funds $" + money + "     Inventory " + invTotal() + " / " + Inventory.getMaxCapacity()
                + "     On shelves " + Market.numOnShelves() + " / " + space);
        shelfInfo.setText("<html><body style='width:210px'><b>" + Shelf.numShelves() + " shelves</b> (max 25)<br>"
                + Market.numOnShelves() + " / " + space + " spots used<br>Upkeep $" + (Shelf.numShelves() * 10) + " a day<br>"
                + "Inventory " + invTotal() + " / " + Inventory.getMaxCapacity() + "</body></html>");


        // shelf cards
        List<Integer> present = new ArrayList<>();
        for (int i = 0; i < Market.shelves.length; i++) {
            if (Market.shelves[i] != null) {
                present.add(i);
            }
        }
        boolean same = present.size() == cardList.size();
        for (int i = 0; same && i < present.size(); i++) {
            same = cardList.get(i).idx == present.get(i);
        }
        if (!same) {
            shelfCards.removeAll();
            cardList.clear();
            for (int idx : present) {
                ShelfCard c = new ShelfCard(idx);
                cardList.add(c);
                shelfCards.add(c);
            }
            shelfCards.revalidate();
        }
        if (selectedShelf < 0 || Market.shelves[selectedShelf] == null) {
            selectedShelf = present.isEmpty() ? -1 : present.get(0);
        }
        shelfCards.repaint();
    }


    static String trim(double d) {
        return d == Math.floor(d) ? String.valueOf((int) d) : String.format("%.2f", d).replaceAll("0$", "");
    }


    void setButtonsEnabled(boolean on) {
        for (Btn b : buttons.values()) {
            b.setEnabled(on);
        }
        speedBox.setEnabled(on);
    }


    // =====================================================================
    //  actions
    // =====================================================================
    /** after any action: reminder mail, then the same win / game over checks the console loop does */
    void acted() {
        afterAction();
    }


    void afterAction() {
        game.checkWinningCondition();   // prints the win scene when every rival is bought
        game.checkGameOver();           // may offer the emergency loan (a dialog)
        refresh();
        if (!game.isPlaying() && !ended) {
            showEnd();
        }
    }


    void showEnd() {
        ended = true;
        boolean won = game.allRivalsBoughtOut();
        setButtonsEnabled(false);
        buttons.get("quit").setEnabled(true);
        String stats = "Day " + Supermarket.getDay() + "  |  Funds $" + Supermarket.getMoney() + "  |  Rivals bought out "
                + game.rivalsBoughtOut() + "/" + game.getRivalCount();
        note(won ? "YOU WIN!" : "Game Over - You Lost...", won ? GREEN : RED);
        note(stats, MUTED);
        Object[] opt = {"Close the game"};
        JOptionPane.showOptionDialog(frame, html("<h2 style='margin:0 0 8px 0;color:" + (won ? "#3ddc84" : "#ff6b6b") + "'>"
                        + (won ? "YOU WIN!" : "Game Over") + "</h2>"
                        + (won ? "You bought out every rival supermarket in town!" : "You ran out of money and had to close the store.")
                        + "<br><br>" + esc(stats), 15, TEXT, 380),
                won ? "You win!" : "Game over", JOptionPane.DEFAULT_OPTION,
                won ? JOptionPane.INFORMATION_MESSAGE : JOptionPane.ERROR_MESSAGE, null, opt, opt[0]);
        System.exit(0);
    }


    void quit() {
        if (JOptionPane.showConfirmDialog(frame, "Quit the game?", "Quit", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
            System.exit(0);
        }
    }


    void openStore() {
        if (running || ended) {
            return;
        }
        if (Market.numOnShelves() == 0 && JOptionPane.showConfirmDialog(frame,
                "Your shelves are empty, so customers can't buy anything.\nOpen the store anyway?", "Empty shelves",
                JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE) != JOptionPane.YES_OPTION) {
            return;
        }
        running = true;
        setButtonsEnabled(false);
        tabs.setSelectedIndex(0);
        Supermarket.customerPauseMs = speedMs();
        new Thread(() -> {
            try {
                game.openStoreWithInterest();
            } catch (Throwable t) {
                StringWriter sw = new StringWriter();
                t.printStackTrace(new PrintWriter(sw));
                SwingUtilities.invokeLater(() -> note("Something went wrong: " + sw, RED));
            }
            SwingUtilities.invokeLater(() -> {
                running = false;
                out.progCur = out.progTotal;
                setButtonsEnabled(true);
                afterAction();
                if (!ended) {
                    tabs.setSelectedIndex(0);
                }
            });
        }, "store-day").start();
    }


    void findEmployees() {
        if (running) {
            return;
        }
        boolean[] found = new boolean[1];
        capture(() -> found[0] = game.searchForEmployees());
        if (found[0]) {
            note("Check your mailbox to hire them.", MUTED);
        }
        acted();
    }


    // =====================================================================
    //  dialogs
    // =====================================================================
    interface Filler {
        void fill(JPanel root, Runnable rebuild);
    }


    void modal(String title, Filler f) {
        if (running) {
            return;
        }
        JDialog d = new JDialog(frame, title, true);
        JPanel root = panel(null, PANEL);
        root.setLayout(new BoxLayout(root, BoxLayout.Y_AXIS));
        root.setBorder(pad(18, 22, 18, 22));
        Btn close = button("Close", PANEL2);
        close.setAlignmentX(Component.LEFT_ALIGNMENT);
        close.addActionListener(e -> d.dispose());
        Runnable[] rb = new Runnable[1];
        rb[0] = () -> {
            root.removeAll();
            f.fill(root, rb[0]);
            root.add(Box.createVerticalStrut(14));
            root.add(close);
            root.revalidate();
            root.repaint();
            if (ZOOM != 1f) {
                applyZoom(d);
            }
            d.pack();
            refresh();
        };
        d.setContentPane(root);
        rb[0].run();
        d.getRootPane().registerKeyboardAction(e -> d.dispose(), KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0),
                JComponent.WHEN_IN_FOCUSED_WINDOW);
        d.setResizable(false);
        d.setLocationRelativeTo(frame);
        d.setVisible(true);
        // the game's checks after you closed it (win / lose)
        afterAction();
    }


    JPanel row(Component... parts) {
        JPanel r = panel(new BorderLayout(12, 0), PANEL2);
        r.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(LINE), pad(10, 14, 10, 14)));
        r.setAlignmentX(Component.LEFT_ALIGNMENT);
        r.setMaximumSize(new Dimension(Integer.MAX_VALUE, 90));
        if (parts.length > 0) {
            r.add(parts[0], BorderLayout.CENTER);
        }
        if (parts.length > 1) {
            r.add(parts[1], BorderLayout.EAST);
        }
        return r;
    }


    JLabel left(String t, int size, boolean bold, Color c) {
        JLabel l = label(t, size, bold, c);
        l.setAlignmentX(Component.LEFT_ALIGNMENT);
        return l;
    }


    // ---------- employees ----------
    Color effColor(String eff) {
        return eff.equals("High") ? GREEN : eff.equals("Medium") ? AMBER : new Color(0xe0, 0x6c, 0x75);
    }


    String staffLine(Employee e) {
        return "ID " + e.getEmployeeID() + "   |   age " + e.getAge() + "   |   " + e.getExperienceYears() + " yrs experience   |   " + e.getEducationLevel();
    }


    void employeesDialog() {
        modal("Employees", (root, rebuild) -> {
            root.add(left("Your employees", 20, true, AMBER));
            root.add(Box.createVerticalStrut(4));
            int total = game.getEmployeesHired();
            root.add(left(total + " hired  |  wages $" + game.getWageBill() + " a day  |  shelves $" + (Shelf.numShelves() * 10) + " a day", 13, false, MUTED));
            root.add(Box.createVerticalStrut(10));
            String[] jobs = {"Cashier", "Stocker", "Janitor", "Security"};
            String[] heads = {"Cashiers", "Stockers", "Janitors", "Security guards"};
            String[] desc = {
                    "Each cashier lets you serve 10 more customers a day (you serve 15 alone).",
                    "Moves up to 20 items a day from your inventory onto the shelves while shops are open.",
                    "Nightly cleanup: Low +5, Medium +10, High +15. Can stop messes before they happen.",
                    "Calms tantrums and catches shoplifters. Higher effectiveness = better odds."};
            List<Employee> staff = game.getStaffList();
            JPanel list = panel(null, PANEL);
            list.setLayout(new BoxLayout(list, BoxLayout.Y_AXIS));
            for (int i = 0; i < jobs.length; i++) {
                int n = game.getStaff(jobs[i]);
                list.add(left(heads[i] + "  (" + n + ")", 16, true, TEXT));
                list.add(html(desc[i], 12, MUTED, 470));
                list.add(Box.createVerticalStrut(6));
                boolean any = false;
                for (Employee e : staff) {
                    if (!game.jobOfEmployee(e).equals(jobs[i])) {
                        continue;
                    }
                    any = true;
                    JPanel info = panel(new GridLayout(0, 1, 0, 2), PANEL2);
                    info.add(label(e.getFullName() + "   $" + e.getDailyWage() + " a day", 16, true, GREEN));
                    if (e.getEffectiveness() != null) {
                        info.add(label("Effectiveness: " + e.getEffectiveness(), 13, true, effColor(e.getEffectiveness())));
                    }
                    info.add(label(staffLine(e), 12, false, MUTED));
                    Btn fire = button("Fire", new Color(0x7a, 0x33, 0x3a));
                    fire.addActionListener(ev -> {
                        game.fireEmployee(e);
                        rebuild.run();
                    });
                    JPanel r = row(info, fire);
                    list.add(r);
                    list.add(Box.createVerticalStrut(6));
                }
                if (!any) {
                    list.add(left("nobody hired yet", 13, false, MUTED));
                    list.add(Box.createVerticalStrut(6));
                }
                list.add(Box.createVerticalStrut(8));
            }
            JScrollPane sp = scroll(list);
            sp.setAlignmentX(Component.LEFT_ALIGNMENT);
            sp.setBorder(BorderFactory.createEmptyBorder());
            sp.setPreferredSize(new Dimension(560, Math.min(440, list.getPreferredSize().height + 8)));
            root.add(sp);
            root.add(Box.createVerticalStrut(6));
            root.add(left("Need more people? Use \"Find Employees\", then open your Mailbox to hire them.", 12, false, MUTED));
        });
    }


    // ---------- mail ----------
    void mailDialog() {
        Supermarket.markMailRead();
        modal("Mailbox", (root, rebuild) -> {
            root.add(left("Your last 3 messages", 20, true, AMBER));
            root.add(Box.createVerticalStrut(10));
            for (int i = 1; i <= 3; i++) {
                String m = plain(game.getMessage(i)).replaceAll("\\s+", " ");
                String lead = "";
                Matcher bm = Pattern.compile("^(\\[[^\\]]+\\])\\s*(.*)$").matcher(m);
                if (bm.matches()) {
                    lead = "<b style='color:#ff7b7b'>" + esc(bm.group(1)) + "</b> ";
                    m = bm.group(2);
                }
                root.add(row(html(lead + esc(m), 14, TEXT, 420)));
                root.add(Box.createVerticalStrut(8));
            }
            Employee ap = game.getApplicantEmployee();
            if (ap != null) {
                root.add(Box.createVerticalStrut(6));
                JPanel info = panel(new GridLayout(0, 1, 0, 3), PANEL2);
                info.add(label(ap.getFullName() + " wants to be hired as a " + ap.getRole(), 16, true, GREEN));
                if (ap.getEffectiveness() != null) {
                    info.add(label("Effectiveness: " + ap.getEffectiveness(), 13, true, effColor(ap.getEffectiveness())));
                }
                info.add(label("Asks $" + ap.getDailyWage() + " a day   |   age " + ap.getAge() + "   |   " + ap.getExperienceYears() + " yrs experience", 12, false, MUTED));
                info.add(label(ap.getEducationLevel(), 12, false, MUTED));
                info.add(label(ap.getPastJobExperience(), 12, false, MUTED));
                Btn hire = button("Hire " + ap.getFullName() + "  $" + ap.getDailyWage(), GREEN);
                hire.addActionListener(e -> {
                    game.hireApplicant();
                    rebuild.run();
                });
                Btn no = button("No", new Color(0xc0, 0x39, 0x2b));
                no.setFont(no.getFont().deriveFont(Font.BOLD, 11f));
                no.setPreferredSize(new Dimension(60, 26));
                no.addActionListener(e -> {
                    game.declineApplicant();
                    rebuild.run();
                });
                JPanel buttons = panel(new BorderLayout(0, 6), PANEL2);
                buttons.add(hire, BorderLayout.CENTER);
                buttons.add(no, BorderLayout.SOUTH);
                JPanel card = row(info, buttons);
                card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 120));
                root.add(card);
            } else {
                root.add(left("No job application waiting.", 13, false, MUTED));
            }
        });
    }


    // ---------- bank ----------
    void bankDialog() {
        modal("Bank", (root, rebuild) -> {
            root.add(left("Account #" + game.getBankID(), 20, true, AMBER));
            root.add(Box.createVerticalStrut(6));
            root.add(left("Current Funds:  $" + Supermarket.getMoney(), 16, true, GREEN));
            root.add(left("Current Debt:  $" + Math.abs(game.getDebt()), 16, true, game.getDebt() < 0 ? AMBER : TEXT));
            root.add(Box.createVerticalStrut(4));
            root.add(left("You can borrow up to $1000 at a time, but only while you owe less than $500. The bank takes up to $300 a day.", 12, false, MUTED));
            root.add(Box.createVerticalStrut(12));
            JLabel result = left(" ", 13, true, MUTED);
            JTextField payField = field();
            Btn pay = button("Pay debt", AMBER);
            pay.addActionListener(e -> {
                int amt = parse(payField.getText());
                String printed = capture(() -> game.payDebt(amt));
                rebuild.run();
                showResult(root, printed);
            });
            JTextField borrowField = field();
            Btn borrow = button("Borrow", GREEN);
            borrow.addActionListener(e -> {
                int amt = parse(borrowField.getText());
                String printed = capture(() -> game.borrowMoney(amt));
                rebuild.run();
                showResult(root, printed);
            });
            root.add(inputRow("Amount to pay: $", payField, pay));
            root.add(Box.createVerticalStrut(8));
            root.add(inputRow("Amount to borrow: $", borrowField, borrow));
            root.add(Box.createVerticalStrut(10));
            root.add(result);
        });
    }


    void showResult(JPanel root, String printed) {
        JLabel l = left(lastLine(printed), 13, true, AMBER);
        root.add(Box.createVerticalStrut(6));
        root.add(l);
        root.revalidate();
        if (ZOOM != 1f) {
            applyZoom(SwingUtilities.getWindowAncestor(root));
        }
        ((JDialog) SwingUtilities.getWindowAncestor(root)).pack();
    }


    JTextField field() {
        JTextField f = new JTextField(8);
        f.setFont(new Font("SansSerif", Font.PLAIN, 15));
        f.setBackground(PANEL2);
        f.setForeground(TEXT);
        f.setCaretColor(TEXT);
        f.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(LINE), pad(5, 8, 5, 8)));
        return f;
    }


    JPanel inputRow(String caption, JTextField f, Btn b) {
        JPanel r = panel(new FlowLayout(FlowLayout.LEFT, 8, 0), PANEL);
        r.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel l = label(caption, 14, false, TEXT);
        l.setPreferredSize(new Dimension(150, 30));
        r.add(l);
        r.add(f);
        r.add(b);
        return r;
    }


    static int parse(String s) {
        try {
            return Integer.parseInt(s.trim());
        } catch (NumberFormatException e) {
            return -1;
        }
    }


    // ---------- rivals ----------
    void rivalsDialog() {
        modal("Buy out your rivals", (root, rebuild) -> {
            root.add(left("Rival stores", 20, true, AMBER));
            root.add(Box.createVerticalStrut(4));
            root.add(left("Buy all three to win. The first two also pay you extra income every day.", 13, false, MUTED));
            root.add(Box.createVerticalStrut(4));
            root.add(left("Funds: $" + Supermarket.getMoney() + "     Income bonus now: +" + game.getBonusPercent() + "%", 14, true, GREEN));
            root.add(Box.createVerticalStrut(12));
            for (int i = 0; i < game.getRivalCount(); i++) {
                final int idx = i;
                boolean owned = game.isRivalOwned(i);
                JPanel info = panel(new GridLayout(0, 1, 0, 3), PANEL2);
                info.add(label(game.getRivalName(i), 16, true, owned ? GREEN : TEXT));
                info.add(label(owned ? "BOUGHT OUT"
                        : "$" + game.getRivalPrice(i) + (game.getRivalBonus(i) > 0 ? "   |   +" + game.getRivalBonus(i) + "% income every day"
                        : "   |   buying this one wins the game"), 13, false, MUTED));
                Btn b = button(owned ? "Owned" : "Buy out", GREEN);
                b.setEnabled(!owned && Supermarket.getMoney() >= game.getRivalPrice(i));
                b.addActionListener(e -> {
                    boolean last = game.rivalsBoughtOut() + 1 >= game.getRivalCount();
                    if (!last && Supermarket.getMoney() - game.getRivalPrice(idx) <= 0) {
                        JOptionPane.showMessageDialog(frame, "That would leave you with $0 and end the game.", "Careful", JOptionPane.WARNING_MESSAGE);
                        return;
                    }
                    game.buyRival(idx);
                    rebuild.run();
                    if (game.allRivalsBoughtOut()) {
                        ((JDialog) SwingUtilities.getWindowAncestor(root)).dispose();
                    }
                });
                root.add(row(info, b));
                root.add(Box.createVerticalStrut(8));
            }
        });
    }


    // ---------- advertising ----------
    void adDialog() {
        modal("Advertising", (root, rebuild) -> {
            root.add(left("Advertising", 20, true, AMBER));
            root.add(Box.createVerticalStrut(4));
            root.add(html("One ad runs for one day: the next time you open. It brings extra customers (nothing is guaranteed), "
                    + "but extra customers only buy if there is room in your line (cashiers!) and food on the shelves.", 13, MUTED, 440));
            root.add(Box.createVerticalStrut(4));
            root.add(left("Funds: $" + Supermarket.getMoney(), 14, true, GREEN));
            root.add(Box.createVerticalStrut(12));
            int[] quotes = game.getAdQuotes();
            int booked = game.getAdTier();
            if (booked > 0) {
                root.add(row(html("You already booked a <b>" + game.getAdName(booked - 1) + "</b> for your next opening.", 15, GREEN, 420)));
                return;
            }
            for (int t = 0; t < 3; t++) {
                final int choice = t + 1;
                JPanel info = panel(new GridLayout(0, 1, 0, 3), PANEL2);
                info.add(label(game.getAdName(t) + "   $" + quotes[t], 16, true, TEXT));
                info.add(label("+" + game.getAdMin(t) + "% to +" + game.getAdMax(t) + "% customers", 13, false, MUTED));
                Btn b = button("Book", GREEN);
                b.setEnabled(Supermarket.getMoney() > quotes[t]);
                b.addActionListener(e -> {
                    capture(() -> game.bookAd(choice));
                    rebuild.run();
                });
                root.add(row(info, b));
                root.add(Box.createVerticalStrut(8));
            }
            root.add(left("Prices change a little every day.", 12, false, MUTED));
        });
    }
}


