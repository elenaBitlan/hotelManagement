package com.example.hotelmanagement;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.hotelmanagement.databinding.ActivityBookingDetailsBinding;

import java.util.Locale;

public class BookingDetailsActivity extends AppCompatActivity {

    public static final String EXTRA_BOOKING_ID = "BOOKING_ID";

    private ActivityBookingDetailsBinding binding;
    private DatabaseHelper databaseHelper;
    private int bookingId = -1;
    private Booking booking;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);

        binding = ActivityBookingDetailsBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        ViewCompat.setOnApplyWindowInsetsListener(binding.main, (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Booking Details");
        }

        databaseHelper = new DatabaseHelper(this);
        bookingId = getIntent().getIntExtra(EXTRA_BOOKING_ID, -1);

        if (bookingId <= 0) {
            Toast.makeText(this, "Invalid booking ID", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        binding.btnEdit.setOnClickListener(v -> {
            Intent intent = new Intent(BookingDetailsActivity.this, AddEditBookingActivity.class);
            intent.putExtra(AddEditBookingActivity.EXTRA_BOOKING_ID, bookingId);
            startActivity(intent);
        });

        binding.btnDelete.setOnClickListener(v -> confirmDelete());

        binding.btnBackToList.setOnClickListener(v -> finish());
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadBookingDetails();
    }

    private void loadBookingDetails() {
        booking = databaseHelper.getBookingById(bookingId);
        if (booking == null) {
            Toast.makeText(this, "Booking not found", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // Room image
        String roomType = booking.getRoomType();
        if (roomType != null && roomType.contains("Deluxe")) {
            binding.imageViewRoom.setImageResource(R.drawable.ic_room_deluxe);
        } else if (roomType != null && roomType.contains("Suite")) {
            binding.imageViewRoom.setImageResource(R.drawable.ic_room_suite);
        } else {
            binding.imageViewRoom.setImageResource(R.drawable.ic_room_standard);
        }

        binding.tvClientName.setText(booking.getClientName());
        binding.tvStatusBadge.setText(String.format("Status: %s", booking.getStatus()));

        binding.tvPhoneDetail.setText(String.format("Phone: %s", booking.getPhone() != null ? booking.getPhone() : "N/A"));
        binding.tvRoomDetail.setText(String.format(Locale.getDefault(), "Room: #%s (%s)", booking.getRoomNumber(), booking.getRoomType()));
        binding.tvCheckInDetail.setText(String.format("Check-in: %s", booking.getCheckInDate()));
        binding.tvNightsDetail.setText(String.format(Locale.getDefault(), "Duration: %d Night(s)", booking.getNights()));
        binding.tvRateDetail.setText(String.format(Locale.getDefault(), "Price per night: $%.2f", booking.getPricePerNight()));

        double total = booking.getNights() * booking.getPricePerNight();
        binding.tvTotalPrice.setText(String.format(Locale.getDefault(), "Total Price: $%.2f", total));

        binding.tvExtrasDetail.setText(String.format("Extras: %s", booking.getExtras() != null ? booking.getExtras() : "None"));

        if (booking.isPaid()) {
            binding.tvPaidDetail.setText("Payment Status: Paid in Full");
            binding.tvPaidDetail.setTextColor(0xFF388E3C);
        } else {
            binding.tvPaidDetail.setText("Payment Status: Pending");
            binding.tvPaidDetail.setTextColor(0xD32F2F);
        }
    }

    private void confirmDelete() {
        new AlertDialog.Builder(this)
                .setTitle("Delete Booking")
                .setMessage("Are you sure you want to delete this booking for " + (booking != null ? booking.getClientName() : "") + "?")
                .setPositiveButton("Yes", (dialog, which) -> {
                    boolean success = databaseHelper.deleteBooking(bookingId);
                    if (success) {
                        Toast.makeText(this, "Booking deleted", Toast.LENGTH_SHORT).show();
                        finish();
                    } else {
                        Toast.makeText(this, "Failed to delete booking", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("No", null)
                .show();
    }
}
