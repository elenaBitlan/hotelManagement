package com.example.hotelmanagement;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;
import java.util.List;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "hotel_management.db";
    private static final int DATABASE_VERSION = 1;

    // Table name and Column names
    public static final String TABLE_BOOKINGS = "bookings";
    public static final String COLUMN_ID = "id";
    public static final String COLUMN_CLIENT_NAME = "client_name";
    public static final String COLUMN_PHONE = "phone";
    public static final String COLUMN_PRICE_PER_NIGHT = "price_per_night";
    public static final String COLUMN_ROOM_NUMBER = "room_number";
    public static final String COLUMN_ROOM_TYPE = "room_type";
    public static final String COLUMN_CHECK_IN_DATE = "check_in_date";
    public static final String COLUMN_NIGHTS = "nights";
    public static final String COLUMN_STATUS = "status";
    public static final String COLUMN_EXTRAS = "extras";
    public static final String COLUMN_IS_PAID = "is_paid";

    // SQL query to create the table
    private static final String CREATE_TABLE_BOOKINGS = "CREATE TABLE " + TABLE_BOOKINGS + " (" +
            COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
            COLUMN_CLIENT_NAME + " TEXT NOT NULL, " +
            COLUMN_PHONE + " TEXT, " +
            COLUMN_PRICE_PER_NIGHT + " REAL, " +
            COLUMN_ROOM_NUMBER + " TEXT, " +
            COLUMN_ROOM_TYPE + " TEXT, " +
            COLUMN_CHECK_IN_DATE + " TEXT, " +
            COLUMN_NIGHTS + " INTEGER, " +
            COLUMN_STATUS + " TEXT, " +
            COLUMN_EXTRAS + " TEXT, " +
            COLUMN_IS_PAID + " INTEGER DEFAULT 0" +
            ");";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL(CREATE_TABLE_BOOKINGS);

        // Insert initial sample data for demonstration
        ContentValues v1 = new ContentValues();
        v1.put(COLUMN_CLIENT_NAME, "John Doe");
        v1.put(COLUMN_PHONE, "555-0101");
        v1.put(COLUMN_PRICE_PER_NIGHT, 90.0);
        v1.put(COLUMN_ROOM_NUMBER, "101");
        v1.put(COLUMN_ROOM_TYPE, "Deluxe");
        v1.put(COLUMN_CHECK_IN_DATE, "2025-05-10");
        v1.put(COLUMN_NIGHTS, 3);
        v1.put(COLUMN_STATUS, "Reserved");
        v1.put(COLUMN_EXTRAS, "Breakfast, Parking");
        v1.put(COLUMN_IS_PAID, 1);
        db.insert(TABLE_BOOKINGS, null, v1);

        ContentValues v2 = new ContentValues();
        v2.put(COLUMN_CLIENT_NAME, "Alice Smith");
        v2.put(COLUMN_PHONE, "555-0102");
        v2.put(COLUMN_PRICE_PER_NIGHT, 50.0);
        v2.put(COLUMN_ROOM_NUMBER, "202");
        v2.put(COLUMN_ROOM_TYPE, "Standard");
        v2.put(COLUMN_CHECK_IN_DATE, "2025-05-12");
        v2.put(COLUMN_NIGHTS, 2);
        v2.put(COLUMN_STATUS, "Checked-In");
        v2.put(COLUMN_EXTRAS, "Breakfast");
        v2.put(COLUMN_IS_PAID, 1);
        db.insert(TABLE_BOOKINGS, null, v2);

        ContentValues v3 = new ContentValues();
        v3.put(COLUMN_CLIENT_NAME, "Michael Brown");
        v3.put(COLUMN_PHONE, "555-0103");
        v3.put(COLUMN_PRICE_PER_NIGHT, 150.0);
        v3.put(COLUMN_ROOM_NUMBER, "305");
        v3.put(COLUMN_ROOM_TYPE, "Suite");
        v3.put(COLUMN_CHECK_IN_DATE, "2025-05-01");
        v3.put(COLUMN_NIGHTS, 5);
        v3.put(COLUMN_STATUS, "Checked-Out");
        v3.put(COLUMN_EXTRAS, "Breakfast, Parking, Spa");
        v3.put(COLUMN_IS_PAID, 1);
        db.insert(TABLE_BOOKINGS, null, v3);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_BOOKINGS);
        onCreate(db);
    }

    /**
     * Inserts a new booking into the database.
     * @param booking The Booking object to insert.
     * @return The row ID of the newly inserted row, or -1 if an error occurred.
     */
    public long addBooking(Booking booking) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_CLIENT_NAME, booking.getClientName());
        values.put(COLUMN_PHONE, booking.getPhone());
        values.put(COLUMN_PRICE_PER_NIGHT, booking.getPricePerNight());
        values.put(COLUMN_ROOM_NUMBER, booking.getRoomNumber());
        values.put(COLUMN_ROOM_TYPE, booking.getRoomType());
        values.put(COLUMN_CHECK_IN_DATE, booking.getCheckInDate());
        values.put(COLUMN_NIGHTS, booking.getNights());
        values.put(COLUMN_STATUS, booking.getStatus());
        values.put(COLUMN_EXTRAS, booking.getExtras());
        values.put(COLUMN_IS_PAID, booking.isPaid() ? 1 : 0);

        long id = db.insert(TABLE_BOOKINGS, null, values);
        if (id != -1) {
            booking.setId((int) id);
        }
        return id;
    }

    /**
     * Retrieves all bookings from the database.
     * @return List of all Booking objects.
     */
    public List<Booking> getAllBookings() {
        List<Booking> bookingList = new ArrayList<>();
        String selectQuery = "SELECT * FROM " + TABLE_BOOKINGS;
        SQLiteDatabase db = this.getReadableDatabase();

        try (Cursor cursor = db.rawQuery(selectQuery, null)) {
            if (cursor.moveToFirst()) {
                int idIndex = cursor.getColumnIndexOrThrow(COLUMN_ID);
                int clientNameIndex = cursor.getColumnIndexOrThrow(COLUMN_CLIENT_NAME);
                int phoneIndex = cursor.getColumnIndexOrThrow(COLUMN_PHONE);
                int priceIndex = cursor.getColumnIndexOrThrow(COLUMN_PRICE_PER_NIGHT);
                int roomNumberIndex = cursor.getColumnIndexOrThrow(COLUMN_ROOM_NUMBER);
                int roomTypeIndex = cursor.getColumnIndexOrThrow(COLUMN_ROOM_TYPE);
                int checkInIndex = cursor.getColumnIndexOrThrow(COLUMN_CHECK_IN_DATE);
                int nightsIndex = cursor.getColumnIndexOrThrow(COLUMN_NIGHTS);
                int statusIndex = cursor.getColumnIndexOrThrow(COLUMN_STATUS);
                int extrasIndex = cursor.getColumnIndexOrThrow(COLUMN_EXTRAS);
                int isPaidIndex = cursor.getColumnIndexOrThrow(COLUMN_IS_PAID);

                do {
                    Booking booking = new Booking(
                            cursor.getInt(idIndex),
                            cursor.getString(clientNameIndex),
                            cursor.getString(phoneIndex),
                            cursor.getDouble(priceIndex),
                            cursor.getString(roomNumberIndex),
                            cursor.getString(roomTypeIndex),
                            cursor.getString(checkInIndex),
                            cursor.getInt(nightsIndex),
                            cursor.getString(statusIndex),
                            cursor.getString(extrasIndex),
                            cursor.getInt(isPaidIndex) == 1
                    );
                    bookingList.add(booking);
                } while (cursor.moveToNext());
            }
        }
        return bookingList;
    }

    /**
     * Updates an existing booking in the database.
     * @param booking The Booking object with updated data.
     * @return Number of rows affected.
     */
    public int updateBooking(Booking booking) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_CLIENT_NAME, booking.getClientName());
        values.put(COLUMN_PHONE, booking.getPhone());
        values.put(COLUMN_PRICE_PER_NIGHT, booking.getPricePerNight());
        values.put(COLUMN_ROOM_NUMBER, booking.getRoomNumber());
        values.put(COLUMN_ROOM_TYPE, booking.getRoomType());
        values.put(COLUMN_CHECK_IN_DATE, booking.getCheckInDate());
        values.put(COLUMN_NIGHTS, booking.getNights());
        values.put(COLUMN_STATUS, booking.getStatus());
        values.put(COLUMN_EXTRAS, booking.getExtras());
        values.put(COLUMN_IS_PAID, booking.isPaid() ? 1 : 0);

        return db.update(TABLE_BOOKINGS, values, COLUMN_ID + " = ?",
                new String[]{String.valueOf(booking.getId())});
    }

    /**
     * Deletes a booking from the database by ID.
     * @param id The ID of the booking to delete.
     * @return True if deleted successfully, false otherwise.
     */
    public boolean deleteBooking(int id) {
        SQLiteDatabase db = this.getWritableDatabase();
        int rowsDeleted = db.delete(TABLE_BOOKINGS, COLUMN_ID + " = ?",
                new String[]{String.valueOf(id)});
        return rowsDeleted > 0;
    }

    /**
     * Retrieves a single booking by ID.
     * @param id The ID of the booking.
     * @return Booking object or null if not found.
     */
    public Booking getBookingById(int id) {
        SQLiteDatabase db = this.getReadableDatabase();
        Booking booking = null;
        String selectQuery = "SELECT * FROM " + TABLE_BOOKINGS + " WHERE " + COLUMN_ID + " = ?";

        try (Cursor cursor = db.rawQuery(selectQuery, new String[]{String.valueOf(id)})) {
            if (cursor.moveToFirst()) {
                booking = new Booking(
                        cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_ID)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_CLIENT_NAME)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_PHONE)),
                        cursor.getDouble(cursor.getColumnIndexOrThrow(COLUMN_PRICE_PER_NIGHT)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_ROOM_NUMBER)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_ROOM_TYPE)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_CHECK_IN_DATE)),
                        cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_NIGHTS)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_STATUS)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_EXTRAS)),
                        cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_IS_PAID)) == 1
                );
            }
        }
        return booking;
    }

    /**
     * Deletes all bookings with status "Checked-Out".
     * @return Number of rows deleted.
     */
    public int deleteCheckedOutBookings() {
        SQLiteDatabase db = this.getWritableDatabase();
        return db.delete(TABLE_BOOKINGS, COLUMN_STATUS + " = ?", new String[]{"Checked-Out"});
    }
}
