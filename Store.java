import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;


public class Store extends JFrame implements ActionListener {
   private JButton dairy, foodStuffs, produces, register;
   private CustomerMovementPanel customerOverlay;
   private JButton apple, banana, beef, milk, orange, tomato, bread, eggs, potato, fridgeRemove, fridgeUpgrade,
           foodStuffRemove, foodStuffUpgrade, produceRemove, produceUpgrade, exit;
   private JLabel appleInventory, bananaInventory, beefInventory, milkInventory, orangeInventory, tomatoInventory,
           breadInventory, eggsInventory, potatoInventory;
   private static boolean upgradedFridge = false, upgradedFoodStuff = false, upgradedProduce = false;
   private static ShelfCard fridgeCard1 = new ShelfCard(Market.shelves[0], new Color(192, 223, 255),
           new Color(229, 241, 255), new Color(213, 250, 255), Color.BLUE);

   private static ShelfCard foodStuffCard1 = new ShelfCard(Market.shelves[1], new Color(189, 101, 0, 128),
           new Color(149, 76, 0, 192), new Color(120, 66, 0), Color.BLACK);

   private static ShelfCard produceCard1 = new ShelfCard(Market.shelves[2], new Color(189, 101, 0, 128),
           new Color(149, 76, 0, 192), new Color(120, 66, 0), Color.BLACK);

   private static ShelfCard fridgeCard2, foodStuffCard2, produceCard2;   // created when the second shelf is bought
   private JScrollPane shelfPane;
   private static boolean fridgeVisible = false, foodStuffVisible = false, produceVisible = false;


   private static final String[] FOODS = {"apple", "banana", "beef", "milk", "orange", "tomato", "bread", "eggs", "potato"};
   private static final String[] SYMBOLS = {"\uD83C\uDF4E", "\uD83C\uDF4C", "\uD83E\uDD69",
           "\uD83E\uDD5B", "\uD83C\uDF4A", "\uD83C\uDF45", "\uD83C\uDF5E", "\uD83E\uDD5A", "\uD83E\uDD54"};


   public Store() {
       this.getContentPane().setPreferredSize(new Dimension(1100, 580));
       this.pack();
       this.setLocationRelativeTo(null);
       this.setLayout(null);


       dairy = new JButton();
       dairy.setBounds(495, 51, 330, 144);
       dairy.addActionListener(this);
       dairy.setOpaque(false);
       dairy.setContentAreaFilled(false);
       dairy.setBorderPainted(false);
       addHoverBox(dairy);
       dairy.setFocusPainted(false);
       this.add(dairy);


       foodStuffs = new JButton();
       foodStuffs.setBounds(659, 291, 331, 170);
       foodStuffs.addActionListener(this);
       foodStuffs.setOpaque(false);
       foodStuffs.setContentAreaFilled(false);
       foodStuffs.setBorderPainted(false);
       addHoverBox(foodStuffs);
       foodStuffs.setFocusPainted(false);
       this.add(foodStuffs);


       produces = new JButton();
       produces.setBounds(52, 299, 325, 228);
       produces.addActionListener(this);
       produces.setOpaque(false);
       produces.setContentAreaFilled(false);
       produces.setBorderPainted(false);
       addHoverBox(produces);
       produces.setFocusPainted(false);
       this.add(produces);


       exit = new JButton();
       exit.setBounds(972, 52, 81, 106);
       exit.addActionListener(this);
       exit.setOpaque(false);
       exit.setContentAreaFilled(false);
       exit.setBorderPainted(false);
       addHoverBox(exit);
       exit.setFocusPainted(false);
       this.add(exit);


       register = new JButton();
       register.setBounds(897, 102, 55, 98);
       register.addActionListener(this);
       register.setOpaque(false);
       register.setContentAreaFilled(false);
       register.setBorderPainted(false);
       addHoverBox(register);
       register.setFocusPainted(false);
       this.add(register);


       // Walking customers sit above the artwork but below the buttons, so every hotspot stays clickable.
       customerOverlay = new CustomerMovementPanel();
       customerOverlay.setBounds(0, 0, 1100, 580);
       this.add(customerOverlay);


       JLabel bg = new JLabel(resizeIcon("/Store.png", 1100, 580));
       bg.setBounds(0, 0, 1100, 580);
       this.add(bg);


       this.setDefaultCloseOperation(EXIT_ON_CLOSE);
       GUI.addMoneyDisplay(this);
       JLabel storeName = new JLabel(GUI.getStoreName(), SwingConstants.CENTER);
       storeName.setFont(new Font("SansSerif", Font.BOLD, 16));
       storeName.setForeground(new Color(255, 239, 194));
       storeName.setBackground(new Color(19, 31, 38));
       storeName.setOpaque(true);
       storeName.setBorder(BorderFactory.createLineBorder(new Color(198, 162, 99), 2));
       storeName.setBounds(158, 8, storeName.getPreferredSize().width + 20, 30);
       this.getLayeredPane().add(storeName, JLayeredPane.POPUP_LAYER);
       this.setVisible(true);
   }


