import javax.imageio.ImageIO;
import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseMotionAdapter;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.net.URL;
import java.text.DecimalFormat;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;

/** Customers use Customer.java profiles, visit the displayed store aisles, check out, and leave. */
public class CustomerMovementPanel extends JPanel {
    static final int MAP_WIDTH = 1264;
    static final int MAP_HEIGHT = 667;
    private static final int CELL_SIZE = 16;
    private static final int MAX_CUSTOMERS_ON_SCREEN = 8;
    private static final int GRID_COLUMNS = MAP_WIDTH / CELL_SIZE;
    private static final int GRID_ROWS = MAP_HEIGHT / CELL_SIZE;

    // Collision rectangles were laid over the shelves and fixtures in the latest Store.png.
    private static final Rectangle[] BLOCKED_AREAS = {
            new Rectangle(574, 54, 382, 169),   // refrigerator cabinet
            new Rectangle(1028, 108, 84, 116),  // checkout desk / till
            new Rectangle(70, 338, 394, 278),   // produce stands
            new Rectangle(764, 330, 376, 214)   // grocery aisle shelf
    };

    // Floor the customers may stand on (cell centres must fall inside one of these). Everything else,
    // including the tiled back wall above the aisles, is off limits.
    private static final Rectangle[] WALKABLE_AREAS = {
            new Rectangle(580, 232, 110, 384),  // central corridor running down to the entrance
            new Rectangle(580, 234, 630, 28),   // lane under the fridge, in front of the register
            new Rectangle(580, 425, 612, 191),  // floor of the lower right room
            new Rectangle(470, 486, 110, 62),   // doorway to the produce room
            new Rectangle(1100, 130, 112, 104)  // floor and mat in front of the exit door
    };

    private static final Point ENTRANCE = new Point(645, 610);
    private static final Point CHECKOUT = new Point(1080, 244);
    private static final Point EXIT = new Point(1160, 133);
    private static final Point[] SHOPPING_STOPS = {
            new Point(500, 526),  // produce aisle edge
            new Point(730, 574),  // lower centre aisle
            new Point(730, 250),  // dairy / top aisle
            new Point(1170, 520)  // right-side aisle
    };

    private final List<CustomerSprite> customers = new ArrayList<>();
    private final Random random = new Random();
    private final BufferedImage[][] frames = new BufferedImage[4][6];
    private final Timer timer;
    private boolean spriteSheetLoaded;
    private boolean shopOpen;
    private int dayNumber = 1;
    private int closingTicks;
    private String payPopup = "", tipPopup = "";   // what the last customer paid, shown above the cashier
    private int popupTicks;
    private boolean closing;
    private Runnable afterClose;
    private int completedCustomers;
    private int visitorsEntered;
    private int groupsEntered;
    private int transactions;
    private int itemsPurchased;
    private double totalSales;
    private int customersOverBudget;
    private BufferedImage cashierSprite;
    private BufferedImage stockerSprite;
    private BufferedImage securitySprite;
    private BufferedImage janitorSprite;

    private static class CustomerSprite {
        final Customer profile;
        double x;
        double y;
        final double speed;
        int facingRow = 0;
        int animationTicks;
        int pauseTicks;
        int stage;
        final int shoppingStops;
        int pathIndex;
        boolean carryingBasket;
        boolean checkedOut;
        final Set<Integer> visitedStops = new HashSet<>();
        List<Point> path = Collections.emptyList();

        CustomerSprite(Customer profile, double x, double y, double speed, int shoppingStops) {
            this.profile = profile;
            this.x = x;
            this.y = y;
            this.speed = speed;
            this.shoppingStops = shoppingStops;
            this.carryingBasket = true;
        }
    }

    public static final class DaySummary {
        public final int dayNumber;
        public final int visitors;
        public final int served;
        public final int groups;
        public final int transactions;
        public final int items;
        public final int stillInside;
        public final int overBudget;
        public final double sales;
        public final int wages;

        DaySummary(int dayNumber, int visitors, int served, int groups, int transactions, int items,
                   int stillInside, int overBudget, double sales, int wages) {
            this.dayNumber = dayNumber;
            this.visitors = visitors;
            this.served = served;
            this.groups = groups;
            this.transactions = transactions;
            this.items = items;
            this.stillInside = stillInside;
            this.overBudget = overBudget;
            this.sales = sales;
            this.wages = wages;
        }

