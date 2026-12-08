/*
 * File: InventoryRulesTest.java
 * Author: Michelle Thompson
 * Course: CS 499 Computer Science Capstone
 * Date: December 2026
 * Purpose: JUnit unit tests for InventoryRules. These run on the computer
 *          (no emulator needed) and check input validation, the low-stock
 *          limit, duplicate SMS prevention, search, sorting, and the
 *          low-stock list, including edge cases from instructor feedback.
 */

package com.example.michellekdptracker;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

public class InventoryRulesTest {

    // Small sample inventory used by several tests
    private List<InventoryItem> sampleItems() {
        return Arrays.asList(
                new InventoryItem(1, "Pens", 22, 1.50),
                new InventoryItem(2, "Paper", 5, 4.00),
                new InventoryItem(3, "Scissors", 6, 6.50),
                new InventoryItem(4, "Tape", 3, 1.50),
                new InventoryItem(5, "pens", 2, 2.00));   // same name as item 1, different case
    }

    // ---------- QUANTITY VALIDATION ----------

    @Test
    public void parseQuantity_acceptsValidNumbers() {
        assertEquals(0, InventoryRules.parseQuantity("0"));
        assertEquals(12, InventoryRules.parseQuantity("12"));
        assertEquals(7, InventoryRules.parseQuantity("  7  "));
        assertEquals(InventoryRules.MAX_QUANTITY,
                InventoryRules.parseQuantity(String.valueOf(InventoryRules.MAX_QUANTITY)));
    }

    @Test
    public void parseQuantity_rejectsBadInput() {
        assertEquals(InventoryRules.INVALID, InventoryRules.parseQuantity(""));
        assertEquals(InventoryRules.INVALID, InventoryRules.parseQuantity("   "));
        assertEquals(InventoryRules.INVALID, InventoryRules.parseQuantity(null));
        assertEquals(InventoryRules.INVALID, InventoryRules.parseQuantity("abc"));
        assertEquals(InventoryRules.INVALID, InventoryRules.parseQuantity("2.5"));
        assertEquals(InventoryRules.INVALID, InventoryRules.parseQuantity("-1"));
    }

    @Test
    public void parseQuantity_rejectsUnusuallyLargeQuantities() {
        // One over the limit, and a number too big to even fit in an int
        assertEquals(InventoryRules.INVALID,
                InventoryRules.parseQuantity(String.valueOf(InventoryRules.MAX_QUANTITY + 1)));
        assertEquals(InventoryRules.INVALID, InventoryRules.parseQuantity("99999999999"));
    }

    // ---------- PRICE VALIDATION ----------

    @Test
    public void parsePrice_acceptsValidPrices() {
        assertEquals(0.0, InventoryRules.parsePrice("0"), 0.0001);
        assertEquals(4.99, InventoryRules.parsePrice("4.99"), 0.0001);
        assertEquals(10.0, InventoryRules.parsePrice(" 10 "), 0.0001);
    }

    @Test
    public void parsePrice_rejectsNegativeAndBadPrices() {
        assertEquals(InventoryRules.INVALID, InventoryRules.parsePrice("-0.01"), 0.0001);
        assertEquals(InventoryRules.INVALID, InventoryRules.parsePrice("-5"), 0.0001);
        assertEquals(InventoryRules.INVALID, InventoryRules.parsePrice("abc"), 0.0001);
        assertEquals(InventoryRules.INVALID, InventoryRules.parsePrice(""), 0.0001);
        assertEquals(InventoryRules.INVALID, InventoryRules.parsePrice(null), 0.0001);
        assertEquals(InventoryRules.INVALID, InventoryRules.parsePrice("NaN"), 0.0001);
        assertEquals(InventoryRules.INVALID, InventoryRules.parsePrice("Infinity"), 0.0001);
        assertEquals(InventoryRules.INVALID, InventoryRules.parsePrice("2000000"), 0.0001);
    }

    // ---------- ITEM ID VALIDATION ----------

    @Test
    public void parseItemId_acceptsPositiveWholeNumbers() {
        assertEquals(1, InventoryRules.parseItemId("1"));
        assertEquals(42, InventoryRules.parseItemId(" 42 "));
    }

    @Test
    public void parseItemId_rejectsInvalidIds() {
        assertEquals(InventoryRules.INVALID, InventoryRules.parseItemId("0"));
        assertEquals(InventoryRules.INVALID, InventoryRules.parseItemId("-3"));
        assertEquals(InventoryRules.INVALID, InventoryRules.parseItemId("abc"));
        assertEquals(InventoryRules.INVALID, InventoryRules.parseItemId("1.5"));
        assertEquals(InventoryRules.INVALID, InventoryRules.parseItemId(""));
        assertEquals(InventoryRules.INVALID, InventoryRules.parseItemId("99999999999"));
    }

    // ---------- LOW-STOCK LIMIT (just above and just below) ----------