   private Store(double b) { // Fridge
       this.setSize(600, 600);
       this.setLocationRelativeTo(null);
       this.setLayout(null);


       fridgeCard().refreshCard();   // the shelf may have changed since this card was last drawn (auto-stock, a day of sales)
       JScrollPane scrollPane = shelfPane = new JScrollPane(fridgeCard());
       scrollPane.setBounds(50, 20, 500, 360);
       scrollPane.setBorder(BorderFactory.createEmptyBorder());
       scrollPane.getVerticalScrollBar().setUnitIncrement(16);



       JLabel text = new JLabel("<html>Stock from Inventory:");
       text.setBounds(40, 390, 300, 30);
       text.setFont(new Font("title", Font.BOLD, 20));
       this.add(text);


       milk = new JButton("Add " + SYMBOLS[3]);
       milk.setBounds(40, 430, 90, 40);
       milk.addActionListener(this);
       this.add(milk);


       milkInventory = new JLabel("<html>In inventory: <font color='orange'>" +
               Inventory.getMilk() + "</font></html>");
       milkInventory.setFont(new Font("lait", Font.PLAIN, 12));
       milkInventory.setBounds(40, 470, 90, 40);
       this.add(milkInventory);


       beef = new JButton("Add " + SYMBOLS[2]);
       beef.setBounds(140, 430, 90, 40);
       beef.addActionListener(this);
       this.add(beef);


       beefInventory = new JLabel("<html>In inventory: <font color='orange'>" +
               Inventory.getBeef() + "</font></html>");
       beefInventory.setFont(new Font("bœuf", Font.PLAIN, 12));
       beefInventory.setBounds(140, 470, 90, 40);
       this.add(beefInventory);


       eggs = new JButton("Add " + SYMBOLS[7]);
       eggs.setBounds(240, 430, 90, 40);
       eggs.addActionListener(this);
       this.add(eggs);


       eggsInventory = new JLabel("<html>In inventory: <font color='orange'>" +
               Inventory.getEggs() + "</font></html>");
       eggsInventory.setFont(new Font("œufs", Font.PLAIN, 12));
       eggsInventory.setBounds(240, 470, 90, 40);
       this.add(eggsInventory);


       fridgeRemove = new JButton("Clear shelf");
       fridgeRemove.setFont(new Font("clear", Font.BOLD, 12));
       fridgeRemove.setBounds(420, 430, 120, 40);
       fridgeRemove.addActionListener(this); // FIXED: Added ActionListener
       this.add(fridgeRemove);


       fridgeUpgrade = new JButton("<html>Upgrade<font color='green'> ($100)</font></html>");
       if (upgradedFridge) {
           fridgeUpgrade.setText("Swap shelves");
       }
       fridgeUpgrade.setFont(new Font("clear", Font.BOLD, 12));
       fridgeUpgrade.setBounds(420, 480, 120, 40);
       fridgeUpgrade.addActionListener(this); // FIXED: Added ActionListener
       this.add(fridgeUpgrade);


       this.add(scrollPane);
       this.setDefaultCloseOperation(DISPOSE_ON_CLOSE);
       this.setVisible(true);
       GUI.bringToFront(this);
   }


