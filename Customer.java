import java.util.Random;




public class Customer {
   private String fullName;
   private String customerType;
   private String funnyShopperQuirk;
   private String disturbingAction;
   private int itemDemand;
   private double budget;
   private int age;
   private int tip;    // extra tip left by Elon Musk / Mark Zuckerberg
   private int paid;   // what this customer paid at the checkout in today's real sale
   private Random rand;




   private static final String[] FIXED_CUSTOMER_NAMES = {
           "Astra Velynn",
           "Kaelor Syn",
           "Zyra Thalune",
           "Orion Vexar",
           "Lunaris Khyre",
           "Vaelen Strix",
           "Elon Musk",
           "Draxil Voren",
           "Nyx Aravelle",
           "Solara Myrr",
           "Kaelis Dray",
           "Viron Talex",
           "Elara Synn",
           "Thorne Vaelix",
           "Elon Musk",
           "Mirae Solun",
           "Ravik Thorne",
           "Selene Vyrra",
           "Kairo Vantir",
           "Aeris Lyth",
           "Vexa Marune",
           "Talon Krynn",
           "Lyra Voss",
           "Zarek Halion",
           "Novae Tryst",
           "Kerry Gao",
           "Evelyn Chen",
           "Jaxen Rhyx",
           "Elon Musk",
           "Sorae Khylen",
           "Vyrin Solace",
           "Mark Zuckerberg",
           "Elon Musk",
           "Nyssa Arctelle",
           "Elon Musk",
           "Astraea Vorn",
           "Zyrix Halune",
           "Kalyx Vyrn",
           "Seren Thalix",
           "Vaelor Kryss",
           "Elion Marix",
           "Mark Zuckerberg",
           "Rhyssa Talune",
           "Mark Zuckerberg",
           "Lyrix Solenne",
           "Thessa Vornyx",
           "Zylar Khyros",
           "Elon Musk",
           "Vespera Klyne",
           "Caelum Draven",
           "Sylis Vorath",
           "Jeff Bezos",
           "Xylar Mynx",
           "Orinith Vael",
           "Zynara Tryst",
           "Kaelen Zoryx",
           "Seraphina Nyx",
           "Tarek Solis",
           "Valkor Thrynn",
           "Elowen Vex",
           "Kyros Halcyon",
           "Aurelia Soren",
           "Draven Khylos",
           "Thalia Vorne",
           "Quorin Ashby",
           "Isolde Kraven",
           "Fenwick Dorran",
           "Saela Quint",
           "Brannoc Vey",
           "Oriel Castane",
           "Juno Halveth",
           "Corvin Lask",
           "Wren Taliser"


   };




   private static final String[] ARCHETYPES = {
           "Average Joe", "Millionaire", "Karen", "Troublemaker", "Hobo"
   };




