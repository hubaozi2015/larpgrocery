import java.util.ArrayList;
import java.util.Arrays;
import java.util.Random;




public class Employee {
   private String fullName;
   private String role;
   private int age;
   private int experienceYears;
   private String educationLevel;
   private String pastJobExperience;
   private String academicStanding;   // NEW: top of class, etc.
   private int academicMarks;         // NEW: marks below 0
   private String employeeID;
   private String rawName;               // e.g. "GREGORY LAUDER" (fullName is the short "Gregory L.")




   private int dailyWage;
   private int effectiveness = -1;     // Janitor and Security only: 0 = Low, 1 = Medium, 2 = High (-1 = not used for this job)
   private int stamina;
   private int morale;




   private Random rand;




   private static final String[] FIXED_NAMES = {
           "GREGORY LAUDER", "NIMANSH CHAUHAN", "SHIV CHHABRA", "CHLOE CUI", "CHRISTINA CUI",
           "SHUYU DAI", "LIAM ELLIOT", "FRED GE", "AVIK JOSHI", "MICHAELA KLERKS",
           "LUNA KONG", "KAYLA LU", "VITTAL NARAYANAN", "NEEL RASTOGI", "NISHKA SHARMA",
           "ARUSH SHRIVASTAVA", "BRYAN TANG", "HAOWEI TIAN", "JAVIS TSAI", "KATE WANG",
           "JAMES WONG", "DAVID YANG", "AIDEN ZHANG", "BARTON ZHANG", "ALEX ZHENG",
           "GEORGE ZHOU", "TIM ZHOU"
   };




   // names nobody on your team has yet: a name is removed when that person is hired and comes back if they are fired
   private static final ArrayList<String> AVAILABLE_NAMES = new ArrayList<>(Arrays.asList(FIXED_NAMES));




   private static synchronized String pickName(Random r) {
       if (AVAILABLE_NAMES.isEmpty()) {
           return FIXED_NAMES[r.nextInt(FIXED_NAMES.length)];
       }
       return AVAILABLE_NAMES.get(r.nextInt(AVAILABLE_NAMES.size()));
   }




   private static final String[] POSSIBLE_ROLES = {
           "Cashier", "Stocker", "Janitor", "Security Guard"
   };




   // Serious degrees only
   private static final String[] DEGREES = {
           "Bachelor of Science in Computer Science",
           "Bachelor of Arts in Business Administration",
           "Master's Degree in Engineering",
           "High School Diploma",
           "Associate Degree in Retail Management"
   };




   // Serious job backgrounds
   private static final String[] BACKGROUNDS = {
           "Worked at a local grocery store",
           "Former warehouse assistant",
           "Interned at a logistics company",
           "Retail customer service representative",
           "Assistant stock manager"
   };




   // Academic standing (no jokes)
   private static final String[] ACADEMIC_STANDING = {
           "Top of Class",
           "Above Average",
           "Average",
           "Below Average",
           "Academic Probation"
   };




   public Employee(String assignedRole) {
       this.rand = new Random();




       if (assignedRole == null || assignedRole.trim().isEmpty()) {
           this.role = POSSIBLE_ROLES[rand.nextInt(POSSIBLE_ROLES.length)];
       } else {
           this.role = assignedRole;
       }




       this.age = 19 + rand.nextInt(40);
       this.experienceYears = rand.nextInt(Math.max(1, age - 18));
       this.stamina = 100;
       this.morale = 90;




       this.employeeID = "EMP-" + (1000 + rand.nextInt(9000));
       this.rawName = pickName(rand);
       this.fullName = shortName(rawName);   // e.g. "Gregory L."
       this.educationLevel = DEGREES[rand.nextInt(DEGREES.length)];
       this.pastJobExperience = BACKGROUNDS[rand.nextInt(BACKGROUNDS.length)];




       // NEW serious academic fields
       this.academicStanding = ACADEMIC_STANDING[rand.nextInt(ACADEMIC_STANDING.length)];




       // NEW: marks below 0
       this.academicMarks = -rand.nextInt(50); // random negative score




       // wage: always 20-40, the better the employee, the more they ask for
       if (role.equals("Janitor") || role.startsWith("Security")) {
           this.effectiveness = rand.nextInt(3);                        // Low, Medium or High
           this.dailyWage = 20 + effectiveness * 7 + rand.nextInt(7);   // Low 20-26, Medium 27-33, High 34-40
       } else {
           // cashiers and stockers: pay follows experience (0 yrs = about $20, 20+ yrs = about $40)
           int w = 20 + Math.min(20, experienceYears) + rand.nextInt(5) - 2;
           this.dailyWage = Math.max(20, Math.min(40, w));
       }
   }




   // "GREGORY LAUDER" -> "Gregory L." (first name, then the first letter of the last name and a dot)
   private static String shortName(String full) {
       String[] parts = full.trim().split("\\s+");
       String first = parts[0].substring(0, 1).toUpperCase() + parts[0].substring(1).toLowerCase();
       if (parts.length < 2) {
           return first;
       }
       return first + " " + Character.toUpperCase(parts[parts.length - 1].charAt(0)) + ".";
   }




   public void displayEmployeeCard() {
       System.out.println("\n==================================================");
       System.out.println("EMPLOYEE DOSSIER: " + fullName.toUpperCase() + " [" + role.toUpperCase() + "]");
       System.out.println("--------------------------------------------------");
       System.out.println("ID: " + employeeID + " | Age: " + age + " | Experience: " + experienceYears + " yrs");
       System.out.println("Education: " + educationLevel);
       System.out.println("Academic Standing: " + academicStanding);
       System.out.println("Academic Marks: " + academicMarks);
       System.out.println("Background: " + pastJobExperience);
       if (effectiveness >= 0) {
           System.out.println("Effectiveness: " + getEffectiveness());
       }
       System.out.println("Wage: $" + dailyWage + "/day | Stamina: " + stamina + "/100 | Morale: " + morale + "/100");
       System.out.println("==================================================");
   }




   // called when this person is hired: their name leaves the list so nobody else can get it
   public void claimName() {
       synchronized (Employee.class) {
           AVAILABLE_NAMES.remove(rawName);
       }
   }
   // called when this person is fired: their name goes back into the list
   public void releaseName() {
       synchronized (Employee.class) {
           if (!AVAILABLE_NAMES.contains(rawName)) {
               AVAILABLE_NAMES.add(rawName);
           }
       }
   }
   public String getFullName() { return fullName; }
   public String getRole() { return role; }
   public int getDailyWage() { return dailyWage; }
   // "Low", "Medium" or "High" for janitors and security guards, null for the other jobs
   public String getEffectiveness() {
       if (effectiveness < 0) {
           return null;
       }
       return new String[] {"Low", "Medium", "High"}[effectiveness];
   }
   // how strong they are at their job: Low = half as good, Medium = normal, High = one and a half times as good
   public double getPower() {
       if (effectiveness < 0) {
           return 1.0;
       }
       return new double[] {0.5, 1.0, 1.5}[effectiveness];
   }
   public int getAge() { return age; }
   public int getExperienceYears() { return experienceYears; }
   public String getEducationLevel() { return educationLevel; }
   public String getPastJobExperience() { return pastJobExperience; }
   public String getEmployeeID() { return employeeID; }
}



