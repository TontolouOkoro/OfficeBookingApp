
package com.example.myapplication;
import android.content.ContentValues;
import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.database.Cursor;
import java.util.ArrayList;

public class database_helper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "OfficeBooking.db";
    private static final int DATABASE_VERSION = 1;

    public database_helper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    public String checkLogin(String username, String password) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT role FROM Users WHERE username = ? AND password = ?",
                new String[]{username, password}
        );
        String role = null;
        if (cursor.moveToFirst()) {
            role = cursor.getString(0);
        }
        cursor.close();
        return role;
    }

    public int getUserId(String username, String password) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT user_id FROM Users WHERE username = ? AND password = ?",
                new String[]{username, password}
        );
        int userId = -1;
        if (cursor.moveToFirst()) {
            userId = cursor.getInt(0);
        }
        cursor.close();
        return userId;
    }

    public ArrayList<String> getAvailableRoomNames() {
        ArrayList<String> roomNames = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT room_name FROM Rooms WHERE status = ?",
                new String[]{"Available"}
        );
        while (cursor.moveToNext()) {
            roomNames.add(cursor.getString(0));
        }
        cursor.close();
        return roomNames;
    }

    public int getRoomId(String roomName) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT room_id FROM Rooms WHERE room_name = ?",
                new String[]{roomName}
        );
        int roomId = -1;
        if (cursor.moveToFirst()) {
            roomId = cursor.getInt(0);
        }
        cursor.close();
        return roomId;
    }
    public Cursor getAllBookings() {

        SQLiteDatabase db = this.getReadableDatabase();

        return db.rawQuery(
                "SELECT " +
                        "Bookings.booking_id, " +
                        "Users.username, " +
                        "Rooms.room_name, " +
                        "Bookings.booking_date, " +
                        "Bookings.start_time, " +
                        "Bookings.end_time, " +
                        "Bookings.status " +
                        "FROM Bookings " +
                        "INNER JOIN Users ON " +
                        "Bookings.user_id = Users.user_id " +
                        "INNER JOIN Rooms ON " +
                        "Bookings.room_id = Rooms.room_id " +
                        "ORDER BY Bookings.booking_id DESC",
                null
        );
    }

    public int clearCancelledBookings() {
        SQLiteDatabase db = this.getWritableDatabase();
        int deletedBookings = 0;
        db.beginTransaction();
        try {
            db.delete(
                    "CancellationRequests",
                    "booking_id IN (" +
                            "SELECT booking_id FROM Bookings " +
                            "WHERE status = ?)",
                    new String[]{"Cancelled"}
            );
            deletedBookings = db.delete(
                    "Bookings",
                    "status = ?",
                    new String[]{"Cancelled"}
            );
            db.setTransactionSuccessful();
        } finally {
            db.endTransaction();
        }
        return deletedBookings;
    }

    public boolean insertBooking(int userId,int roomId, String bookingDate, String startTime, String endTime, String status) {

        SQLiteDatabase db = this.getWritableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT booking_id FROM Bookings " +
                        "WHERE room_id = ? " +
                        "AND booking_date = ? " +
                        "AND status IN ('Pending', 'Approved')",
                new String[]{
                        String.valueOf(roomId),
                        bookingDate
                }
        );
        boolean alreadyBooked = cursor.moveToFirst();
        cursor.close();
        if (alreadyBooked) {
            return false;
        }
        ContentValues values = new ContentValues();
        values.put("user_id", userId);
        values.put("room_id", roomId);
        values.put("booking_date", bookingDate);
        values.put("start_time", startTime);
        values.put("end_time", endTime);
        values.put("status", status);
        long result = db.insert("Bookings", null, values);
        return result != -1;
    }

    public Cursor getPendingBookings() {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery(
                "SELECT " +
                        "Bookings.booking_id, " +
                        "Users.username, " +
                        "Rooms.room_name, " +
                        "Bookings.booking_date, " +
                        "Bookings.start_time, " +
                        "Bookings.end_time " +
                        "FROM Bookings " +
                        "INNER JOIN Users ON Bookings.user_id = Users.user_id " +
                        "INNER JOIN Rooms ON Bookings.room_id = Rooms.room_id " +
                        "WHERE Bookings.status = ?",
                new String[]{"Pending"}
        );
    }
    public boolean updateBookingStatus(int bookingId, String newStatus) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("status", newStatus);
        int result = db.update(
                "Bookings",
                values,
                "booking_id = ? AND status = ?",
                new String[]{
                        String.valueOf(bookingId),
                        "Pending"
                }
        );
        return result > 0;
    }

    public Cursor getPendingCancellationRequests() {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery(
                "SELECT " +
                        "CancellationRequests.request_id, " +
                        "Bookings.booking_id, " +
                        "Users.username, " +
                        "Rooms.room_name, " +
                        "Bookings.booking_date, " +
                        "Bookings.start_time, " +
                        "Bookings.end_time " +
                        "FROM CancellationRequests " +
                        "INNER JOIN Bookings ON " +
                        "CancellationRequests.booking_id = Bookings.booking_id " +
                        "INNER JOIN Users ON " +
                        "Bookings.user_id = Users.user_id " +
                        "INNER JOIN Rooms ON " +
                        "Bookings.room_id = Rooms.room_id " +
                        "WHERE CancellationRequests.status = ?",
                new String[]{"Pending"}
        );
    }

    public Cursor getEmployeeBookings(int userId) {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery(
                "SELECT " +
                        "Bookings.booking_id, " +
                        "Rooms.room_name, " +
                        "Bookings.booking_date, " +
                        "Bookings.start_time, " +
                        "Bookings.end_time, " +
                        "Bookings.status, " +
                        "CancellationRequests.status AS cancellation_status " +
                        "FROM Bookings " +
                        "INNER JOIN Rooms ON " +
                        "Bookings.room_id = Rooms.room_id " +
                        "LEFT JOIN CancellationRequests ON " +
                        "Bookings.booking_id = CancellationRequests.booking_id " +
                        "AND CancellationRequests.status = 'Pending' " +
                        "WHERE Bookings.user_id = ? " +
                        "AND Bookings.status IN ('Pending', 'Approved') " +
                        "ORDER BY Bookings.booking_id DESC",
                new String[]{String.valueOf(userId)}
        );
    }

    public boolean submitCancellationRequest(int bookingId) {
        SQLiteDatabase db = this.getWritableDatabase();
        Cursor bookingCursor = db.rawQuery(
                "SELECT status FROM Bookings WHERE booking_id = ?",
                new String[]{String.valueOf(bookingId)}
        );
        if (!bookingCursor.moveToFirst()) {
            bookingCursor.close();
            return false;
        }
        String bookingStatus = bookingCursor.getString(0);
        bookingCursor.close();
        if (!bookingStatus.equals("Pending") &&
                !bookingStatus.equals("Approved")) {
            return false;
        }
        Cursor requestCursor = db.rawQuery(
                "SELECT request_id FROM CancellationRequests " +
                        "WHERE booking_id = ? AND status = ?",
                new String[]{
                        String.valueOf(bookingId),
                        "Pending"
                }
        );
        boolean alreadyRequested = requestCursor.moveToFirst();
        requestCursor.close();
        if (alreadyRequested) {
            return false;
        }
        ContentValues values = new ContentValues();
        values.put("booking_id", bookingId);
        values.put("status", "Pending");
        long result = db.insert(
                "CancellationRequests",
                null,
                values
        );
        return result != -1;
    }
    public boolean processCancellationRequest(
            int requestId,
            int bookingId,
            boolean approve) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.beginTransaction();
        try {
            ContentValues requestValues = new ContentValues();
            requestValues.put(
                    "status",
                    approve ? "Approved" : "Rejected"
            );
            int requestUpdated = db.update(
                    "CancellationRequests",
                    requestValues,
                    "request_id = ? AND status = ?",
                    new String[]{
                            String.valueOf(requestId),
                            "Pending"
                    }
            );
            if (requestUpdated == 0) {
                return false;
            }
            if (approve) {
                ContentValues bookingValues = new ContentValues();
                bookingValues.put("status", "Cancelled");
                int bookingUpdated = db.update(
                        "Bookings",
                        bookingValues,
                        "booking_id = ?",
                        new String[]{
                                String.valueOf(bookingId)
                        }
                );
                if (bookingUpdated == 0) {
                    return false;
                }
            }
            db.setTransactionSuccessful();
            return true;
        } finally {
            db.endTransaction();
        }
    }

    @Override
    public void onCreate(SQLiteDatabase Localdb) {
        Localdb.execSQL("CREATE TABLE Users (" +
                "user_id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "username TEXT NOT NULL, " +
                "password TEXT NOT NULL, " +
                "role TEXT NOT NULL)");
        Localdb.execSQL("CREATE TABLE Rooms (" +
                "room_id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "room_name TEXT NOT NULL, " +
                "capacity INTEGER, " +
                "status TEXT)");
        Localdb.execSQL("CREATE TABLE Bookings (" +
                "booking_id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "user_id INTEGER, " +
                "room_id INTEGER, " +
                "booking_date TEXT, " +
                "start_time TEXT, " +
                "end_time TEXT, " +
                "status TEXT, " +
                "FOREIGN KEY(user_id) REFERENCES Users(user_id), " +
                "FOREIGN KEY(room_id) REFERENCES Rooms(room_id))");
        Localdb.execSQL("CREATE TABLE CancellationRequests (" +
                "request_id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "booking_id INTEGER, " +
                "status TEXT, " +
                "FOREIGN KEY(booking_id) REFERENCES Bookings(booking_id))");
    }

    @Override
    public void onUpgrade(SQLiteDatabase Localdb, int oldVersion, int newVersion) {

        Localdb.execSQL("DROP TABLE IF EXISTS CancellationRequests");
        Localdb.execSQL("DROP TABLE IF EXISTS Bookings");
        Localdb.execSQL("DROP TABLE IF EXISTS Rooms");
        Localdb.execSQL("DROP TABLE IF EXISTS Users");

        onCreate(Localdb);
    }
}
