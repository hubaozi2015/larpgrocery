import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;


//Person A (Game Flow & Finances):
// Responsible for building the Main class console loop and text menu s
// orchestrating the daily store simulation cycle (openStore())
// handling financial deductions like wages and shelf maintenance,
// and running the end-of-day rivalry comparison report against Chad's store.
/* MONEY */


public class Supermarket {
  //the variables are name, bankAccount, debt = 0, day, dailyIncome, start at 1000$ from dad
  // dailyCosts, shelves and employeesHired
  public static final String ERROR = "\u001B[91m";
  public static final String RED = "\u001B[31m";
  public static final String YELLOW = "\u001B[33m";
  public static final String GREEN = "\u001B[92m";
  public static final String BROWN = "\u001B[38;5;130m";
  public static final String ORANGE = "\u001B[38;5;208m";
  public static final String APPLE_RED = "\u001B[38;5;160m";
  public static final String WHITE = "\u001B[97m";
  public static final String CYAN = "\u001B[36m";
  public static final String RESET = "\u001B[0m";
  private int quit = 0;
  private int lastRivalIncome = 0;
  private int actionsSinceOpen = 0;
  private static int unreadMail = 3;
  private static String name = "";
  private static int bankID = 0;
  private static int money = 1000;
  private static int day = 0;
  private int dailyIncome = 0;
  private int dailyCosts = 0;
  private int employeesHired = 0;
  private String message1 = "Welcome to start the store! Remeber to stock the shelves, check your employees' performance, and check your mailbox.";
  private String message2 = "Remeber to open the store once you are ready! ";
  private String message3 = "Best of luck! - Andy Z ";


  private int debt = 0;
  private boolean playing = true;
  private static final int MAX_LOAN = 1000;
  private static final int MAX_DEBT_TO_BORROW = 500; // you can only borrow while you owe less than 500$
  private static final int EMERGENCY_LOAN = 500; // offered when you hit $0 instead of losing right away


  // rival supermarkets you have to buy out to win
  private String[] rivals = {"Georges garbage's Supermarket", "David's Superstore", "Mega Good Mart"};
  private int[] rivalPrices = {2500, 6000, 12500};   // total $6000, about 2 weeks of good play
  private boolean[] rivalOwned = new boolean[3];
  private int[] rivalBonus = {10, 20, 0};   // % extra income once you own that store (the last store wins the game, so no bonus)
  private Scanner in = new Scanner(System.in);


  // Neel's market items
  private String[] items = Inventory.getItems();
  // what a customer pays for an item
  private int[] prices = {5, 9, 19, 10, 8, 4, 7, 8, 3};
  private int[] marketStockSnapshot = Inventory.getInventory();


  // Shelves from market
  private Shelf[] shelves = Market.shelves;
  // what each item looks like on a shelf
  private String[] symbols = {"\uD83C\uDF4E", "\uD83C\uDF4C", "\uD83E\uDD69",
                              "\uD83E\uDD5B", "\uD83C\uDF4A", "\uD83C\uDF45",
                              "\uD83C\uDF5E", "\uD83E\uDD5A", "\uD83E\uDD54"};


  // staff
  private int cashiers = 0;
  private int stockers = 0;
  private int janitors = 0;
  private int security = 0;
  private int stockerStamina = 0;
  private String applicant = null;                          // the job the applicant wants: Cashier, Stocker, Janitor or Security
  private Employee applicantEmployee = null;                 // who applied (their name shows in the mail)
  private ArrayList<Employee> staff = new ArrayList<>();     // everyone you have hired


  // store condition and current values
  private int cleanliness = 100;
  private int customersServed = 0;
  private static final double PREVENT_CHANCE = 0.13;
  private int messes = 0;
  private int fits = 0;


  // grocery-store extras
  private static final String[] DAY_NAMES = {"Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday", "Sunday"};
  private static final double SPECIAL_DISCOUNT = 0.85;
  private static final double SPOIL_CHANCE = 0.08;
  private static final double BROKEN_FRIDGE_SPOIL_CHANCE = 0.30;
  private static final int FRIDGE_REPAIR_COST = 50;
  private static final double SHOPLIFT_CHANCE = 0.30;
  private static final double GUARD_CATCH_PER_GUARD = 0.30;
  // ITEMS can now GO BAD on the shelves
  private boolean[] perishable = {false, true, true, true, false, true, true, true, false};
  private int specialItem = -1; //todays special/discounted item
  private int lastSpent = 0;  // what the customer who just shopped paid
  private boolean sceneInLine = false; // tantrums
  private int thefts = 0;
  private int lostToTantrums = 0;
  private int lostToTheft = 0;
  // advertising and random events
  private int adTier = 0; // which ad you chose
  private int adBoost = 0;  // % more customers today
  private int adSpend = 0;   // what that ad cost
  private String adToday = ""; // today's ad name
  private int adCostToday = 0;
  private int adBoostToday = 0;
  private static final double[] AD_PRICE_FACTOR = {5, 14, 34};   // flyers, radio, TV
  private static final int[] AD_MIN_BOOST = {10, 20, 40};          // worst case, % more customers
  private static final int[] AD_MAX_BOOST = {25, 55, 100};         // best case, % more customers
  private static final String[] AD_NAMES = {"Flyers", "Radio ad", "TV ad"};
  private int[] adQuote = new int[3];
  private int adQuoteDay = -1;
  private double eventChance = 0.25; // chance of events in a day
  private boolean fridgeBroken = false; // broken fridge


  // Getters and Setters
  public String getName() {
      return name; }
  public void setName(String name) {
      this.name = name; }
  public int getBankID() {
      return bankID; }
  public void setBankID(int bankID) {
      this.bankID = bankID; }
  public static int getMoney() {
      return money; }
  public static void setMoney(int money) {
      Supermarket.money = money; }
  public static int getDay() {
      return day; }
  public static void setDay(int day) {
      Supermarket.day = day; }
  public int getDailyIncome() {
      return dailyIncome; }
  public void setDailyIncome(int dailyIncome) {
      this.dailyIncome = dailyIncome; }
  public int getDailyCosts() {
      return dailyCosts; }
  public void setDailyCosts(int dailyCosts) {
      this.dailyCosts = dailyCosts; }
  public int getShelvesCount() {
      return Shelf.numShelves(); }
  public int getEmployeesHired() {
      return employeesHired; }
  public void setEmployeesHired(int employeesHired) {
      this.employeesHired = employeesHired; }


