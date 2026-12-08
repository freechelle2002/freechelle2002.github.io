# Enhancement One: Software Design and Engineering

[Home](./) | [Enhancement One](enhancement-one.md) | [Enhancement Two](enhancement-two.md) | [Enhancement Three](enhancement-three.md) | [Code](code.md)

## Artifact

**MichelleKDPTracker** is an Android inventory tracker app I built in CS-360 Mobile Architecture and Programming in spring 2026. It is written in Java, uses XML for its screens, and stores data in a SQLite database. Users can create an account, log in, and add, update, delete, and view inventory items that each have a name, quantity, and price.

## Why I Included This Artifact

I picked this app because it is a complete project with a login screen, an inventory screen, and a database, so it gives me room to show improvements in all three capstone categories. In my code review, I found real problems a user would notice. The app crashed if someone typed a number that was too large or not valid, the inventory showed up as one block of text, users had to type an item ID to change or delete anything, and the low-stock text alert was never actually sent. The code also had no file headers, a leftover button name called buttonSayHello, and a "magic number" for the SMS permission.

## What I Changed

- **File headers and clear names.** Every file now has a header with my name, the date, the version, and the purpose of the file. I renamed buttonSayHello to buttonLogin so the code is easier to read.
- **Input validation.** I added two helper methods, parseQuantity and parsePrice, that use try/catch to check the user's input, block negative numbers, and show an error message instead of letting the app crash. The update and delete methods also check the item ID the same way. In the final version, these rules live in a new **InventoryRules** class: quantities must be whole numbers from 0 to 1,000,000, prices from 0 to 1,000,000, and item IDs 1 or more, so blank values, letters, negatives, and unrealistic typos show a message instead of crashing.
- **A tappable list instead of a block of text.** I replaced the text display with a RecyclerView. I created an InventoryItem class to hold one item, an item_inventory layout for each row, and an InventoryAdapter class that connects the list of items to the screen. When the user taps a row, the item's ID, name, quantity, and price fill into the boxes automatically, so they no longer have to type the ID.
- **Working low-stock alerts.** A checkLowStock method runs after an item is added or updated and sends a text alert when the quantity is 5 or less, but only if the user allowed SMS permission. If permission was not given, it shows a message on screen instead. The text is only sent when an item **first** drops to the limit (10 → 4 sends a text, 4 → 3 does not), so the user does not get duplicate or unnecessary texts. I replaced the magic number with named constants like SMS_PERMISSION_REQUEST_CODE and LOW_STOCK_LIMIT.

## How the Pieces Work Together

Based on my instructor's feedback, here is how the list, the adapter, and the database connect. When the user adds, updates, or deletes an item, the change is saved to the SQLite database first. Then the app reads the items back from the database, turns each row into an InventoryItem object, and puts them in a list. That list is handed to the InventoryAdapter, which tells the RecyclerView how many rows to show and fills in each row's name, ID, quantity, and price. When a row is tapped, the adapter sends that item back to the inventory screen so its details fill into the boxes. If the database has an error while loading, the app shows "Could not load inventory" instead of crashing. I also changed the screen's outer ScrollView to a NestedScrollView, Android's recommended layout for a scrolling list inside a scrolling screen.

![Tappable inventory list](enhancement1-list.png)

![Low-stock text alert after adding an item with a quantity of 3](enhancement1-alert.png)

## Course Outcomes

This enhancement fully meets Outcome 4, because I used well-known Android techniques like a RecyclerView, an adapter, helper methods, and automated JUnit tests to make the app more useful and reliable. It also shows progress on Outcome 5, because checking user input before it reaches the database keeps bad data out and prevents crashes, and on Outcome 2, because the file headers, comments, and clearer names make the code easier for other developers to understand. It supports Outcome 1 too, through the code review and in-code comments. Outcome 3 is shown in Enhancement Two. One small item I did not finish is renaming a few leftover login-screen IDs like editTextText and button2; Android Studio's rename tool did not work on them, so I left them to keep the app stable.

## What I Learned

I learned how a RecyclerView and an adapter work together to turn a list of data into rows on the screen, and why it helps to keep each piece of code in its own class. I also learned how important defensive programming is. Before, I only checked if a box was empty, but input can be wrong in other ways and needs to be checked before it is used. My biggest challenge was the Android emulator, which kept showing the old version of my app. I had to use the terminal to check the connection, remove the old app, and create a new virtual device. It taught me to troubleshoot step by step instead of giving up.

## How I Used Feedback

My instructor asked for more detail on how the RecyclerView, adapter, and database work together (added above), database error handling, a way to prevent duplicate or unnecessary SMS alerts, and automated unit tests. I did all of these.

**Testing:** I wrote 20 JUnit unit tests in **InventoryRulesTest**. They run on the computer in seconds (no emulator) and all pass. They cover:

- Blank input, letters, decimals, and negative numbers for quantity
- Unusually large quantities (1,000,001 and 99,999,999,999)
- Negative prices, NaN, infinity, and prices over the limit
- Invalid item IDs: 0, -3, "abc", 1.5, and blank
- Quantities just below, at, and just above the low-stock limit (4, 5, and 6)
- Duplicate SMS prevention: a text is sent when an item first gets low, but not again when it is already low or after it is restocked

The SMS permission check is handled in the code by showing an on-screen message when permission is denied. That part needs Android's real permission screen, so it is not covered by an automated test.

All 31 tests in the project passing in Android Studio:

![All 31 tests passed](tests-all-passed.png)

## Code

- [Original code (before enhancements)](code.md#original-code)
- [Enhanced code](code.md#enhanced-code), including [InventoryRules.java](https://github.com/freechelle2002/freechelle2002.github.io/blob/main/code/enhanced/InventoryRules.java) and [InventoryRulesTest.java](https://github.com/freechelle2002/freechelle2002.github.io/blob/main/code/enhanced/test/InventoryRulesTest.java)

**AI Acknowledgment:** I used Claude (Anthropic) to walk me through the code changes step by step, provide code examples that I added to my project and tested myself, help troubleshoot the Android emulator, and help organize and word this page.
