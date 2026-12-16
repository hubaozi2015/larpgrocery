import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;


public class GUI extends JFrame implements ActionListener, KeyListener {
   private JButton store, inventory, office;
   private JButton apple, banana, beef, milk, orange, tomato, bread, eggs, potato;
   private static int cartApple = 0, cartBanana = 0, cartBeef = 0, cartMilk = 0, cartOrange = 0,
           cartTomato = 0, cartBread = 0, cartEggs = 0, cartPotato = 0;
   private JButton computer, TLShelf, TRShelf, BLShelf, BRShelf, buy, exit;
   private JLabel stock, cart, total, cash;
   private static final String[] FOODS = {"apple", "banana", "beef", "milk", "orange", "tomato", "bread", "eggs", "potato"};
   private static final String[] SYMBOLS = {"\uD83C\uDF4E", "\uD83C\uDF4C", "\uD83E\uDD69",
           "\uD83E\uDD5B", "\uD83C\uDF4A", "\uD83C\uDF45", "\uD83C\uDF5E", "\uD83E\uDD5A", "\uD83E\uDD54"};
   static Supermarket game = new Supermarket();
   private static GUI buyWindow, computerWindow;   // reuse the open one instead of stacking copies
   private JLabel computerHeader, computerStatus;
   private JLabel mailText, applicantText, searchInfo, staffSummary;
   private JButton hireApplicantBtn, declineApplicantBtn, searchEmployeeBtn, bankBtn, autoBuyBtn, autoStockBtn;
   private JLabel[] staffLabels = new JLabel[6];
   private JButton[] fireButtons = new JButton[6];
   private JLabel[] rivalLabels = new JLabel[3];
   private JButton[] buyRivalButtons = new JButton[3];


   public GUI() {
       this.setSize(800, 800);
       this.setLocationRelativeTo(null);
       this.setLayout(null);


       store = new JButton();
       store.setBounds(204, 312, 214, 184);
       store.addActionListener(this);
       store.setOpaque(false);
       store.setContentAreaFilled(false);
       store.setBorderPainted(false);
       addHoverBox(store);
       store.setFocusPainted(false);
       store.setFocusable(false);
       this.add(store);


       inventory = new JButton();
       inventory.setBounds(506, 455, 220, 236);
       inventory.addActionListener(this);
       inventory.setOpaque(false);
       inventory.setContentAreaFilled(false);
       inventory.setBorderPainted(false);
       addHoverBox(inventory);
       inventory.setFocusPainted(false);
       inventory.setFocusable(false);
       this.add(inventory);


       office = new JButton();
       office.setBounds(494, 22, 162, 196);
       office.addActionListener(this);
       office.setOpaque(false);
       office.setContentAreaFilled(false);
       office.setBorderPainted(false);
       addHoverBox(office);
       office.setFocusPainted(false);
       office.setFocusable(false);
       this.add(office);


       JLabel bg = new JLabel(resizeIcon("/StartBG.png", 800, 800));
       bg.setBounds(0, 0, 800, 800);
       this.add(bg);


       this.setDefaultCloseOperation(EXIT_ON_CLOSE);
       addMoneyDisplay(this);
       this.setVisible(true);


       // Force frame focus for cheats
       this.setFocusable(true);
       this.requestFocusInWindow();
   }


   private GUI(char a) { // Inventory
       this.setSize(800, 800);
       this.setLocationRelativeTo(null);
       this.setLayout(null);


       TLShelf = new JButton();
       TLShelf.setBounds(99, 163, 267, 218);
       TLShelf.addActionListener(this);
       TLShelf.setOpaque(false);
       TLShelf.setContentAreaFilled(false);
       TLShelf.setBorderPainted(false);
       addHoverBox(TLShelf);
       TLShelf.setFocusPainted(false);
       TLShelf.setFocusable(false);
       this.add(TLShelf);


       TRShelf = new JButton();
       TRShelf.setBounds(434, 163, 274, 218);
       TRShelf.addActionListener(this);
       TRShelf.setOpaque(false);
       TRShelf.setContentAreaFilled(false);
       TRShelf.setBorderPainted(false);
       addHoverBox(TRShelf);
       TRShelf.setFocusPainted(false);
       TRShelf.setFocusable(false);
       this.add(TRShelf);


       BLShelf = new JButton();
       BLShelf.setBounds(94, 397, 272, 203);
       BLShelf.addActionListener(this);
       BLShelf.setOpaque(false);
       BLShelf.setContentAreaFilled(false);
       BLShelf.setBorderPainted(false);
       addHoverBox(BLShelf);
       BLShelf.setFocusPainted(false);
       BLShelf.setFocusable(false);
       this.add(BLShelf);


       BRShelf = new JButton();
       BRShelf.setBounds(435, 397, 184, 203);
       BRShelf.addActionListener(this);
       BRShelf.setOpaque(false);
       BRShelf.setContentAreaFilled(false);
       BRShelf.setBorderPainted(false);
       addHoverBox(BRShelf);
       BRShelf.setFocusPainted(false);
       BRShelf.setFocusable(false);
       this.add(BRShelf);


       exit = new JButton();
       exit.setBounds(340, 684, 120, 116);
       exit.addActionListener(this);
       exit.setOpaque(false);
       exit.setContentAreaFilled(false);
       exit.setBorderPainted(false);
       addHoverBox(exit);
       exit.setFocusPainted(false);
       exit.setFocusable(false);
       this.add(exit);


       JLabel bg = new JLabel(resizeIcon("/Warehouse.jpeg", 800, 800));
       bg.setBounds(0, 0, 800, 800);
       this.add(bg);


       this.setDefaultCloseOperation(EXIT_ON_CLOSE);
       addMoneyDisplay(this);
       this.setVisible(true);
       this.setFocusable(true);
       this.requestFocusInWindow();
   }


