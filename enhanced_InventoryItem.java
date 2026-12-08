/*
 * File: InventoryItem.java
 * Author: Michelle Thompson
 * Course: CS 499 Computer Science Capstone
 * Date: November 2026
 * Version: 1.0 (new in the CS 499 enhancement)
 * Purpose: Holds the information for one inventory item so it can be
 *          shown as its own row in the inventory list.
 */

package com.example.michellekdptracker;

public class InventoryItem {

    private final int id;
    private final String name;
    private final int quantity;
    private final double price;

    public InventoryItem(int id, String name, int quantity, double price) {
        this.id = id;
        this.name = name;
        this.quantity = quantity;
        this.price = price;
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public int getQuantity() {
        return quantity;
    }

    public double getPrice() {
        return price;
    }
}