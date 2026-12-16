import java.util.Random;


public class LauderBike {
   private String lenderName;
   private int principalDebt;
   private double dailyInterestRate;
   private int creditScore;
   private int consecutiveMissedDays;
   private Random rand;


   public LauderBike(String name, int initialDebt) {
       this.lenderName = name;
       this.principalDebt = Math.abs(initialDebt);
       this.dailyInterestRate = 0.015;
       this.creditScore = 450;
       this.consecutiveMissedDays = 0;
       this.rand = new Random();
   }


   public void applyDailyInterest() {
       int addedInterest = (int)(principalDebt * dailyInterestRate);
       principalDebt += addedInterest;
       creditScore = Math.max(300, creditScore - 5);
   }


   public void processDailyCollection(Supermarket gameInstance) {
       int dailyDue = 300;
       System.out.println("\n--------------------------------------------------");
       System.out.println(" [LAUDERBIKE BANK & LOAN SHARKING REPORT]");
       System.out.println("--------------------------------------------------");
       System.out.println("Main Banker: " + lenderName + " | Current Balance Owed: $" + principalDebt);


       if (Supermarket.getMoney() >= dailyDue) {
           Supermarket.setMoney(Supermarket.getMoney() - dailyDue);
           principalDebt = Math.max(0, principalDebt - dailyDue);
           creditScore = Math.min(850, creditScore + 10);
           consecutiveMissedDays = 0;
           System.out.println("LauderBike grins, pocketing your daily payment of $" + dailyDue + ".");
       } else {
           consecutiveMissedDays++;
           creditScore = Math.max(300, creditScore - 25);
           System.out.println("LAUDERBIKE RAGE: You couldn't pay the daily $300 bank fee!");
           System.out.println("WARNING: LauderBike parked his stunt unicycle right outside your front doors.");
       }
       System.out.println("--------------------------------------------------\n");
   }


   public void runBankMenu(Supermarket gameInstance) {
       System.out.println("\n==================================================");
       System.out.println(" WELCOME TO LAUDERBIKE CENTRAL BANK & LOAN OFFICE ");
       System.out.println("==================================================");
       System.out.println("Main Banker LauderBike adjusts his aviator sunglasses.");
       System.out.println("Outstanding Principal Debt: $" + principalDebt);
       System.out.println("Your Cash on Hand: $" + Supermarket.getMoney());
   }


   public void payDebt(Supermarket gameInstance, int amount) {
       if (amount > 0 && amount <= Supermarket.getMoney() && amount <= principalDebt) {
           Supermarket.setMoney(Supermarket.getMoney() - amount);
           principalDebt -= amount;
           System.out.println("You paid $" + amount + " to LauderBike. He tips his hat.");
       } else {
           System.out.println("LauderBike laughs: \"You don't have that kind of cash! Try again.\"");
       }
   }


   public void borrowMoney(Supermarket gameInstance, int amount) {
       if (amount > 0 && amount <= 20000) {
           Supermarket.setMoney(Supermarket.getMoney() + amount);
           principalDebt += amount;
           System.out.println("LauderBike hands you a bulging sack of cash. \"Pleasure doing business!\"");
       } else {
           System.out.println("LauderBike shakes his head: \"That's too rich for my blood.\"");
       }
   }


   public boolean checkCriticalFailure() {
       return principalDebt >= 150000 || consecutiveMissedDays >= 5;
   }


   public boolean checkCompleteVictory() {
       return principalDebt <= 0;
   }


   public int getPrincipalDebt() { return principalDebt; }
}