  // ===== accessors used by SupermarketGUI (the console game doesn't need them) =====
  public static int getUnreadMail() {
      return unreadMail; }
  public static void markMailRead() {
      unreadMail = 0; }
  public String getMessage(int n) {
      return n == 1 ? message1 : (n == 2 ? message2 : message3); }
  public String getApplicant() {
      return applicant; }
  public Employee getApplicantEmployee() {
      return applicantEmployee; }
  public List<Employee> getStaffList() {
      return new ArrayList<>(staff); }
  public String jobOfEmployee(Employee e) {
      return jobOf(e); }
  // you turn the applicant down (they are gone, a new one applies after the next day)
  public void declineApplicant() {
      if (applicant != null) {
          System.out.println("You turned down " + applicantEmployee.getFullName() + ".");
          applicant = null;
          applicantEmployee = null;
      } }
  public boolean hireApplicant() {
      if (applicant == null) {
          return false;
      }
      staff.add(applicantEmployee);
      updateEmployeesHired(applicant, 1);
      System.out.println("You hired " + applicantEmployee.getFullName() + " as a " + applicantEmployee.getRole() + "!");
      applicant = null;
      applicantEmployee = null;
      return true; }
  public int getDebt() {
      return debt; }
  public int getCleanliness() {
      return cleanliness; }
  public int getStaff(String job) {
      if (job.equals("Cashier")) { return cashiers; }
      if (job.equals("Stocker")) { return stockers; }
      if (job.equals("Janitor")) { return janitors; }
      return security; }
  public int getRivalCount() {
      return rivals.length; }
  public String getRivalName(int i) {
      return rivals[i]; }
  public int getRivalPrice(int i) {
      return rivalPrices[i]; }
  public boolean isRivalOwned(int i) {
      return rivalOwned[i]; }
  public int getRivalBonus(int i) {
      return rivalBonus[i]; }
  public int getBonusPercent() {
      return rivalBonusPercent(); }
  public String getBonusText() {
      return bonusText(); }
  public int[] getAdQuotes() {
      refreshAdQuotes();
      return adQuote.clone(); }
  public int getAdTier() {
      return adTier; }
  public String getAdName(int t) {
      return AD_NAMES[t]; }
  public int getAdMin(int t) {
      return AD_MIN_BOOST[t]; }
  public int getAdMax(int t) {
      return AD_MAX_BOOST[t]; }
  public int getPrice(int item) {
      return prices[item]; }
  public String getSymbol(int item) {
      return symbols[item]; }
  public boolean isPlaying() {
      return playing; }
  public void stopPlaying() {
      playing = false; }
  // the GUI calls this after every menu action (same job as the console loop: the "open your store" reminders)
  public void guiActionDone() {
      actionsSinceOpen++;
      checkOpenReminder(); }


  // addIncome does add to dailyIncome and bankAccount
  public void addIncome(int amount) {
      updateDailyIncome(amount);
      updateBankAccount(amount); }
  // addCost(amount): add to dailyCosts, subtract from bankAccount
  public void addCost(int amount) {
      updateDailyCosts(amount);
      updateBankAccount(-amount); }
  // resetDailyMoney(): set both daily values to 0
  public void resetDailyMoney() {
      dailyIncome = 0;
      dailyCosts = 0; }
  // isGameOver(): the game is over once you run out of money
  public boolean isGameOver() {
      return money <= 0; }


  public void playLosingScene() {
      say(RED, "\nYou ran out of money and had to close the store.");
      say(RED, "Game Over  - You Lost... ");
  }
  public void playWinningScene() {
      say(GREEN, "\n You bought out every rival supermarket in town!");
      say(GREEN, "YOU WIN!");
  }
  public void handleInvalidChoice() {
      say(ERROR, "Invalid choice. Please try again.");
  }
  