    @Test
    public void isLowStock_checksValuesAroundTheLimit() {
        int limit = InventoryRules.LOW_STOCK_LIMIT;
        assertTrue(InventoryRules.isLowStock(limit - 1));   // just below
        assertTrue(InventoryRules.isLowStock(limit));       // exactly at the limit
        assertFalse(InventoryRules.isLowStock(limit + 1));  // just above
        assertTrue(InventoryRules.isLowStock(0));
        assertFalse(InventoryRules.isLowStock(-1));
    }

    // ---------- DUPLICATE SMS PREVENTION ----------

    @Test
    public void lowStockAlert_sentForNewLowItem() {
        assertTrue(InventoryRules.shouldSendLowStockAlert(null, 3));
        assertFalse(InventoryRules.shouldSendLowStockAlert(null, 6));
    }

    @Test
    public void lowStockAlert_sentOnlyWhenCrossingTheLimit() {
        assertTrue(InventoryRules.shouldSendLowStockAlert(10, 5));   // drops to the limit: warn
        assertTrue(InventoryRules.shouldSendLowStockAlert(6, 4));    // drops below: warn
        assertFalse(InventoryRules.shouldSendLowStockAlert(4, 3));   // already low: no repeat text
        assertFalse(InventoryRules.shouldSendLowStockAlert(5, 5));   // no change: no repeat text
        assertFalse(InventoryRules.shouldSendLowStockAlert(3, 10));  // restocked: no text
    }

    // ---------- SEARCH ----------

    @Test
    public void search_findsItemIgnoringCaseAndSpaces() {
        Map<String, List<InventoryItem>> index = InventoryRules.buildNameIndex(sampleItems());
        List<InventoryItem> found = InventoryRules.findByName(index, "  TAPE ");
        assertEquals(1, found.size());
        assertEquals(4, found.get(0).getId());
    }

    @Test
    public void search_keepsBothItemsWithTheSameName() {
        Map<String, List<InventoryItem>> index = InventoryRules.buildNameIndex(sampleItems());
        List<InventoryItem> found = InventoryRules.findByName(index, "pens");
        assertEquals(2, found.size());   // "Pens" (id 1) and "pens" (id 5) are both kept
    }

    @Test
    public void search_returnsEmptyListWhenNotFound() {
        Map<String, List<InventoryItem>> index = InventoryRules.buildNameIndex(sampleItems());
        assertTrue(InventoryRules.findByName(index, "Stapler").isEmpty());
    }

    @Test
    public void search_worksOnEmptyInventory() {
        Map<String, List<InventoryItem>> index = InventoryRules.buildNameIndex(new ArrayList<>());
        assertTrue(index.isEmpty());
        assertTrue(InventoryRules.findByName(index, "Pens").isEmpty());
    }

    @Test
    public void search_hashMapAndLinearSearchAgree() {
        List<InventoryItem> items = sampleItems();
        Map<String, List<InventoryItem>> index = InventoryRules.buildNameIndex(items);
        for (String name : new String[]{"Pens", "paper", "Scissors", "Stapler"}) {
            assertEquals(InventoryRules.findByNameLinear(items, name).size(),
                    InventoryRules.findByName(index, name).size());
        }
    }

    // ---------- SORT ----------

    @Test
    public void sort_byQuantityPutsLowestFirst() {
        List<InventoryItem> sorted = InventoryRules.sortedCopy(sampleItems(), InventoryRules.byQuantity());
        assertEquals(2, sorted.get(0).getQuantity());
        assertEquals(22, sorted.get(sorted.size() - 1).getQuantity());
    }

    @Test
    public void sort_byPriceAndByName() {
        List<InventoryItem> byPrice = InventoryRules.sortedCopy(sampleItems(), InventoryRules.byPrice());
        assertEquals(1.50, byPrice.get(0).getPrice(), 0.0001);
        assertEquals(6.50, byPrice.get(byPrice.size() - 1).getPrice(), 0.0001);

        List<InventoryItem> byName = InventoryRules.sortedCopy(sampleItems(), InventoryRules.byName());
        assertEquals("Paper", byName.get(0).getName());
        assertEquals("Tape", byName.get(byName.size() - 1).getName());
    }

    @Test
    public void sort_doesNotChangeTheOriginalList() {
        List<InventoryItem> original = sampleItems();
        InventoryRules.sortedCopy(original, InventoryRules.byQuantity());
        assertEquals(1, original.get(0).getId());
    }

    // ---------- LOW-STOCK LIST ----------

    @Test
    public void lowStockList_onlyLowItemsLowestFirst() {
        List<InventoryItem> low = InventoryRules.lowStockItems(sampleItems());
        assertEquals(3, low.size());                 // pens (2), Tape (3), Paper (5); Scissors (6) is left out
        assertEquals(2, low.get(0).getQuantity());
        assertEquals(3, low.get(1).getQuantity());
        assertEquals(5, low.get(2).getQuantity());
    }

    @Test
    public void lowStockList_emptyInventoryGivesEmptyList() {
        assertTrue(InventoryRules.lowStockItems(new ArrayList<>()).isEmpty());
    }
}