   private Store(int a, int b) { // FoodStuffs
       this.setSize(600, 600);
       this.setLocationRelativeTo(null);
       this.setLayout(null);


       foodStuffCard().refreshCard();   // the shelf may have changed since this card was last drawn (auto-stock, a day of sales)
       JScrollPane scrollPane = shelfPane = new JScrollPane(foodStuffCard());
       scrollPane.setBounds(125, 20, 350, 360);
       scrollPane.setBorder(BorderFactory.createEmptyBorder());
       scrollPane.getVerticalScrollBar().setUnitIncrement(16);



       JLabel text = new JLabel("<html>Stock from Inventory:</html>");
       text.setBounds(40, 390, 300, 30);
       text.setFont(new Font("title", Font.BOLD, 20));
       this.add(text);


       bread = new JButton("Add " + SYMBOLS[6]);
       bread.setBounds(40, 430, 90, 40);
       bread.addActionListener(this);
       this.add(bread);


       breadInventory = new JLabel("<html>In inventory: <font color='orange'>" +
               Inventory.getBread() + "</font></html>");
       breadInventory.setFont(new Font("SansSerif", Font.PLAIN, 12));
       breadInventory.setBounds(40, 470, 90, 40);
       this.add(breadInventory);


       potato = new JButton("Add " + SYMBOLS[8]);
       potato.setBounds(140, 430, 90, 40);
       potato.addActionListener(this);
       this.add(potato);


       potatoInventory = new JLabel("<html>In inventory: <font color='orange'>" +
               Inventory.getPotato() + "</font></html>");
       potatoInventory.setFont(new Font("SansSerif", Font.PLAIN, 12));
       potatoInventory.setBounds(140, 470, 90, 40);
       this.add(potatoInventory);


       foodStuffRemove = new JButton("Clear shelf");
       foodStuffRemove.setFont(new Font("clear", Font.BOLD, 12));
       foodStuffRemove.setBounds(420, 430, 120, 40);
       foodStuffRemove.addActionListener(this); // FIXED: Added ActionListener
       this.add(foodStuffRemove);


       foodStuffUpgrade = new JButton("<html>Upgrade<font color='green'> ($100)</font></html>");
       if (upgradedFoodStuff) {
           foodStuffUpgrade.setText("Swap shelves");
       }
       foodStuffUpgrade.setFont(new Font("clear", Font.BOLD, 12));
       foodStuffUpgrade.setBounds(420, 480, 120, 40);
       foodStuffUpgrade.addActionListener(this); // FIXED: Added ActionListener
       this.add(foodStuffUpgrade);


       this.add(scrollPane);


       this.setDefaultCloseOperation(DISPOSE_ON_CLOSE);
       this.setVisible(true);
       GUI.bringToFront(this);
   }


