package com.example.myapplication;

import android.content.SharedPreferences;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.activity.ComponentActivity;

public class MainActivity extends ComponentActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_main);

        EditText usernameInput = findViewById(R.id.userID);
        EditText passwordInput = findViewById(R.id.password);

        Button button = findViewById(R.id.myButton);

        database_helper dbHelper = new database_helper(this);

        button.setOnClickListener(v -> {

            String username = usernameInput.getText().toString().trim();
            String password = passwordInput.getText().toString();

            if (username.isEmpty() || password.isEmpty()) {

                Toast.makeText(this,
                        "Please enter your User ID and password",
                        Toast.LENGTH_SHORT).show();

                return;
            }

            String userRole = dbHelper.checkLogin(username, password);

            if (userRole != null) {

                SharedPreferences preferences =
                        getSharedPreferences("UserSession", MODE_PRIVATE);

                preferences.edit()
                        .putString("USER_ROLE", userRole)
                        .putInt("USER_ID", dbHelper.getUserId(username, password))
                        .apply();

                Toast.makeText(this,
                        "Login successful!",
                        Toast.LENGTH_SHORT).show();

                Intent intent = new Intent(MainActivity.this, Dashboard.class);
                startActivity(intent);

                finish();

            } else {

                Toast.makeText(this,
                        "Invalid User ID or password",
                        Toast.LENGTH_SHORT).show();
            }
        });
    }
}