   private GUI(int i) { // Inventory to buy
       this.setSize(800, 800);
       this.setLocationRelativeTo(null);
       this.setLayout(null);
       this.getContentPane().setBackground(new Color(50, 60, 70));


       JLabel inventory = new JLabel("<html>Current Stock:");
       inventory.setFont(new Font("SansSerif", Font.BOLD, 30));
       inventory.setForeground(Color.WHITE); // Make text visible on dark background
       inventory.setBounds(40, 30, 300, 40);
       this.add(inventory);


       stock = new JLabel(stockText());
       stock.setFont(new Font("SansSerif", Font.BOLD, 18));
       stock.setForeground(Color.WHITE);
       stock.setBounds(40, 80, 300, 450);
       this.add(stock);


       JLabel funds = new JLabel("Current Funds:");
       funds.setFont(new Font("SansSerif", Font.BOLD, 30));
       funds.setForeground(Color.WHITE);
       funds.setBounds(40, 580, 300, 40);
       this.add(funds);


       cash = new JLabel("<html><font color='green'>$" + Supermarket.getMoney() + "</font></html>");
       cash.setBounds(40, 630, 300, 40);
       cash.setFont(new Font("SansSerif", Font.BOLD, 28));
       this.add(cash);


       JPanel line = new JPanel();
       line.setBounds(399, 30, 2, 700);
       line.setBackground(new Color(150, 150, 150));
       this.add(line);


       JLabel header = new JLabel("<html>Purchasing Counter");
       header.setBounds(430, 30, 320, 40);
       header.setFont(new Font("SansSerif", Font.BOLD, 30));
       header.setForeground(Color.WHITE);
       this.add(header);


       JPanel buttonPanel = new JPanel();
       buttonPanel.setLayout(new GridLayout(0, 1, 0, 6));


       apple = new JButton("Buy Apples " + SYMBOLS[0]);
       apple.addActionListener(this);
       apple.setFont(new Font("SansSerif", Font.BOLD, 18));
       apple.setPreferredSize(new Dimension(280, 60));
       apple.setFocusable(false);
       buttonPanel.add(apple);


       banana = new JButton("Buy Bananas " + SYMBOLS[1]);
       banana.addActionListener(this);
       banana.setFont(new Font("SansSerif", Font.BOLD, 18));
       banana.setPreferredSize(new Dimension(280, 60));
       banana.setFocusable(false);
       buttonPanel.add(banana);


       beef = new JButton("Buy Beef " + SYMBOLS[2]);
       beef.addActionListener(this);
       beef.setFont(new Font("SansSerif", Font.BOLD, 18));
       beef.setPreferredSize(new Dimension(280, 60));
       beef.setFocusable(false);
       buttonPanel.add(beef);


       milk = new JButton("Buy Milk " + SYMBOLS[3]);
       milk.addActionListener(this);
       milk.setFont(new Font("SansSerif", Font.BOLD, 18));
       milk.setPreferredSize(new Dimension(280, 60));
       milk.setFocusable(false);
       buttonPanel.add(milk);


       orange = new JButton("Buy Oranges " + SYMBOLS[4]);
       orange.addActionListener(this);
       orange.setFont(new Font("SansSerif", Font.BOLD, 18));
       orange.setPreferredSize(new Dimension(280, 60));
       orange.setFocusable(false);
       buttonPanel.add(orange);


       tomato = new JButton("Buy Tomatoes " + SYMBOLS[5]);
       tomato.addActionListener(this);
       tomato.setFont(new Font("SansSerif", Font.BOLD, 18));
       tomato.setPreferredSize(new Dimension(280, 60));
       tomato.setFocusable(false);
       buttonPanel.add(tomato);


       bread = new JButton("Buy Bread " + SYMBOLS[6]);
       bread.addActionListener(this);
       bread.setFont(new Font("SansSerif", Font.BOLD, 18));
       bread.setPreferredSize(new Dimension(280, 60));
       bread.setFocusable(false);
       buttonPanel.add(bread);


       eggs = new JButton("Buy Eggs " + SYMBOLS[7]);
       eggs.addActionListener(this);
       eggs.setFont(new Font("SansSerif", Font.BOLD, 18));
       eggs.setPreferredSize(new Dimension(280, 60));
       eggs.setFocusable(false);
       buttonPanel.add(eggs);


       potato = new JButton("Buy Potatoes " + SYMBOLS[8]);
       potato.addActionListener(this);
       potato.setFont(new Font("SansSerif", Font.BOLD, 18));
       potato.setPreferredSize(new Dimension(280, 60));
       potato.setFocusable(false);
       buttonPanel.add(potato);


       JScrollPane FoodOptions = new JScrollPane(buttonPanel);
       FoodOptions.setBounds(430, 90, 320, 260);
       FoodOptions.setBorder(BorderFactory.createLineBorder(Color.BLACK, 2));
       this.add(FoodOptions);


       cart = new JLabel(getCart());
       cart.setBounds(430, 370, 320, 200);
       cart.setFont(new Font("SansSerif", Font.BOLD, 18));
       cart.setForeground(Color.WHITE);
       this.add(cart);


       total = new JLabel("<html>Total: <font color='green'>$" + getPrice() + "</font></html>");
       total.setFont(new Font("SansSerif", Font.BOLD, 28));
       total.setForeground(Color.WHITE);
       total.setBounds(430, 580, 320, 40);
       this.add(total);


       buy = new JButton("Buy");
       buy.addActionListener(this);
       buy.setFont(new Font("SansSerif", Font.BOLD, 24));
       buy.setBounds(430, 640, 140, 60);
       buy.setFocusable(false);
       this.add(buy);


       exit = new JButton("Exit");
       exit.addActionListener(this);
       exit.setFont(new Font("SansSerif", Font.BOLD, 24));
       exit.setBounds(610, 640, 140, 60);
       exit.setFocusable(false);
       this.add(exit);


       autoBuyBtn = new JButton("Auto-buy 5 of each");
       autoBuyBtn.addActionListener(this);
       autoBuyBtn.setBounds(430, 710, 140, 40);
       autoBuyBtn.setFocusable(false);
       this.add(autoBuyBtn);


       autoStockBtn = new JButton("Auto-stock shelves");
       autoStockBtn.addActionListener(this);
       autoStockBtn.setBounds(610, 710, 140, 40);
       autoStockBtn.setFocusable(false);
       this.add(autoStockBtn);


       this.setDefaultCloseOperation(DISPOSE_ON_CLOSE);
       this.setVisible(true);
       bringToFront(this);
       this.setFocusable(true);
       this.requestFocusInWindow();
   }


