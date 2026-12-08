/*
 * File: InventoryAdapter.java
 * Author: Michelle Thompson
 * Course: CS 499 Computer Science Capstone
 * Date: November 2026
 * Version: 1.0 (new in the CS 499 enhancement)
 * Purpose: Connects the list of inventory items to the RecyclerView so
 *          each item shows as its own row that the user can tap.
 */

package com.example.michellekdptracker;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;
import java.util.Locale;

public class InventoryAdapter extends RecyclerView.Adapter<InventoryAdapter.ItemViewHolder> {

    // Lets the inventory screen know which item the user tapped
    public interface OnItemClickListener {
        void onItemClick(InventoryItem item);
    }

    private final List<InventoryItem> items;
    private final OnItemClickListener listener;

    public InventoryAdapter(List<InventoryItem> items, OnItemClickListener listener) {
        this.items = items;
        this.listener = listener;
    }

    // Creates a new row using the item_inventory layout
    @NonNull
    @Override
    public ItemViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_inventory, parent, false);
        return new ItemViewHolder(view);
    }

    // Fills in one row with an item's information
    @Override
    public void onBindViewHolder(@NonNull ItemViewHolder holder, int position) {
        InventoryItem item = items.get(position);

        holder.textViewRowName.setText(item.getName());
        holder.textViewRowDetails.setText(String.format(Locale.US,
                "ID: %d  |  Qty: %d  |  Price: $%.2f",
                item.getId(), item.getQuantity(), item.getPrice()));

        // When the row is tapped, send that item back to the inventory screen
        holder.itemView.setOnClickListener(v -> listener.onItemClick(item));
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    // Holds the text boxes for one row so they do not have to be looked up again
    static class ItemViewHolder extends RecyclerView.ViewHolder {
        final TextView textViewRowName;
        final TextView textViewRowDetails;

        ItemViewHolder(@NonNull View itemView) {
            super(itemView);
            textViewRowName = itemView.findViewById(R.id.textViewRowName);
            textViewRowDetails = itemView.findViewById(R.id.textViewRowDetails);
        }
    }
}