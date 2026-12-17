
package com.example.myapplication;

import android.os.Bundle;
import android.content.Intent;
import android.content.SharedPreferences;
import android.widget.Button;
import android.widget.Spinner;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.Toast;
import androidx.activity.ComponentActivity;
import java.util.ArrayList;

public class Make_booking extends ComponentActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.make_booking);
        database_helper dbHelper = new database_helper(this);
        Button button = findViewById(R.id.BackBtn);
        button.setOnClickListener(v -> {
            Intent intent = new Intent(
                    Make_booking.this,
                    Bookings.class);
            startActivity(intent);
        });



        ArrayList<String> rooms = dbHelper.getAvailableRoomNames();

        // Dropdown adapter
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

        // Booking input fields
        EditText etDate = findViewById(R.id.etDate);
        EditText etTime = findViewById(R.id.etTime);

        Button btnRequestBooking =
                findViewById(R.id.btnRequestBooking);

        // Request Booking button
        btnRequestBooking.setOnClickListener(v -> {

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
                    "Pending"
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
