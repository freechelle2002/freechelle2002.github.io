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
    private Button buttonSayHello;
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
        buttonSayHello = findViewById(R.id.button);
        buttonCreateAccount = findViewById(R.id.button2);
        textGreeting = findViewById(R.id.textView);

        databaseHelper = new DatabaseHelper(this);

        // DISABLE BUTTONS UNTIL FIELDS FILLED
        buttonSayHello.setEnabled(false);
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
                buttonSayHello.setEnabled(fieldsFilled);
                buttonCreateAccount.setEnabled(fieldsFilled);
            }

            @Override
            public void afterTextChanged(Editable s) {}
        };

        nameText.addTextChangedListener(textWatcher);
        passwordText.addTextChangedListener(textWatcher);

        // BUTTON ACTIONS
        buttonCreateAccount.setOnClickListener(v -> createAccount());
        buttonSayHello.setOnClickListener(v -> loginUser());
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

        boolean validUser = databaseHelper.checkUser(username, password);

        if (validUser) {
            textGreeting.setText("Login successful");
            Toast.makeText(this, "Welcome " + username, Toast.LENGTH_SHORT).show();

            // GO TO INVENTORY SCREEN
            Intent intent = new Intent(MainActivity.this, InventoryActivity.class);
            startActivity(intent);

        } else {
            textGreeting.setText("Invalid username or password");
            Toast.makeText(this, "Login failed", Toast.LENGTH_SHORT).show();
        }
    }
}