  // MAIN LOOP
  /* Menu loop (Main)
  create the scanner and the store
  play intro cutscene
  while playing:
      show stats and menu
      read choice
      1 -> stock inventory
      2 -> check employees
      3 -> check mail
      4 -> openStore(), then add interest
      5 -> bank menu
      other -> "invalid choice"
      if game over -> play losing scene, stop
      else if debt >= 0 -> play winning scene, stop */
  public void openStore() {
      actionsSinceOpen = 0;
      updateDay();
      resetDailyStats();
      resetStaffStamina();


      if (adTier > 0) {
          // an ad can over- or under-perform: the boost is random within its range
          adBoost = AD_MIN_BOOST[adTier - 1] + (int) (Math.random() * (AD_MAX_BOOST[adTier - 1] - AD_MIN_BOOST[adTier - 1] + 1));
      }
      Customer[] customers = generateCustomers();
      int capacity = getCashierCapacity();
      pickSpecial();
      sceneInLine = false;
      String adReport = "";
      adToday = "";
      if (adTier > 0) {
          updateDailyCosts(adSpend);        // the money was paid when you booked it, it just shows up in today's costs
          adReport = AD_NAMES[adTier - 1] + " result: +" + adBoost + "% customers today.";
          adToday = AD_NAMES[adTier - 1];
          adCostToday = adSpend;
          adBoostToday = adBoost;
          adTier = 0;
          adBoost = 0;
          adSpend = 0;
      }
      say(YELLOW, "\n=== Day " + day + " (" + dayName(day) + "): the doors open! " + customers.length + " customers are coming in ===");
      if (isWeekend(day)) {
          say(YELLOW, "Weekend rush: more shoppers than usual!");
      }
      announceSpecial();
      if (adReport.length() > 0) {
          say(CYAN, adReport);
      }
      randomEvent();
      for (int i = 0; i < customers.length; i++) {
          if (customerEntered != null) {
              customerEntered.accept(customers[i]);   // lets a screen show this customer walking in
          }
          System.out.print((i + 1) + "/" + customers.length + "  ");
          boolean scared = sceneInLine && i < capacity;
          sceneInLine = false;
          if (scared) {
              say(RED, customers[i].getFullName() + " (" + customers[i].getCustomerType() + ") saw the scene at the checkout and left.");
          } else {
              customerShops(customers[i], i < capacity);
              if (i < capacity) {
                  handleTrouble(customers[i]);
              }
          }
          restockWithStockers();
          waitABit();
      }


      applyRivalBonus();
      spoilStock();
      handleCustomerFeedback();
      payBills();
      printDaySummary();
      sendAutomatedMail();
      makeApplicant();
  }
  // auto-stocking
  public void stockAllShelves() {
      Market.autoStock();
  }
  // how many of this item are in your Market inventory
  private int inventoryCount(int item) {
      return Inventory.getInventory()[item];
  }
  private void takeFromInventory(int item) {
      switch (item) {
          case 0: Inventory.setApple(-1); break;
          case 1: Inventory.setBanana(-1); break;
          case 2: Inventory.setBeef(-1); break;
          case 3: Inventory.setMilk(-1); break;
          case 4: Inventory.setOrange(-1); break;
          case 5: Inventory.setTomato(-1); break;
          case 6: Inventory.setBread(-1); break;
          case 7: Inventory.setEggs(-1); break;
          default: Inventory.setPotato(-1); break;
      }
  }
  private boolean addToShelf(int item) {
      for (int s = 0; s < shelves.length; s++) {
          if (shelves[s] == null) {
              continue;
          }
          String[][] grid = shelves[s].getShelve();
          for (int c = 0; c < grid[0].length; c++) {
              for (int r = 0; r < grid.length; r++) {
                  if (grid[r][c] == null) {
                      grid[r][c] = symbols[item];
                      return true;
                  }
              }
          }
      }
      return false;
  }
  // takes one item off the shelves
  private boolean takeFromShelf(int item) {
      for (int s = 0; s < shelves.length; s++) {
          if (shelves[s] == null) {
              continue;
          }
          String[][] grid = shelves[s].getShelve();
          for (int r = 0; r < grid.length; r++) {
              for (int c = 0; c < grid[r].length; c++) {
                  if (symbols[item].equals(grid[r][c])) {
                      grid[r][c] = null;
                      return true;
                  }
              }
          }
      }
      return false;
  }
  private int countOnShelves(int item) {
      int total = 0;
      for (int s = 0; s < shelves.length; s++) {
          if (shelves[s] == null) {
              continue;
          }
          String[][] grid = shelves[s].getShelve();
          for (int r = 0; r < grid.length; r++) {
              for (int c = 0; c < grid[r].length; c++) {
                  if (symbols[item].equals(grid[r][c])) {
                      total++;
                  }
              }
          }
      }
      return total;
  }
  private int totalOnShelves() {
      int total = 0;
      for (int i = 0; i < items.length; i++) {
          total += countOnShelves(i);
      }
      return total;
  }
  private int shelfCapacity() {
      int total = 0;
      for (int s = 0; s < shelves.length; s++) {
          if (shelves[s] == null) {
              continue;
          }
          total += shelves[s].getShelve().length * shelves[s].getShelve()[0].length;
      }
      return total;
  }
  public Shelf[] getShelves() {
      return shelves;
  }
  public void showShelves() {
      Shelf[] stockedShelves = new Shelf[shelves.length];
      int stockedCount = 0;
      for (int s = 0; s < shelves.length; s++) {
          if (shelves[s] == null) {
              continue;
          }
          String[][] grid = shelves[s].getShelve();
          boolean hasStock = false;
          for (String[] row : grid) {
              for (String item : row) {
                  if (item != null) {
                      hasStock = true;
                      break;
                  }
              }
              if (hasStock) {
                  break;
              }
          }
          if (!hasStock) {
              continue;
          }
          stockedShelves[stockedCount++] = shelves[s];
      }
      if (stockedCount == 0) {
          System.out.println("No items on shelves.");
          return;
      }




      for (int s = 0; s < stockedCount; s++) {
          if (s > 0) {
              System.out.print("  |  ");
          }
          System.out.print(stockedShelves[s].getShelfName());
      }
      System.out.println();




      for (int r = 0; r < stockedShelves[0].getShelve().length; r++) {
          for (int s = 0; s < stockedCount; s++) {
              if (s > 0) {
                  System.out.print("  |  ");
              }
              String[][] grid = stockedShelves[s].getShelve();
              for (int c = 0; c < grid[r].length; c++) {
                  System.out.print(grid[r][c] == null ? "[  ]" : "[" + grid[r][c] + "]");
              }
          }
          System.out.println();
      }
      }
  public void payBills() {
      addCost(getWageBill());   // wages: every employee has their own wage (20-40)
      addCost(Shelf.numShelves() * 10);     // shelf maintenance
      int mortgage = Math.min(300, -debt);
      addCost(mortgage);
      debt += mortgage;
      updateDebt();
  }
  public void printDaySummary() {
      System.out.println("\n--- End of Day " + day + " ---");
      System.out.println("Customers served: " + customersServed);
      System.out.println("Daily Income: " + dailyIncome);
      System.out.println("Daily Costs: " + dailyCosts);
      if (lostToTantrums > 0) {
          System.out.println("Lost to tantrums: " + lostToTantrums);
      }
      if (lostToTheft > 0) {
          System.out.println("Lost to shoplifting: " + lostToTheft);
      }
      int profit = dailyIncome - dailyCosts;
      System.out.println("Profit: " + profit);
      if (adToday.length() > 0) {
          int adProfit = (int) Math.round(dailyIncome * adBoostToday / (100.0 + adBoostToday) * 0.6) - adCostToday;
          System.out.println("Ad (" + adToday + "): cost $" + adCostToday + ", +" + adBoostToday + "% customers, estimated " + (adProfit >= 0 ? "+" : "-") + Math.abs(adProfit) + "$ profit.");
      }
      endOfDayReport();
  }


  public void checkOpenReminder() {
      if (actionsSinceOpen > 0 && actionsSinceOpen % 5 == 0) {
          String[] reminders = {
              ERROR + "[Reminder]"  + RESET + " Customers are waiting outside! Open your store (option 4) to start the day.",
              ERROR + "[Reminder]"  + RESET + " Your store is still closed. No customers means no income.",
              ERROR + "[Reminder]"  + RESET + " The sign on the door still says CLOSED. Open the store with option 4."
          };
          addMail(reminders[(int) (Math.random() * reminders.length)]);
      }
  }


