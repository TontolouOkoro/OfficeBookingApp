
package com.example.myapplication;

import android.content.SharedPreferences;
import android.content.Intent;
import android.database.Cursor;
import android.graphics.Color;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.ComponentActivity;

public class My_bookings extends ComponentActivity {

    database_helper dbHelper;
    LinearLayout myBookingsContainer;
    int userId;

    private int dp(int value) {
        return (int) (value * getResources()
                .getDisplayMetrics().density);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.my_bookings);

        dbHelper = new database_helper(this);

        myBookingsContainer =
                findViewById(R.id.myBookingsContainer);

        SharedPreferences preferences =
                getSharedPreferences("UserSession", MODE_PRIVATE);

        userId = preferences.getInt("USER_ID", -1);

        Button backButton = findViewById(R.id.BackBtn);

        backButton.setOnClickListener(v -> {
            startActivity(new Intent(this, Bookings.class));
            finish();
        });

        Button dashboardButton =
                findViewById(R.id.DashboardButton);

        dashboardButton.setOnClickListener(v -> {
            startActivity(new Intent(this, Dashboard.class));
            finish();
        });

        Button bookingsButton =
                findViewById(R.id.BookingsButton);

        bookingsButton.setOnClickListener(v -> {
            startActivity(new Intent(this, Bookings.class));
            finish();
        });

        loadMyBookings();
    }

    private void loadMyBookings() {

        myBookingsContainer.removeAllViews();

        if (userId == -1) {
            Toast.makeText(this,
                    "Unable to retrieve user account.",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        Cursor cursor = dbHelper.getEmployeeBookings(userId);

        if (cursor == null || cursor.getCount() == 0) {

            TextView emptyMessage = new TextView(this);
            emptyMessage.setText("You have no pending or approved bookings.");
            emptyMessage.setTextColor(Color.BLACK);
            emptyMessage.setTextSize(14);

            myBookingsContainer.addView(emptyMessage);

            if (cursor != null) cursor.close();
            return;
        }

        while (cursor.moveToNext()) {

            int bookingId = cursor.getInt(
                    cursor.getColumnIndexOrThrow("booking_id"));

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

            String cancellationStatus = cursor.getString(
                    cursor.getColumnIndexOrThrow("cancellation_status"));

            createBookingCard(
                    bookingId,
                    roomName,
                    date,
                    startTime,
                    endTime,
                    status,
                    cancellationStatus
            );
        }

        cursor.close();
    }

    private void createBookingCard(
            int bookingId,
            String roomName,
            String date,
            String startTime,
            String endTime,
            String status,
            String cancellationStatus) {

        // MAIN CARD
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(14), dp(12), dp(14), dp(12));
        card.setBackgroundColor(Color.parseColor("#D3D3D3"));

        LinearLayout.LayoutParams cardParams =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        dp(130)
                );

        cardParams.setMargins(0, 0, 0, dp(10));
        card.setLayoutParams(cardParams);

        // ROOM TITLE
        TextView roomText = new TextView(this);
        roomText.setText("Booking for " + roomName + ":");
        roomText.setTextColor(Color.BLACK);
        roomText.setTextSize(14);
        roomText.setTypeface(null,
                android.graphics.Typeface.BOLD);

        card.addView(roomText);

        // DATE AND TIME
        TextView dateText = new TextView(this);
        dateText.setText(
                date + " - " + startTime + " to " + endTime
        );
        dateText.setTextColor(Color.BLACK);
        dateText.setTextSize(12);

        card.addView(dateText);

        // BOOKING STATUS
        TextView statusText = new TextView(this);

        statusText.setText("Status: " + status);
        statusText.setTextColor(Color.BLACK);
        statusText.setTextSize(12);

        card.addView(statusText);

        // BUTTON ROW
        LinearLayout buttonRow = new LinearLayout(this);
        buttonRow.setOrientation(LinearLayout.HORIZONTAL);
        buttonRow.setGravity(Gravity.END | Gravity.CENTER_VERTICAL);

        buttonRow.setLayoutParams(
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        0,
                        1
                )
        );

        Button cancelButton = new Button(this);
        cancelButton.setText("CANCEL");
        cancelButton.setTextColor(Color.parseColor("#C62828"));
        cancelButton.setTextSize(14);
        cancelButton.setTypeface(null,
                android.graphics.Typeface.BOLD);
        cancelButton.setPadding(dp(8), dp(8), dp(8), dp(8));

        if ("Pending".equals(cancellationStatus)) {

            cancelButton.setVisibility(View.GONE);

            statusText.setText(
                    "Status: " + status +
                            " (Cancellation Pending)"
            );

        } else {

            cancelButton.setOnClickListener(v -> {

                boolean submitted =
                        dbHelper.submitCancellationRequest(bookingId);

                if (submitted) {

                    Toast.makeText(this,
                            "Cancellation request submitted.",
                            Toast.LENGTH_SHORT).show();

                    loadMyBookings();

                } else {

                    Toast.makeText(this,
                            "Unable to submit cancellation request.",
                            Toast.LENGTH_SHORT).show();
                }
            });
        }

        buttonRow.addView(cancelButton);
        card.addView(buttonRow);

        myBookingsContainer.addView(card);
    }
}
