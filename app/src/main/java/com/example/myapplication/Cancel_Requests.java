
package com.example.myapplication;

import android.content.Intent;
import android.database.Cursor;
import android.graphics.Color;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.ComponentActivity;

public class Cancel_Requests extends ComponentActivity {

    database_helper dbHelper;
    LinearLayout pendingCancellationContainer;

    private int dp(int value) {
        return (int) (value * getResources()
                .getDisplayMetrics().density);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.manager_cancelrequests);

        dbHelper = new database_helper(this);

        pendingCancellationContainer =
                findViewById(R.id.pendingCancellationContainer);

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

        loadCancellationRequests();
    }

    private void loadCancellationRequests() {

        pendingCancellationContainer.removeAllViews();

        Cursor cursor = dbHelper.getPendingCancellationRequests();

        if (cursor == null || cursor.getCount() == 0) {

            TextView emptyMessage = new TextView(this);
            emptyMessage.setText("No pending cancellation requests.");
            emptyMessage.setTextSize(14);
            emptyMessage.setTextColor(Color.BLACK);

            pendingCancellationContainer.addView(emptyMessage);

            if (cursor != null) cursor.close();
            return;
        }

        while (cursor.moveToNext()) {

            int requestId = cursor.getInt(
                    cursor.getColumnIndexOrThrow("request_id"));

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

            createCancellationCard(
                    requestId,
                    bookingId,
                    username,
                    roomName,
                    date,
                    startTime,
                    endTime
            );
        }

        cursor.close();
    }

    private void createCancellationCard(
            int requestId,
            int bookingId,
            String username,
            String roomName,
            String date,
            String startTime,
            String endTime) {

        // MAIN CARD
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(12), dp(12), dp(12), dp(12));
        card.setBackgroundColor(Color.parseColor("#D3D3D3"));

        LinearLayout.LayoutParams cardParams =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        dp(110)
                );

        cardParams.setMargins(0, 0, 0, dp(10));
        card.setLayoutParams(cardParams);

        // ROOM TITLE
        TextView roomText = new TextView(this);
        roomText.setText("Cancel booking for " + roomName + ":");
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

        // APPROVE BUTTON
        Button approveButton = new Button(this);
        approveButton.setText("APPROVE");
        approveButton.setTextColor(Color.parseColor("#4CAF50"));
        approveButton.setTextSize(14);
        approveButton.setTypeface(null,
                android.graphics.Typeface.BOLD);
        approveButton.setPadding(dp(8), dp(8), dp(8), dp(8));

        // DECLINE BUTTON
        Button declineButton = new Button(this);
        declineButton.setText("DECLINE");
        declineButton.setTextColor(Color.parseColor("#C62828"));
        declineButton.setTextSize(14);
        declineButton.setTypeface(null,
                android.graphics.Typeface.BOLD);
        declineButton.setPadding(dp(8), dp(8), dp(8), dp(8));

        buttonRow.addView(approveButton);
        buttonRow.addView(declineButton);

        card.addView(buttonRow);

        pendingCancellationContainer.addView(card);

        // APPROVE CANCELLATION
        approveButton.setOnClickListener(v -> {

            boolean updated = dbHelper.processCancellationRequest(
                    requestId,
                    bookingId,
                    true
            );

            if (updated) {
                Toast.makeText(this,
                        "Cancellation approved for " + username,
                        Toast.LENGTH_SHORT).show();

                loadCancellationRequests();

            } else {
                Toast.makeText(this,
                        "Unable to approve cancellation.",
                        Toast.LENGTH_SHORT).show();
            }
        });

        // REJECT CANCELLATION
        declineButton.setOnClickListener(v -> {

            boolean updated = dbHelper.processCancellationRequest(
                    requestId,
                    bookingId,
                    false
            );

            if (updated) {
                Toast.makeText(this,
                        "Cancellation rejected.",
                        Toast.LENGTH_SHORT).show();

                loadCancellationRequests();

            } else {
                Toast.makeText(this,
                        "Unable to reject cancellation.",
                        Toast.LENGTH_SHORT).show();
            }
        });
    }
}
