

import java.util.Scanner;


public class Market {
 public static Shelf[] shelves = new Shelf[25];
 private static int index;
 static {
     shelves[0] = new Shelf("Shelf 1");
     shelves[1] = new Shelf("Shelf 2");
     shelves[2] = new Shelf("Shelf 3");
     index = 3;
 }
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




 public static void openSupermarket() {
     System.out.println();
     Scanner input = new Scanner(System.in);
     while (true) {
         System.out.println(CYAN + "What would you like to do?:\n1. Buy stock\n2. Sell stock\n" +
                  "3. Buy shelves\n4. Stock shelves\n5. Inspect shelves\n6. Inspect inventory\n7. Rename shelf\n8. Auto-stock shelves\n9. Auto-buy 5 of each item\n10. Leave" + RESET);
         if (input.hasNextInt()) {
             int choice = input.nextInt();
             if (choice == 1) {
                  buyStock();
             } else if (choice == 2) {
                  sellStock();
             } else if (choice == 3) {
                  purchaseShelf();
               } else if (choice == 4) {
                   stockShelf();
               } else if (choice == 5) {
                   printShelf();
               } else if (choice == 6) {
                   System.out.println();
                   printItems();
                   input.nextLine();
                   System.out.println();
               } else if (choice == 7) {
                   renameShelf();
               } else if (choice == 8) {
                   autoStock();
               } else if (choice == 9) {
                   autoBuy();
               } else if (choice == 10) {
                   return;
               } else {
                   System.out.println(ERROR + "Invalid input, please input a number from 1 to 10." + RESET);
               }
           } else {
               System.out.println(ERROR + "Invalid input, please input a number from 1 to 10." + RESET);
               input.next();
           }
       }
   }




   private static void buyStock() {
       System.out.println();
       Scanner input = new Scanner(System.in);
       System.out.println("What stock would you like to buy? You have " + GREEN
+ "$" + Supermarket.getMoney() + RESET);
       printItems();
       System.out.println("NOTE: please type out the exact same spelling and "
+
               "capitalization as the food you want to buy");
       String fruit = input.nextLine();
       while (!Inventory.checkFood(fruit)) {
           System.out.println(ERROR + "Invalid input, please input a food name:" + RESET);
            fruit = input.nextLine();
     }
     System.out.println("How much " +        CYAN + fruit + RESET + " do you want to buy? (0 to cancel)");
     while (true) {
            if (input.hasNextInt()) {
                int num = input.nextInt();
                if (num == 0) {
                    input.nextLine();
                    System.out.println(ERROR + "Purchase cancelled." + RESET);
                    System.out.println();
                    return;
                }
                if (num > 0) {
                    int before = inventoryTotal();
                    Inventory.buyItem(fruit, num);
                    int bought = inventoryTotal() - before;
                    if (before >= Inventory.getMaxCapacity()) {
                        System.out.println(ERROR + "Your inventory is full (" + before + "/" + Inventory.getMaxCapacity()
                                + " items), nothing was bought. Stock your shelves first (option 8), then buy more." + RESET);
                    } else if (bought < num) {
                        System.out.println(ERROR + "You could only buy " + bought + " of the " + num
                                + " (inventory limit " + Inventory.getMaxCapacity() + " or not enough money)." + RESET);
                    }
                    break;
                } else {
                    System.out.println(ERROR + "Please enter a number greater than 0 (or 0 to cancel):" + RESET);
                }
            } else {
                System.out.println(ERROR + "Please input an integer:" + RESET);
                input.next();
            }
     }
     System.out.println("Your stock is now:");
     printItems();
     System.out.println("You now have " + CYAN + numOnShelves() + RESET + " items on the shelf out of "
                + CYAN + (Shelf.numShelves() * 60) + RESET + " spaces");
     System.out.println("You now have " + GREEN + "$" +
Supermarket.getMoney() + RESET);
     input.nextLine();
     System.out.println();




 }




