# OfficeBookingApp 

This app was created using Android Studio

# IMPORTANT!!

Before running this app be sure you are able to login using the default credentials for both:

Manager:
    Username=manager1
    password=123456

Employee:
    Username=employee1
    password=123456

open up android studio and check the local database through the App Inspector tool. If the credentials are not found:
1. Open the App Inspector tool
2. Select the running app process
3. Find and select the OfficeBooking.db
4. and look for the New Query or SQL query option then paste in the following sql code

INSERT INTO Users (username, password, role)
VALUES ('employee1', '123456', 'employee');

INSERT INTO Users (username, password, role)
VALUES ('manager1', '123456', 'manager');
