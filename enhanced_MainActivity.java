/*
 * File: MainActivity.java
 * Author: Michelle Thompson
 * Course: CS 499 Computer Science Capstone
 * Date: November 2026
 * Version: 2.0 (enhanced from CS-360 version 1.0)
 * Purpose: Login screen for the inventory app. Lets users create
 *          an account and log in before opening the inventory screen.
 */

package com.example.michellekdptracker;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    private EditText nameText;
    private EditText passwordText;
    private Button buttonLogin;
    private Button buttonCreateAccount;
    private TextView textGreeting;

    private DatabaseHelper databaseHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // CONNECT UI ELEMENTS
        nameText = findViewById(R.id.editTextText);
        passwordText = findViewById(R.id.editTextTextPassword);
        buttonLogin = findViewById(R.id.button);
        buttonCreateAccount = findViewById(R.id.button2);
        textGreeting = findViewById(R.id.textView);

        databaseHelper = new DatabaseHelper(this);

        // DISABLE BUTTONS UNTIL FIELDS FILLED
        buttonLogin.setEnabled(false);
        buttonCreateAccount.setEnabled(false);

        // WATCH TEXT INPUT
        TextWatcher textWatcher = new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                String username = nameText.getText().toString().trim();
                String password = passwordText.getText().toString().trim();

                boolean fieldsFilled = !username.isEmpty() && !password.isEmpty();
                buttonLogin.setEnabled(fieldsFilled);
                buttonCreateAccount.setEnabled(fieldsFilled);
            }

            @Override
            public void afterTextChanged(Editable s) {}
        };

        nameText.addTextChangedListener(textWatcher);
        passwordText.addTextChangedListener(textWatcher);

        // BUTTON ACTIONS
        buttonCreateAccount.setOnClickListener(v -> createAccount());
        buttonLogin.setOnClickListener(v -> loginUser());
    }

    // =========================
    // CREATE ACCOUNT
    // =========================
    private void createAccount() {
        String username = nameText.getText().toString().trim();
        String password = passwordText.getText().toString().trim();

        // CHECK IF USERNAME EXISTS
        if (databaseHelper.usernameExists(username)) {
            textGreeting.setText("Username already exists");
            Toast.makeText(this, "Username already exists", Toast.LENGTH_SHORT).show();
            return;
        }

        // INSERT USER
        boolean inserted = databaseHelper.insertUser(username, password);

        if (inserted) {
            textGreeting.setText("Account created for " + username);
            Toast.makeText(this, "Account created successfully", Toast.LENGTH_SHORT).show();

            // CLEAR FIELDS (nice improvement)
            nameText.setText("");
            passwordText.setText("");
        } else {
            textGreeting.setText("Account creation failed");
            Toast.makeText(this, "Account creation failed", Toast.LENGTH_SHORT).show();
        }
    }

    // =========================
    // LOGIN USER
    // =========================
    private void loginUser() {
        String username = nameText.getText().toString().trim();
        String password = passwordText.getText().toString().trim();

        int userId = databaseHelper.getUserId(username, password);

        if (userId != DatabaseHelper.INVALID_USER) {
            textGreeting.setText("Login successful");
            Toast.makeText(this, "Welcome " + username, Toast.LENGTH_SHORT).show();

            // GO TO INVENTORY SCREEN and send the logged-in user's ID with it
            Intent intent = new Intent(MainActivity.this, InventoryActivity.class);
            intent.putExtra("USER_ID", userId);
            startActivity(intent);

        } else {
            textGreeting.setText("Invalid username or password");
            Toast.makeText(this, "Login failed", Toast.LENGTH_SHORT).show();
        }
    }
}