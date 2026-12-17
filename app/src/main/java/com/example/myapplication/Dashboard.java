
package com.example.myapplication;

import android.util.Log;
import android.database.sqlite.SQLiteDatabase;
import android.database.Cursor;
import android.os.Bundle;
import android.content.Intent;
import android.content.SharedPreferences;
import android.widget.Button;

import androidx.activity.ComponentActivity;

public class Dashboard extends ComponentActivity {
    private void logout() {
        SharedPreferences preferences =
                getSharedPreferences("UserSession", MODE_PRIVATE);

        preferences.edit().clear().apply();
        Intent intent = new Intent(this, MainActivity.class);
        intent.setFlags(
                Intent.FLAG_ACTIVITY_NEW_TASK |
                        Intent.FLAG_ACTIVITY_CLEAR_TASK
        );
        startActivity(intent);
        finish();
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);
        SharedPreferences preferences =
                getSharedPreferences("UserSession", MODE_PRIVATE);
        String userRole = preferences.getString("USER_ROLE", "employee");


        database_helper dbHelper = new database_helper(this);
        SQLiteDatabase database = dbHelper.getWritableDatabase();
        Log.d("DATABASE_TEST", "Database successfully opened!");
        Cursor cursor = database.rawQuery(
                "SELECT name FROM sqlite_master WHERE type='table'",
                null
        );

        while (cursor.moveToNext()) {
            Log.d("DATABASE_TABLE", cursor.getString(0));
        }

        cursor.close();

        if (userRole.equals("manager")) {
            setContentView(R.layout.manager_dashboard);

            Button LogoutBtn = findViewById(R.id.LogoutBtn);
            LogoutBtn.setOnClickListener(v -> {
                logout();
            });

            Button button = findViewById(R.id.BookingsButton);
            button.setOnClickListener(v -> {
                Intent intent = new Intent(Dashboard.this, Bookings.class);
                startActivity(intent);

            });


        } else {
            setContentView(R.layout.dashboard);

            Button LogoutBtn = findViewById(R.id.LogoutBtn);
            LogoutBtn.setOnClickListener(v -> {
                logout();
            });

            Button button = findViewById(R.id.BookingsButton);
            button.setOnClickListener(v -> {
                Intent intent = new Intent(Dashboard.this, Bookings.class);
                startActivity(intent);
            });

        }
        dbHelper.close();
    }
}
