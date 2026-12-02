# Enhancement Two: Algorithms and Data Structures

[Back to Home](./)

## Artifact

For this enhancement, I used the same app from my first enhancement, **MichelleKDPTracker**. It is an Android inventory tracker app I built in CS-360 Mobile Architecture and Programming in spring 2026. It is written in Java, uses XML for its screens, and stores inventory items in a SQLite database. Users can log in and add, update, delete, and view items that each have a name, quantity, and price.

## Why I Included This Artifact

My code review showed that the app had no way to search or sort the inventory. The original displayItems method pulled every row from the database and added each one to a block of text in the order it was added. To find one item, a user had to look through every item, which takes O(n) time, where n is the number of items. That is fine with a few items, but a real inventory can have hundreds or thousands, and it would get slow and hard to use.

## What I Changed

- **Search by name with a HashMap.** When the items are loaded, each one is stored in a HashMap with its name in lowercase as the key, so "Pens" and "pens" both match. Looking up an item in a HashMap takes O(1) time on average, so the search stays fast no matter how big the inventory gets, instead of O(n) for checking every item.
- **Sort by name, quantity, or price.** These buttons use Java's built-in sort with a Comparator, which runs in O(n log n) time. That is much faster than a simple sort like bubble sort, which takes O(n²) time. I sort a copy of the list so the original order is kept.
- **Show Low Stock with a PriorityQueue.** A PriorityQueue works like a min-heap. Every item at or below the low-stock limit of 5 is added to the queue, then removed in order so the lowest quantity always comes first. Adding or removing an item takes O(log n) time, so building the whole low-stock list takes O(n log n) time.

## How the Pieces Work Together

When the user adds, updates, or deletes an item, the change is saved to the SQLite database first, and then displayItems runs. That calls a new loadItems method, which reads every row from the database one time and puts each item into both an ArrayList (used for sorting) and the HashMap (used for searching). Building these takes O(n) time, but it only happens when the data changes. After that, every search uses the HashMap without going back to the database, and every sort or low-stock check uses the list that is already loaded. A new showItems method then hands the results to the InventoryAdapter, which tells the RecyclerView which rows to show. This also split up the code: getting the data and showing the data used to be mixed together in one method, and now each part has its own method. I also added comments in the code that explain the Big O time for each feature.

Searching for "pen" returns only the Pen item:

![Search result showing only the Pen item](enhancement2-search.png)

The low-stock list shows only the item at the limit:

![Low-stock list showing Scissors with a quantity of 5](enhancement2-lowstock.png)

## Course Outcomes

This enhancement shows Outcome 3, because I chose data structures that solve real problems in the app, explained their time complexity in Big O notation, and thought through the trade-offs. The HashMap uses extra memory because it stores a second way to reach each item, but the faster search is worth it for an inventory that keeps growing. Also, if two items have the same name, the HashMap keeps only the newest one, which I noted in my code comments. It also shows Outcome 4, because search, sorting, and a low-stock list are features a real business would use to manage its inventory. It connects to Outcome 5 too: the search looks up names in the HashMap instead of building a SQL query from what the user types, so the search box cannot be used to send harmful commands to the database.

## What I Learned

This enhancement helped Big O finally make sense to me. Adding it to my own app showed me how the choice of data structure changes how the app acts as it grows. A HashMap is like a filing cabinet with a labeled drawer for each item, a PriorityQueue keeps the most important item at the front, and Java's built-in sort is already efficient, so I do not need to write my own. I also learned it is better to load data once and reuse it than to go back to the database every time a button is clicked. One challenge was deciding where the data should be loaded so the search is truly O(1) and does not reload everything each time.

## Still to Come

Before my final ePortfolio, I plan to add unit tests for the search, sorting, and low-stock logic, including an empty inventory, a name that does not exist, and quantities just above and below the limit. I also plan to fix the inventory list so it scrolls all the way down when there are many items.