 private static void sellStock() {
     System.out.println();
     Scanner input = new Scanner(System.in);
     System.out.println("What stock would you like to sell? You have " +
GREEN + "$" + Supermarket.getMoney() + RESET);
     printItems();
       System.out.println("NOTE: please type out the exact same spelling and "
+
               "capitalization as the food you want to sell");
       String fruit = input.nextLine();
       while (!Inventory.checkFood(fruit)) {
           System.out.println(ERROR + "Invalid input, please input a food name:" + RESET);
           fruit = input.nextLine();
       }
       System.out.println("How much " +     CYAN + fruit + RESET + " do you want to sell? (0 to cancel)");
       while (true) {
           if (input.hasNextInt()) {
               int num = input.nextInt();
               if (num == 0) {
                   input.nextLine();
                   System.out.println(ERROR + "Sale cancelled." + RESET);
                   System.out.println();
                   return;
               }
               if (num > 0) {
                    Inventory.sellInventory(fruit, num);
                    break;
               } else {
                    System.out.println(ERROR + "Please enter a number greater than 0 (or 0 to cancel):" + RESET);
               }
           } else {
               System.out.println(ERROR + "Please input an integer:" + RESET);
               input.next();
           }
       }
       System.out.println("Your stock is now:");
       printItems();
       System.out.println("You now have " + CYAN + numOnShelves() + RESET + " items on the shelf out of "
               + CYAN + (Shelf.numShelves() * 60) + RESET + " spaces");
       System.out.println("You now have " + GREEN + "$" +
Supermarket.getMoney() + RESET);
       input.nextLine();
       System.out.println();
   }




   private static void purchaseShelf() {
     System.out.println();
     Scanner input = new Scanner(System.in);
     System.out.println("A shelf will cost $100, do you want to buy? (y/n) You have " + GREEN + "$" + Supermarket.getMoney() + RESET);
     String answer = input.nextLine();
     if (answer.equalsIgnoreCase("y")) {
           if (Supermarket.getMoney() < 100) {
               System.out.println(ERROR + "You don't have enough money to buy a shelf!" + RESET);
           } else if (index < 25) {
               System.out.print("What will be the name of your shelf?: ");
               String name = input.nextLine();
               Supermarket.setMoney(Supermarket.getMoney() - 100);
               shelves[index] = new Shelf(name);
               index++;
           } else {
               System.out.println(ERROR + "You already have the maximum amount of shelves!" + RESET);
           }
     }
     input.nextLine();
     System.out.println();
 }




 private static void stockShelf() {
     System.out.println();
     Scanner input = new Scanner(System.in);
     System.out.println("What shelf would you like to stock? (name or index)");




     while (true) {
           int shelfIndex;
           if (input.hasNextInt()) {
               shelfIndex = findShelve(input.nextInt());
               input.nextLine();
           } else {
               String name = input.nextLine();
               if (name.equalsIgnoreCase("e")) {
                 System.out.println();
                 return;
             }
             shelfIndex = findShelve(name);
         }




         if (shelfIndex != -1) {
             System.out.println("-----" + CYAN +
shelves[shelfIndex].getShelfName() + RESET + "-----");
             shelves[shelfIndex].PrintShelf();
             System.out.println("Inventory:");
             printItems();
             System.out.println("What food would you like to fill this shelf with? (name)");
             String food = input.nextLine();
             while (!Inventory.checkFood(food)) {
                 System.out.println(ERROR + "Invalid input, please input a food name:" + RESET);
                 food = input.nextLine();
             }
             shelves[shelfIndex].fillShelf(food);
             shelves[shelfIndex].PrintShelf();
             break;
         }
         System.out.println(ERROR + "This shelf doesn't exist, try again (or 'e' to escape):" + RESET);
     }
     System.out.println("You now have " + CYAN + numOnShelves() + RESET + " items on the shelf out of "
             + CYAN + (Shelf.numShelves() * 60) + RESET + " spaces");
     input.nextLine();
     System.out.println();
 }