  // AUTOMATED MAILS!!
  public void sendAutomatedMail() {
      String[] options = new String[12];
      int n = 0;
      int onShelves = totalOnShelves();
      int profit = dailyIncome - dailyCosts;


      // always possible
      options[n++] = ERROR + "[Sales Report]" + RESET + " Day " + day + ": " + customersServed + " customers served. Income $"
              + dailyIncome + ", costs $" + dailyCosts + ", profit $" + profit + ".";
      options[n++] = ERROR + "[Bills]" + RESET + " Today's bills: wages $" + getWageBill()
              + " and shelf maintenance $" + (Shelf.numShelves() * 10) + ".";
      options[n++] = ERROR + "[Rival News]" + RESET + " The competition earned about $" + lastRivalIncome
              + " today. Your profit was $" + profit + ".";


      // only when it applies
      if (onShelves == 0) {
          options[n++] = ERROR + "[Stock Alert]" + RESET + " Your shelves are empty! Customers can't buy anything until you restock.";
      } else if (onShelves < 15) {
          options[n++] = ERROR + "[Stock Alert]" + RESET + " Shelves are running low: only " + onShelves + " items left.";
      }
      if (cleanliness < 70) {
          options[n++] = ERROR + "[Cleanliness]" + RESET + " The store is only " + cleanliness
                  + "/100 clean. Below 50, customers start staying away.";
      }
      if (money < 600 && money > 200) {
          options[n++] = ERROR + "[Bank Notice]" + RESET + " Your funds are low ($" + money + "). Keep an eye on the daily bills.";
      }
      if (money < 200) {
          options[n++] = ERROR + "[Loan Shark]" + RESET + " You still have $" + Math.abs(money) + ". Don't let it reach $0";
      }
      for (int i = 0; i < rivals.length; i++) {
          if (!rivalOwned[i] && money >= rivalPrices[i]) {
              options[n++] = ERROR + "[Opportunity]" + RESET + " You can afford to buy out " + rivals[i] + " ($" + rivalPrices[i]
                      + ")! Use option 7.";
              break;
          }
      }
      if (cashiers == 0) {
          options[n++] = ERROR + "[Tip]" + RESET + " A cashier lets you serve 10 more customers every day.";
      } else if (stockers == 0) {
          options[n++] = ERROR + "[Tip]" + RESET + " Stockers refill the shelves during the day, so you don't run out.";
      } else if (janitors == 0) {
          options[n++] = ERROR + "[Tip]" + RESET + " A janitor cleans up messes before they hurt your cleanliness.";
      } else if (security == 0) {
          options[n++] = ERROR + "[Tip]" + RESET + " Security stops tantrums and shoplifters before they cost you sales.";
      }


      String[] town = {
          ERROR + "[Town News]" + RESET + " A local paper ran a short story about your store.",
          ERROR + "[Customer Review]" + RESET + " \"Decent prices. Would shop here again.\" - 4 stars",
          ERROR + "[Neighbour]" + RESET + " The shop next door says hello and wishes you a good week.",
          ERROR + "[Supplier]" + RESET + " Wholesale prices are holding steady this week."
      };
      options[n++] = town[(int) (Math.random() * town.length)];


      addMail(options[(int) (Math.random() * n)]);
  }
  // MailBox Feature
  public void readMail() {
      displayMessages();
      unreadMail = 0; // reset unread mail count after reading
      if (applicant != null) {
          System.out.println("1. Hire " + applicantEmployee.getFullName() + " as a " + applicantEmployee.getRole()
                  + (applicantEmployee.getEffectiveness() == null ? "" : " (" + applicantEmployee.getEffectiveness() + " effectiveness)")
                  + " for $" + applicantEmployee.getDailyWage() + " a day  0. Back");
          if (readUserInput() == 1) {
              hireApplicant();
          }
      }
  }
  public void checkEmployees() {
      System.out.println("You have " + employeesHired + " employees hired.");
      System.out.println("Cashiers: " + cashiers + "  Stockers: " + stockers
              + "  Janitors: " + janitors + "  Security: " + security);
      for (int i = 0; i < staff.size(); i++) {
          System.out.println("   - " + describe(staff.get(i)));
      }
  }
  public void bankMenu() {
      System.out.println("\nAccount #" + bankID);
      System.out.println("Current Funds: " + money);
      System.out.println("Current Debt: " + Math.abs(debt));
  }
  public void openStoreWithInterest() {
      openStore();
      addInterest();
  }
  private static void waitASecond() {
      try {
          Thread.sleep(1500);
      } catch (InterruptedException e) {
          Thread.currentThread().interrupt();
      }
  }
  public static int customerPauseMs = 500;   // pause between customers (~12.5s for an average 25-customer weekday), 0 = no pause
  private static void waitABit() {
      try {
          Thread.sleep(customerPauseMs);
      } catch (InterruptedException e) {
          Thread.currentThread().interrupt();
      }
  }
  private static void waitASecondOnly() {
      try {
          Thread.sleep(1000);
      } catch (InterruptedException e) {
          Thread.currentThread().interrupt();
      }
  }
  // Make it easier to use colored text in the console
  private static void say(String colour, String text) {
      System.out.println(colour + text + RESET);
  }
  public void playIntroCutscene() {
      say(YELLOW, "==================================================");
      say(YELLOW, "=== DAD'S GROCERY ===");
      say(YELLOW, "==================================================");
      say(WHITE,  "Your dad has left you his grocery store.");
      waitASecond();
      say(BROWN,  "Dad: \"Take care of it, kid. This store is all I have left.\"");
      waitASecond();
      say(RED,    "Warning: if your money ever hits $0, the store closes for good.");
      waitASecond();
      say(WHITE,  "Across the street, \"George's Garbage Supermarket\" has just opened.");
      waitASecond();
      say(GREEN,  "Goal: buy out all the other stores in town. ");
      say(YELLOW, "==================================================\n");
      waitASecondOnly();
      waitASecondOnly();
      waitASecondOnly();
      System.out.print(CYAN + "Name your store: " + RESET);
      if (in.hasNextLine()) {
          waitASecond();
          setName(in.nextLine().trim());
      }
      if (name.length() == 0) {
          setName("Dad's Grocery"); // BEST NAME FOR STORE IN THE WORLD!!
          System.out.println("\n\n\n\n\n\n\n\n\n\n\n\n\n\n\n\n\n\n\n\n (Note: Name set to \"" + name + "\" as it was empty. )");
          waitASecondOnly();
          waitASecondOnly();
      }
      if (name.length() > 13) {
          setName(name.substring(0, 13).trim()); // keep only the first 13 characters
          System.out.println("\n\n\n\n\n\n\n\n\n\n\n\n\n\n\n\n\n\n\n\n (Note: Name shortened to \"" + name + "\" as it was too long. )");
          waitASecondOnly();
          waitASecondOnly();
      }
      setBankID(1000 + (int) (Math.random() * 9000)); // random bank id for no particular reason
  }
  public static void main(String[] args) {
      Supermarket game = new Supermarket();
      game.runGameLoop();
  }
  public void resetStaffStamina() {
      stockerStamina = stockers * 20;
  }
  public void customerShops(Customer customer, boolean hasCapacity) {
      lastSpent = 0;
      String who = customer.getFullName() + " (" + customer.getCustomerType() + ")";
      if (!hasCapacity) {
          say(RED, who + " left: the line was too long.");
          return;
      }
      int wants = customer.getItemDemand();   // Average Joe 4, Millionaire 8, Karen 3, ...
      boolean[] tooPricey = new boolean[items.length];
      String receipt = "";
      int bought = 0;
      int spent = 0;
      while (bought < wants) {
          // items that are on the shelves and that this customer can still afford
          int[] pool = new int[items.length + 1];
          int n = 0;
          for (int i = 0; i < items.length; i++) {
              if (!tooPricey[i] && countOnShelves(i) > 0) {
                  pool[n++] = i;
                  if (i == specialItem) {
                      pool[n++] = i;      // shoppers are twice as likely to grab today's special
                  }
              }
          }
          if (n == 0) {
              break;
          }
          int i = pool[(int) (Math.random() * n)];
          int price = priceOf(i);
          if (customer.checkoutItems(price)) {      // uses the customer's budget
              takeFromShelf(i);
              addIncome(price);
              bought++;
              spent += price;
              receipt += (receipt.length() > 0 ? ", " : "") + symbols[i] + " " + items[i] + " $" + price
                      + (i == specialItem ? " (sale)" : "");
          } else {
              tooPricey[i] = true;
          }
      }
      if (bought > 0) {
          customersServed++;
          lastSpent = spent;
          customer.setPaid(spent);   // so a screen can show what they paid
          say(GREEN, who + " bought " + bought + (bought == 1 ? " item" : " items") + " for $" + spent + ": " + receipt
                  + (bought < wants ? "  (wanted " + wants + ")" : ""));
          if (customer.getCustomerType().contains("Trillionaire")) {
              int tip = 8 + (int) (Math.random() * 18);
              addIncome(tip);
              customer.setTip(tip);
              say(GREEN, "   -> " + customer.getFullName() + " left a $" + tip + " tip!");
          } else if (customer.getCustomerType().contains("Multi-Billionaire")) {
              int tip = 2 + (int) (Math.random() * 9);
              addIncome(tip);
              customer.setTip(tip);
              say(GREEN, "   -> " + customer.getFullName() + " left a $" + tip + " tip!");
          }
      } else if (totalOnShelves() == 0) {
          say(RED, who + " left empty-handed: the shelves are empty!");
      } else {
          say(RED, who + " left empty-handed: nothing they could afford.");
      }
  }
  public void handleTrouble(Customer customer) {
      String type = customer.getCustomerType();
      String name = customer.getFullName();
      if (type.contains("Multi-Billionaire")) {
          return;   // Mark Zuckerberg doesnt do harm
      }
      boolean rowdy = type.equals("Troublemaker");
      boolean mess = false;
      boolean cleaned = false;
      boolean fit = false;
      boolean calmed = false;
      if ((rowdy || type.equals("Hobo")) && Math.random() < 0.5) {
          if (Math.random() >= janitorPower() * PREVENT_CHANCE) {
              messes++;
              cleanliness = Math.max(0, cleanliness - 5);
              mess = true;
          } else {
              cleaned = true;
          }
      }
      if ((rowdy || type.equals("Karen")) && Math.random() < 0.3) {
          if (Math.random() >= securityPower() * PREVENT_CHANCE) {
              fits++;
              fit = true;
          } else {
              calmed = true;
          }
      }
      if (mess || cleaned || fit || calmed) {
          String incident = customer.getIncident();      // from Customer.java, e.g. "Tries to ..."
          say(YELLOW, "   !! " + name + " " + Character.toLowerCase(incident.charAt(0)) + incident.substring(1));
          if (mess) {
              say(ORANGE, "   -> " + name + " made a mess! Cleanliness is now " + cleanliness + ".");
          }
          if (cleaned) {
              say(CYAN, "   -> Your janitor cleaned up after " + name + " in time.");
          }
          if (fit) {
              say(ORANGE, "   -> " + name + " threw a tantrum at the checkout!");
              tantrumConsequences(name);
          }
          if (calmed) {
              say(CYAN, "   -> Your security guard calmed " + name + " down.");
          }
      }
      if (type.equals("Hobo") && Math.random() < SHOPLIFT_CHANCE) {
          shoplift(name);
      }
  }
  // a tantrum that nobody calmed: the customer storms out without paying and scares off the next person in line
  private void tantrumConsequences(String name) {
      if (lastSpent > 0) {
          addIncome(-lastSpent);          // the sale is lost (the groceries are already ruined)
          customersServed--;
          lostToTantrums += lastSpent;
          say(ORANGE, "   -> " + name + " stormed out without paying and trashed their groceries: you lose the $" + lastSpent + " sale.");
          lastSpent = 0;
      }
      sceneInLine = true;
      say(ORANGE, "   -> The scene scares off the next person in line!");
  }
  // a Hobo slips an item off the shelf; a security guard may catch them and get it back
  private void shoplift(String name) {
      int[] pool = new int[items.length];
      int n = 0;
      for (int i = 0; i < items.length; i++) {
          if (countOnShelves(i) > 0) {
              pool[n++] = i;
          }
      }
      if (n == 0) {
          return;
      }
      int i = pool[(int) (Math.random() * n)];
      takeFromShelf(i);
      if (Math.random() < securityPower() * GUARD_CATCH_PER_GUARD) {
          addToShelf(i);
          say(CYAN, "   -> Your security guard caught " + name + " shoplifting and got the " + symbols[i] + " " + items[i] + " back.");
      } else {
          thefts++;
          lostToTheft += prices[i];
          say(ORANGE, "   -> " + name + " shoplifted a " + symbols[i] + " " + items[i] + " (worth $" + prices[i] + ").");
      }
  }
  // new: advertising
  private void refreshAdQuotes() {
      if (adQuoteDay == day) {
          return;      // one quote per day max
      }
      double avgPrice = 0;
      for (int i = 0; i < prices.length; i++) {
          avgPrice += prices[i];
      }
      avgPrice = avgPrice / prices.length;
      for (int t = 0; t < 3; t++) {
          adQuote[t] = (int) Math.round(avgPrice * AD_PRICE_FACTOR[t] * (0.85 + Math.random() * 0.30));
      }
      adQuoteDay = day;
  }
  public void manageAdvertising() {
      refreshAdQuotes();
      System.out.println("\nAdvertising: one ad runs for one day, your next opening. It could bring extra customers (nothing is guaranteed).");
      System.out.println("Extra customers only buy if there is room in the line (cashiers!) and food on the shelves.");
      System.out.println("Current Funds: " + money);
      if (adTier > 0) {
          System.out.println("You already booked a " + AD_NAMES[adTier - 1] + " for your next opening.");
          return;
      }
      System.out.println("Today's prices:");
      for (int t = 0; t < 3; t++) {
          System.out.println((t + 1) + ". " + AD_NAMES[t] + " $" + adQuote[t] + "  (+" + AD_MIN_BOOST[t] + "% to +" + AD_MAX_BOOST[t] + "% customers)");
      }
      System.out.println("0. Back");
      int choice = readUserInput();
      if (choice >= 1 && choice <= 3) {
          bookAd(choice);
      } else if (choice != 0) {
          handleInvalidChoice();
      }
  }
  // books ad number choice (1 flyers, 2 radio, 3 TV) for the next opening
  public void bookAd(int choice) {
      refreshAdQuotes();
      if (adTier > 0) {
          System.out.println("You already booked a " + AD_NAMES[adTier - 1] + " for your next opening.");
      } else if (money <= adQuote[choice - 1]) {
          System.out.println("You can't afford that without running out of money.");
      } else {
          updateBankAccount(-adQuote[choice - 1]);
          adTier = choice;
          adSpend = adQuote[choice - 1];
          System.out.println(AD_NAMES[choice - 1] + " booked for $" + adSpend + ". It runs the next time you open.");
      }
  }
  // random events with choice
  private void randomEvent() {
      fridgeBroken = false;
      if (Math.random() >= eventChance) {
          return;
      }
      int event = (int) (Math.random() * 3);
      if (event == 0) {
          supplierDeal();
      } else if (event == 1) {
          fridgeBreakdown();
      } else {
          healthInspector();
      }
  }
  private int inventoryTotal() {
      int total = 0;
      for (int n : Inventory.getInventory()) {
          total += n;
      }
      return total;
  }
  private void addToInventory(int item, int qty) {
      switch (item) {
          case 0: Inventory.setApple(qty); break;
          case 1: Inventory.setBanana(qty); break;
          case 2: Inventory.setBeef(qty); break;
          case 3: Inventory.setMilk(qty); break;
          case 4: Inventory.setOrange(qty); break;
          case 5: Inventory.setTomato(qty); break;
          case 6: Inventory.setBread(qty); break;
          case 7: Inventory.setEggs(qty); break;
          default: Inventory.setPotato(qty); break;
      }
  }
  private void supplierDeal() {
      int item = (int) (Math.random() * items.length);
      int qty = Math.min(30, Inventory.getMaxCapacity() - inventoryTotal());
      if (qty < 10) {
          return;      // no room in the back room, the supplier moves on
      }
      int cost = (int) Math.ceil(Inventory.getPrices()[item] * 0.5 * qty);
      say(YELLOW, "\n[Event] A supplier is clearing out stock: " + qty + " " + symbols[item] + " " + items[item]
              + " for $" + cost + " (half price).");
      System.out.println("You have $" + money + ".  1. Buy them  0. No thanks");
      if (readUserInput() == 1) {
          if (money <= cost) {
              System.out.println("You can't afford that without running out of money.");
          } else {
              updateBankAccount(-cost);
              addToInventory(item, qty);
              say(GREEN, "Deal! " + qty + " " + items[item] + " added to your inventory.");
          }
      }
  }
  private void fridgeBreakdown() {
      say(YELLOW, "\n[Event] The fridge broke down! Perishable food left on the shelves will spoil much faster tonight (about "
              + (int) (BROKEN_FRIDGE_SPOIL_CHANCE * 100) + "% instead of " + (int) (SPOIL_CHANCE * 100) + "%).");
      System.out.println("You have $" + money + ".  1. Pay $" + FRIDGE_REPAIR_COST + " for an emergency repair  0. Leave it");
      if (readUserInput() == 1 && money > FRIDGE_REPAIR_COST) {
          addCost(FRIDGE_REPAIR_COST);
          say(GREEN, "The repairman fixed it. Your food is safe.");
      } else {
          fridgeBroken = true;
          say(ORANGE, "You leave it for now. Fingers crossed...");
      }
  }
  private void healthInspector() {
      say(YELLOW, "\n[Event] A health inspector is visiting the store today!");
      if (cleanliness >= 80) {
          addIncome(100);
          say(GREEN, "The store is spotless: you win a $100 cleanliness award!");
      } else if (cleanliness < 60) {
          int fine = Math.max(0, Math.min(80, money - 1));
          addCost(fine);
          say(RED, "The store is dirty: you are fined $" + fine + ".");
      } else {
          say(WHITE, "The inspector is satisfied. Nothing happens.");
      }
  }
  // ---- store life: days of the week, daily special, spoilage ----
  public String dayName(int d) {
      return DAY_NAMES[((d - 1) % 7 + 7) % 7];
  }
  public boolean isWeekend(int d) {
      return ((d - 1) % 7 + 7) % 7 >= 5;      // Saturday and Sunday
  }
  private void pickSpecial() {
      specialItem = (int) (Math.random() * items.length);
  }
  // the price a customer pays today: today's special is cheaper
  private int priceOf(int item) {
      if (item == specialItem) {
          return Math.max(1, (int) Math.round(prices[item] * SPECIAL_DISCOUNT));
      }
      return prices[item];
  }
  private void announceSpecial() {
      say(CYAN, "Today's special: " + symbols[specialItem] + " " + items[specialItem] + " at $" + priceOf(specialItem)
              + " (usually $" + prices[specialItem] + "). Shoppers love a deal!");
  }
  // overnight, perishable items left on the shelves can go bad
  private void spoilStock() {
      String report = "";
      int total = 0;
      for (int i = 0; i < items.length; i++) {
          if (!perishable[i]) {
              continue;
          }
          int spoiled = 0;
          int onShelf = countOnShelves(i);
          for (int k = 0; k < onShelf; k++) {
              if (Math.random() < (fridgeBroken ? BROKEN_FRIDGE_SPOIL_CHANCE : SPOIL_CHANCE) && takeFromShelf(i)) {
                  spoiled++;
              }
          }
          if (spoiled > 0) {
              report += (report.length() > 0 ? ", " : "") + spoiled + " " + symbols[i] + " " + items[i];
              total += spoiled;
          }
      }
      if (total > 0) {
          say(ORANGE, "\nOvernight, " + total + " perishable item(s) left on the shelves went bad and were thrown out: " + report + ".");
      }
  }


