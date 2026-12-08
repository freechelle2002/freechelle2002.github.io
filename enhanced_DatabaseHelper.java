/*
 * File: DatabaseHelper.java
 * Author: Michelle Thompson
 * Course: CS 499 Computer Science Capstone
 * Date: December 2026
 * Version: 3.1 (final ePortfolio version)
 * Purpose: Manages the SQLite database for the app, including the
 *          users table and the inventory table.
 * Enhancements:
 *   - Passwords are salted and hashed (PBKDF2) instead of saved as plain text.
 *   - Each inventory item is linked to the user who created it (user_id),
 *     so each user only sees and changes their own items.
 *   - NOT NULL and CHECK constraints stop bad data (like negative
 *     quantities or prices) from getting into the database.
 *   - onUpgrade moves old data to the new tables instead of deleting it.
 *   - Database calls are wrapped in try/catch so errors don't crash the app.
 */

package com.example.michellekdptracker;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.SQLException;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.util.Base64;
import android.util.Log;

import java.security.MessageDigest;
import java.security.SecureRandom;
import java.security.spec.KeySpec;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String TAG = "DatabaseHelper";

    // DATABASE INFO
    private static final String DATABASE_NAME = "KDPTracker.db";
    // Version 2 adds password hashing, user_id, and constraints
    private static final int DATABASE_VERSION = 2;

    // USER TABLE
    public static final String TABLE_USERS = "users";
    public static final String COL_USER_ID = "id";
    public static final String COL_USERNAME = "username";
    public static final String COL_PASSWORD = "password"; // now stores the HASH, not the real password
    public static final String COL_SALT = "salt";

    // INVENTORY TABLE
    public static final String TABLE_INVENTORY = "inventory";
    public static final String COL_ITEM_ID = "item_id";
    public static final String COL_ITEM_NAME = "item_name";
    public static final String COL_QUANTITY = "quantity";
    public static final String COL_PRICE = "price";
    public static final String COL_OWNER_ID = "user_id"; // links each item to a user

    // PASSWORD HASHING SETTINGS
    // PBKDF2WithHmacSHA1 works on every Android version this app supports (minSdk 24).
    // Running the hash many times makes guessing passwords much slower for an attacker.
    private static final String HASH_ALGORITHM = "PBKDF2WithHmacSHA1";
    private static final int HASH_ITERATIONS = 10000;
    private static final int HASH_KEY_LENGTH = 256; // bits
    private static final int SALT_LENGTH = 16;      // bytes

    // Returned by getUserId() when the login is wrong
    public static final int INVALID_USER = -1;

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    // Used only by the database tests: passing null for the name makes a
    // temporary in-memory database, so tests never touch the real saved data.
    DatabaseHelper(Context context, String databaseName) {
        super(context, databaseName, null, DATABASE_VERSION);
    }

    // Turns on foreign keys so an item can't point to a user that doesn't exist
    @Override
    public void onConfigure(SQLiteDatabase db) {
        super.onConfigure(db);
        db.setForeignKeyConstraintsEnabled(true);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        createUsersTable(db);
        createInventoryTable(db);
    }

    private void createUsersTable(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE " + TABLE_USERS + " ("
                + COL_USER_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COL_USERNAME + " TEXT NOT NULL UNIQUE, "
                + COL_PASSWORD + " TEXT NOT NULL, "
                + COL_SALT + " TEXT NOT NULL)");
    }

    private void createInventoryTable(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE " + TABLE_INVENTORY + " ("
                + COL_ITEM_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COL_ITEM_NAME + " TEXT NOT NULL, "
                + COL_QUANTITY + " INTEGER NOT NULL CHECK (" + COL_QUANTITY + " >= 0), "
                + COL_PRICE + " REAL NOT NULL CHECK (" + COL_PRICE + " >= 0), "
                + COL_OWNER_ID + " INTEGER NOT NULL, "
                + "FOREIGN KEY (" + COL_OWNER_ID + ") REFERENCES "
                + TABLE_USERS + "(" + COL_USER_ID + ") ON DELETE CASCADE)");
    }

    // Old version dropped (deleted) both tables, which lost all data.
    // New version copies the old data into the new tables instead.
    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        if (oldVersion < 2) {
            db.beginTransaction();
            try {
                db.execSQL("ALTER TABLE " + TABLE_USERS + " RENAME TO users_old");
                db.execSQL("ALTER TABLE " + TABLE_INVENTORY + " RENAME TO inventory_old");
                createUsersTable(db);
                createInventoryTable(db);

                // Move each old user over and hash their old plain-text password
                Cursor users = db.rawQuery("SELECT id, username, password FROM users_old", null);
                try {
                    while (users.moveToNext()) {
                        String salt = generateSalt();
                        ContentValues values = new ContentValues();
                        values.put(COL_USER_ID, users.getInt(0));
                        values.put(COL_USERNAME, users.getString(1));
                        values.put(COL_PASSWORD, hashPassword(users.getString(2), salt));
                        values.put(COL_SALT, salt);
                        db.insert(TABLE_USERS, null, values);
                    }
                } finally {
                    users.close();
                }

                // Old items didn't have an owner, so give them to the first account.
                // MAX(..., 0) fixes any negative numbers so they pass the new CHECK rules.
                db.execSQL("INSERT INTO " + TABLE_INVENTORY + " ("
                        + COL_ITEM_ID + ", " + COL_ITEM_NAME + ", " + COL_QUANTITY + ", "
                        + COL_PRICE + ", " + COL_OWNER_ID + ") "
                        + "SELECT item_id, IFNULL(item_name, 'Unnamed item'), "
                        + "MAX(IFNULL(quantity, 0), 0), MAX(IFNULL(price, 0), 0), "
                        + "(SELECT MIN(" + COL_USER_ID + ") FROM " + TABLE_USERS + ") "
                        + "FROM inventory_old "
                        + "WHERE (SELECT COUNT(*) FROM " + TABLE_USERS + ") > 0");

                db.execSQL("DROP TABLE users_old");
                db.execSQL("DROP TABLE inventory_old");
                db.setTransactionSuccessful();
            } finally {
                db.endTransaction();
            }
        }
    }

    // ---------- PASSWORD SECURITY ----------

    // Makes a random salt so two users with the same password get different hashes
    private static String generateSalt() {
        byte[] salt = new byte[SALT_LENGTH];
        new SecureRandom().nextBytes(salt);
        return Base64.encodeToString(salt, Base64.NO_WRAP);
    }

    // Turns a password + salt into a hash. The real password is never saved.
    private static String hashPassword(String password, String salt) {
        try {
            byte[] saltBytes = Base64.decode(salt, Base64.NO_WRAP);
            KeySpec spec = new PBEKeySpec(password.toCharArray(), saltBytes,
                    HASH_ITERATIONS, HASH_KEY_LENGTH);
            SecretKeyFactory factory = SecretKeyFactory.getInstance(HASH_ALGORITHM);
            byte[] hash = factory.generateSecret(spec).getEncoded();
            return Base64.encodeToString(hash, Base64.NO_WRAP);
        } catch (Exception e) {
            throw new IllegalStateException("Could not hash password", e);
        }
    }

    // ---------- USER METHODS ----------

    public boolean insertUser(String username, String password) {
        try {
            SQLiteDatabase db = this.getWritableDatabase();
            String salt = generateSalt();
            ContentValues values = new ContentValues();
            values.put(COL_USERNAME, username);
            values.put(COL_PASSWORD, hashPassword(password, salt));
            values.put(COL_SALT, salt);
            long result = db.insert(TABLE_USERS, null, values);
            return result != -1;
        } catch (SQLException | IllegalStateException e) {
            Log.e(TAG, "insertUser failed", e);
            return false;
        }
    }

    // Returns the user's ID if the username and password match, or INVALID_USER (-1) if not
    public int getUserId(String username, String password) {
        Cursor cursor = null;
        try {
            SQLiteDatabase db = this.getReadableDatabase();
            cursor = db.rawQuery("SELECT " + COL_USER_ID + ", " + COL_PASSWORD + ", " + COL_SALT
                            + " FROM " + TABLE_USERS + " WHERE " + COL_USERNAME + "=?",
                    new String[]{username});
            if (cursor.moveToFirst()) {
                int id = cursor.getInt(0);
                String savedHash = cursor.getString(1);
                String salt = cursor.getString(2);
                String typedHash = hashPassword(password, salt);
                // MessageDigest.isEqual compares safely without leaking timing info
                if (MessageDigest.isEqual(savedHash.getBytes(), typedHash.getBytes())) {
                    return id;
                }
            }
            return INVALID_USER;
        } catch (SQLException | IllegalStateException e) {
            Log.e(TAG, "getUserId failed", e);
            return INVALID_USER;
        } finally {
            if (cursor != null) {
                cursor.close();
            }
        }
    }

    // Kept so older code still works; it now uses the hashed password check
    public boolean checkUser(String username, String password) {
        return getUserId(username, password) != INVALID_USER;
    }

    public boolean usernameExists(String username) {
        Cursor cursor = null;
        try {
            SQLiteDatabase db = this.getReadableDatabase();
            cursor = db.rawQuery("SELECT " + COL_USER_ID + " FROM " + TABLE_USERS
                    + " WHERE " + COL_USERNAME + "=?", new String[]{username});
            return cursor.getCount() > 0;
        } catch (SQLException e) {
            Log.e(TAG, "usernameExists failed", e);
            return false;
        } finally {
            if (cursor != null) {
                cursor.close();
            }
        }
    }

    // ---------- INVENTORY METHODS (CRUD) ----------
    // Every method needs the userId, so a user can only touch their own items.

    public boolean insertItem(int userId, String name, int quantity, double price) {
        try {
            SQLiteDatabase db = this.getWritableDatabase();
            ContentValues values = new ContentValues();
            values.put(COL_ITEM_NAME, name);
            values.put(COL_QUANTITY, quantity);
            values.put(COL_PRICE, price);
            values.put(COL_OWNER_ID, userId);
            long result = db.insert(TABLE_INVENTORY, null, values);
            return result != -1;
        } catch (SQLException e) {
            Log.e(TAG, "insertItem failed", e);
            return false;
        }
    }

    // Column order stays item_id, item_name, quantity, price
    // so InventoryActivity can keep reading columns 0, 1, 2, 3.
    public Cursor getAllItems(int userId) {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery("SELECT " + COL_ITEM_ID + ", " + COL_ITEM_NAME + ", "
                + COL_QUANTITY + ", " + COL_PRICE + " FROM " + TABLE_INVENTORY
                + " WHERE " + COL_OWNER_ID + "=?", new String[]{String.valueOf(userId)});
    }

    public boolean updateItem(int userId, int id, String name, int quantity, double price) {
        try {
            SQLiteDatabase db = this.getWritableDatabase();
            ContentValues values = new ContentValues();
            values.put(COL_ITEM_NAME, name);
            values.put(COL_QUANTITY, quantity);
            values.put(COL_PRICE, price);
            int rows = db.update(TABLE_INVENTORY, values,
                    COL_ITEM_ID + "=? AND " + COL_OWNER_ID + "=?",
                    new String[]{String.valueOf(id), String.valueOf(userId)});
            return rows > 0;
        } catch (SQLException e) {
            Log.e(TAG, "updateItem failed", e);
            return false;
        }
    }

    public boolean deleteItem(int userId, int id) {
        try {
            SQLiteDatabase db = this.getWritableDatabase();
            int rows = db.delete(TABLE_INVENTORY,
                    COL_ITEM_ID + "=? AND " + COL_OWNER_ID + "=?",
                    new String[]{String.valueOf(id), String.valueOf(userId)});
            return rows > 0;
        } catch (SQLException e) {
            Log.e(TAG, "deleteItem failed", e);
            return false;
        }
    }
}