        public String toHtml() {
            DecimalFormat money = new DecimalFormat("$#,##0.00");
            double average = transactions == 0 ? 0 : sales / transactions;
            double netAfterWages = sales - wages;
            return "<html><div style='width:390px;'>"
                    + "<h2>End of Day " + dayNumber + " Report</h2>"
                    + "<b>Customer traffic</b><br>"
                    + "Visitors: " + visitors + "<br>"
                    + "Customers served: " + served + "<br>"
                    + "Groups welcomed: " + groups + "<br>"
                    + "Still in the store when closed: " + stillInside + "<br>"
                    + "<hr><b>Sales</b><br>"
                    + "Successful checkouts: " + transactions + "<br>"
                    + "Items purchased: " + items + "<br>"
                    + "Customers over budget: " + overBudget + "<br>"
                    + "Total sales: <b>" + money.format(sales) + "</b><br>"
                    + "Average checkout: " + money.format(average) + "<br>"
                    + "<hr><b>Staff costs</b><br>"
                    + "Estimated daily wages: " + money.format(wages) + "<br>"
                    + "Sales after wages: <b>" + money.format(netAfterWages) + "</b>"
                    + "</div></html>";
        }
    }

    public CustomerMovementPanel() {
        setOpaque(false);
        setFocusable(false);
        loadSpriteSheet();
        cashierSprite = loadImage("art/staff_cashier.png");
        stockerSprite = loadImage("art/staff_stocker.png");
        securitySprite = loadImage("art/staff_security.png");
        janitorSprite = loadImage("art/staff_janitor.png");
        timer = new Timer(30, event -> tick());
        addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent event) {
                showCustomerAt(event.getX(), event.getY());
            }
            @Override public void mouseExited(MouseEvent event) {
                setCursor(Cursor.getDefaultCursor());
            }
        });
        addMouseMotionListener(new MouseMotionAdapter() {
            @Override public void mouseMoved(MouseEvent event) {
                setCursor(customerAt(event.getX(), event.getY()) == null
                        ? Cursor.getDefaultCursor() : Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            }
        });
    }

    /** Customers are added (addCustomer) only while the store is open. */
    public void setShopOpen(boolean open) {
        if (shopOpen == open) return;
        shopOpen = open;
        closing = false;
        if (shopOpen) {
            timer.start();
        } else {
            timer.stop();
        }
        repaint();
    }

    /** A customer from the real day walks in at the entrance and shops with their own profile. */
    public void addCustomer(Customer profile) {
        if (!shopOpen || closing || customers.size() >= MAX_CUSTOMERS_ON_SCREEN) return;   // a full store: this one isn't drawn
        CustomerSprite shopper = new CustomerSprite(profile,
                ENTRANCE.x + random.nextInt(61) - 30, ENTRANCE.y,
                3.15 + random.nextDouble() * 0.975, 2 + random.nextInt(2));
        shopper.pauseTicks = 1;
        customers.add(shopper);
        visitorsEntered++;
    }

    /** Closing time: no new customers; whoever is inside finishes shopping, pays and leaves. whenAllGone runs once the store is empty. */
    public void closeShop(Runnable whenAllGone) {
        closing = true;
        closingTicks = 0;
        afterClose = whenAllGone;
        if (!shopOpen || customers.isEmpty()) finishClosing();
    }

    private void finishClosing() {
        closing = false;
        shopOpen = false;
        timer.stop();
        customers.clear();
        repaint();
        Runnable done = afterClose;
        afterClose = null;
        if (done != null) done.run();
    }

    public boolean isShopOpen() { return shopOpen; }
    int getCustomerCountForTest() { return customers.size(); }
    int getVisitorsForTest() { return visitorsEntered; }

    /** Stops arrivals, closes the doors, and snapshots a report for the player's end-of-day screen. */
    public DaySummary endDay() {
        shopOpen = false;
        timer.stop();
        int stillInside = customers.size();
        DaySummary result = new DaySummary(dayNumber, visitorsEntered, completedCustomers, groupsEntered,
                transactions, itemsPurchased, stillInside, customersOverBudget,
                totalSales, GUI.game == null ? 0 : GUI.game.getWageBill());
        customers.clear();
        dayNumber++;
        visitorsEntered = 0;
        completedCustomers = 0;
        groupsEntered = 0;
        transactions = 0;
        itemsPurchased = 0;
        customersOverBudget = 0;
        totalSales = 0;
        repaint();
        return result;
    }

    private void tick() {
        if (!shopOpen) return;
        if (popupTicks > 0) popupTicks--;
        for (int i = customers.size() - 1; i >= 0; i--) updateCustomer(customers.get(i));
        if (closing && (customers.isEmpty() || ++closingTicks > 2400)) {
            finishClosing();   // everyone left (or, as a safety net, closing has taken about 70 seconds)
            return;
        }
        repaint();
    }

    private void updateCustomer(CustomerSprite customer) {
        if (customer.pauseTicks > 0) {
            customer.pauseTicks--;
            if (customer.pauseTicks == 0) planNextLeg(customer);
            return;
        }
        if (customer.pathIndex >= customer.path.size()) {
            arriveAtDestination(customer);
            return;
        }

        Point next = customer.path.get(customer.pathIndex);
        double dx = next.x - customer.x;
        double dy = next.y - customer.y;
        double distance = Math.hypot(dx, dy);
        if (distance <= customer.speed) {
            customer.x = next.x;
            customer.y = next.y;
            customer.pathIndex++;
        } else if (distance > 0) {
            customer.x += dx / distance * customer.speed;
            customer.y += dy / distance * customer.speed;
        }
        if (Math.abs(dx) > Math.abs(dy)) customer.facingRow = dx < 0 ? 1 : 2;
        else customer.facingRow = dy < 0 ? 3 : 0;
        customer.animationTicks++;
        if (customer.pathIndex >= customer.path.size()) arriveAtDestination(customer);
    }

    private void arriveAtDestination(CustomerSprite customer) {
        if (customer.stage < customer.shoppingStops) {
            customer.stage++;
            customer.pauseTicks = 6 + random.nextInt(12);
        } else if (customer.stage == customer.shoppingStops) {
            completeCheckout(customer);
            customer.stage++;
            customer.pauseTicks = 8;
        } else {
            completedCustomers++;
            customers.remove(customer);
        }
    }

    private void completeCheckout(CustomerSprite shopper) {
        if (shopper.checkedOut) return;
        shopper.checkedOut = true;
        int paid = shopper.profile.getPaid();      // the amount from the real day's sale
        int tip = shopper.profile.getTip();         // only the big spenders leave one
        payPopup = paid > 0 ? "paid $" + paid : "no sale";
        tipPopup = tip > 0 ? "tip +$" + tip : "";
        popupTicks = 70;                            // about 2 seconds; the next customer's payment replaces it
        shopper.carryingBasket = false;
    }

    private void planNextLeg(CustomerSprite customer) {
        Point destination;
        if (customer.stage < customer.shoppingStops) {
            int stopIndex;
            do { stopIndex = random.nextInt(SHOPPING_STOPS.length); }
            while (customer.visitedStops.contains(stopIndex));
            customer.visitedStops.add(stopIndex);
            destination = SHOPPING_STOPS[stopIndex];
        } else if (customer.stage == customer.shoppingStops) {
            destination = CHECKOUT;
        } else {
            destination = EXIT;
        }
        customer.path = findPath(new Point((int)Math.round(customer.x), (int)Math.round(customer.y)), destination);
        customer.pathIndex = 0;
        if (customer.path.isEmpty()) {
            if (customer.stage > customer.shoppingStops) {
                customers.remove(customer);    // already at the exit
            } else {
                customer.stage++;              // can't reach this stop: skip it
                customer.pauseTicks = 6;
            }
        }
    }

    private CustomerSprite customerAt(int componentX, int componentY) {
        if (customers.isEmpty()) return null;
        double sx = getWidth() / (double)MAP_WIDTH;
        double sy = getHeight() / (double)MAP_HEIGHT;
        double mapX = componentX / Math.max(0.0001, sx);
        double mapY = componentY / Math.max(0.0001, sy);
        for (int i = customers.size() - 1; i >= 0; i--) {
            CustomerSprite shopper = customers.get(i);
            Rectangle hit = new Rectangle((int)shopper.x - 56, (int)shopper.y - 126, 112, 132);
            if (hit.contains(mapX, mapY)) return shopper;
        }
        return null;
    }

    private void showCustomerAt(int componentX, int componentY) {
        CustomerSprite selected = customerAt(componentX, componentY);
        if (selected == null) return;
        CustomerSprite shopper = selected;
        {
            Customer c = shopper.profile;
            String html = "<html><div style='width:370px;'>"
                    + "<h2>" + escapeHtml(c.getFullName()) + "</h2>"
                    + "<b>Customer type:</b> " + escapeHtml(c.getCustomerType()) + "<br>"
                    + "<b>Age:</b> " + c.getAge() + "<br>"
                    + "<b>Shopping list:</b> About " + c.getItemDemand() + " items<br>"
                    + "<b>Budget remaining:</b> $" + String.format("%.2f", c.getBudget()) + "<br>"
                    + "<hr><b>Quirk:</b><br>" + escapeHtml(c.getQuirk()) + "<br><br>"
                    + "<b>Customer incident:</b><br>" + escapeHtml(c.getIncident())
                    + "</div></html>";
            JOptionPane.showMessageDialog(this, html, "Customer Profile", JOptionPane.INFORMATION_MESSAGE);
        }
    }

    private static String escapeHtml(String text) {
        if (text == null) return "";
        return text.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }

    private void loadSpriteSheet() {
        BufferedImage sheet = loadImage("art/customer.png");
        if (sheet == null) return;
        int frameWidth = sheet.getWidth() / 6;
        int frameHeight = sheet.getHeight() / 4;
        if (frameWidth <= 0 || frameHeight <= 0) return;
        for (int row = 0; row < 4; row++) {
            for (int column = 0; column < 6; column++) {
                frames[row][column] = sheet.getSubimage(column * frameWidth, row * frameHeight,
                        frameWidth, frameHeight);
            }
        }
        spriteSheetLoaded = true;
    }

    private BufferedImage loadImage(String relativePath) {
        try {
            URL resource = CustomerMovementPanel.class.getResource("/" + relativePath);
            if (resource != null) return ImageIO.read(resource);
            File file = new File(relativePath);
            if (file.isFile()) return ImageIO.read(file);
        } catch (IOException | RuntimeException ignored) { }
        return null;
    }

    /** Grid route finder for the actual customer walkways in the new store picture. */
    private static List<Point> findPath(Point start, Point destination) {
        int startX = clamp(start.x / CELL_SIZE, 0, GRID_COLUMNS - 1);
        int startY = clamp(start.y / CELL_SIZE, 0, GRID_ROWS - 1);
        int goalX = clamp(destination.x / CELL_SIZE, 0, GRID_COLUMNS - 1);
        int goalY = clamp(destination.y / CELL_SIZE, 0, GRID_ROWS - 1);
        Point safeStart = nearestWalkableCell(startX, startY);
        Point safeGoal = nearestWalkableCell(goalX, goalY);
        if (safeStart == null || safeGoal == null) return Collections.emptyList();
        startX = safeStart.x; startY = safeStart.y; goalX = safeGoal.x; goalY = safeGoal.y;

        int[][] parents = new int[GRID_ROWS][GRID_COLUMNS];
        for (int y = 0; y < GRID_ROWS; y++) java.util.Arrays.fill(parents[y], -1);
        ArrayDeque<Point> queue = new ArrayDeque<>();
        queue.add(new Point(startX, startY));
        parents[startY][startX] = startY * GRID_COLUMNS + startX;
        int[] dx = {0, 1, 0, -1};
        int[] dy = {-1, 0, 1, 0};
        while (!queue.isEmpty()) {
            Point current = queue.removeFirst();
            if (current.x == goalX && current.y == goalY) break;
            for (int d = 0; d < 4; d++) {
                int nx = current.x + dx[d], ny = current.y + dy[d];
                if (nx < 0 || nx >= GRID_COLUMNS || ny < 0 || ny >= GRID_ROWS
                        || parents[ny][nx] != -1 || !isWalkable(nx, ny)) continue;
                parents[ny][nx] = current.y * GRID_COLUMNS + current.x;
                queue.addLast(new Point(nx, ny));
            }
        }
        if (parents[goalY][goalX] == -1) return Collections.emptyList();
        List<Point> reversed = new ArrayList<>();
        int cursor = goalY * GRID_COLUMNS + goalX;
        int startKey = startY * GRID_COLUMNS + startX;
        while (cursor != startKey) {
            int x = cursor % GRID_COLUMNS, y = cursor / GRID_COLUMNS;
            reversed.add(new Point(x * CELL_SIZE + CELL_SIZE / 2, y * CELL_SIZE + CELL_SIZE / 2));
            cursor = parents[y][x];
            if (cursor < 0) return Collections.emptyList();
        }
        Collections.reverse(reversed);
        return reversed;
    }

    private static boolean isWalkable(int gridX, int gridY) {
        int x = gridX * CELL_SIZE + CELL_SIZE / 2;
        int y = gridY * CELL_SIZE + CELL_SIZE / 2;
        boolean onFloor = false;
        for (Rectangle floor : WALKABLE_AREAS) {
            if (floor.contains(x, y)) { onFloor = true; break; }
        }
        if (!onFloor) return false;
        for (Rectangle blocked : BLOCKED_AREAS) if (blocked.contains(x, y)) return false;
        return true;
    }

    private static Point nearestWalkableCell(int startX, int startY) {
        if (isWalkable(startX, startY)) return new Point(startX, startY);
        for (int radius = 1; radius < Math.max(GRID_COLUMNS, GRID_ROWS); radius++) {
            for (int y = Math.max(0, startY - radius); y <= Math.min(GRID_ROWS - 1, startY + radius); y++) {
                for (int x = Math.max(0, startX - radius); x <= Math.min(GRID_COLUMNS - 1, startX + radius); x++) {
                    if (Math.abs(x - startX) + Math.abs(y - startY) == radius && isWalkable(x, y))
                        return new Point(x, y);
                }
            }
        }
        return null;
    }

    static List<Point> findPathForTest(Point start, Point destination) { return findPath(start, destination); }
    static boolean allRoutesReachableForTest() {
        for (Point stop : SHOPPING_STOPS) if (findPath(ENTRANCE, stop).isEmpty()) return false;
        return !findPath(ENTRANCE, CHECKOUT).isEmpty()
                && !findPath(CHECKOUT, EXIT).isEmpty();
    }
    private static int clamp(int value, int min, int max) { return Math.max(min, Math.min(max, value)); }

    @Override protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        Graphics2D g = (Graphics2D)graphics.create();
        g.scale(getWidth() / (double)MAP_WIDTH, getHeight() / (double)MAP_HEIGHT);
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
        paintStoreStaff(g);
        if (shopOpen) {
            customers.sort((p, q) -> Double.compare(p.y, q.y));
            for (CustomerSprite customer : customers) paintCustomer(g, customer);
            if (popupTicks > 0) {   // last checkout, above the cashier and on top of everything
                drawTag(g, payPopup, 1064, 74,
                        payPopup.startsWith("paid") ? new Color(30, 120, 55, 240) : new Color(150, 50, 40, 240), 13);
                if (!tipPopup.isEmpty()) {
                    drawTag(g, tipPopup, 1064, 51, new Color(176, 125, 20, 245), 13);
                }
            }
        }
        g.dispose();
    }

    /** Draws the cashier and every hired role on the actual store floor. */
    private void paintStoreStaff(Graphics2D g) {
        List<Employee> staff = GUI.game == null
                ? Collections.emptyList() : GUI.game.getStaffList();
        boolean cashierFound = false;
        int cashiers = 0, stockers = 0, guards = 0, janitors = 0;

        // The cashier always has a station at the register, even before a hire.
        // Extra cashiers line up to the left of the register, four to a row.
        for (Employee employee : staff) {
            String role = employee.getRole() == null ? "" : employee.getRole().toLowerCase();
            if (role.contains("cashier")) {
                int x = 1064 - (cashiers % 4) * 78;
                int y = 252 + (cashiers / 4) * 8;
                paintStaffSprite(g, cashierSprite, employee.getFullName(), "CASHIER", x, y);
                cashierFound = true;
                cashiers++;
            }
        }
        if (!cashierFound) {
            paintStaffSprite(g, cashierSprite, "CASHIER", "REGISTER", 1064, 252);
        }

        // Other employees stand in sensible open walkways, not on top of the shelves.
        for (Employee employee : staff) {
            String role = employee.getRole() == null ? "" : employee.getRole().toLowerCase();
            if (role.contains("cashier")) continue;
            if (role.contains("stock")) {
                int x = 718 + (stockers % 2) * 78;
                int y = 594 + (stockers / 2) * 8;
                paintStaffSprite(g, stockerSprite, employee.getFullName(), "STOCKER", x, y);
                stockers++;
            } else if (role.contains("security")) {
                int x = 1200 - (guards % 2) * 76;
                int y = 244 + (guards / 2) * 8;
                paintStaffSprite(g, securitySprite, employee.getFullName(), "SECURITY", x, y);
                guards++;
            } else if (role.contains("janitor") || role.contains("clean")) {
                int x = 494 + (janitors % 2) * 76;
                int y = 594 + (janitors / 2) * 8;
                paintStaffSprite(g, janitorSprite, employee.getFullName(), "JANITOR", x, y);
                janitors++;
            }
        }
    }

    private void paintStaffSprite(Graphics2D g, BufferedImage sprite, String name,
                                  String roleLabel, int centerX, int feetY) {
        int maxWidth = 78;
        int maxHeight = 132;
        int top = feetY - maxHeight;
        if (sprite != null) {
            double scale = Math.min(maxWidth / (double) sprite.getWidth(),
                    maxHeight / (double) sprite.getHeight());
            int dw = Math.max(1, (int) Math.round(sprite.getWidth() * scale));
            int dh = Math.max(1, (int) Math.round(sprite.getHeight() * scale));
            g.drawImage(sprite, centerX - dw / 2, feetY - dh, dw, dh, this);
            top = feetY - dh;
        }
        drawNameTag(g, name == null || name.trim().isEmpty() ? roleLabel : name.trim(), centerX, top - 22);
    }

    /** Small dark label with white text, used above customers and employees. */
    private static void drawNameTag(Graphics2D g, String text, int centerX, int y) {
        drawTag(g, text, centerX, y, new Color(18, 24, 31, 210));
    }

    private static void drawTag(Graphics2D g, String text, int centerX, int y, Color background) {
        drawTag(g, text, centerX, y, background, 10);
    }

    private static void drawTag(Graphics2D g, String text, int centerX, int y, Color background, int fontSize) {
        if (text.length() > 16) text = text.substring(0, 15) + "…";
        g.setFont(new Font("SansSerif", Font.BOLD, fontSize));
        int width = g.getFontMetrics().stringWidth(text) + 14;
        g.setColor(background);
        g.fillRoundRect(centerX - width / 2, y, width, fontSize + 7, 8, 8);
        g.setColor(Color.WHITE);
        drawCentered(g, text, centerX, y + fontSize + 2);
    }

    private void paintCustomer(Graphics2D g, CustomerSprite customer) {
        int columnBase = customer.carryingBasket ? 3 : 0;
        int column = customer.pauseTicks > 0 ? columnBase : columnBase + 1 + (customer.animationTicks / 6 % 2);
        int drawWidth = 126;
        int drawHeight = 130;
        int drawX = (int)Math.round(customer.x - drawWidth / 2.0);
        int drawY = (int)Math.round(customer.y - drawHeight + 5);
        if (spriteSheetLoaded && frames[customer.facingRow][column] != null) {
            g.drawImage(frames[customer.facingRow][column], drawX, drawY, drawWidth, drawHeight, this);
        } else {
            // This fallback is only used if a build is missing the customer artwork.
            g.setColor(new Color(0, 0, 0, 70)); g.fillOval(drawX + 24, drawY + 120, 74, 10);
            g.setColor(new Color(236, 180, 112)); g.fillOval(drawX + 36, drawY + 8, 54, 105);
            g.setColor(new Color(35, 44, 59)); g.fillOval(drawX + 52, drawY + 46, 6, 7);
            g.fillOval(drawX + 72, drawY + 46, 6, 7);
        }
        drawNameTag(g, customer.profile.getFullName(), (int)Math.round(customer.x), drawY + 4);
    }

    private static void drawCentered(Graphics2D g, String text, int centerX, int y) {
        g.drawString(text, centerX - g.getFontMetrics().stringWidth(text) / 2, y);
    }

    @Override public void removeNotify() { timer.stop(); super.removeNotify(); }
    @Override public void addNotify() { super.addNotify(); if (shopOpen) timer.start(); }
}