   private static final String[] SHOPPER_QUIRKS = {
           "Attempts to interview a broom about workplace harassment policies.",
           "Demands a refund from gravity for making them trip over their own ego.",
           "Argues with a mailbox for ‘withholding emotional support’.",
           "Threatens to report a cloud for ‘looking suspiciously fluffy’.",
           "Tries to return sunlight because it was ‘too judgmental’.",
           "Lectures a doorknob about respecting personal boundaries.",
           "Files a noise complaint against their own thoughts.",
           "Interrogates a blender for ‘spreading rumors’.",
           "Accuses a chair of political bias for not supporting them properly.",
           "Attempts to unionize dust bunnies under their bed.",
           "Sues a puddle for emotional damage after stepping in it.",
           "Demands a written apology from the wind for touching their hair.",
           "Tries to negotiate peace between two mismatched socks.",
           "Calls customer service to complain about the moon’s brightness.",
           "Attempts to discipline a lamp for ‘illuminating their flaws’.",
           "Writes hate mail to a toaster for burning their ‘art’.",
           "Blames a refrigerator for their poor life choices.",
           "Threatens to evict a spider for ‘illegal web construction’.",
           "Accuses a pencil of sabotage for breaking under pressure.",
           "Files a restraining order against their own shadow.",
           "Lectures a goldfish about commitment issues.",
           "Demands a loyalty oath from their houseplants.",
           "Attempts to cancel a rug for tripping them.",
           "Argues with a mirror about ‘spreading misinformation’.",
           "Calls the police on a squirrel for ‘suspicious nut activity’.",
           "Tries to fire the sun for showing up every day uninvited.",
           "Writes a manifesto about the tyranny of doorknobs.",
           "Attempts to interrogate a vacuum cleaner about missing socks.",
           "Blames a ceiling fan for creating ‘hostile breezes’.",
           "Demands therapy from a couch because it ‘knows too much’.",
           "Accuses a spoon of betrayal for dropping soup.",
           "Attempts to debate a microwave about ethics.",
           "Files a complaint against rain for ‘emotional manipulation’.",
           "Threatens to sue a tree for dropping leaves without consent.",
           "Argues with a clock about time being ‘too linear’.",
           "Demands a raise from their alarm clock for waking them up.",
           "Attempts to cancel gravity for ‘systemic oppression’.",
           "Writes angry letters to clouds for blocking their vibes.",
           "Accuses a notebook of conspiracy for being blank.",
           "Tries to negotiate with a locked door using interpretive dance.",
           "Blames a carpet for their lack of personality.",
           "Attempts to coach a rock into becoming more ambitious.",
           "Demands a refund from silence for being ‘too loud’.",
           "Lectures a mailbox about emotional availability.",
           "Accuses a curtain of hiding secrets.",
           "Attempts to mentor a mop about career advancement.",
           "Threatens to expose a pillow for ‘false comfort advertising’.",
           "Argues with a doormat about who really welcomes people.",
           "Files a lawsuit against air for existing without permission.",
   };




   private static final String[] DISTURBING_EVENTS = {
           "Attempts to interview a broom about workplace harassment policies.",
           "Demands a refund from gravity for making them trip over their own ego.",
           "Argues with a mailbox for ‘withholding emotional support’.",
           "Threatens to report a cloud for ‘looking suspiciously fluffy’.",
           "Tries to return sunlight because it was ‘too judgmental’.",
           "Lectures a doorknob about respecting personal boundaries.",
           "Files a noise complaint against their own thoughts.",
           "Interrogates a blender for ‘spreading rumors’.",
           "Accuses a chair of political bias for not supporting them properly.",
           "Attempts to unionize dust bunnies under their bed.",
           "Sues a puddle for emotional damage after stepping in it.",
           "Demands a written apology from the wind for touching their hair.",
           "Tries to negotiate peace between two mismatched socks.",
           "Calls customer service to complain about the moon’s brightness.",
           "Attempts to discipline a lamp for ‘illuminating their flaws’.",
           "Writes hate mail to a toaster for burning their ‘art’.",
           "Blames a refrigerator for their poor life choices.",
           "Threatens to evict a spider for ‘illegal web construction’.",
           "Accuses a pencil of sabotage for breaking under pressure.",
           "Files a restraining order against their own shadow.",
           "Lectures a goldfish about commitment issues.",
           "Demands a loyalty oath from their houseplants.",
           "Attempts to cancel a rug for tripping them.",
           "Argues with a mirror about ‘spreading misinformation’.",
           "Calls the police on a squirrel for ‘suspicious nut activity’.",
           "Tries to fire the sun for showing up every day uninvited.",
           "Writes a manifesto about the tyranny of doorknobs.",
           "Attempts to interrogate a vacuum cleaner about missing socks.",
           "Blames a ceiling fan for creating ‘hostile breezes’.",
           "Demands therapy from a couch because it ‘knows too much’.",
           "Accuses a spoon of betrayal for dropping soup.",
           "Attempts to debate a microwave about ethics.",
           "Files a complaint against rain for ‘emotional manipulation’.",
           "Threatens to sue a tree for dropping leaves without consent.",
           "Argues with a clock about time being ‘too linear’.",
           "Demands a raise from their alarm clock for waking them up.",
           "Attempts to cancel gravity for ‘systemic oppression’.",
           "Writes angry letters to clouds for blocking their vibes.",
           "Accuses a notebook of conspiracy for being blank.",
           "Tries to negotiate with a locked door using interpretive dance.",
           "Blames a carpet for their lack of personality.",
           "Attempts to coach a rock into becoming more ambitious.",
           "Demands a refund from silence for being ‘too loud’.",
           "Lectures a mailbox about emotional availability.",
           "Accuses a curtain of hiding secrets.",
           "Attempts to mentor a mop about career advancement.",
           "Threatens to expose a pillow for ‘false comfort advertising’.",
           "Argues with a doormat about who really welcomes people.",
           "Files a lawsuit against air for existing without permission.",
   };


