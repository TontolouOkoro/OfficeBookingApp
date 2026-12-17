
package com.example.myapplication;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.content.Intent;
import android.widget.Button;
import android.widget.Spinner;
import android.widget.ArrayAdapter;
import java.util.ArrayList;
import android.widget.EditText;
import android.widget.Toast;
import java.util.ArrayList;

import androidx.activity.ComponentActivity;

public class Manager_Make_booking extends ComponentActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.manager_makebooking);
        database_helper dbHelper = new database_helper(this);
        Button button = findViewById(R.id.BackBtn);
        button.setOnClickListener(v -> {
            Intent intent = new Intent(
                    Manager_Make_booking.this,
                    Bookings.class);
            startActivity(intent);
        });

        ArrayList<String> rooms = dbHelper.getAvailableRoomNames();
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                rooms
        );
        adapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        Spinner roomSelection = findViewById(R.id.roomSelection);
        roomSelection.setAdapter(adapter);
        Button btnSelectRoom = findViewById(R.id.btnSelectRoom);
        btnSelectRoom.setOnClickListener(v -> {
            roomSelection.performClick();
        });

        EditText etDate = findViewById(R.id.etDate);
        EditText etTime = findViewById(R.id.etTime);

        Button btnCreateBooking =
                findViewById(R.id.btnCreateBooking);

        // Request Booking button
        btnCreateBooking.setOnClickListener(v -> {

            // Get booking details
            String bookingDate =
                    etDate.getText().toString().trim();

            String bookingTime =
                    etTime.getText().toString().trim();

            // Check room selection
            if (roomSelection.getSelectedItem() == null) {
                Toast.makeText(this,
                        "Please select a room",
                        Toast.LENGTH_SHORT).show();
                return;
            }

            String selectedRoom =
                    roomSelection.getSelectedItem().toString();

            // Get logged-in user ID
            SharedPreferences preferences =
                    getSharedPreferences("UserSession", MODE_PRIVATE);

            int userId = preferences.getInt("USER_ID", -1);

            // Validate inputs
            if (bookingDate.isEmpty() ||
                    bookingTime.isEmpty() ||
                    userId == -1) {

                Toast.makeText(this,
                        "Please check your booking details and login",
                        Toast.LENGTH_SHORT).show();
                return;
            }

            // Separate start and end time
            String[] times = bookingTime.split("-", 2);

            if (times.length != 2 ||
                    times[0].trim().isEmpty() ||
                    times[1].trim().isEmpty()) {

                Toast.makeText(this,
                        "Enter time as: 12:30pm - 1:30pm",
                        Toast.LENGTH_SHORT).show();
                return;
            }

            String startTime = times[0].trim();
            String endTime = times[1].trim();

            // Get selected room ID
            int roomId = dbHelper.getRoomId(selectedRoom);

            if (roomId == -1) {
                Toast.makeText(this,
                        "Selected room could not be found",
                        Toast.LENGTH_SHORT).show();
                return;
            }

            // Insert booking into SQLite
            boolean success = dbHelper.insertBooking(
                    userId,
                    roomId,
                    bookingDate,
                    startTime,
                    endTime,
                    "Approved"
            );

            // Display result
            if (success) {
                Toast.makeText(this,
                        "Booking request submitted!",
                        Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this,
                        "This room is already booked on that date!",
                        Toast.LENGTH_SHORT).show();
            }
        });
    }
}