   private Store(char c, int i) { // Produce Shelf
       this.setSize(600, 600);
       this.setLocationRelativeTo(null);
       this.setLayout(null);


       produceCard().refreshCard();   // the shelf may have changed since this card was last drawn (auto-stock, a day of sales)
       JScrollPane scrollPane = shelfPane = new JScrollPane(produceCard());
       scrollPane.setBounds(125, 20, 350, 360);
       scrollPane.setBorder(BorderFactory.createEmptyBorder());
       scrollPane.getVerticalScrollBar().setUnitIncrement(16);



       JLabel text = new JLabel("<html>Stock from Inventory:</html>");
       text.setBounds(40, 390, 300, 30);
       text.setFont(new Font("title", Font.BOLD, 20));
       this.add(text);


       apple = new JButton("Add " + SYMBOLS[0]);
       apple.setBounds(40, 430, 90, 40);
       apple.addActionListener(this);
       this.add(apple);


       appleInventory = new JLabel("<html>In inventory: <font color='orange'>" +
               Inventory.getApple() + "</font></html>");
       appleInventory.setFont(new Font("SansSerif", Font.PLAIN, 12));
       appleInventory.setBounds(40, 470, 90, 40);
       this.add(appleInventory);


       banana = new JButton("Add " + SYMBOLS[1]);
       banana.setBounds(140, 430, 90, 40);
       banana.addActionListener(this);
       this.add(banana);


       bananaInventory = new JLabel("<html>In inventory: <font color='orange'>" +
               Inventory.getBanana() + "</font></html>");
       bananaInventory.setFont(new Font("SansSerif", Font.PLAIN, 12));
       bananaInventory.setBounds(140, 470, 90, 40);
       this.add(bananaInventory);


       orange = new JButton("Add " + SYMBOLS[4]);
       orange.setBounds(240, 430, 90, 40);
       orange.addActionListener(this);
       this.add(orange);


       orangeInventory = new JLabel("<html>In inventory: <font color='orange'>" +
               Inventory.getOrange() + "</font></html>");
       orangeInventory.setFont(new Font("SansSerif", Font.PLAIN, 12));
       orangeInventory.setBounds(240, 470, 90, 40);
       this.add(orangeInventory);


       tomato = new JButton("Add " + SYMBOLS[5]);
       tomato.setBounds(340, 430, 90, 40);
       tomato.addActionListener(this);
       this.add(tomato);


       tomatoInventory = new JLabel("<html>In inventory: <font color='orange'>" +
               Inventory.getTomato() + "</font></html>");
       tomatoInventory.setFont(new Font("SansSerif", Font.PLAIN, 12));
       tomatoInventory.setBounds(340, 470, 90, 40);
       this.add(tomatoInventory);


       produceRemove = new JButton("Clear shelf");
       produceRemove.setFont(new Font("clear", Font.BOLD, 12));
       produceRemove.setBounds(420, 430, 120, 40);
       produceRemove.addActionListener(this);
       this.add(produceRemove);


       produceUpgrade = new JButton("<html>Upgrade<font color='green'> ($100)</font></html>");
       if (upgradedProduce) {
           produceUpgrade.setText("Swap shelves");
       }
       produceUpgrade.setFont(new Font("clear", Font.BOLD, 12));
       produceUpgrade.setBounds(420, 480, 120, 40);
       produceUpgrade.addActionListener(this); // FIXED: Added ActionListener
       this.add(produceUpgrade);


       this.add(scrollPane);


       this.setDefaultCloseOperation(DISPOSE_ON_CLOSE);
       this.setVisible(true);
       GUI.bringToFront(this);
   }