 public static void printShelf() {
     System.out.println();
     Scanner input = new Scanner(System.in);
     System.out.println("You have " + CYAN + Shelf.numShelves() + RESET + " shelves, and their names are: "
               + CYAN + Shelf.ShelvesNames() + RESET);
     System.out.println("What shelf would you like to inspect? (name or index)");




     while (true) {
           int shelfIndex;
           if (input.hasNextInt()) {
               shelfIndex = findShelve(input.nextInt());
               input.nextLine();
           } else {
               String name = input.nextLine();
               if (name.equalsIgnoreCase("e")) {
                   System.out.println();
                   return;
               }
               shelfIndex = findShelve(name);
           }




           if (shelfIndex != -1) {
               shelves[shelfIndex].PrintShelf();
               break;
           }
           System.out.println(ERROR + "This shelf doesn't exist, try again (or 'e' to escape):" + RESET);
     }
     input.nextLine();
     System.out.println();
 }




 public static void renameShelf() {
     System.out.println();
     Scanner input = new Scanner(System.in);
     System.out.println("What shelf would you like to rename? (name or index)");
     while (true) {
           int shelfIndex;
         if (input.hasNextInt()) {
             shelfIndex = findShelve(input.nextInt());
             input.nextLine();
         } else {
             String name = input.nextLine();
             if (name.equalsIgnoreCase("e")) {
                 System.out.println();
                 return;
             }
             shelfIndex = findShelve(name);
         }




         if (shelfIndex != -1) {
             System.out.print("What would you like to rename " + CYAN +
shelves[shelfIndex].getShelfName() + RESET + " to?: ");
             String newName = input.nextLine();
             shelves[shelfIndex].setShelfName(newName);
             System.out.println("Shelf renamed to " + CYAN + newName + RESET
+ "!");
             break;
         }
         System.out.println(ERROR + "This shelf doesn't exist, try again (or 'e' to escape):" + RESET);
     }
     input.nextLine();
     System.out.println();
 }
 public static void printItems() {
     System.out.println(APPLE_RED + "1. apple: " + Inventory.getApple() +
RESET);
     System.out.println(YELLOW + "2. banana: " + Inventory.getBanana() +
RESET);
     System.out.println(BROWN + "3. beef: " + Inventory.getBeef() + RESET);
     System.out.println(WHITE + "4. milk: " + Inventory.getMilk() + RESET);
     System.out.println(ORANGE + "5. orange: " + Inventory.getOrange() +
RESET);
     System.out.println(RED + "6. tomato: " + Inventory.getTomato() + RESET);
     System.out.println(BROWN + "7. bread: " + Inventory.getBread() + RESET);
     System.out.println(WHITE + "8. eggs: " + Inventory.getEggs() + RESET);
     System.out.println(YELLOW + "9. potato: " + Inventory.getPotato() + RESET);
 }
   public static int findShelve(String n) {
       for (int i = 0; i < 25; i++) {
           if (shelves[i] != null && n.equals(shelves[i].getShelfName())) {
               return i;
           }
       }
       return -1;
   }
   public static int findShelve(int n) {
       if (n >= 0 && n < 25 && shelves[n] != null) {
           return n;
       }
       return -1;
   }
   // AUTO-STOCK: moves everything in your inventory onto the shelves (spread over all shelves
   // until they are full) so you don't have to stock each shelf by hand.
   private static final String[] FOODS = {"apple", "banana", "beef", "milk", "orange", "tomato", "bread", "eggs", "potato"};
   private static final String[] SYMBOLS = {"\uD83C\uDF4E", "\uD83C\uDF4C", "\uD83E\uDD69",
                                            "\uD83E\uDD5B", "\uD83C\uDF4A", "\uD83C\uDF45",
                                            "\uD83C\uDF5E", "\uD83E\uDD5A", "\uD83E\uDD54"};
   // Option 9: tries to buy 5 of every item. Skips what the inventory cap or your money
   // can't cover, and always keeps at least $1 so it can't bankrupt you (money <= 0 is game over).
   public static void autoBuy() {
       final int PER_ITEM = 5;
       double[] prices = Inventory.getPrices();
       int spentBefore = Supermarket.getMoney();
       int totalBought = 0;
       System.out.println();
       for (int f = 0; f < FOODS.length; f++) {
           int room = Inventory.getMaxCapacity() - inventoryTotal();
           int affordable = (int) ((Supermarket.getMoney() - 1) / prices[f]);   // keeps $1 or more
           int want = Math.min(PER_ITEM, Math.min(room, Math.max(affordable, 0)));
           int before = Inventory.getInventory()[f];
           if (want > 0) {
               Inventory.buyItem(FOODS[f], want);
           }
           int bought = Inventory.getInventory()[f] - before;
           totalBought += bought;
           String line = SYMBOLS[f] + " " + FOODS[f] + ": bought " + bought + " of " + PER_ITEM;
           if (bought < PER_ITEM) {
               line += room <= 0 ? " (inventory full)" : " (not enough money)";
               System.out.println(ERROR + line + RESET);
           } else {
               System.out.println(line);
           }
       }
       System.out.println("Bought " + CYAN + totalBought + RESET + " items for " + GREEN + "$"
               + (spentBefore - Supermarket.getMoney()) + RESET + ". You now have " + GREEN + "$"
               + Supermarket.getMoney() + RESET + " and " + CYAN + inventoryTotal() + RESET + "/"
               + Inventory.getMaxCapacity() + " items in your inventory.");
       System.out.println();
   }


