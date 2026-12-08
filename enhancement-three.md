# Enhancement Three: Databases

[Home](./) | [Enhancement One](enhancement-one.md) | [Enhancement Two](enhancement-two.md) | [Enhancement Three](enhancement-three.md) | [Code](code.md)

## Artifact

For this enhancement, I used the same app from my first two enhancements, **MichelleKDPTracker**. It is an Android inventory app I made in CS-360 Mobile Architecture and Programming in spring 2026. It is written in Java, the screens are made with XML, and it saves users and inventory items in a SQLite database. Users can make an account, log in, and add, update, delete, search, and sort their items.

## Why I Included This Artifact

My code review found some real problems with how the app saved data. Passwords were saved exactly as the user typed them, so anyone who got the database file could read them. All users shared one inventory, so any account could see or delete anyone's items. The tables did not have rules to stop bad data like a blank name or a negative number. The onUpgrade method deleted both tables, which would erase everyone's data the first time I changed the database. There was also no error handling, so a database problem could crash the app.

## What I Changed

- **Hashed and salted passwords.** A hash scrambles the password into a long string that cannot be turned back into the password. A salt is a random value added to each password before it is hashed, so two people with the same password still end up with different hashes. The app saves only the hash and the salt, never the real password. When someone logs in, the app hashes what they typed the same way and checks if it matches. I used PBKDF2WithHmacSHA1 because it works on every Android version my app supports, starting at Android 7.0. Each password gets its own random 16-byte salt from SecureRandom and is run through PBKDF2 **10,000 times** to make a 256-bit hash. That only adds a tiny delay for a real user logging in once, but an attacker trying millions of guesses has to repeat all 10,000 rounds for every guess. A higher count would be stronger but slower on older phones, so 10,000 was my balance. Hashes are compared with MessageDigest.isEqual, which does not give away timing clues.
- **Each user has their own items.** I added a user_id column to the inventory table with a foreign key to the users table. Every add, update, delete, and view now uses the logged-in user's ID, so people only see and change their own items.
- **Table rules.** Usernames have to be unique, names and numbers cannot be left empty, and quantity and price cannot be less than 0 (NOT NULL, UNIQUE, and CHECK constraints). This is a second layer of protection behind the input checks from Enhancement One.
- **Safe upgrade.** I changed the database to version 2 and rewrote onUpgrade so it moves the old data into the new tables instead of deleting it. It also turns old plain-text passwords into hashes. It all runs inside a transaction, so if any step fails, nothing is changed.
- **Error handling.** The database methods use try/catch, so if something goes wrong, the user sees a "failed" message instead of the app crashing.

## How the Pieces Work Together

When a user logs in, the login screen gets that user's ID from the database and sends it to the inventory screen. If the inventory screen opens without an ID, it says "Please log in first" and closes. After that, every button sends the user's ID to the database, so only that user's items come back. All queries still use ? placeholders, which keeps what the user types from being run as SQL. The items then go into the same list and HashMap from Enhancement Two, so search and sort still work the same way.

Screenshots from the emulator, first testuser1, then a second account, testuser2:

![testuser1 screenshot](enhancement3-testuser1.png)

![testuser2 screenshot](enhancement3-testuser2.png)

## Course Outcomes

This enhancement fully meets Outcome 5, a security mindset, because I looked for ways someone could misuse the app, fixed them, and then wrote tests that try those attacks. Hashing protects passwords even if the database file is stolen, and linking items to each user keeps one person from seeing or deleting someone else's data. It also meets Outcome 4, because I used common tools that real apps use, like password hashing, table rules, foreign keys, transactions, a safe upgrade, and automated tests. There was a trade-off too. Hashing the password 10,000 times makes logging in a tiny bit slower, but it makes guessing passwords much slower for an attacker, so it is worth it.

## What I Learned

This enhancement showed me that a database can work fine and still not be safe. I now understand why passwords should never be saved as typed, what hashing and salting do, and why an app with accounts needs to check who is asking for the data. I also learned that updating a database carelessly can erase everyone's information. My challenges were finding a hashing method that works on older Android versions, making the code changes in the right order, and an emulator that kept freezing. When I tested the upgrade with my old account, my old password still worked after it was turned into a hash, which showed me the upgrade worked.

## How I Used Feedback

My instructor suggested automated tests for incorrect passwords, duplicate usernames, and invalid inventory values, testing whether one user can update or delete another user's item by typing its item ID, and more detail on the hashing iteration count (added above).

**Testing:** I wrote 9 database tests in **DatabaseHelperTest**. Each one uses a temporary in-memory database, so real data is never touched. They run with Robolectric, a tool that runs Android code and SQLite right on the computer. I switched to it when my emulator kept freezing. All 9 pass:

- Correct password logs in; wrong or blank password is rejected; unknown username is rejected
- Duplicate username is rejected
- The real password is never saved, every user has a salt, and two users with the same password get different hashes
- A normal item saves; the database itself blocks a negative quantity or price
- Updating or deleting an item ID that does not exist fails
- **testuser2 types in testuser1's item ID and tries to see, update, and delete it: all blocked, and testuser1's item is unchanged**

![Database tests passing in Android Studio](tests-database.png)

## Code

- [Original code (before enhancements)](code.md#original-code)
- [Enhanced code](code.md#enhanced-code), including [DatabaseHelper.java](https://github.com/freechelle2002/freechelle2002.github.io/blob/main/code/enhanced/DatabaseHelper.java) and [DatabaseHelperTest.java](https://github.com/freechelle2002/freechelle2002.github.io/blob/main/code/enhanced/test/DatabaseHelperTest.java)

**AI Acknowledgment:** I used Claude (Anthropic) to walk me through the code changes step by step, provide code examples that I added to my project and tested myself, and help organize and word this page.
