package com.example.kai;

import android.content.ContentValues;
import android.content.Intent;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.textfield.TextInputEditText;

public class MainActivity extends AppCompatActivity {

    // Declare UI elements
    TextInputEditText etEmail, etPassword;
    Button btnLogin;
    TextView tvRegister;

    // Database helper
    DatabaseHelper dbHelper;

    // SharedPreferences for session management
    SharedPreferences prefs;

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);



        // Check if user is already logged in — skip login screen
        prefs = getSharedPreferences("KaiPrefs", MODE_PRIVATE);
        if (prefs.getBoolean("isLoggedIn", false)) {
            // Already logged in — go straight to home
            startActivity(new Intent(this, HomeActivity.class));
            finish(); // Remove login from back stack
            return;
        }

        setContentView(R.layout.activity_main);

        // Link Java variables to XML views by their IDs
        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        btnLogin = findViewById(R.id.btnLogin);
        tvRegister = findViewById(R.id.tvRegister);

        dbHelper = new DatabaseHelper(this);

        // Login button click
        btnLogin.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                handleLogin();
            }
        });

        // "Create one" link click
        tvRegister.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Open registration screen
                startActivity(new Intent(MainActivity.this, RegisterActivity.class));
            }
        });
    }

    private void handleLogin() {
        // Get text from input fields
        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString().trim();

        // Basic validation
        if (email.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "Please fill in all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        // Check credentials in database
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.query(
                DatabaseHelper.TABLE_USERS,        // table
                null,                              // all columns
                DatabaseHelper.COL_USER_EMAIL + "=? AND " +
                        DatabaseHelper.COL_USER_PASSWORD + "=?",  // WHERE
                new String[]{email, password},     // values
                null, null, null
        );

        if (cursor.moveToFirst()) {
            // Login successful!
            // Save login state so user stays logged in
            prefs.edit().putBoolean("isLoggedIn", true).apply();
            prefs.edit().putString("userEmail", email).apply();

            Toast.makeText(this, "Welcome back! 🌿", Toast.LENGTH_SHORT).show();

            // Go to Home screen
            Intent intent = new Intent(MainActivity.this, HomeActivity.class);
            startActivity(intent);
            finish(); // Prevent going back to login with back button

        } else {
            Toast.makeText(this, "Invalid email or password", Toast.LENGTH_SHORT).show();
        }

        cursor.close();
        db.close();
    }
}