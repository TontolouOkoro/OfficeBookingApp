
package com.example.myapplication;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.content.Intent;
import android.widget.Button;
import androidx.activity.ComponentActivity;

public class Bookings extends ComponentActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        SharedPreferences preferences =
                getSharedPreferences("UserSession", MODE_PRIVATE);
        String userRole = preferences.getString("USER_ROLE", "employee");


        if (userRole.equals("manager")){

            setContentView(R.layout.manager_bookings);

            Button button = findViewById(R.id.MakeBookingBtn);
            button.setOnClickListener(v -> {
                Intent intent = new Intent(Bookings.this, Manager_Make_booking.class);
                startActivity(intent);
            });

            Button button2 = findViewById(R.id.YourBookingsBtn);
            button2.setOnClickListener(v -> {
                Intent intent = new Intent(Bookings.this, My_bookings.class);
                startActivity(intent);
            });

            Button button3 = findViewById(R.id.ViewAllBookingsBtn);
            button3.setOnClickListener(v -> {
                Intent intent = new Intent(Bookings.this, Manager_ViewAllBookings.class);
                startActivity(intent);
            });

            Button button4 = findViewById(R.id.BookingRequestsBtn);
            button4.setOnClickListener(v -> {
                Intent intent = new Intent(Bookings.this, Booking_Requests.class);
                startActivity(intent);
            });

            Button button5 = findViewById(R.id.CancelRequestsBtn);
            button5.setOnClickListener(v -> {
                Intent intent = new Intent(Bookings.this, Cancel_Requests.class);
                startActivity(intent);
            });

            Button button6 = findViewById(R.id.DashboardButton);
            button6.setOnClickListener(v -> {
                Intent intent = new Intent(Bookings.this, Dashboard.class);
                startActivity(intent);
            });

        } else {

            setContentView(R.layout.bookings);

            Button button = findViewById(R.id.MakeBookingBtn);
            button.setOnClickListener(v -> {
                Intent intent = new Intent(Bookings.this, Make_booking.class);
                startActivity(intent);
            });

            Button button2 = findViewById(R.id.YourBookingsBtn);
            button2.setOnClickListener(v -> {
                Intent intent = new Intent(Bookings.this, My_bookings.class);
                startActivity(intent);
            });

            Button button3 = findViewById(R.id.DashboardButton);
            button3.setOnClickListener(v -> {
                Intent intent = new Intent(Bookings.this, Dashboard.class);
                startActivity(intent);
            });
        }
    }
}