   private GUI(boolean b) { // Office
       this.setSize(800, 800);
       this.setLocationRelativeTo(null);
       this.setLayout(null);


       computer = new JButton();
       computer.setBounds(364, 175, 88, 217);
       computer.addActionListener(this);
       computer.setOpaque(false);
       computer.setContentAreaFilled(false);
       computer.setBorderPainted(false);
       addHoverBox(computer);
       computer.setFocusPainted(false);
       computer.setFocusable(false);
       this.add(computer);


       exit = new JButton();
       exit.setBounds(704, 230, 71, 385);
       exit.addActionListener(this);
       exit.setOpaque(false);
       exit.setContentAreaFilled(false);
       exit.setBorderPainted(false);
       addHoverBox(exit);
       exit.setFocusPainted(false);
       exit.setFocusable(false);
       this.add(exit);


       JLabel bg = new JLabel(resizeIcon("/Office.jpeg", 800, 800));
       bg.setBounds(0, 0, 800, 800);
       this.add(bg);


       this.setDefaultCloseOperation(EXIT_ON_CLOSE);
       addMoneyDisplay(this);
       this.setVisible(true);


       this.setFocusable(true);
       this.requestFocusInWindow();
   }


   private GUI(double d) {
       this.setSize(800, 800);
       this.setLocationRelativeTo(null);
       this.setLayout(null);


       Supermarket.markMailRead();
       computerHeader = new JLabel();
       computerHeader.setFont(new Font("SansSerif", Font.BOLD, 14));
       computerHeader.setBounds(20, 10, 760, 25);
       this.add(computerHeader);

       bankBtn = new JButton("Bank");
       bankBtn.setBounds(680, 8, 100, 28);
       bankBtn.addActionListener(this);
       bankBtn.setFocusable(false);
       this.add(bankBtn);


       computerStatus = new JLabel("Welcome to the store computer.");
       computerStatus.setFont(new Font("SansSerif", Font.ITALIC, 13));
       computerStatus.setBounds(20, 35, 760, 20);
       this.add(computerStatus);


       JPanel mailBoxPanel = new JPanel();
       mailBoxPanel.setLayout(null);
       mailBoxPanel.setBounds(20, 65, 370, 335);
       mailBoxPanel.setBackground(new Color(230, 240, 255));
       this.add(mailBoxPanel);


       JLabel mailTitle = new JLabel("MailBox");
       mailTitle.setFont(new Font("SansSerif", Font.BOLD, 16));
       mailTitle.setBounds(10, 10, 200, 25);
       mailBoxPanel.add(mailTitle);


       mailText = new JLabel();
       mailText.setFont(new Font("SansSerif", Font.PLAIN, 12));
       mailText.setBounds(10, 40, 350, 175);
       mailBoxPanel.add(mailText);


       applicantText = new JLabel();
       applicantText.setFont(new Font("SansSerif", Font.BOLD, 12));
       applicantText.setBounds(10, 220, 350, 45);
       mailBoxPanel.add(applicantText);


       hireApplicantBtn = new JButton("Hire");
       hireApplicantBtn.setBounds(10, 275, 165, 40);
       hireApplicantBtn.addActionListener(this);
       hireApplicantBtn.setFocusable(false);
       mailBoxPanel.add(hireApplicantBtn);


       declineApplicantBtn = new JButton("Decline");
       declineApplicantBtn.setBounds(190, 275, 165, 40);
       declineApplicantBtn.addActionListener(this);
       declineApplicantBtn.setFocusable(false);
       mailBoxPanel.add(declineApplicantBtn);


       JPanel searchPanel = new JPanel();
       searchPanel.setLayout(null);
       searchPanel.setBounds(410, 65, 370, 335);
       searchPanel.setBackground(new Color(235, 250, 235));
       this.add(searchPanel);


       JLabel searchTitle = new JLabel("Search for New Employees");
       searchTitle.setFont(new Font("SansSerif", Font.BOLD, 16));
       searchTitle.setBounds(10, 10, 250, 25);
       searchPanel.add(searchTitle);


       searchEmployeeBtn = new JButton("Search for Employee");
       searchEmployeeBtn.setFont(new Font("SansSerif", Font.BOLD, 13));
       searchEmployeeBtn.setBounds(10, 45, 350, 40);
       searchEmployeeBtn.addActionListener(this);
       searchEmployeeBtn.setFocusable(false);
       searchPanel.add(searchEmployeeBtn);


       searchInfo = new JLabel();
       searchInfo.setFont(new Font("SansSerif", Font.PLAIN, 12));
       searchInfo.setBounds(10, 95, 350, 220);
       searchPanel.add(searchInfo);


       JPanel staffPanel = new JPanel();
       staffPanel.setLayout(null);
       staffPanel.setBounds(20, 415, 370, 335);
       staffPanel.setBackground(new Color(255, 245, 230));
       this.add(staffPanel);


       JLabel staffTitle = new JLabel("Employee Management");
       staffTitle.setFont(new Font("SansSerif", Font.BOLD, 16));
       staffTitle.setBounds(10, 10, 250, 25);
       staffPanel.add(staffTitle);


       staffSummary = new JLabel();
       staffSummary.setFont(new Font("SansSerif", Font.PLAIN, 12));
       staffSummary.setBounds(10, 35, 350, 35);
       staffPanel.add(staffSummary);


       for (int i = 0; i < staffLabels.length; i++) {
           staffLabels[i] = new JLabel();
           staffLabels[i].setFont(new Font("SansSerif", Font.PLAIN, 12));
           staffLabels[i].setBounds(10, 80 + (i * 40), 265, 30);
           staffPanel.add(staffLabels[i]);


           fireButtons[i] = new JButton("Fire");
           fireButtons[i].setBounds(285, 80 + (i * 40), 75, 30);
           fireButtons[i].addActionListener(this);
           fireButtons[i].setFocusable(false);
           staffPanel.add(fireButtons[i]);
       }


       JPanel rivalsPanel = new JPanel();
       rivalsPanel.setLayout(null);
       rivalsPanel.setBounds(410, 415, 370, 335);
       rivalsPanel.setBackground(new Color(255, 235, 235));
       this.add(rivalsPanel);


       JLabel rivalsTitle = new JLabel("Buy Out a Rival Store");
       rivalsTitle.setFont(new Font("SansSerif", Font.BOLD, 16));
       rivalsTitle.setBounds(10, 10, 250, 25);
       rivalsPanel.add(rivalsTitle);


       for (int i = 0; i < 3; i++) {
           rivalLabels[i] = new JLabel();
           rivalLabels[i].setFont(new Font("SansSerif", Font.PLAIN, 12));
           rivalLabels[i].setBounds(10, 55 + (i * 90), 235, 65);
           rivalsPanel.add(rivalLabels[i]);


           buyRivalButtons[i] = new JButton("Buy Out");
           buyRivalButtons[i].setBounds(255, 65 + (i * 90), 105, 40);
           buyRivalButtons[i].addActionListener(this);
           buyRivalButtons[i].setFocusable(false);
           rivalsPanel.add(buyRivalButtons[i]);
       }


       refreshComputer();


       this.setDefaultCloseOperation(DISPOSE_ON_CLOSE);
       this.setVisible(true);
       bringToFront(this);


       this.setFocusable(true);
       this.requestFocusInWindow();
   }


