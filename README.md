# larpgrocery
Project made by Andy(me), Kavin, Neel! 

A grocery store tycoon game written in Java for our ICS3UR group project. Run your own supermarket: buy stock, fill shelves, hire staff, serve customers, and buy out three rival supermarkets before you go broke.

You can play it in the **console** or in a **window** (Swing GUI). 

## Goal

- **Win:** buy out all 3 rival supermarkets.
- **Lose:** your money drops to $0 or below (and you can't take an emergency loan).

Each rival you buy also gives a permanent income bonus (+10%, then +20% more), shown next to your funds in the stats line.

## How to run

You need a Java Development Kit (JDK 8 or newer).

```bash
# compile everything
javac *.java

# play in the console
java Supermarket

# play in a window
java SupermarketGUI
```

All the `.java` files must be in the same folder.

## How the game works

Every day you stock up, then open the store. Customers arrive, shop, pay (or misbehave), and at night the bills are paid.

### Market, inventory and shelves
- 9 items to buy and sell, with an auto-buy option (5 of each) and an auto-stock option that fills your shelves.
- Your back-room inventory holds up to 100 items. Shelves are filled from it (up to 25 shelves).
- Fresh food can spoil if it sits on the shelves.

### Customers
Five shopper types, plus two famous visitors:

| Type | Notes |
|---|---|
| Five everyday shopper types | Buy a few items each, some are more demanding than others |
| Elon Musk | Trillionaire, spends big and tips $5 to $20 |
| Mark Zuckerberg | Multi-billionaire, buys up to 10 items |

Customers can also throw tantrums or shoplift. Weekends bring about 30% more customers, and each day has a special item on sale.

### Employees
Hire people from your mailbox. Each employee has a name (like "Gregory L."), a daily wage between $20 and $40, and a job:

| Job | What they do |
|---|---|
| Cashier | Serves 10 more customers a day each (you serve 15 alone) |
| Stocker | Moves up to 20 items a day from inventory onto the shelves |
| Janitor | Cleans up at night and stops messes. Rated Low, Medium or High |
| Security guard | Calms tantrums and catches shoplifters. Rated Low, Medium or High |

- Janitors and guards are rated **Low, Medium or High effectiveness**. The better they are, the more they do and the more they cost: Low about $20 to $26, Medium $27 to $33, High $34 to $40 a day.
- You can have at most 20 employees, and at most 5 of each job.
- You can look for new applicants up to 3 times a day.

### Money and the bank
- Bank loans of up to $1000 at a time (only while you owe less than $500).
- The bank takes up to $300 of your debt back every night, and interest is added when you open the store.
- If you hit $0, the bank offers a $500 emergency loan once.

### Growing the store
- **Advertising:** pay for an ad for a day to bring in more customers.
- **Random events:** a supplier clearing out stock at half price, a broken fridge, or a health inspector.
- **Rival supermarkets:** buy them out for a permanent income bonus, and win by buying all three.

## Project structure

| File | What it does | Who |
|---|---|---|
| `Supermarket.java` | Main game: day loop, finances, bank, ads, events | Andy |
| `Market.java`, `Inventory.java`, `Shelf.java` | Buying and selling stock, inventory and shelves | Neel |
| `Customer.java`, `Employee.java`, `LauderBike.java`, `CutsceneManager.java` | Customers, employees, extras and the intro cutscene | Kavin |
| `SupermarketGUI.java` | Window version of the game (Swing) | Added on top of the console game |

## Team

- **Andy:** game flow and finances
- **Neel:** market, inventory and shelves
- **Kavin:** customers, employees and cutscenes

ICS3UR, [school name], [year]

## Tips

- Hire a cashier or two early: serving more customers is the fastest way to earn.
- A High effectiveness janitor or guard costs more but is worth it per dollar.
- Keep some cash in reserve: the bank takes its $300 every night.
- In the window version, the speed menu controls how fast customers are served (Slow, Normal, Fast, Instant).
