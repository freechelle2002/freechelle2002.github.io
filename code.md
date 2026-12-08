# Code: Original and Enhanced

[Home](./) | [Enhancement One](enhancement-one.md) | [Enhancement Two](enhancement-two.md) | [Enhancement Three](enhancement-three.md) | [Code](code.md)

This page links to the code for **MichelleKDPTracker**, the Android inventory app (Java, XML, SQLite) I first built in CS-360 and enhanced in CS 499. Click any file to view it on GitHub, or download the full Android Studio project as a zip.

## Original Code

The CS-360 version before any enhancements.

- [Download the original project (zip)](MichelleKDPTracker_Original.zip)
- [MainActivity.java](https://github.com/freechelle2002/freechelle2002.github.io/blob/main/code/original/MainActivity.java): login and create account
- [InventoryActivity.java](https://github.com/freechelle2002/freechelle2002.github.io/blob/main/code/original/InventoryActivity.java): inventory screen (add, update, delete, view as one block of text)
- [DatabaseHelper.java](https://github.com/freechelle2002/freechelle2002.github.io/blob/main/code/original/DatabaseHelper.java): SQLite database (plain-text passwords, shared inventory)
- [activity_inventory.xml](https://github.com/freechelle2002/freechelle2002.github.io/blob/main/code/original/activity_inventory.xml): inventory screen layout
- [activity_main.xml](https://github.com/freechelle2002/freechelle2002.github.io/blob/main/code/original/activity_main.xml): login screen layout

## Enhanced Code

The final version with all three enhancements and automated tests.

- [Download the enhanced project (zip)](MichelleKDPTracker_Enhanced.zip)

**App code**

| File | What it does | Enhancement |
|---|---|---|
| [MainActivity.java](https://github.com/freechelle2002/freechelle2002.github.io/blob/main/code/enhanced/MainActivity.java) | Login and create account; sends the logged-in user's ID to the inventory screen | One, Three |
| [InventoryActivity.java](https://github.com/freechelle2002/freechelle2002.github.io/blob/main/code/enhanced/InventoryActivity.java) | Inventory screen: add, update, delete, search, sort, low stock, SMS alerts | One, Two, Three |
| [InventoryRules.java](https://github.com/freechelle2002/freechelle2002.github.io/blob/main/code/enhanced/InventoryRules.java) | Input checks, low-stock rules, HashMap search, sorting, PriorityQueue low-stock list | One, Two |
| [DatabaseHelper.java](https://github.com/freechelle2002/freechelle2002.github.io/blob/main/code/enhanced/DatabaseHelper.java) | SQLite: hashed and salted passwords, user_id on items, table rules, safe upgrade, error handling | Three |
| [InventoryItem.java](https://github.com/freechelle2002/freechelle2002.github.io/blob/main/code/enhanced/InventoryItem.java) | Holds one inventory item | One |
| [InventoryAdapter.java](https://github.com/freechelle2002/freechelle2002.github.io/blob/main/code/enhanced/InventoryAdapter.java) | Connects the item list to the RecyclerView rows | One |
| [activity_inventory.xml](https://github.com/freechelle2002/freechelle2002.github.io/blob/main/code/enhanced/activity_inventory.xml) | Inventory screen layout (search, sort, low stock, scrolling list) | One, Two |
| [item_inventory.xml](https://github.com/freechelle2002/freechelle2002.github.io/blob/main/code/enhanced/item_inventory.xml) | Layout for one row in the list | One |

**Automated tests (31 total, all passing)**

| File | What it tests |
|---|---|
| [InventoryRulesTest.java](https://github.com/freechelle2002/freechelle2002.github.io/blob/main/code/enhanced/test/InventoryRulesTest.java) | 20 unit tests: input validation, invalid IDs, low-stock limit, duplicate SMS prevention, search, sort, low-stock list |
| [SearchBenchmarkTest.java](https://github.com/freechelle2002/freechelle2002.github.io/blob/main/code/enhanced/test/SearchBenchmarkTest.java) | Benchmark: one-by-one search vs. HashMap search for 1,000 to 100,000 items |
| [DatabaseHelperTest.java](https://github.com/freechelle2002/freechelle2002.github.io/blob/main/code/enhanced/test/DatabaseHelperTest.java) | 9 database tests: passwords and login, duplicate usernames, table rules, user isolation |

![All 31 tests passed](tests-all-passed.png)