   @Override
   public void actionPerformed(ActionEvent e) {
       if (e.getSource() == store) {
           this.dispose();
           new Store();
       } if (e.getSource() == inventory) {
           this.dispose();
           new GUI('a');
       } if (e.getSource() == office) {
           this.dispose();
           new GUI(true);
       } if (e.getSource() == computer) {
           if (computerWindow == null || !computerWindow.isDisplayable()) {
               computerWindow = new GUI(1.0);
           }
           bringToFront(computerWindow);
       } if (e.getSource() == TLShelf || e.getSource() == TRShelf || e.getSource() == BLShelf ||
               e.getSource() == BRShelf) {
           if (buyWindow == null || !buyWindow.isDisplayable()) {
               buyWindow = new GUI(1);
           }
           bringToFront(buyWindow);
       } if (e.getSource() == apple) {
           cartApple++;
           cart.setText(getCart());
           total.setText("<html>Total: <font color='green'>" + "$" + getPrice() + "</font>");
       } if (e.getSource() == banana) {
           cartBanana++;
           cart.setText(getCart());
           total.setText("<html>Total: <font color='green'>" + "$" + getPrice() + "</font>");
       } if (e.getSource() == beef) {
           cartBeef++;
           cart.setText(getCart());
           total.setText("<html>Total: <font color='green'>" + "$" + getPrice() + "</font>");
       } if (e.getSource() == milk) {
           cartMilk++;
           cart.setText(getCart());
           total.setText("<html>Total: <font color='green'>" + "$" + getPrice() + "</font>");
       } if (e.getSource() == orange) {
           cartOrange++;
           cart.setText(getCart());
           total.setText("<html>Total: <font color='green'>" + "$" + getPrice() + "</font>");
       } if (e.getSource() == tomato) {
           cartTomato++;
           cart.setText(getCart());
           total.setText("<html>Total: <font color='green'>" + "$" + getPrice() + "</font>");
       } if (e.getSource() == bread) {
           cartBread++;
           cart.setText(getCart());
           total.setText("<html>Total: <font color='green'>" + "$" + getPrice() + "</font>");
       } if (e.getSource() == eggs) {
           cartEggs++;
           cart.setText(getCart());
           total.setText("<html>Total: <font color='green'>" + "$" + getPrice() + "</font>");
       } if (e.getSource() == potato) {
           cartPotato++;
           cart.setText(getCart());
           total.setText("<html>Total: <font color='green'>" + "$" + getPrice() + "</font>");
       } if (e.getSource() == buy) {
           buyCart();
       } if (e.getSource() == exit) {
           this.dispose();
           if (autoBuyBtn == null) {   // the buy window only closes; the warehouse behind it stays open
               new GUI();
           }
       } if (e.getSource() == autoBuyBtn) {
           Market.autoBuy();
           refreshBuyWindow();
       } if (e.getSource() == autoStockBtn) {
           Market.autoStock();
           refreshBuyWindow();
       } if (e.getSource() == hireApplicantBtn) {
           Employee hired = game.getApplicantEmployee();
           if (game.hireApplicant()) {
               JOptionPane.showMessageDialog(this, "You hired " + hired.getFullName() + " as a " + hired.getRole() + "!");
           }
           refreshComputer();
       } if (e.getSource() == declineApplicantBtn) {
           game.declineApplicant();
           refreshComputer();
       } if (e.getSource() == searchEmployeeBtn) {
           if (!game.searchForEmployees()) {
               JOptionPane.showMessageDialog(this, "You have used all three employee searches for today. Try again tomorrow.");
           }
           refreshComputer();
       } if (e.getSource() == bankBtn) {
           showBank();
           refreshComputer();
       }
       for (int i = 0; i < fireButtons.length; i++) {
           if (e.getSource() == fireButtons[i]) {
               java.util.List<Employee> team = game.getStaffList();
               if (i < team.size() && JOptionPane.showConfirmDialog(this,
                       "Fire " + team.get(i).getFullName() + "?", "Fire employee", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
                   game.fireEmployee(team.get(i));
               }
               refreshComputer();
           }
       }
       for (int i = 0; i < buyRivalButtons.length; i++) {
           if (e.getSource() == buyRivalButtons[i]) {
               game.buyRival(i);
               refreshComputer();
               checkWin(this);
           }
       }
   }


   private static String getCart() {
       String cartList = "<html>";
       if (cartApple > 0) {
           cartList += "<font color='orange'>" + cartApple + "</font> Apples<br>";
       } if (cartBanana > 0) {
           cartList += "<font color='orange'>" + cartBanana + "</font> Bananas<br>";
       } if (cartBeef > 0) {
           cartList += "<font color='orange'>" + cartBeef + "</font> Beef<br>";
       } if (cartMilk > 0) {
           cartList += "<font color='orange'>" + cartMilk + "</font> Milk<br>";
       } if (cartOrange > 0) {
           cartList += "<font color='orange'>" + cartOrange + "</font> Oranges<br>";
       } if (cartTomato > 0) {
           cartList += "<font color='orange'>" + cartTomato + "</font> Tomatoes<br>";
       } if (cartBread > 0) {
           cartList += "<font color='orange'>" + cartBread + "</font> Bread<br>";
       } if (cartEggs > 0) {
           cartList += "<font color='orange'>" + cartEggs + "</font> Eggs<br>";
       } if (cartPotato > 0) {
           cartList += "<font color='orange'>" + cartPotato + "</font> Potatoes";
       }
       return cartList;
   }


   private int getPrice() {
       return (int) (cartApple * 2 + cartBanana * 3.5 + cartMilk * 4 + cartBeef * 7.5 + cartOrange * 3 + cartTomato * 1.5 +
               cartBread * 2.5 + cartEggs * 3 + cartPotato);
   }


   private void buyCart() {
       int[] wantedItems = {cartApple, cartBanana, cartBeef, cartMilk, cartOrange, cartTomato, cartBread, cartEggs, cartPotato};
       int wanted = 0;
       int before = inventoryUsed();
       for (int i = 0; i < wantedItems.length; i++) {
           wanted += wantedItems[i];
           Inventory.buyItem(Inventory.getItems()[i], wantedItems[i]);
       }
       int bought = inventoryUsed() - before;


       // Reset cart counts
       cartApple = 0;
       cartBanana = 0;
       cartBeef = 0;
       cartMilk = 0;
       cartOrange = 0;
       cartTomato = 0;
       cartBread = 0;
       cartEggs = 0;
       cartPotato = 0;
       refreshBuyWindow();
       if (bought < wanted) {
           JOptionPane.showMessageDialog(this, "Only bought " + bought + " of " + wanted + " items: inventory limit is "
                   + Inventory.getMaxCapacity() + " or you ran out of money.");
       }
       checkGameEnd(this);
   }


   private void refreshBuyWindow() {
       cart.setText(getCart());
       total.setText("<html>Total: <font color='orange'>$" + getPrice() + "</font>");
       stock.setText(stockText());
       cash.setText("<html><font color='green'>$" + Supermarket.getMoney() + "</font>");
   }


   private static int inventoryUsed() {
       int used = 0;
       for (int n : Inventory.getInventory()) {
           used += n;
       }
       return used;
   }


   private static String stockText() {
       String[] names = {"Apples", "Bananas", "Beef", "Milk", "Oranges", "Tomato", "Bread", "Eggs", "Potatoes"};
       int[] have = Inventory.getInventory();
       String text = "<html>";
       for (int i = 0; i < names.length; i++) {
           text += "Number of " + names[i] + ": <font color='orange'>" + have[i] + "</font><br><br>";
       }
       int used = inventoryUsed();
       return text + "Inventory: <font color='" + (used >= Inventory.getMaxCapacity() ? "red" : "orange") + "'>"
               + used + " / " + Inventory.getMaxCapacity() + "</font></html>";
   }


   private void showBank() {
       while (true) {
           int choice = JOptionPane.showOptionDialog(this,
                   "Funds: $" + Supermarket.getMoney() + "\nDebt: $" + (-game.getDebt())
                           + "\nYou can borrow up to $1000, but only while you owe less than $500.",
                   "Bank", JOptionPane.DEFAULT_OPTION, JOptionPane.PLAIN_MESSAGE, null,
                   new String[]{"Pay debt", "Borrow", "Close"}, "Close");
           if (choice != 0 && choice != 1) {
               return;
           }
           String text = JOptionPane.showInputDialog(this, choice == 0 ? "Amount to pay:" : "Amount to borrow:");
           try {
               int amount = Integer.parseInt(text.trim());
               int funds = Supermarket.getMoney();
               if (choice == 0) {
                   game.payDebt(amount);
               } else {
                   game.borrowMoney(amount);
               }
               if (Supermarket.getMoney() == funds) {
                   JOptionPane.showMessageDialog(this, "The bank can't do that (check the amount and the limits).");
               }
           } catch (Exception ex) {
               // cancelled or not a number: show the bank again
           }
       }
   }


   /** At $0 the bank offers a $500 emergency loan; if that is refused or impossible the game ends. */
   static void checkGameEnd(Component parent) {
       if (!game.isGameOver()) {
           return;
       }
       game.inputOverride = () -> JOptionPane.showConfirmDialog(parent,
               "You're out of money! Take a $500 emergency loan to stay open?", "Out of money",
               JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION ? 1 : 0;
       game.checkGameOver();
       game.inputOverride = null;
       if (!game.isPlaying()) {
           JOptionPane.showMessageDialog(parent, "GAME OVER: you ran out of money and had to close the store.");
           System.exit(0);
       }
   }


   static void checkWin(Component parent) {
       if (game.allRivalsBoughtOut()) {
           JOptionPane.showMessageDialog(parent, "YOU WIN! You bought out every rival supermarket in town!");
           System.exit(0);
       }
   }


   private void refreshComputer() {
       computerHeader.setText("Funds: $" + Supermarket.getMoney() + "  |  Debt: $" + (-game.getDebt())
               + "  |  Day " + Supermarket.getDay() + "  |  Cleanliness " + game.getCleanliness()
               + "  |  Rival bonus +" + game.getBonusPercent() + "%");
       String msg1 = game.getMessage(1).replaceAll("\u001B\\[[0-9;]*m", "");
       String msg2 = game.getMessage(2).replaceAll("\u001B\\[[0-9;]*m", "");
       String msg3 = game.getMessage(3).replaceAll("\u001B\\[[0-9;]*m", "");


       mailText.setText("<html>1. " + msg1 + "<br><br>"
               + "2. " + msg2 + "<br><br>"
               + "3. " + msg3 + "</html>");


       Employee app = game.getApplicantEmployee();
       if (app != null) {
           applicantText.setText("<html>Applicant: <font color='green'>" + app.getFullName()
                   + "</font> (" + app.getRole() + " - $" + app.getDailyWage() + "/day)</html>");
           hireApplicantBtn.setVisible(true);
           declineApplicantBtn.setVisible(true);
       } else {
           applicantText.setText("No pending job applications.");
           hireApplicantBtn.setVisible(false);
           declineApplicantBtn.setVisible(false);
       }


       if (app != null) {
           String eff = app.getEffectiveness() == null ? "N/A" : app.getEffectiveness();
           searchInfo.setText("<html><b>Latest Applicant Dossier:</b><br>"
                   + "Name: " + app.getFullName() + "<br>"
                   + "Role: " + app.getRole() + " ($" + app.getDailyWage() + "/day)<br>"
                   + "Age: " + app.getAge() + " | Experience: " + app.getExperienceYears() + " yrs<br>"
                   + "Effectiveness: " + eff + "<br>"
                   + "Education: " + app.getEducationLevel() + "</html>");
       } else {
           searchInfo.setText("<html>Click the button above to search for new job candidates (max 3 per day).<br><br>"
                   + "Applicants will appear in your MailBox on the left.</html>");
       }


       staffSummary.setText("<html>Hired: " + game.getEmployeesHired() + " | Daily Wages: $" + game.getWageBill() + "<br>"
               + "Cashiers: " + game.getStaff("Cashier") + " | Stockers: " + game.getStaff("Stocker")
               + " | Janitors: " + game.getStaff("Janitor") + " | Security: " + game.getStaff("Security") + "</html>");


       java.util.List<Employee> staff = game.getStaffList();
       for (int i = 0; i < staffLabels.length; i++) {
           if (i < staff.size()) {
               Employee emp = staff.get(i);
               staffLabels[i].setText(emp.getFullName() + " - " + emp.getRole() + " ($" + emp.getDailyWage() + "/day)");
               staffLabels[i].setVisible(true);
               fireButtons[i].setVisible(true);
           } else {
               staffLabels[i].setVisible(false);
               fireButtons[i].setVisible(false);
           }
       }


       for (int i = 0; i < 3; i++) {
           boolean owned = game.isRivalOwned(i);
           int price = game.getRivalPrice(i);
           int bonus = game.getRivalBonus(i);
           String bonusText = bonus > 0 ? "+" + bonus + "% daily income" : "Buy all to win!";


           if (owned) {
               rivalLabels[i].setText("<html><b>" + game.getRivalName(i) + "</b><br><font color='green'>BOUGHT OUT</font></html>");
               buyRivalButtons[i].setText("Owned");
               buyRivalButtons[i].setEnabled(false);
           } else {
               rivalLabels[i].setText("<html><b>" + game.getRivalName(i) + "</b><br>Cost: $" + price + " (" + bonusText + ")</html>");
               buyRivalButtons[i].setText("Buy Out");
               buyRivalButtons[i].setEnabled(Supermarket.getMoney() >= price);
           }
       }
   }


   /** Pop-up windows open in front of the window that launched them. */
   static void bringToFront(JFrame frame) {
       SwingUtilities.invokeLater(() -> {
           frame.setAlwaysOnTop(true);
           frame.toFront();
           frame.requestFocus();
           frame.setAlwaysOnTop(false);
       });
   }


   /** Funds shown permanently in the top-left corner of a screen; refreshes itself while the window is open. */
   static void addMoneyDisplay(JFrame frame) {
       JLabel money = new JLabel("", SwingConstants.CENTER);
       money.setBounds(10, 8, 140, 30);
       money.setOpaque(true);
       money.setBackground(new Color(19, 31, 38));
       money.setForeground(new Color(120, 230, 140));
       money.setFont(new Font("SansSerif", Font.BOLD, 16));
       money.setBorder(BorderFactory.createLineBorder(new Color(198, 162, 99), 2));
       frame.getLayeredPane().add(money, JLayeredPane.POPUP_LAYER);
       Timer refresh = new Timer(250, e -> {
           if (!frame.isDisplayable()) {
               ((Timer) e.getSource()).stop();
           }
           money.setText("$" + Supermarket.getMoney());
       });
       refresh.setInitialDelay(0);
       refresh.start();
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
       ImageIcon originalIcon = new ImageIcon(GUI.class.getResource(path));
       Image scaledImage = originalIcon.getImage().getScaledInstance(width, height, Image.SCALE_SMOOTH);
       return new ImageIcon(scaledImage);
   }


   @Override
   public void keyTyped(KeyEvent e) {
       char input = e.getKeyChar();
       if (input == 'M') {
           Supermarket.setMoney(999999);
       }
   }


   @Override
   public void keyPressed(KeyEvent e) {


   }


   @Override
   public void keyReleased(KeyEvent e) {


   }


   private static String storeName = "Dad's Grocery";

   public static void setStoreName(String name) {
       storeName = (name == null || name.trim().isEmpty()) ? "Dad's Grocery" : name.trim();
   }

   public static String getStoreName() {
       return storeName;
   }


   public static void main(String[] args) {
       // Press C on any screen for +$1000 (ignored while typing in a text field).
       KeyboardFocusManager.getCurrentKeyboardFocusManager().addKeyEventDispatcher(event -> {
           if (event.getID() == java.awt.event.KeyEvent.KEY_TYPED
                   && (event.getKeyChar() == 'c' || event.getKeyChar() == 'C')
                   && !(KeyboardFocusManager.getCurrentKeyboardFocusManager().getFocusOwner()
                           instanceof javax.swing.text.JTextComponent)) {
               Supermarket.setMoney(Supermarket.getMoney() + 1000);
               System.out.println("(Cheats) +$1000, funds: $" + Supermarket.getMoney());
               return true;
           }
           return false;
       });
       SwingUtilities.invokeLater(() -> StartScreen.show(() -> new GUI()));
   }
}