  public void restockWithStockers() {
      int i = 0;
      while (i < items.length && stockerStamina > 0 && totalOnShelves() < shelfCapacity()) {
          if (inventoryCount(i) > 0 && addToShelf(i)) {
              takeFromInventory(i);
              stockerStamina--;
          } else {
              i++;
          }
      }
  }
  // essentially a more advanced versioin of setMailbox
  public void addMail(String letter) {
      message3 = message2;
      message2 = message1;
      message1 = letter;
      unreadMail++;
  }
  // set the new mail into the box
  public void setMailbox(String letter) {
      addMail(letter);
  }
  public String randomApplicant() {
      String[] jobs = {"Cashier", "Stocker", "Janitor", "Security"};
      return jobs[(int) (Math.random() * jobs.length)];
  }
  public int getCashierCapacity() {
      return 15 + cashiers * 10; // you can serve 15 yourself
  }
  public Customer[] generateCustomers() {
      int count = 20 + (int) (Math.random() * 11);
      if (isWeekend(day)) {
          count = count * 13 / 10;      // weekend rush: 30% more customers
      }
      if (adBoost > 0) {
          count = count * (100 + adBoost) / 100;   // your ad brings extra shoppers
      }
      if (cleanliness < 50) {
          count = count / 2;
      }
      Customer[] customers = new Customer[count];
      for (int i = 0; i < count; i++) {
          customers[i] = new Customer();   // random name + type from Customer.java
      }
      return customers;
  }
  public void addInterest() {
      debt = (int) Math.round(debt * 1.001);
  }
  public void payDebt(int amount) {
      if (amount > 0 && amount <= money && amount <= -debt) {
          updateBankAccount(-amount);
          debt += amount;
          System.out.println("You paid $" + amount + ".");
      } else {
          System.out.println("You can't pay that amount.");
      }
  }
  // bank loans: max $1000 each, and only while you owe less than $500
  public void borrowMoney(int amount) {
      int owed = -debt;
      if (owed >= MAX_DEBT_TO_BORROW) {
          System.out.println("You cannot lend more money at this time. Also, you currently owe $" + owed + ".");
      } else if (amount <= 0 || amount > MAX_LOAN) {
          System.out.println("The bank cannot lend that amount of money at this time.");
      } else {
          updateBankAccount(amount);
          debt -= amount;
          System.out.println("You borrowed $" + amount + ".");
      }
  }




