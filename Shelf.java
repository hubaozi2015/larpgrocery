
public class Shelf {
  private String[][] shelve = new String[15][4];
  private String shelfName;
  public Shelf(String n) {
      shelfName = n;
  }


 public String getShelfName() {
     return shelfName;
 }


 public String[][] getShelve() {
     return shelve;
 }


 public void setShelfName(String s) {
     shelfName = s;
 }


 public void fillShelf(String food) {
     switch (food) {
         case "apple":
             for (int i = 0; i < shelve[0].length; i++) {
                 for (int j = 0; j < shelve.length; j++) {
                     if (shelve[j][i] == null && Inventory.getApple() > 0) {
                         shelve[j][i] = "\uD83C\uDF4E";
                         Inventory.setApple(-1);
                     }
                 }
             }
             break;
         case "banana":
             for (int i = 0; i < shelve[0].length; i++) {
                 for (int j = 0; j < shelve.length; j++) {
                     if (shelve[j][i] == null && Inventory.getBanana() > 0) {
                         shelve[j][i] = "\uD83C\uDF4C";
                         Inventory.setBanana(-1);
                     }
                 }
             }
             break;
         case "beef":
             for (int i = 0; i < shelve[0].length; i++) {
                 for (int j = 0; j < shelve.length; j++) {
                     if (shelve[j][i] == null && Inventory.getBeef() > 0) {
                         shelve[j][i] = "\uD83E\uDD69";
                         Inventory.setBeef(-1);
                     }
                 }
           }
           break;
       case "milk":
           for (int i = 0; i < shelve[0].length; i++) {
               for (int j = 0; j < shelve.length; j++) {
                   if (shelve[j][i] == null && Inventory.getMilk() > 0) {
                       shelve[j][i] = "\uD83E\uDD5B";
                       Inventory.setMilk(-1);
                   }
               }
           }
           break;
       case "orange":
           for (int i = 0; i < shelve[0].length; i++) {
               for (int j = 0; j < shelve.length; j++) {
                   if (shelve[j][i] == null && Inventory.getOrange() > 0) {
                       shelve[j][i] = "\uD83C\uDF4A";
                       Inventory.setOrange(-1);
                   }
               }
           }
           break;
       case "tomato":
           for (int i = 0; i < shelve[0].length; i++) {
               for (int j = 0; j < shelve.length; j++) {
                   if (shelve[j][i] == null && Inventory.getTomato() > 0) {
                       shelve[j][i] = "\uD83C\uDF45";
                       Inventory.setTomato(-1);
                   }
               }
           }
           break;
       case "bread":
           for (int i = 0; i < shelve[0].length; i++) {
               for (int j = 0; j < shelve.length; j++) {
                   if (shelve[j][i] == null && Inventory.getBread() > 0) {
                       shelve[j][i] = "\uD83C\uDF5E";
                       Inventory.setBread(-1);
                   }
               }
           }
           break;
       case "eggs":
           for (int i = 0; i < shelve[0].length; i++) {
               for (int j = 0; j < shelve.length; j++) {
                   if (shelve[j][i] == null && Inventory.getEggs() > 0) {
                       shelve[j][i] = "\uD83E\uDD5A";
                       Inventory.setEggs(-1);
                   }
               }
           }
           break;
       case "potato":
           for (int i = 0; i < shelve[0].length; i++) {
               for (int j = 0; j < shelve.length; j++) {
                   if (shelve[j][i] == null && Inventory.getPotato() > 0) {
                       shelve[j][i] = "\uD83E\uDD54";
                       Inventory.setPotato(-1);
                   }
               }
           }
           break;
   }


}


public void clearShelf() {
   for (int i = 0; i < shelve[0].length; i++) {
       for (int j = 0; j < shelve.length; j++) {
           String item = shelve[j][i];
           if (item == null) {
               continue;
           }
           switch (item) {
               case "🍎": Inventory.setApple(1); break;
               case "🍌": Inventory.setBanana(1); break;
               case "🥩": Inventory.setBeef(1); break;
               case "🥛": Inventory.setMilk(1); break;
               case "🍊": Inventory.setOrange(1); break;
               case "🍅": Inventory.setTomato(1); break;
               case "🍞": Inventory.setBread(1); break;
               case "🥚": Inventory.setEggs(1); break;
               case "🥔": Inventory.setPotato(1); break;
           }
           shelve[j][i] = null;
       }
   }
}


public static int numShelves() {
   int count = 0;
   for (int i = 0; i < 25; i++) {
       if (Market.shelves[i] != null) {
           count++;
       }
   }
   return count;
}


public static String ShelvesNames() {
   String list = "";
   boolean first = true;
       for (int i = 0; i < 25; i++) {
           if (first && Market.shelves[i] != null) {
               list += Market.shelves[i].shelfName;
               first = false;
           } else if (Market.shelves[i] != null) {
               list += ", " + Market.shelves[i].shelfName;
           }
       }
       return list;
   }


   public void PrintShelf() {
       for (int i = 0; i < shelve[0].length; i++) {
           for (int j = 0; j < shelve.length; j++) {
               if (shelve[j][i] == null) {
                   System.out.print("[ ]");
               } else {
                   System.out.print("[" + shelve[j][i] + "]");
               }
           }
           System.out.println();
       }
       System.out.println();
   }
}