   @Override
   public void actionPerformed(ActionEvent e) {
       if (e.getSource() == register) {
           showRegisterMenu();
       } if (e.getSource() == dairy) {
           new Store(1.0);
       } if (e.getSource() == foodStuffs) {
           new Store(1, 2);
       } if (e.getSource() == exit) {
           this.dispose();
           new GUI();
       } if (e.getSource() == produces) {
           new Store('a', 2);
       } if (e.getSource() == milk) {
           fridgeShelf().fillShelf("milk");
           fridgeCard().refreshCard();
           milkInventory.setText("<html>In inventory:  <font color='orange'>" + Inventory.getMilk() + "</font></html>");
       } if (e.getSource() == beef) {
           fridgeShelf().fillShelf("beef");
           fridgeCard().refreshCard();
           beefInventory.setText("<html>In inventory:  <font color='orange'>" + Inventory.getBeef() + "</font></html>");
       } if (e.getSource() == eggs) {
           fridgeShelf().fillShelf("eggs");
           fridgeCard().refreshCard();
           eggsInventory.setText("<html>In inventory:  <font color='orange'>" + Inventory.getEggs() + "</font></html>");
       } if (e.getSource() == bread) {
           foodStuffShelf().fillShelf("bread");
           foodStuffCard().refreshCard(); // FIXED: Refreshes proper card
           breadInventory.setText("<html>In inventory:  <font color='orange'>" + Inventory.getBread() + "</font></html>");
       } if (e.getSource() == potato) {
           foodStuffShelf().fillShelf("potato");
           foodStuffCard().refreshCard(); // FIXED: Refreshes proper card
           potatoInventory.setText("<html>In inventory:  <font color='orange'>" + Inventory.getPotato() + "</font></html>");
       } if (e.getSource() == apple) {
           produceShelf().fillShelf("apple");
           produceCard().refreshCard(); // FIXED: Refreshes proper card
           appleInventory.setText("<html>In inventory:  <font color='orange'>" + Inventory.getApple() + "</font></html>");
       } if (e.getSource() == banana) {
           produceShelf().fillShelf("banana");
           produceCard().refreshCard(); // FIXED: Refreshes proper card
           bananaInventory.setText("<html>In inventory:  <font color='orange'>" + Inventory.getBanana() + "</font></html>");
       } if (e.getSource() == orange) {
           produceShelf().fillShelf("orange");
           produceCard().refreshCard(); // FIXED: Refreshes proper card
           orangeInventory.setText("<html>In inventory:  <font color='orange'>" + Inventory.getOrange() + "</font></html>");
       } if (e.getSource() == tomato) {
           produceShelf().fillShelf("tomato");
           produceCard().refreshCard(); // FIXED: Refreshes proper card
           tomatoInventory.setText("<html>In inventory:  <font color='orange'>" + Inventory.getTomato() + "</font></html>");
       } if (e.getSource() == fridgeRemove) {
           fridgeShelf().clearShelf();
           fridgeCard().refreshCard();
           refreshInventoryLabels();
       } if (e.getSource() == fridgeUpgrade) {
           if (upgradedFridge) {
               fridgeVisible = !fridgeVisible;
               shelfPane.setViewportView(fridgeCard());
           } else if (Supermarket.getMoney() >= 100) {
               Supermarket.setMoney(Supermarket.getMoney() - 100);
               Market.shelves[3] = new Shelf("Shelf 4");
               fridgeCard2 = new ShelfCard(Market.shelves[3], new Color(192, 223, 255),
                       new Color(229, 241, 255), new Color(213, 250, 255), Color.BLUE);
               upgradedFridge = true;
               fridgeUpgrade.setText("Swap shelves");
           }
       } if (e.getSource() == foodStuffRemove) {
           foodStuffShelf().clearShelf();
           foodStuffCard().refreshCard();
           refreshInventoryLabels();
       } if (e.getSource() == foodStuffUpgrade) {
           if (upgradedFoodStuff) {
               foodStuffVisible = !foodStuffVisible;
               shelfPane.setViewportView(foodStuffCard());
           } else if (Supermarket.getMoney() >= 100) {
               Supermarket.setMoney(Supermarket.getMoney() - 100);
               Market.shelves[4] = new Shelf("Shelf 5");
               foodStuffCard2 = new ShelfCard(Market.shelves[4], new Color(189, 101, 0, 128),
                       new Color(149, 76, 0, 192), new Color(120, 66, 0), Color.BLACK);
               upgradedFoodStuff = true;
               foodStuffUpgrade.setText("Swap shelves");
           }
       } if (e.getSource() == produceRemove) {
           produceShelf().clearShelf();
           produceCard().refreshCard();
           refreshInventoryLabels();
       } if (e.getSource() == produceUpgrade) {
           if (upgradedProduce) {
               produceVisible = !produceVisible;
               shelfPane.setViewportView(produceCard());
           } else if (Supermarket.getMoney() >= 100) {
               Supermarket.setMoney(Supermarket.getMoney() - 100);
               Market.shelves[5] = new Shelf("Shelf 6");
               produceCard2 = new ShelfCard(Market.shelves[5], new Color(189, 101, 0, 128),
                       new Color(149, 76, 0, 192), new Color(120, 66, 0), Color.BLACK);
               upgradedProduce = true;
               produceUpgrade.setText("Swap shelves");
           }
       }
   }


