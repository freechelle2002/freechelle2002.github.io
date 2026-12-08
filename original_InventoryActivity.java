package com.example.michellekdptracker;

import android.Manifest;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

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

    private DatabaseHelper databaseHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_inventory);

        databaseHelper = new DatabaseHelper(this);

        editTextItemName = findViewById(R.id.editTextItemName);
        editTextQuantity = findViewById(R.id.editTextQuantity);
        editTextPrice = findViewById(R.id.editTextPrice);
        editTextItemId = findViewById(R.id.editTextItemId);

        buttonAddItem = findViewById(R.id.buttonAddItem);
        buttonUpdateItem = findViewById(R.id.buttonUpdateItem);
        buttonDeleteItem = findViewById(R.id.buttonDeleteItem);
        buttonViewItems = findViewById(R.id.buttonViewItems);

        textViewInventory = findViewById(R.id.textViewInventory);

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
                    new String[]{Manifest.permission.SEND_SMS}, 1);
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);

        if (requestCode == 1) {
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

        int quantity = Integer.parseInt(quantityText);
        double price = Double.parseDouble(priceText);

        boolean inserted = databaseHelper.insertItem(name, quantity, price);

        if (inserted) {
            Toast.makeText(this, "Item added", Toast.LENGTH_SHORT).show();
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

        int id = Integer.parseInt(idText);
        int quantity = Integer.parseInt(quantityText);
        double price = Double.parseDouble(priceText);

        boolean updated = databaseHelper.updateItem(id, name, quantity, price);

        if (updated) {
            Toast.makeText(this, "Item updated", Toast.LENGTH_SHORT).show();
            clearFields();
            displayItems();
        } else {
            Toast.makeText(this, "Update failed", Toast.LENGTH_SHORT).show();
        }
    }

    private void deleteItem() {
        String idText = editTextItemId.getText().toString().trim();

        if (idText.isEmpty()) {
            Toast.makeText(this, "Please enter item ID", Toast.LENGTH_SHORT).show();
            return;
        }

        int id = Integer.parseInt(idText);

        boolean deleted = databaseHelper.deleteItem(id);

        if (deleted) {
            Toast.makeText(this, "Item deleted", Toast.LENGTH_SHORT).show();
            clearFields();
            displayItems();
        } else {
            Toast.makeText(this, "Delete failed", Toast.LENGTH_SHORT).show();
        }
    }

    // ✅ GRID DISPLAY FIX (this is the important part)
    private void displayItems() {
        Cursor cursor = databaseHelper.getAllItems();

        if (cursor.getCount() == 0) {
            textViewInventory.setText("No inventory items found.");
            cursor.close();
            return;
        }

        StringBuilder builder = new StringBuilder();

        builder.append("ID | Item | Qty | Price\n");
        builder.append("-----------------------------\n");

        while (cursor.moveToNext()) {
            builder.append(cursor.getInt(0)).append(" | ");
            builder.append(cursor.getString(1)).append(" | ");
            builder.append(cursor.getInt(2)).append(" | ");
            builder.append(cursor.getDouble(3)).append("\n");
        }

        textViewInventory.setText(builder.toString());
        cursor.close();
    }

    private void clearFields() {
        editTextItemId.setText("");
        editTextItemName.setText("");
        editTextQuantity.setText("");
        editTextPrice.setText("");
    }
}