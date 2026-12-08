# Enhancement Two: Algorithms and Data Structures

[Home](./) | [Enhancement One](enhancement-one.md) | [Enhancement Two](enhancement-two.md) | [Enhancement Three](enhancement-three.md) | [Code](code.md)

## Artifact

For this enhancement, I used the same app from my first enhancement, **MichelleKDPTracker**. It is an Android inventory tracker app I built in CS-360 Mobile Architecture and Programming in spring 2026. It is written in Java, uses XML for its screens, and stores inventory items in a SQLite database. Users can log in and add, update, delete, and view items that each have a name, quantity, and price.

## Why I Included This Artifact

My code review showed that the app had no way to search or sort the inventory. The original displayItems method pulled every row from the database and added each one to a block of text in the order it was added. To find one item, a user had to look through every item, which takes O(n) time, where n is the number of items. That is fine with a few items, but a real inventory can have hundreds or thousands, and it would get slow and hard to use.

## What I Changed

- **Search by name with a HashMap.** When the items are loaded, each one is stored in a HashMap with its name in lowercase as the key, so "Pens" and "pens" both match. Each name points to a **list** of items, so if two items have the same name, both are kept and both show up in the results. Looking up an item in a HashMap takes O(1) time on average, so the search stays fast no matter how big the inventory gets, instead of O(n) for checking every item.
- **Sort by name, quantity, or price.** These buttons use Java's built-in sort with a Comparator, which runs in O(n log n) time. That is much faster than a simple sort like bubble sort, which takes O(n²) time. I sort a copy of the list so the original order is kept.
- **Show Low Stock with a PriorityQueue.** A PriorityQueue works like a min-heap. Every item at or below the low-stock limit of 5 is added to the queue, then removed in order so the lowest quantity always comes first. Adding or removing an item takes O(log n) time, so building the whole low-stock list takes O(n log n) time.

## How the Pieces Work Together

When the user adds, updates, or deletes an item, the change is saved to the SQLite database first, and then displayItems runs. That calls a new loadItems method, which reads every row from the database one time and puts each item into both an ArrayList (used for sorting) and the HashMap (used for searching). Building these takes O(n) time, but it only happens when the data changes. After that, every search uses the HashMap without going back to the database, and every sort or low-stock check uses the list that is already loaded. A new showItems method then hands the results to the InventoryAdapter, which tells the RecyclerView which rows to show. This also split up the code: getting the data and showing the data used to be mixed together in one method, and now each part has its own method. In the final version, the search, sort, and low-stock logic live in a new **InventoryRules** class, so they can be unit tested without the emulator. I also added comments in the code that explain the Big O time for each feature.

Searching for "pen" returns only the Pen item:

![Search result showing only the Pen item](enhancement2-search.png)

The low-stock list shows only the item at the limit:

![Low-stock list showing Scissors with a quantity of 5](enhancement2-lowstock.png)

## Course Outcomes

This enhancement fully meets Outcome 3, because I chose data structures that solve real problems in the app, explained their time and space complexity, measured the difference with a benchmark, and managed the trade-offs. The HashMap uses about one extra entry per item, which is O(n) extra space, and the list and HashMap are rebuilt in O(n) time after each add, update, or delete. That is worth it, because changes happen one at a time when a person taps a button, while searches can happen again and again, and each search stays O(1) on average. Mapping each name to a list fixed the duplicate-name problem, with the small cost of one list per name. It also meets Outcome 4, because search, sorting, and a low-stock list are features a real business would use to manage its inventory. It connects to Outcome 5 too: the search looks up names in the HashMap instead of building a SQL query from what the user types, so the search box cannot be used to send harmful commands to the database. Outcomes 1 and 2 are shown more in my code review, narratives, and comments.

## What I Learned

This enhancement helped Big O finally make sense to me. Adding it to my own app showed me how the choice of data structure changes how the app acts as it grows. A HashMap is like a filing cabinet with a labeled drawer for each item, a PriorityQueue keeps the most important item at the front, and Java's built-in sort is already efficient, so I do not need to write my own. I also learned it is better to load data once and reuse it than to go back to the database every time a button is clicked. One challenge was deciding where the data should be loaded so the search is truly O(1) and does not reload everything each time. Running the benchmark was one of my favorite parts, because it turned Big O from a formula into real numbers.

## How I Used Feedback

My instructor suggested finishing the unit tests, measuring performance with different inventory sizes, mapping each name to a collection of items, explaining space complexity and rebuild costs, and fixing the scrolling issue. I did all of these: duplicate names and space/rebuild costs are covered above, and I changed the screen's ScrollView to a NestedScrollView for the scrolling issue. (My emulator kept freezing in the final week, so I confirmed that change by building the app and running all tests, but I could not record it scrolling.)

**Benchmark:** 1,000 searches for the last item, old way (check every item) vs. HashMap:

| Items | Old way, check every item | New way, HashMap |
|---|---|---|
| 1,000 | 274 ms | 1 ms |
| 10,000 | 588 ms | 0 ms |
| 100,000 | 10,218 ms | 2 ms |

The old way grows with the inventory (O(n)), while the HashMap stays almost instant (O(1) average). Exact times depend on the computer, but the pattern matches the Big O analysis.

![Benchmark results in Android Studio](enhancement2-benchmark.png)

**Unit tests** (all pass) check search with different upper and lower case and extra spaces, two items with the same name, a name that does not exist, an empty inventory, that the HashMap and one-by-one search always agree, sorting by quantity, price, and name, that sorting does not change the original list, and that the low-stock list only includes items at or below 5, lowest first.

## Code

- [Original code (before enhancements)](code.md#original-code)
- [Enhanced code](code.md#enhanced-code), including [InventoryRules.java](https://github.com/freechelle2002/freechelle2002.github.io/blob/main/code/enhanced/InventoryRules.java) and [SearchBenchmarkTest.java](https://github.com/freechelle2002/freechelle2002.github.io/blob/main/code/enhanced/test/SearchBenchmarkTest.java)

**AI Acknowledgment:** I used Claude (Anthropic) to walk me through the code changes step by step, provide code examples that I added to my project and tested myself, and help organize and word this page.
