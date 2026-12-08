/*
 * File: DatabaseHelperTest.java
 * Author: Michelle Thompson
 * Course: CS 499 Computer Science Capstone
 * Date: December 2026
 * Purpose: Tests for DatabaseHelper. They use Robolectric, which runs
 *          Android code (including SQLite) right on the computer, so no
 *          emulator is needed. Each test uses a temporary in-memory
 *          database, so the app's real data is never touched.
 *          They check password hashing, login, duplicate usernames, the
 *          table rules, and that one user cannot see, update, or delete
 *          another user's items.
 */

package com.example.michellekdptracker;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertTrue;

import android.content.Context;
import android.database.Cursor;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 34)
public class DatabaseHelperTest {

    private DatabaseHelper db;

    @Before
    public void setUp() {
        Context context = RuntimeEnvironment.getApplication();
        // null name = temporary in-memory database just for this test
        db = new DatabaseHelper(context, null);
    }

    @After
    public void tearDown() {
        db.close();
    }

    // Helper: counts the rows a user gets back from getAllItems
    private int countItems(int userId) {
        Cursor cursor = db.getAllItems(userId);
        int count = cursor.getCount();
        cursor.close();
        return count;
    }

    // ---------- PASSWORDS AND LOGIN ----------

    @Test
    public void correctPassword_logsIn() {
        assertTrue(db.insertUser("testuser1", "test123"));
        assertNotEquals(DatabaseHelper.INVALID_USER, db.getUserId("testuser1", "test123"));
    }

    @Test
    public void wrongPassword_isRejected() {
        db.insertUser("testuser1", "test123");
        assertEquals(DatabaseHelper.INVALID_USER, db.getUserId("testuser1", "wrongpass"));
        assertEquals(DatabaseHelper.INVALID_USER, db.getUserId("testuser1", ""));
    }

    @Test
    public void unknownUsername_isRejected() {
        assertEquals(DatabaseHelper.INVALID_USER, db.getUserId("nobody", "test123"));
    }

    @Test
    public void duplicateUsername_isRejected() {
        assertTrue(db.insertUser("testuser1", "test123"));
        assertFalse(db.insertUser("testuser1", "different"));
        assertTrue(db.usernameExists("testuser1"));
    }

    @Test
    public void passwordIsStoredAsSaltedHash() {
        db.insertUser("userA", "samePassword");
        db.insertUser("userB", "samePassword");

        Cursor cursor = db.getReadableDatabase().rawQuery(
                "SELECT password, salt FROM users ORDER BY id", null);
        cursor.moveToFirst();
        String hashA = cursor.getString(0);
        String saltA = cursor.getString(1);
        cursor.moveToNext();
        String hashB = cursor.getString(0);
        cursor.close();

        assertNotEquals("samePassword", hashA);   // the real password is never saved
        assertFalse(saltA.isEmpty());             // every user has a salt
        assertNotEquals(hashA, hashB);            // same password, different salt, different hash
    }

    // ---------- TABLE RULES (CHECK constraints) ----------

    @Test
    public void validItem_isSaved() {
        db.insertUser("testuser1", "test123");
        int user = db.getUserId("testuser1", "test123");
        assertTrue(db.insertItem(user, "Notebook", 3, 4.99));
        assertEquals(1, countItems(user));
    }

    @Test
    public void negativeQuantityOrPrice_isBlockedByDatabase() {
        db.insertUser("testuser1", "test123");
        int user = db.getUserId("testuser1", "test123");
        assertFalse(db.insertItem(user, "Bad", -1, 2.00));
        assertFalse(db.insertItem(user, "Bad", 2, -0.50));
        assertEquals(0, countItems(user));
    }

    @Test
    public void invalidItemId_updateAndDeleteFail() {
        db.insertUser("testuser1", "test123");
        int user = db.getUserId("testuser1", "test123");
        assertFalse(db.updateItem(user, 9999, "Ghost", 1, 1.00));
        assertFalse(db.deleteItem(user, 9999));
    }

    // ---------- EACH USER ONLY TOUCHES THEIR OWN ITEMS ----------

    @Test
    public void otherUser_cannotSeeUpdateOrDeleteMyItem() {
        db.insertUser("testuser1", "test123");
        db.insertUser("testuser2", "test123");
        int user1 = db.getUserId("testuser1", "test123");
        int user2 = db.getUserId("testuser2", "test123");

        db.insertItem(user1, "Notebook", 3, 4.99);
        Cursor cursor = db.getAllItems(user1);
        cursor.moveToFirst();
        int notebookId = cursor.getInt(0);
        cursor.close();

        // testuser2 does not see testuser1's item
        assertEquals(0, countItems(user2));

        // testuser2 types in the item ID, but the user_id check blocks it
        assertFalse(db.updateItem(user2, notebookId, "Hacked", 0, 0.00));
        assertFalse(db.deleteItem(user2, notebookId));

        // testuser1's item is still there and unchanged
        cursor = db.getAllItems(user1);
        assertTrue(cursor.moveToFirst());
        assertEquals("Notebook", cursor.getString(1));
        assertEquals(3, cursor.getInt(2));
        cursor.close();
    }
}