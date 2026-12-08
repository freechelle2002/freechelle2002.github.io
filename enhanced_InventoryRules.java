/*
 * File: InventoryRules.java
 * Author: Michelle Thompson
 * Course: CS 499 Computer Science Capstone
 * Date: December 2026
 * Version: 1.0 (new in the final CS 499 ePortfolio)
 * Purpose: Holds the app's inventory rules (input checks, low-stock rules,
 *          search, sort, and low-stock list) in one plain Java class.
 *          Keeping these rules out of the screen code means they can be
 *          tested with fast JUnit unit tests, without the Android emulator.
 */

package com.example.michellekdptracker;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.PriorityQueue;

public final class InventoryRules {

    // Items at or below this quantity count as low stock
    public static final int LOW_STOCK_LIMIT = 5;

    // Upper limits so an unrealistic typo (like 999999999) is rejected
    public static final int MAX_QUANTITY = 1000000;
    public static final double MAX_PRICE = 1000000.0;

    // Returned by the parse methods when the input is not valid
    public static final int INVALID = -1;

    // This class only has static helper methods, so it is never created
    private InventoryRules() {
    }

    // ---------- INPUT VALIDATION ----------

    // Returns the quantity if it is a whole number from 0 to MAX_QUANTITY.
    // Returns INVALID (-1) for blank text, letters, decimals, negatives, or numbers that are too big.
    public static int parseQuantity(String text) {
        if (text == null || text.trim().isEmpty()) {
            return INVALID;
        }
        try {
            int quantity = Integer.parseInt(text.trim());
            if (quantity < 0 || quantity > MAX_QUANTITY) {
                return INVALID;
            }
            return quantity;
        } catch (NumberFormatException e) {
            return INVALID;
        }
    }

    // Returns the price if it is a number from 0 to MAX_PRICE.
    // Returns INVALID (-1) for blank text, letters, negatives, NaN, infinity, or prices that are too big.
    public static double parsePrice(String text) {
        if (text == null || text.trim().isEmpty()) {
            return INVALID;
        }
        try {
            double price = Double.parseDouble(text.trim());
            if (Double.isNaN(price) || Double.isInfinite(price) || price < 0 || price > MAX_PRICE) {
                return INVALID;
            }
            return price;
        } catch (NumberFormatException e) {
            return INVALID;
        }
    }

    // Returns the item ID if it is a whole number of 1 or more, or INVALID (-1) if not.
    public static int parseItemId(String text) {
        if (text == null || text.trim().isEmpty()) {
            return INVALID;
        }
        try {
            int id = Integer.parseInt(text.trim());
            return id > 0 ? id : INVALID;
        } catch (NumberFormatException e) {
            return INVALID;
        }
    }

    // ---------- LOW-STOCK RULES ----------

    public static boolean isLowStock(int quantity) {
        return quantity >= 0 && quantity <= LOW_STOCK_LIMIT;
    }

    // Decides if a low-stock text should be sent.
    // A text is only sent when an item FIRST drops to the limit or below.
    // oldQuantity is null for a brand-new item.
    // Example: 10 -> 4 sends a text, but 4 -> 3 does not, because the user was already warned.
    // This prevents duplicate or unnecessary SMS messages.
    public static boolean shouldSendLowStockAlert(Integer oldQuantity, int newQuantity) {
        if (!isLowStock(newQuantity)) {
            return false;
        }
        return oldQuantity == null || !isLowStock(oldQuantity);
    }

    // ---------- SEARCH (HashMap) ----------

    // Makes the search key: trimmed and lowercase, so "Pens", " pens " and "PENS" all match.
    public static String nameKey(String name) {
        return name == null ? "" : name.trim().toLowerCase(Locale.ROOT);
    }

    // Builds the search index in O(n) time and O(n) extra space.
    // Each name maps to a LIST of items, so two items with the same name are both kept.
    public static Map<String, List<InventoryItem>> buildNameIndex(List<InventoryItem> items) {
        Map<String, List<InventoryItem>> index = new HashMap<>();
        for (InventoryItem item : items) {
            String key = nameKey(item.getName());
            List<InventoryItem> matches = index.get(key);
            if (matches == null) {
                matches = new ArrayList<>();
                index.put(key, matches);
            }
            matches.add(item);
        }
        return index;
    }

    // Finds every item with this name in O(1) average time.
    // Returns an empty list (never null) when nothing matches.
    public static List<InventoryItem> findByName(Map<String, List<InventoryItem>> index, String name) {
        List<InventoryItem> matches = index.get(nameKey(name));
        if (matches == null) {
            return Collections.emptyList();
        }
        return new ArrayList<>(matches);
    }

    // The old way, kept for comparison in the benchmark test: checks every item, O(n) time.
    public static List<InventoryItem> findByNameLinear(List<InventoryItem> items, String name) {
        String key = nameKey(name);
        List<InventoryItem> matches = new ArrayList<>();
        for (InventoryItem item : items) {
            if (nameKey(item.getName()).equals(key)) {
                matches.add(item);
            }
        }
        return matches;
    }

    // ---------- SORT ----------

    // Sorts a copy with Java's built-in sort, O(n log n) time.
    // The original list is not changed.
    public static List<InventoryItem> sortedCopy(List<InventoryItem> items, Comparator<InventoryItem> comparator) {
        List<InventoryItem> sorted = new ArrayList<>(items);
        sorted.sort(comparator);
        return sorted;
    }

    public static Comparator<InventoryItem> byName() {
        return Comparator.comparing(InventoryItem::getName, String.CASE_INSENSITIVE_ORDER);
    }

    public static Comparator<InventoryItem> byQuantity() {
        return Comparator.comparingInt(InventoryItem::getQuantity);
    }

    public static Comparator<InventoryItem> byPrice() {
        return Comparator.comparingDouble(InventoryItem::getPrice);
    }

    // ---------- LOW-STOCK LIST (PriorityQueue) ----------

    // Returns the low-stock items, lowest quantity first.
    // Uses a PriorityQueue (min-heap): each add/remove is O(log n), so the whole list is O(n log n).
    public static List<InventoryItem> lowStockItems(List<InventoryItem> items) {
        PriorityQueue<InventoryItem> queue = new PriorityQueue<>(byQuantity());
        for (InventoryItem item : items) {
            if (isLowStock(item.getQuantity())) {
                queue.add(item);
            }
        }
        List<InventoryItem> result = new ArrayList<>();
        while (!queue.isEmpty()) {
            result.add(queue.poll());
        }
        return result;
    }
}