/*
 * File: InventoryActivity.java
 * Author: Michelle Thompson
 * Course: CS 499 Computer Science Capstone
 * Date: December 2026
 * Version: 3.1 (final ePortfolio version)
 * Purpose: Inventory screen. Lets the logged-in user add, update, delete,
 *          view, search, and sort their own inventory items, and sends a
 *          low-stock text alert when an item first drops to the limit.
 *          The rules for checking input, low stock, search, and sorting
 *          live in InventoryRules so they can be unit tested.
 */

package com.example.michellekdptracker;

import android.Manifest;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.database.SQLException;
import android.os.Bundle;
import android.telephony.SmsManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class InventoryActivity extends AppCompatActivity {

    private EditText editTextItemName;
    private EditText editTextQuantity;
    private EditText editTextPrice;
    private EditText editTextItemId;

    private Button buttonAddItem;
    private Button buttonUpdateItem;
    private Button buttonDeleteItem;
    private Button buttonViewItems;

    private TextView textViewInventory;
    private RecyclerView recyclerViewInventory;
    private EditText editTextSearch;

    // Data structures for the algorithms enhancement:
    // currentItems holds the items shown on screen so they can be sorted.
    // itemsByName is a HashMap that finds items by name in O(1) average time,
    // instead of checking every item one by one in O(n) time.
    // Each name maps to a list, so two items with the same name are both kept.
    private List<InventoryItem> currentItems = new ArrayList<>();
    private Map<String, List<InventoryItem>> itemsByName = new HashMap<>();

    private DatabaseHelper databaseHelper;

    // The ID of the user who logged in. Every database call uses it
    // so each user only sees and changes their own items.
    private int userId;

    // Settings for low-stock text alerts (the low-stock limit is in InventoryRules)
    private static final int SMS_PERMISSION_REQUEST_CODE = 1;
    private static final String ALERT_PHONE_NUMBER = "5554";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_inventory);

        databaseHelper = new DatabaseHelper(this);

        // Get the logged-in user's ID that MainActivity sent over.
        // If there isn't one, go back to the login screen instead of showing data.
        userId = getIntent().getIntExtra("USER_ID", DatabaseHelper.INVALID_USER);
        if (userId == DatabaseHelper.INVALID_USER) {
            Toast.makeText(this, "Please log in first", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        editTextItemName = findViewById(R.id.editTextItemName);
        editTextQuantity = findViewById(R.id.editTextQuantity);
        editTextPrice = findViewById(R.id.editTextPrice);
        editTextItemId = findViewById(R.id.editTextItemId);

        buttonAddItem = findViewById(R.id.buttonAddItem);
        buttonUpdateItem = findViewById(R.id.buttonUpdateItem);
        buttonDeleteItem = findViewById(R.id.buttonDeleteItem);
        buttonViewItems = findViewById(R.id.buttonViewItems);

        textViewInventory = findViewById(R.id.textViewInventory);

        // Set up the inventory list so each item shows as its own row
        recyclerViewInventory = findViewById(R.id.recyclerViewInventory);
        recyclerViewInventory.setLayoutManager(new LinearLayoutManager(this));

        // Search, sort, and low-stock buttons for the algorithms enhancement
        editTextSearch = findViewById(R.id.editTextSearch);
        findViewById(R.id.buttonSearch).setOnClickListener(v -> searchItem());
        findViewById(R.id.buttonSortName).setOnClickListener(v -> sortItems(InventoryRules.byName()));
        findViewById(R.id.buttonSortQuantity).setOnClickListener(v -> sortItems(InventoryRules.byQuantity()));
        findViewById(R.id.buttonSortPrice).setOnClickListener(v -> sortItems(InventoryRules.byPrice()));
        findViewById(R.id.buttonLowStock).setOnClickListener(v -> showLowStock());

        buttonAddItem.setOnClickListener(v -> addItem());
        buttonUpdateItem.setOnClickListener(v -> updateItem());
        buttonDeleteItem.setOnClickListener(v -> deleteItem());
        buttonViewItems.setOnClickListener(v -> displayItems());

        // SMS permission check
        checkSmsPermission();
    }

    private void checkSmsPermission() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.SEND_SMS)
                != PackageManager.PERMISSION_GRANTED) {

            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.SEND_SMS}, SMS_PERMISSION_REQUEST_CODE);
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);

        if (requestCode == SMS_PERMISSION_REQUEST_CODE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                Toast.makeText(this, "SMS Permission Granted", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, "SMS Permission Denied", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void addItem() {
        String name = editTextItemName.getText().toString().trim();
        String quantityText = editTextQuantity.getText().toString().trim();
        String priceText = editTextPrice.getText().toString().trim();

        if (name.isEmpty() || quantityText.isEmpty() || priceText.isEmpty()) {
            Toast.makeText(this, "Please fill in item name, quantity, and price", Toast.LENGTH_SHORT).show();
            return;
        }

        // InventoryRules checks the input so bad values show a message instead of crashing
        int quantity = InventoryRules.parseQuantity(quantityText);
        double price = InventoryRules.parsePrice(priceText);

        if (quantity == InventoryRules.INVALID || price == InventoryRules.INVALID) {
            Toast.makeText(this, "Quantity must be 0 to " + InventoryRules.MAX_QUANTITY
                    + " and price must be 0 to " + (int) InventoryRules.MAX_PRICE, Toast.LENGTH_LONG).show();
            return;
        }

        boolean inserted = databaseHelper.insertItem(userId, name, quantity, price);

        if (inserted) {
            Toast.makeText(this, "Item added", Toast.LENGTH_SHORT).show();
            // A new item has no old quantity, so pass null
            checkLowStock(name, null, quantity);
            clearFields();
            displayItems();
        } else {
            Toast.makeText(this, "Failed to add item", Toast.LENGTH_SHORT).show();
        }
    }

    private void updateItem() {
        String idText = editTextItemId.getText().toString().trim();
        String name = editTextItemName.getText().toString().trim();
        String quantityText = editTextQuantity.getText().toString().trim();
        String priceText = editTextPrice.getText().toString().trim();

        if (idText.isEmpty() || name.isEmpty() || quantityText.isEmpty() || priceText.isEmpty()) {
            Toast.makeText(this, "Please fill in ID, item name, quantity, and price", Toast.LENGTH_SHORT).show();
            return;
        }

        // Check the item ID so letters, zero, or negative values do not crash the app
        int id = InventoryRules.parseItemId(idText);
        if (id == InventoryRules.INVALID) {
            Toast.makeText(this, "Item ID must be a whole number of 1 or more", Toast.LENGTH_SHORT).show();
            return;
        }

        int quantity = InventoryRules.parseQuantity(quantityText);
        double price = InventoryRules.parsePrice(priceText);

        if (quantity == InventoryRules.INVALID || price == InventoryRules.INVALID) {
            Toast.makeText(this, "Quantity must be 0 to " + InventoryRules.MAX_QUANTITY
                    + " and price must be 0 to " + (int) InventoryRules.MAX_PRICE, Toast.LENGTH_LONG).show();
            return;
        }

        // Remember the old quantity so a low-stock text is only sent once
        Integer oldQuantity = findQuantityById(id);

        boolean updated = databaseHelper.updateItem(userId, id, name, quantity, price);

        if (updated) {
            Toast.makeText(this, "Item updated", Toast.LENGTH_SHORT).show();
            checkLowStock(name, oldQuantity, quantity);
            clearFields();
            displayItems();
        } else {
            // Also happens if the ID belongs to another user, because of the user_id check
            Toast.makeText(this, "Update failed: no item with that ID", Toast.LENGTH_SHORT).show();
        }
    }

    private void deleteItem() {
        String idText = editTextItemId.getText().toString().trim();

        if (idText.isEmpty()) {
            Toast.makeText(this, "Please enter item ID", Toast.LENGTH_SHORT).show();
            return;
        }

        int id = InventoryRules.parseItemId(idText);
        if (id == InventoryRules.INVALID) {
            Toast.makeText(this, "Item ID must be a whole number of 1 or more", Toast.LENGTH_SHORT).show();
            return;
        }

        boolean deleted = databaseHelper.deleteItem(userId, id);

        if (deleted) {
            Toast.makeText(this, "Item deleted", Toast.LENGTH_SHORT).show();
            clearFields();
            displayItems();
        } else {
            Toast.makeText(this, "Delete failed: no item with that ID", Toast.LENGTH_SHORT).show();
        }
    }

    // Returns the current quantity of an item, or null if it is not in the list.
    private Integer findQuantityById(int id) {
        if (currentItems.isEmpty()) {
            loadItems();
        }
        for (InventoryItem item : currentItems) {
            if (item.getId() == id) {
                return item.getQuantity();
            }
        }
        return null;
    }

    // Loads this user's items from the database. Each item goes into the list
    // (used for sorting), then the HashMap index is built (used for searching).
    // Building both takes O(n) time and O(n) extra memory, but it only happens
    // when the data changes, so every search after that is O(1) on average.
    private void loadItems() {
        List<InventoryItem> loaded = new ArrayList<>();
        Cursor cursor = null;
        try {
            cursor = databaseHelper.getAllItems(userId);
            while (cursor.moveToNext()) {
                loaded.add(new InventoryItem(
                        cursor.getInt(0),
                        cursor.getString(1),
                        cursor.getInt(2),
                        cursor.getDouble(3)));
            }
        } catch (SQLException e) {
            // A database error shows a message instead of crashing the app
            Toast.makeText(this, "Could not load inventory", Toast.LENGTH_SHORT).show();
        } finally {
            if (cursor != null) {
                cursor.close();
            }
        }
        currentItems = loaded;
        itemsByName = InventoryRules.buildNameIndex(loaded);
    }

    // Shows a list of items as tappable rows. Tapping a row fills in the
    // boxes at the top so the user can update or delete that item.
    private void showItems(List<InventoryItem> items) {
        if (items.isEmpty()) {
            textViewInventory.setText("No inventory items found.");
        } else {
            textViewInventory.setText("Tap an item to edit or delete it");
        }

        InventoryAdapter adapter = new InventoryAdapter(items, item -> {
            editTextItemId.setText(String.valueOf(item.getId()));
            editTextItemName.setText(item.getName());
            editTextQuantity.setText(String.valueOf(item.getQuantity()));
            editTextPrice.setText(String.valueOf(item.getPrice()));
        });
        recyclerViewInventory.setAdapter(adapter);
    }

    // Reloads the items from the database and shows all of them.
    private void displayItems() {
        loadItems();
        showItems(currentItems);
    }

    // Finds items by name using the HashMap, O(1) on average.
    // If more than one item has the same name, all of them are shown.
    private void searchItem() {
        String searchName = editTextSearch.getText().toString().trim();

        if (searchName.isEmpty()) {
            Toast.makeText(this, "Please enter an item name to search", Toast.LENGTH_SHORT).show();
            return;
        }

        // Only load from the database if the data has not been loaded yet
        if (currentItems.isEmpty()) {
            loadItems();
        }

        List<InventoryItem> found = InventoryRules.findByName(itemsByName, searchName);
        showItems(found);
        if (found.isEmpty()) {
            textViewInventory.setText("Item not found: " + searchName);
        }
    }

    // Sorts a copy of the items with Java's built-in sort, O(n log n).
    private void sortItems(Comparator<InventoryItem> comparator) {
        if (currentItems.isEmpty()) {
            loadItems();
        }
        showItems(InventoryRules.sortedCopy(currentItems, comparator));
    }

    // Shows low-stock items, lowest quantity first, using a PriorityQueue (min-heap).
    private void showLowStock() {
        if (currentItems.isEmpty()) {
            loadItems();
        }

        List<InventoryItem> lowStockItems = InventoryRules.lowStockItems(currentItems);
        showItems(lowStockItems);
        if (lowStockItems.isEmpty()) {
            textViewInventory.setText("No items are low on stock.");
        } else {
            textViewInventory.setText("Low stock items (lowest quantity first)");
        }
    }

    // Sends a low-stock text only when an item FIRST drops to the limit or below,
    // so the user is not sent the same warning over and over.
    // If SMS permission was not given, it shows an on-screen message instead.
    private void checkLowStock(String name, Integer oldQuantity, int newQuantity) {
        if (!InventoryRules.shouldSendLowStockAlert(oldQuantity, newQuantity)) {
            return;
        }

        String message = "Low stock alert: " + name + " has only " + newQuantity + " left.";

        if (ContextCompat.checkSelfPermission(this, Manifest.permission.SEND_SMS)
                == PackageManager.PERMISSION_GRANTED) {
            try {
                SmsManager smsManager = SmsManager.getDefault();
                smsManager.sendTextMessage(ALERT_PHONE_NUMBER, null, message, null, null);
                Toast.makeText(this, "Low-stock text sent for " + name, Toast.LENGTH_SHORT).show();
            } catch (Exception e) {
                Toast.makeText(this, message, Toast.LENGTH_LONG).show();
            }
        } else {
            Toast.makeText(this, message, Toast.LENGTH_LONG).show();
        }
    }

    private void clearFields() {
        editTextItemId.setText("");
        editTextItemName.setText("");
        editTextQuantity.setText("");
        editTextPrice.setText("");
    }
}