  public static void returnToMainMenu() {
      displayMenu();
  }


  public void runBankMenu() {
      bankMenu();
      System.out.println("1. Pay your debt  2. Borrow money  0. Back");
      int choice = readUserInput();
      if (choice == 1) {
          System.out.print("Amount to pay: ");
          payDebt(readUserInput());
      } else if (choice == 2) {
          System.out.print("Amount to borrow (max $" + MAX_LOAN + "): ");
          borrowMoney(readUserInput());
      } else if (choice != 0) {
          handleInvalidChoice();
      }
  }
  // true once every rival store has been bought
  public boolean allRivalsBoughtOut() {
      for (int i = 0; i < rivalOwned.length; i++) {
          if (!rivalOwned[i]) {
              return false;
          }
      }
      return true;
  }
  // menu option 7: spend money to buy out a rival
  public void buyOutRival() {
      System.out.println("\nRival stores:");
      for (int i = 0; i < rivals.length; i++) {
          System.out.println((i + 1) + ". " + rivals[i] + " - " + (rivalOwned[i] ? "BOUGHT OUT" : "$" + rivalPrices[i] + (rivalBonus[i] > 0 ? "  (+" + rivalBonus[i] + "% income)" : "  (buy this to win)")));
      }
      System.out.print("Which store do you want to buy out? (0 to cancel): ");
      int i = readUserInput() - 1;
      if (i == -1) {
          return;
      }
      buyRival(i);
  }
  // the checks and the purchase for rival number i (0, 1, 2); true if you bought it
  public boolean buyRival(int i) {
      if (i < 0 || i >= rivals.length) {
          handleInvalidChoice();
      } else if (rivalOwned[i]) {
          System.out.println("You already own " + rivals[i] + ".");
      } else if (money < rivalPrices[i]) {
          System.out.println("You need $" + rivalPrices[i] + " to buy out " + rivals[i] + ".");
      } else {
          updateBankAccount(-rivalPrices[i]);
          rivalOwned[i] = true;
          System.out.println("You bought out " + rivals[i] + "!");
          if (rivalBonusPercent() > 0) {
              System.out.println("Your income bonus is now +" + rivalBonusPercent() + "% (x" + (100 + rivalBonusPercent()) / 100.0 + ").");
          }
          return true;
      }
      return false;
  }
  public int rivalsBoughtOut() {
      int count = 0;
      for (int i = 0; i < rivalOwned.length; i++) {
          if (rivalOwned[i]) {
              count++;
          }
      }
      return count;
  }
  // total % income bonus from the rival stores you own
  private int rivalBonusPercent() {
      int total = 0;
      for (int i = 0; i < rivalOwned.length; i++) {
          if (rivalOwned[i]) {
              total += rivalBonus[i];
          }
      }
      return total;
  }
  // " (x1.1)" for the stats line, nothing when you have no bonus yet
  private String bonusText() {
      int b = rivalBonusPercent();
      return b > 0 ? " (x" + (100 + b) / 100.0 + ")" : "";
  }
  // end of the day: your rival stores add a % on top of the day's income
  private void applyRivalBonus() {
      int b = rivalBonusPercent();
      int bonus = (int) Math.round(dailyIncome * b / 100.0);
      if (bonus > 0) {
          addIncome(bonus);
          say(GREEN, "\nRival store bonus (+" + b + "% income): +$" + bonus);
      }
  }
  public void checkGameOver() {
      if (playing && isGameOver()) {
          if (offerEmergencyLoan()) {
              return;   // the bank bailed you out, keep playing
          }
          playLosingScene();
          playing = false;
      }
  }
  // when you hit $0 or less, the bank may lend you $500 to stay open (same rules as a normal loan)
  private boolean offerEmergencyLoan() {
      int owed = -debt;
      if (owed >= MAX_DEBT_TO_BORROW) {
          say(RED, "\nYou're out of money, and the bank won't lend you more: you already owe $" + owed + ".");
          return false;
      }
      say(YELLOW, "\nYou're out of money! The bank offers you an emergency loan of $" + EMERGENCY_LOAN + ".");
      System.out.println("You have $" + money + ".  1. Take the $" + EMERGENCY_LOAN + " loan  0. Close the store");
      if (readUserInput() != 1) {
          return false;
      }
      borrowMoney(EMERGENCY_LOAN);
      if (isGameOver()) {
          say(RED, "Even with the loan, you still have $" + money + ". It's not enough to stay open.");
          return false;
      }
      say(GREEN, "The store stays open, for now. You have $" + money + " and owe $" + (-debt) + ".");
      return true;
  }
  public void checkWinningCondition() {
      if (playing && allRivalsBoughtOut()) {
          playWinningScene();
          playing = false;
      }
  }
  public void displayStats() {
      System.out.println("\n\n\n\n\n\n\n\n\n\n\n\n\n\n\n\n\n\n\n\n\n\n\n\n\n=== " + name + " ===");
      System.out.println(ORANGE + "Stats: Day: " + day + " | Funds: " + money + "$" + bonusText() + " | Debt: " + Math.abs(debt) + " | Cleanliness: " + cleanliness
              + " | Rivals bought out: " + rivalsBoughtOut() + "/" + rivals.length
              + " | Next open: " + dayName(day + 1) + (isWeekend(day + 1) ? " (weekend rush)" : "") + RESET);
  }
  public static void displayMenu() {
      System.out.println(CYAN + "1. Stock and Manage Inventory");
      System.out.println("2. Employee Management");
      if (unreadMail > 0) {
          System.out.println("3. MailBox" + ERROR + " (" + unreadMail + ") " + RESET);
      } else {
          System.out.println("3. MailBox ");
      }
      System.out.println(CYAN + "4. Open your Store");
      System.out.println("5. Bank Menu");
      System.out.println("6. Search for new employees");
      System.out.println("7. Try to buy out a rival store");
      System.out.println("8. Store Advertising ");
      System.out.println("0. Quit the game immediately" + RESET);
      System.out.println();
      System.out.println(ERROR + "Now enter your choice: " + RESET);
  }
  // return -1 for invalid input
  // when set (by the Swing screens), decisions are asked through this instead of the console
  public java.util.function.IntSupplier inputOverride = null;
  public java.util.function.Consumer<Customer> customerEntered = null;
  public int readUserInput() {
      if (inputOverride != null) {
          return inputOverride.getAsInt();
      }
      if (!in.hasNextLine()) {
          playing = false;
          return 0;
      }
      try {
          return Integer.parseInt(in.nextLine().trim());
      } catch (NumberFormatException e) {
          return -1;
      }
  }
  public void processUserChoice(int choice) {
      switch (choice) {
          case 1:
              manageMarketShelves();
              break;
          case 2:
              manageEmployees();
              break;
          case 3:
              readMail();
              break;
          case 4:
              manageStoreOperations();
              break;
          case 5:
              manageFinances();
              break;
          case 6:
              searchForEmployees();
              break;
          case 7:
              buyOutRival();
              break;
          case 8:
              manageAdvertising();
              break;
          case 9:
               money = money + 2000;
               System.out.println("(Cheats) You have received a bonus of 2000$ and you now have: " + money + " $ ");
               break;
          case 0:
           if (quit == 0) {
               System.out.println("(System) Choose this option again to confirm to quit the game. ");
               quit++;
           }
           else {
               System.out.println(CYAN + "Final Stats: Day: " + day + " | Funds: " + money + "$ | Debt: " + Math.abs(debt) + " | Cleanliness: " + cleanliness + RESET);
               System.out.println(ERROR + "(System) Ok, the game will quit now. " + RESET);
               playing = false;
           }
           break;
      
          default:
              handleInvalidChoice();
              break;
      }
  }
  public void endOfDayReport() {
      int profit = dailyIncome - dailyCosts;
      int rivalIncome = 100 + (int) (Math.random() * 200);
      lastRivalIncome = rivalIncome;
      System.out.println("Rival Income: " + rivalIncome);
      if (profit > rivalIncome) {
          System.out.println("You beat your rival competitor in sales!");
      } else {
          System.out.println("Your rival's income was higher today.");
          System.out.println("You lost the day.");
      }
  }
  // if you couldn't afford the bills, the rest goes on your debt
  public void updateDebt() {
      if (money < 0) {
          debt += money;
          money = 0;
      }
  }
  public void updateBankAccount(int change) {
      money += change;
  }
  public void updateDailyIncome(int amount) {
      dailyIncome += amount;
  }
  public void updateDailyCosts(int amount) {
      dailyCosts += amount; }
  public void updateEmployeesHired(String job, int change) {
      if (job.equals("Cashier")) {
          cashiers += change;
      } else if (job.equals("Stocker")) {
          stockers += change;
      } else if (job.equals("Janitor")) {
          janitors += change;
      } else {
          security += change;
      }
      employeesHired += change; }
  public void displayMessages() {
      System.out.println("\nYour last 3 messages are:");
      System.out.println("1. " + message1);
      System.out.println("2. " + message2);
      System.out.println("3. " + message3);
  }
  public void updateDay() {
      day++;
  }
  public void resetDailyStats() {
      resetDailyMoney();
      customersServed = 0;
      messes = 0;
      fits = 0;
      thefts = 0;
      lostToTantrums = 0;
      lostToTheft = 0;
      // you tidy up a bit each night
      cleanliness = Math.min(100, cleanliness + 5 + (int) Math.round(janitorPower() * 10));
  }
  public void handleCustomerFeedback() {
      if (messes > 0 || fits > 0 || thefts > 0) {
          addMail("Complaint: " + messes + " mess(es), " + fits + " tantrum(s) and " + thefts + " theft(s) today!");
      }
  }
  public void manageMarketShelves() {
      Market.openSupermarket();
      marketStockSnapshot = Inventory.getInventory();
      System.out.println("Returned from Market. Remaining Market stock:");
      printMarketStock();
  }
  private void printMarketStock() {
      String[] marketItems = Inventory.getItems();
      for (int i = 0; i < marketItems.length; i++) {
          System.out.println(marketItems[i] + ": " + marketStockSnapshot[i]);
      }
  }
  public void manageEmployees() {
      checkEmployees();
      if (employeesHired == 0) {
          System.out.println("Check your mail for job applications.");
          return;
      }
      System.out.println("Fire someone (type their number, 0 = back):");
      for (int i = 0; i < staff.size(); i++) {
          System.out.println((i + 1) + ". " + describe(staff.get(i)));
      }
      int choice = readUserInput();
      if (choice >= 1 && choice <= staff.size()) {
          fireEmployee(staff.get(choice - 1));
      } else if (choice != 0) {
          handleInvalidChoice();
      }
  }
  // a new person applies for a job: they get a name and the mail says who they are
  private void makeApplicant() {
      applicant = randomApplicant();
      applicantEmployee = createEmployee(applicant);
      String eff = applicantEmployee.getEffectiveness() == null ? "" : " with " + applicantEmployee.getEffectiveness() + " effectiveness";
      addMail("Job application: " + applicantEmployee.getFullName() + " wants to be hired as a "
              + applicantEmployee.getRole() + eff + " ($" + applicantEmployee.getDailyWage() + " a day).");
  }
  // "Luna K. - Janitor (High effectiveness) - $36/day"
  private String describe(Employee e) {
      String eff = e.getEffectiveness() == null ? "" : " (" + e.getEffectiveness() + " effectiveness)";
      return e.getFullName() + " - " + e.getRole() + eff + " - $" + e.getDailyWage() + "/day";
  }
  // total of everybody's wages for one day
  public int getWageBill() {
      int total = 0;
      for (Employee e : staff) {
          total += e.getDailyWage();
      }
      return total;
  }
  // how many "full strength" janitors / guards you have: Low = 0.5, Medium = 1, High = 1.5 each
  public double janitorPower() {
      double p = 0;
      for (Employee e : staff) {
          if (jobOf(e).equals("Janitor")) {
              p += e.getPower();
          }
      }
      return p;
  }
  public double securityPower() {
      double p = 0;
      for (Employee e : staff) {
          if (jobOf(e).equals("Security")) {
              p += e.getPower();
          }
      }
      return p;
  }
  private Employee createEmployee(String job) {
      String role = job.equals("Security") ? "Security Guard" : job;
      Employee e = new Employee(role);
      for (int tries = 0; tries < 50 && nameInUse(e.getFullName()); tries++) {
          e = new Employee(role);      // nobody on your team shares a name
      }
      return e;
  }
  private boolean nameInUse(String n) {
      for (Employee s : staff) {
          if (s.getFullName().equals(n)) {
              return true;
          }
      }
      return false;
  }
  private String jobOf(Employee e) {
      return e.getRole().startsWith("Security") ? "Security" : e.getRole();
  }
  public void fireEmployee(Employee e) {
      if (staff.remove(e)) {
          updateEmployeesHired(jobOf(e), -1);
          System.out.println("You fired " + e.getFullName() + " (" + e.getRole() + ").");
      }
  }
  // find new job applicants and add them to the mailbox
  // you can only look for people 3 times a day (a new applicant also arrives by itself after each day)
  private static final int MAX_FINDS_PER_DAY = 3;
  private int findsToday = 0;
  private int findsDay = -1;
  public boolean searchForEmployees() {
      if (findsDay != day) {
          findsDay = day;
          findsToday = 0;
      }
      if (findsToday >= MAX_FINDS_PER_DAY) {
          System.out.println("No employee applications at this time. Try again tomorrow.");
          return false;
      }
      findsToday++;
      makeApplicant();
      System.out.println(applicantEmployee.getFullName() + " applied to be a " + applicantEmployee.getRole() + "! Check your mail to hire them.");
      return true;
  }
  public void manageFinances() {
      runBankMenu();
  }
  public void manageStoreOperations() {
      openStoreWithInterest();
  }
  private void waitForEnter() {
      System.out.print(CYAN +"Press Enter to continue...");
      if (in.hasNextLine()) {
          in.nextLine();
      } else {
          playing = false;
      }
  }




  public void runGameLoop() {
      playIntroCutscene();
      while (playing) {
          displayStats();
          displayMenu();
          actionsSinceOpen++;
          processUserChoice(readUserInput());
          checkOpenReminder();
          checkWinningCondition();
          checkGameOver();
          if (playing) {
              waitForEnter();
          }
      }
   in.close();
  }
}




