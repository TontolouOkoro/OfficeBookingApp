
package com.example.myapplication;

import android.content.Intent;
import android.database.Cursor;
import android.graphics.Color;
import android.os.Bundle;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.activity.ComponentActivity;

public class Manager_ViewAllBookings extends ComponentActivity {

    database_helper dbHelper;
    LinearLayout myBookingsContainer;

    private int dp(int value) {
        return (int) (value * getResources()
                .getDisplayMetrics().density);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.manager_allbookings);

        dbHelper = new database_helper(this);

        myBookingsContainer =
                findViewById(R.id.myBookingsContainer);

        Button backButton = findViewById(R.id.BackBtn);

        backButton.setOnClickListener(v -> {
            startActivity(new Intent(
                    this, Bookings.class
            ));
            finish();
        });

        Button dashboardButton = findViewById(R.id.DashboardButton);
        dashboardButton.setOnClickListener(v -> {
            startActivity(new Intent(
                    this, Dashboard.class
            ));
            finish();
        });

        Button bookingsButton = findViewById(R.id.BookingsButton);
        bookingsButton.setOnClickListener(v -> {
            startActivity(new Intent(
                    this, Bookings.class
            ));
            finish();
        });

        Button ClearCancelledBtn = findViewById(R.id.ClearCancelledBtn);
        ClearCancelledBtn.setOnClickListener(v -> {
            new android.app.AlertDialog.Builder(this)
                    .setTitle("Clear Cancelled Bookings")
                    .setMessage("Are you sure you want to permanently delete all cancelled bookings?")
                    .setPositiveButton("YES", (dialog, which) -> {

                        int deleted = dbHelper.clearCancelledBookings();

                        android.widget.Toast.makeText(
                                this,
                                deleted + " cancelled booking(s) deleted.",
                                android.widget.Toast.LENGTH_SHORT
                        ).show();

                        loadAllBookings();
                    })
                    .setNegativeButton("NO", null)
                    .show();

        });

        loadAllBookings();
    }

    private void loadAllBookings() {

        myBookingsContainer.removeAllViews();

        Cursor cursor = dbHelper.getAllBookings();

        if (cursor == null || cursor.getCount() == 0) {

            TextView emptyMessage = new TextView(this);
            emptyMessage.setText("There are no bookings yet.");
            emptyMessage.setTextColor(Color.BLACK);
            emptyMessage.setTextSize(14);

            myBookingsContainer.addView(emptyMessage);

            if (cursor != null) {
                cursor.close();
            }

            return;
        }

        while (cursor.moveToNext()) {

            int bookingId = cursor.getInt(
                    cursor.getColumnIndexOrThrow("booking_id"));

            String username = cursor.getString(
                    cursor.getColumnIndexOrThrow("username"));

            String roomName = cursor.getString(
                    cursor.getColumnIndexOrThrow("room_name"));

            String date = cursor.getString(
                    cursor.getColumnIndexOrThrow("booking_date"));

            String startTime = cursor.getString(
                    cursor.getColumnIndexOrThrow("start_time"));

            String endTime = cursor.getString(
                    cursor.getColumnIndexOrThrow("end_time"));

            String status = cursor.getString(
                    cursor.getColumnIndexOrThrow("status"));

            createBookingCard(
                    bookingId,
                    username,
                    roomName,
                    date,
                    startTime,
                    endTime,
                    status
            );
        }

        cursor.close();
    }

    private void createBookingCard(
            int bookingId,
            String username,
            String roomName,
            String date,
            String startTime,
            String endTime,
            String status) {

        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(14), dp(12), dp(14), dp(12));
        card.setBackgroundColor(Color.parseColor("#D3D3D3"));

        LinearLayout.LayoutParams cardParams =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                );

        cardParams.setMargins(0, 0, 0, dp(10));
        card.setLayoutParams(cardParams);

        TextView bookingTitle = new TextView(this);
        bookingTitle.setText("Booking #" + bookingId);
        bookingTitle.setTextColor(Color.BLACK);
        bookingTitle.setTextSize(14);
        bookingTitle.setTypeface(null,
                android.graphics.Typeface.BOLD);

        card.addView(bookingTitle);

        TextView userText = new TextView(this);
        userText.setText("Employee: " + username);
        userText.setTextColor(Color.BLACK);
        userText.setTextSize(12);

        card.addView(userText);

        TextView roomText = new TextView(this);
        roomText.setText("Room: " + roomName);
        roomText.setTextColor(Color.BLACK);
        roomText.setTextSize(12);

        card.addView(roomText);

        TextView dateText = new TextView(this);
        dateText.setText(
                "Date: " + date +
                        "\nTime: " + startTime + " to " + endTime
        );
        dateText.setTextColor(Color.BLACK);
        dateText.setTextSize(12);

        card.addView(dateText);

        TextView statusText = new TextView(this);
        statusText.setText("Status: " + status);
        statusText.setTextColor(Color.BLACK);
        statusText.setTextSize(12);
        statusText.setTypeface(null,
                android.graphics.Typeface.BOLD);

        card.addView(statusText);

        myBookingsContainer.addView(card);
    }
}