   public static final String CYAN = "\u001B[36m";
   public static final String RESET = "\u001B[0m";


   public Customer() {
       this.rand = new Random();
       this.fullName = FIXED_CUSTOMER_NAMES[rand.nextInt(FIXED_CUSTOMER_NAMES.length)];
       this.age = 18 + rand.nextInt(63);
       if (fullName.equals("Elon Musk")) {
           this.customerType = CYAN + "Trillionaire" + RESET;   // Elon Musk is always a Trillionaire
       } else if (fullName.toLowerCase().contains("mark")) {
           this.customerType = CYAN + "Multi-Billionaire" + RESET;   // any "Mark" (Mark Zuckerberg) is a Multi-Billionaire
       } else {
           this.customerType = ARCHETYPES[rand.nextInt(ARCHETYPES.length)];
       }
       this.funnyShopperQuirk = SHOPPER_QUIRKS[rand.nextInt(SHOPPER_QUIRKS.length)];
       this.disturbingAction = DISTURBING_EVENTS[rand.nextInt(DISTURBING_EVENTS.length)];
       configureArchetypeAttributes();
   }




   private void configureArchetypeAttributes() {
       if (customerType.contains("Trillionaire")) {  
           this.itemDemand = 14;
           this.budget = 1000000.0;
           return;
       }
       if (customerType.contains("Multi-Billionaire")) {  
           this.itemDemand = 10;
           this.budget = 5000.0;
           return;
       }
       switch (customerType) {
           case "Millionaire":
               this.itemDemand = 8;
               this.budget = 2000.0;
               break;
           case "Karen":
               this.itemDemand = 3;
               this.budget = 50.0;
               break;
           case "Troublemaker":
               this.itemDemand = 2;
               this.budget = 25.0;
               break;
           case "Hobo":
               this.itemDemand = 1;
               this.budget = 10.0;
               break;
           default:
               this.itemDemand = 4;
               this.budget = 100.0;
               break;
       }
   }




   public void executeCustomerBehavior() {
       System.out.println("\n[CUSTOMER EVENT] " + fullName.toUpperCase() + " (" + customerType.toUpperCase() + ") entered the store.");
       System.out.println("Quirk: " + funnyShopperQuirk);
       System.out.println("Incident: " + fullName + " " + disturbingAction);
   }




   public boolean checkoutItems(int totalCost) {
       if (budget >= totalCost) {
           budget -= totalCost;
           return true;
       }
       return false;
   }




   public String getFullName() { return fullName; }
   public String getCustomerType() { return customerType.replace(CYAN, "").replace(RESET, ""); }
   public int getItemDemand() { return itemDemand; }
   public String getIncident() { return disturbingAction; }
   public String getQuirk() { return funnyShopperQuirk; }
   public int getAge() { return age; }
   public int getPaid() { return paid; }
   public void setPaid(int paid) { this.paid = paid; }
   public int getTip() { return tip; }
   public void setTip(int tip) { this.tip = tip; }
   public double getBudget() { return budget; }
}



