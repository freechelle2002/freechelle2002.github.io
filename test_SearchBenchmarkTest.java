/*
 * File: SearchBenchmarkTest.java
 * Author: Michelle Thompson
 * Course: CS 499 Computer Science Capstone
 * Date: December 2026
 * Purpose: Measures how long it takes to search the inventory by name
 *          with the old way (checking every item, O(n)) and the new way
 *          (HashMap lookup, O(1) average) for different inventory sizes.
 *          The times print in the Run window. Exact numbers depend on the
 *          computer, but the pattern shows how each approach grows.
 */

package com.example.michellekdptracker;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class SearchBenchmarkTest {

    private static final int SEARCHES = 1000;

    @Test
    public void compareLinearSearchAndHashMapSearch() {
        int[] sizes = {1000, 10000, 100000};
        System.out.println("Items     | Old way, check every item (ms) | New way, HashMap (ms)");

        for (int size : sizes) {
            // Build a fake inventory with item names Item0, Item1, Item2, ...
            List<InventoryItem> items = new ArrayList<>();
            for (int i = 0; i < size; i++) {
                items.add(new InventoryItem(i + 1, "Item" + i, i % 20, 1.0 + i % 10));
            }
            Map<String, List<InventoryItem>> index = InventoryRules.buildNameIndex(items);

            // Search for the LAST item, the worst case for checking every item
            String target = "Item" + (size - 1);

            long start = System.nanoTime();
            int linearFound = 0;
            for (int i = 0; i < SEARCHES; i++) {
                linearFound += InventoryRules.findByNameLinear(items, target).size();
            }
            long linearMs = (System.nanoTime() - start) / 1000000;

            start = System.nanoTime();
            int hashFound = 0;
            for (int i = 0; i < SEARCHES; i++) {
                hashFound += InventoryRules.findByName(index, target).size();
            }
            long hashMs = (System.nanoTime() - start) / 1000000;

            // Both ways must find the same item every time
            assertEquals(SEARCHES, linearFound);
            assertEquals(SEARCHES, hashFound);

            System.out.printf("%-9d | %-30d | %d%n", size, linearMs, hashMs);
        }
        System.out.println("(" + SEARCHES + " searches for each size)");
    }
}