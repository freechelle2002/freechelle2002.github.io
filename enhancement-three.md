# Enhancement Three: Databases

[Back to Home](https://freechelle2002.github.io/)

## Artifact

MichelleKDPTracker is an Android inventory tracker app I built in CS-360 Mobile Architecture and Programming in spring 2026. It is written in Java, uses XML for its screens, and saves users and inventory items in a SQLite database. Users can make an account, log in, and add, update, delete, search, and sort their items.

## Why I Included This Artifact

I picked this app for the databases category because my code review found some real problems with how it saved data:

- Passwords were saved exactly as the user typed them, so anyone who got the database file could read them.
- All users shared one inventory, so any account could see or delete anyone's items.
- The tables did not have rules to stop bad data like a blank name or a negative number.
- The onUpgrade method deleted both tables, which would erase everyone's data the first time I changed the database.
- There was no error handling, so a database problem could crash the app.

## What I Changed

- **Hashed and salted passwords.** A hash scrambles the password into a long string that cannot be turned back into the password. A salt is a random value added to each password before it is hashed, so two people with the same password still end up with different hashes. The app saves only the hash and the salt, never the real password. I used PBKDF2WithHmacSHA1 because it works on every Android version my app supports, starting at Android 7.0.
- **Each user only sees their own items.** I added a user_id column to the inventory table so every item is linked to the user who added it. Every add, update, delete, and view now uses the logged-in user's ID.
- **Table rules.** Usernames have to be unique, names and numbers cannot be left empty, and quantity and price cannot be less than 0. This is a second layer of protection behind the input checks from my first enhancement.
- **Safe database upgrade.** I changed the database to version 2 and rewrote onUpgrade so it moves the old data into the new tables instead of deleting it. It even turns old plain-text passwords into hashes.
- **Error handling.** I added try/catch blocks to the database methods, so if something goes wrong, the user sees a "failed" message instead of the app crashing. This came from my instructor's feedback on my first enhancement.

## How the Pieces Work Together

When a user logs in, the login screen gets that user's ID from the database and sends it to the inventory screen. If the inventory screen opens without an ID, it says "Please log in first" and closes. After that, every button sends the user's ID to the database, so only that user's items come back. Those items then go into the same list and HashMap from my second enhancement, so search and sort still work the same way.

![testuser1 logged in with the Notebook item they added](enhancement3-testuser1.png)

![testuser2 created and logged in successfully](enhancement3-testuser2.png)

The first screenshot shows testuser1 logged in with the Notebook item they added. The second shows a second account, testuser2, that was created and logged in. Both passwords are saved as hashes. Because every inventory query includes the logged-in user's ID, testuser2 can only see items that testuser2 adds, and the Notebook item stays private to testuser1.

## Course Outcomes

- **Outcome 5 (security mindset):** I looked for ways someone could misuse the app and fixed them. Hashing protects passwords even if the database file is stolen, and linking items to each user keeps one person from seeing or deleting someone else's data.
- **Outcome 4 (industry tools and techniques):** I used common tools that real apps use, like password hashing, table rules, and a safe upgrade.
- **Trade-off:** Hashing the password many times makes logging in a tiny bit slower, but it makes it much harder for someone to guess passwords, so it is worth it.

## What I Learned

This enhancement showed me that a database can work fine and still not be safe. Before, I thought of the database as just a place to save things. Now I understand why passwords should never be saved as typed, what hashing and salting do, and why an app with accounts needs to check who is asking for the data. I also learned that updating a database carelessly can erase everyone's information, so I have to think about the people who already have data saved.

I had a few challenges. I had to find a hashing method that works on older Android versions. When I changed the database methods, the inventory screen showed errors until I passed the user ID over from the login screen, so I had to make the changes in the right order. The emulator also froze a few times, and once the app would not install, so I had to uninstall it and run it again. When I tested the upgrade with my old account, my old password still worked after it was turned into a hash, which showed me the upgrade worked.

[Back to Home](https://freechelle2002.github.io/)