   public static void autoStock() {
       System.out.println();
       int moved = 0;
       boolean placed = true;
       while (placed) {
           placed = false;
           for (int f = 0; f < FOODS.length; f++) {
               if (Inventory.getInventory()[f] > 0 && placeOnShelf(f)) {
                   removeFromInventory(f);
                   moved++;
                   placed = true;
               }
           }
       }
       int left = 0;
       for (int n : Inventory.getInventory()) {
           left += n;
       }
       if (moved == 0 && left == 0) {
           System.out.println(ERROR + "Your inventory is empty, buy some stock first." + RESET);
       } else if (moved == 0) {
           System.out.println(ERROR + "Your shelves are full, buy a shelf or sell something first." + RESET);
       } else {
           System.out.println("Moved " + CYAN + moved + RESET + " items onto your shelves.");
           if (left > 0) {
               System.out.println(ERROR + left + " items are still in your inventory (shelves are full)." + RESET);
           }
       }
       System.out.println("You now have " + CYAN + numOnShelves() + RESET + " items on the shelf out of "
               + CYAN + (Shelf.numShelves() * 60) + RESET + " spaces");
       System.out.println();
   }
   // puts one of this food in the first empty spot on any shelf (same order as Shelf.fillShelf)
   private static boolean placeOnShelf(int food) {
       for (int s = 0; s < shelves.length; s++) {
           if (shelves[s] == null) {
               continue;
           }
           String[][] grid = shelves[s].getShelve();
           for (int i = 0; i < grid[0].length; i++) {
               for (int j = 0; j < grid.length; j++) {
                   if (grid[j][i] == null) {
                       grid[j][i] = SYMBOLS[food];
                       return true;
                   }
               }
           }
       }
       return false;
   }
   private static void removeFromInventory(int food) {
       switch (food) {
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
   // how many items are in your inventory right now (not on a shelf yet)
   private static int inventoryTotal() {
       int total = 0;
       for (int n : Inventory.getInventory()) {
           total += n;
       }
       return total;
   }
   public static int numOnShelves() {
       int count = 0;
       for (int i = 0; i < 25; i++) {
           if (shelves[i] != null) {
               for (int j = 0; j < 4; j++) {
                    for (int k = 0; k < 15; k++) {
                        if (shelves[i].getShelve()[k][j] != null) {
                            count++;
                        }
                    }
               }
           }
       }
       return count;
   }
}

