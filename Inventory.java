public class Inventory {




 private static int tomatoNum = 0;
 private static int appleNum = 0;
 private static int orangeNum = 0;
 private static int bananaNum = 0;
 private static int milkNum = 0;
 private static int beefNum = 0;
 private static int breadNum = 0;
 private static int eggsNum = 0;
 private static int potatoNum = 0;
 private final static double applePrice = 2;
 private final static double orangePrice = 3;
 private final static double tomatoPrice = 1.5;
 private final static double bananaPrice = 3.5;
 private final static double milkPrice = 4;
 private final static double beefPrice = 7.5;
 private final static double breadPrice = 2.5;
 private final static double eggsPrice = 3;
 private final static double potatoPrice = 1;
 private final static int maxCapacity = 150;




 public static void buyItem(String item, int num) {
     if (num <= 0) { // If nothing or negative things will be purchased, do nothing
            return;
     }
     int sumStorage = appleNum + orangeNum + tomatoNum + bananaNum + milkNum
+ beefNum + breadNum + eggsNum + potatoNum;
     switch (item) { // Check for each item
            case "apple":
               if (Supermarket.getMoney() >= num * applePrice && maxCapacity >=
sumStorage + num) { // Check if enough money to buy the items
                      Supermarket.setMoney((int) (Supermarket.getMoney() - num *
applePrice));
                      appleNum += num;
               } else if (Supermarket.getMoney() >= applePrice) { // If not enough money, buy as many as possible
                      int canBuy = (int) (Supermarket.getMoney() / applePrice);
                      if (canBuy + sumStorage > maxCapacity) {
                          canBuy = maxCapacity - sumStorage;
                      }
                      Supermarket.setMoney((int) (Supermarket.getMoney() - canBuy
* applePrice));
                      appleNum += canBuy;
               }
               break;
            case "orange":
                if (Supermarket.getMoney() >= num * orangePrice && maxCapacity
>= sumStorage + num) {
                    Supermarket.setMoney((int) (Supermarket.getMoney() - num *
orangePrice));
                    orangeNum += num;
                } else if (Supermarket.getMoney() >= orangePrice) {
                    int canBuy = (int) (Supermarket.getMoney() / orangePrice);
                    if (canBuy + sumStorage > maxCapacity) {
                         canBuy = maxCapacity - sumStorage;
                    }
                    Supermarket.setMoney((int) (Supermarket.getMoney() - canBuy
* orangePrice));
                    orangeNum += canBuy;
                }
                break;
         case "tomato":
                if (Supermarket.getMoney() >= num * tomatoPrice && maxCapacity
>= sumStorage + num) {
                    Supermarket.setMoney((int) (Supermarket.getMoney() - num *
tomatoPrice));
                    tomatoNum += num;
                } else if (Supermarket.getMoney() >= tomatoPrice) {
                    int canBuy = (int) (Supermarket.getMoney() / tomatoPrice);
                    if (canBuy + sumStorage > maxCapacity) {
                         canBuy = maxCapacity - sumStorage;
                    }
                    Supermarket.setMoney((int) (Supermarket.getMoney() - canBuy
* tomatoPrice));
                    tomatoNum += canBuy;
                }
                break;
         case "banana":
                if (Supermarket.getMoney() >= num * bananaPrice && maxCapacity
>= sumStorage + num) {
                    Supermarket.setMoney((int) (Supermarket.getMoney() - num *
bananaPrice));
                    bananaNum += num;
                } else if (Supermarket.getMoney() >= bananaPrice) {
                    int canBuy = (int) (Supermarket.getMoney() / bananaPrice);
                    if (canBuy + sumStorage > maxCapacity) {
                         canBuy = maxCapacity - sumStorage;
                    }
                    Supermarket.setMoney((int) (Supermarket.getMoney() - canBuy
* bananaPrice));
                    bananaNum += canBuy;
                }
                break;
         case "milk":
                if (Supermarket.getMoney() >= num * milkPrice && maxCapacity >=
sumStorage + num) {
                    Supermarket.setMoney((int) (Supermarket.getMoney() - num *
milkPrice));
                    milkNum += num;
                } else if (Supermarket.getMoney() >= milkPrice) {
                    int canBuy = (int) (Supermarket.getMoney() / milkPrice);
                    if (canBuy + sumStorage > maxCapacity) {
                         canBuy = maxCapacity - sumStorage;
                    }
                    Supermarket.setMoney((int) (Supermarket.getMoney() - canBuy
* milkPrice));
                    milkNum += canBuy;
                }
                break;
         case "beef":
                if (Supermarket.getMoney() >= num * beefPrice && maxCapacity >=
sumStorage + num) {
                    Supermarket.setMoney((int) (Supermarket.getMoney() - num *
beefPrice));
                    beefNum += num;
                } else if (Supermarket.getMoney() >= beefPrice) {
                    int canBuy = (int) (Supermarket.getMoney() / beefPrice);
                    if (canBuy + sumStorage > maxCapacity) {
                         canBuy = maxCapacity - sumStorage;
                    }
                    Supermarket.setMoney((int) (Supermarket.getMoney() - canBuy
* beefPrice));
                    beefNum += canBuy;
                }
                break;
         case "bread":
                if (Supermarket.getMoney() >= num * breadPrice && maxCapacity >= sumStorage + num) {
                    Supermarket.setMoney((int) (Supermarket.getMoney() - num * breadPrice));
                    breadNum += num;
                } else if (Supermarket.getMoney() >= breadPrice) {
                    int canBuy = (int) (Supermarket.getMoney() / breadPrice);
                    if (canBuy + sumStorage > maxCapacity) {
                         canBuy = maxCapacity - sumStorage;
                    }
                    Supermarket.setMoney((int) (Supermarket.getMoney() - canBuy * breadPrice));
                    breadNum += canBuy;
                }
                break;
         case "eggs":
                if (Supermarket.getMoney() >= num * eggsPrice && maxCapacity >= sumStorage + num) {
                    Supermarket.setMoney((int) (Supermarket.getMoney() - num * eggsPrice));
                    eggsNum += num;
                } else if (Supermarket.getMoney() >= eggsPrice) {
                    int canBuy = (int) (Supermarket.getMoney() / eggsPrice);
                    if (canBuy + sumStorage > maxCapacity) {
                         canBuy = maxCapacity - sumStorage;
                    }
                    Supermarket.setMoney((int) (Supermarket.getMoney() - canBuy * eggsPrice));
                    eggsNum += canBuy;
                }
                break;
         case "potato":
                if (Supermarket.getMoney() >= num * potatoPrice && maxCapacity >= sumStorage + num) {
                    Supermarket.setMoney((int) (Supermarket.getMoney() - num * potatoPrice));
                    potatoNum += num;
                } else if (Supermarket.getMoney() >= potatoPrice) {
                    int canBuy = (int) (Supermarket.getMoney() / potatoPrice);
                    if (canBuy + sumStorage > maxCapacity) {
                         canBuy = maxCapacity - sumStorage;
                    }
                    Supermarket.setMoney((int) (Supermarket.getMoney() - canBuy * potatoPrice));
                    potatoNum += canBuy;
                }
                break;
     }
 }




 public static void sellInventory(String item, int num) {
     if (num <= 0) { // If nothing or negative is to be sold, don't do anything
          return;
     }




     switch (item) {
          case "apple":
             if (appleNum >= num) { // Check if there's enough items to sell
                    Supermarket.setMoney((int) (Supermarket.getMoney() + num *
applePrice * 0.8));
                    appleNum -= num;
             } else { // Else sell all that you have
                    Supermarket.setMoney((int) (Supermarket.getMoney() +
appleNum * applePrice * 0.8));
                    appleNum = 0;
             }
             break;
          case "orange":
             if (orangeNum >= num) {
                    Supermarket.setMoney((int) (Supermarket.getMoney() + num *
orangePrice * 0.8));
                    orangeNum -= num;
             } else {
                    Supermarket.setMoney((int) (Supermarket.getMoney() +
orangeNum * orangePrice * 0.8));
                    orangeNum = 0;
             }
             break;
          case "tomato":
             if (tomatoNum >= num) {
                    Supermarket.setMoney((int) (Supermarket.getMoney() + num *
tomatoPrice * 0.8));
                    tomatoNum -= num;
             } else {
                    Supermarket.setMoney((int) (Supermarket.getMoney() +
tomatoNum * tomatoPrice * 0.8));
                    tomatoNum = 0;
             }
             break;
          case "banana":
             if (bananaNum >= num) {
                    Supermarket.setMoney((int) (Supermarket.getMoney() + num *
bananaPrice * 0.8));
                    bananaNum -= num;
             } else {
                    Supermarket.setMoney((int) (Supermarket.getMoney() +
bananaNum * bananaPrice * 0.8));
                    bananaNum = 0;
             }
             break;
         case "milk":
             if (milkNum >= num) {
                    Supermarket.setMoney((int) (Supermarket.getMoney() + num *
milkPrice * 0.8));
                    milkNum -= num;
             } else {
                    Supermarket.setMoney((int) (Supermarket.getMoney() + milkNum
* milkPrice * 0.8));
                    milkNum = 0;
             }
             break;
         case "beef":
             if (beefNum >= num) {
                    Supermarket.setMoney((int) (Supermarket.getMoney() + num *
beefPrice * 0.8));
                    beefNum -= num;
             } else {
                    Supermarket.setMoney((int) (Supermarket.getMoney() + beefNum
* beefPrice * 0.8));
                    beefNum = 0;
             }
             break;
          case "bread":
             if (breadNum >= num) {
                    Supermarket.setMoney((int) (Supermarket.getMoney() + num * breadPrice * 0.8));
                    breadNum -= num;
             } else {
                    Supermarket.setMoney((int) (Supermarket.getMoney() + breadNum * breadPrice * 0.8));
                    breadNum = 0;
             }
             break;
          case "eggs":
             if (eggsNum >= num) {
                    Supermarket.setMoney((int) (Supermarket.getMoney() + num * eggsPrice * 0.8));
                    eggsNum -= num;
             } else {
                    Supermarket.setMoney((int) (Supermarket.getMoney() + eggsNum * eggsPrice * 0.8));
                    eggsNum = 0;
             }
             break;
          case "potato":
             if (potatoNum >= num) {
                    Supermarket.setMoney((int) (Supermarket.getMoney() + num * potatoPrice * 0.8));
                    potatoNum -= num;
             } else {
                    Supermarket.setMoney((int) (Supermarket.getMoney() + potatoNum * potatoPrice * 0.8));
                    potatoNum = 0;
             }
             break;
     }
 }




 public static boolean checkFood(String f) {
     if (f.equals("apple")) {
         return true;
     } else if (f.equals("banana")) {
         return true;
     } else if (f.equals("beef")) {
         return true;
     } else if (f.equals("milk")) {
       return true;
   } else if (f.equals("orange")) {
       return true;
   } else if (f.equals("tomato")) {
       return true;
   } else if (f.equals("bread")) {
       return true;
   } else if (f.equals("eggs")) {
       return true;
   } else if (f.equals("potato")) {
       return true;
   }
   return false;
}




public static void setApple(int n) {
   if (n + appleNum >= 0) {
       appleNum += n;
   }
}




public static void setBanana(int n) {
   if (n + bananaNum >= 0) {
       bananaNum += n;
   }
}




public static void setBeef(int n) {
   if (n + beefNum >= 0) {
       beefNum += n;
   }
}




public static void setMilk(int n) {
   if (n + milkNum >= 0) {
       milkNum += n;
   }
}




public static void setOrange(int n) {
   if (n + orangeNum >= 0) {
       orangeNum += n;
   }
}




public static void setTomato(int n) {
   if (n + tomatoNum >= 0) {
       tomatoNum += n;
     }
 }




public static void setBread(int n) {
   if (n + breadNum >= 0) {
       breadNum += n;
   }
}




public static void setEggs(int n) {
   if (n + eggsNum >= 0) {
       eggsNum += n;
   }
}




public static void setPotato(int n) {
   if (n + potatoNum >= 0) {
       potatoNum += n;
   }
}




 public static int getApple() {
     return appleNum;
 }




 public static int getBanana() {
     return bananaNum;
 }




 public static int getBeef() {
     return beefNum;
 }




 public static int getMilk() {
     return milkNum;
 }




 public static int getOrange() {
     return orangeNum;
 }




 public static int getTomato() {
     return tomatoNum;
 }




 public static int getBread() {
     return breadNum;
 }




 public static int getEggs() {
     return eggsNum;
 }




 public static int getPotato() {
     return potatoNum;
 }




 public static int getMaxCapacity() {
     return maxCapacity;
 }




 // buy price of each item, same order as getItems()
 public static double[] getPrices() {
     return new double[] {applePrice, bananaPrice, beefPrice, milkPrice, orangePrice,
tomatoPrice, breadPrice, eggsPrice, potatoPrice};
 }


 public static String[] getItems() {
     return new String[] {"apple", "banana", "beef", "milk", "orange",
"tomato", "bread", "eggs", "potato"};
 }






 public static int[] getInventory() {
     return new int[] {appleNum, bananaNum, beefNum, milkNum, orangeNum,
tomatoNum, breadNum, eggsNum, potatoNum};
 }




 // Unicode characters
 // Apple 🍎
 // Tomato 🍅
 // Orange 🍊
   // Banana🍌
   // Milk 🥛
   // Beef 🥩
}