   // Each area has a first shelf (0, 1, 2) and an optional second one (3, 4, 5); "Visible" means the second is showing.
   private static Shelf fridgeShelf() { return Market.shelves[fridgeVisible ? 3 : 0]; }
   private static Shelf foodStuffShelf() { return Market.shelves[foodStuffVisible ? 4 : 1]; }
   private static Shelf produceShelf() { return Market.shelves[produceVisible ? 5 : 2]; }
   private static ShelfCard fridgeCard() { return fridgeVisible ? fridgeCard2 : fridgeCard1; }
   private static ShelfCard foodStuffCard() { return foodStuffVisible ? foodStuffCard2 : foodStuffCard1; }
   private static ShelfCard produceCard() { return produceVisible ? produceCard2 : produceCard1; }


   private void refreshInventoryLabels() {
       JLabel[] labels = {appleInventory, bananaInventory, beefInventory, milkInventory, orangeInventory,
               tomatoInventory, breadInventory, eggsInventory, potatoInventory};
       int[] have = Inventory.getInventory();
       for (int i = 0; i < labels.length; i++) {
           if (labels[i] != null) {
               labels[i].setText("<html>In inventory:  <font color='orange'>" + have[i] + "</font></html>");
           }
       }
   }


   private void showRegisterMenu() {
       JDialog dialog = new JDialog(this, "Cash Register", true);
       JPanel root = new JPanel();
       root.setLayout(new BoxLayout(root, BoxLayout.Y_AXIS));
       root.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));

       JButton openStore = new JButton("OPEN STORE");
       openStore.setFont(new Font("clear", Font.BOLD, 20));
       openStore.setAlignmentX(Component.CENTER_ALIGNMENT);
       openStore.addActionListener(ev -> {
           dialog.dispose();
           openStoreForDay();
       });
       root.add(openStore);
       root.add(Box.createVerticalStrut(15));

       JLabel adHeader = new JLabel("Advertising");
       adHeader.setFont(new Font("clear", Font.BOLD, 20));
       adHeader.setAlignmentX(Component.CENTER_ALIGNMENT);
       root.add(adHeader);
       root.add(new JLabel("Funds: $" + Supermarket.getMoney()));
       root.add(Box.createVerticalStrut(8));

       int booked = GUI.game.getAdTier();
       if (booked > 0) {
           root.add(new JLabel("You already booked a " + GUI.game.getAdName(booked - 1) + " for your next opening."));
       } else {
           int[] quotes = GUI.game.getAdQuotes();
           for (int t = 0; t < 3; t++) {
               final int choice = t + 1;
               JButton book = new JButton(GUI.game.getAdName(t) + "  $" + quotes[t] + "  (+"
                       + GUI.game.getAdMin(t) + "% to +" + GUI.game.getAdMax(t) + "% customers)");
               book.setEnabled(Supermarket.getMoney() > quotes[t]);
               book.setAlignmentX(Component.CENTER_ALIGNMENT);
               book.addActionListener(ev -> {
                   GUI.game.bookAd(choice);
                   dialog.dispose();
                   showRegisterMenu();
               });
               root.add(book);
               root.add(Box.createVerticalStrut(6));
           }
           root.add(new JLabel("<html><center>One ad runs for one day, the next time you open.<br>Prices change a little every day.</center></html>"));
       }

       for (Component part : root.getComponents()) {
           ((JComponent) part).setAlignmentX(Component.CENTER_ALIGNMENT);
       }
       dialog.setContentPane(root);
       dialog.pack();
       dialog.setLocationRelativeTo(this);
       dialog.setVisible(true);
   }


   private void openStoreForDay() {
       if (Market.numOnShelves() == 0 && JOptionPane.showConfirmDialog(this,
               "Your shelves are empty, so customers can't buy anything.\nOpen the store anyway?", "Empty shelves",
               JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE) != JOptionPane.YES_OPTION) {
           return;
       }
       register.setEnabled(false);
       customerOverlay.setShopOpen(true);

       // The day simulation reports to the console; copy that text so it can be shown in the end-of-day report,
       // and ask its yes/no decisions (supplier deals, broken fridge) in a dialog instead of on the console.
       final java.io.PrintStream realOut = System.out;
       final java.io.ByteArrayOutputStream captured = new java.io.ByteArrayOutputStream();
       System.setOut(new java.io.PrintStream(new java.io.OutputStream() {
           @Override public void write(int b) {
               realOut.write(b);
               synchronized (captured) { captured.write(b); }
           }
       }, true));
       GUI.game.inputOverride = () -> {
           String recent = lastLines(captured, 3);
           int[] answer = new int[1];
           try {
               SwingUtilities.invokeAndWait(() -> answer[0] = JOptionPane.showOptionDialog(this,
                       "<html>" + recent.replace("\n", "<br>") + "</html>", "Decision",
                       JOptionPane.DEFAULT_OPTION, JOptionPane.QUESTION_MESSAGE, null,
                       new String[]{"1", "0"}, "0"));
           } catch (Exception ex) {
               return 0;
           }
           return answer[0] == 0 ? 1 : 0;
       };

       GUI.game.customerEntered = shopper -> SwingUtilities.invokeLater(() -> customerOverlay.addCustomer(shopper));

       new Thread(() -> {
           try {
               GUI.game.openStoreWithInterest();
           } finally {
               System.setOut(realOut);
               GUI.game.inputOverride = null;
               GUI.game.customerEntered = null;
               String log;
               synchronized (captured) { log = captured.toString(); }
               // the report appears once the last customers have paid and walked out through the exit
               SwingUtilities.invokeLater(() -> customerOverlay.closeShop(() -> {
                   register.setEnabled(true);
                   Timer pause = new Timer(1500, e -> {   // a moment with the empty store before the report
                       showDayReport(log);
                       GUI.checkGameEnd(this);
                   });
                   pause.setRepeats(false);
                   pause.start();
               }));
           }
       }, "store-day").start();
   }


   private static String lastLines(java.io.ByteArrayOutputStream captured, int count) {
       String text;
       synchronized (captured) { text = captured.toString(); }
       String[] lines = text.replaceAll("\u001B\\[[0-9;]*m", "").split("\n");
       StringBuilder recent = new StringBuilder();
       int found = 0;
       for (int i = lines.length - 1; i >= 0 && found < count; i--) {
           if (lines[i].trim().isEmpty()) continue;
           recent.insert(0, lines[i].trim() + (found == 0 ? "" : "\n"));
           found++;
       }
       return recent.toString();
   }


   /** End-of-day report: the summary the console prints, then the full log of the day underneath. */
   private void showDayReport(String rawLog) {
       String log = rawLog.replaceAll("\u001B\\[[0-9;]*m", "");
       int summaryStart = log.indexOf("--- End of Day");
       String text = summaryStart < 0 ? log
               : log.substring(summaryStart).trim() + "\n\n=============== Full day log ===============\n"
                       + log.substring(0, summaryStart).trim();
       text += "\n\nFunds: $" + Supermarket.getMoney();
       JTextArea area = new JTextArea(text);
       area.setEditable(false);
       area.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
       area.setCaretPosition(0);
       JScrollPane scroll = new JScrollPane(area);
       scroll.setPreferredSize(new Dimension(760, 480));
       JOptionPane.showMessageDialog(this, scroll, "End of Day Summary", JOptionPane.PLAIN_MESSAGE);
   }


   private static void addHoverBox(JButton b) {
       b.setBorder(BorderFactory.createLineBorder(Color.YELLOW, 3));
       b.addMouseListener(new java.awt.event.MouseAdapter() {
           public void mouseEntered(java.awt.event.MouseEvent e) {
               b.setBorderPainted(true);
           }

           public void mouseExited(java.awt.event.MouseEvent e) {
               b.setBorderPainted(false);
           }
       });
   }


   private static ImageIcon resizeIcon(String path, int width, int height) {
       java.net.URL url = GUI.class.getResource(path);
       if (url == null) {
           System.err.println("Image not found on classpath: " + path);
           return null;
       }
       ImageIcon originalIcon = new ImageIcon(url);
       Image scaledImage = originalIcon.getImage().getScaledInstance(width, height, Image.SCALE_SMOOTH);
       return new ImageIcon(scaledImage);
   }
}
