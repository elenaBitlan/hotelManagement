package com.example.hotelmanagement;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.RadioButton;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.hotelmanagement.databinding.ActivityAddEditBookingBinding;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

public class AddEditBookingActivity extends AppCompatActivity {

    public static final String EXTRA_BOOKING_ID = "BOOKING_ID";

    private ActivityAddEditBookingBinding binding;
    private DatabaseHelper databaseHelper;
    private int bookingId = -1;
    private Booking currentBooking = null;

    private static final String[] ROOM_TYPES = {"Standard ($50)", "Deluxe ($90)", "Suite ($150)"};
    private static final double[] ROOM_PRICES = {50.0, 90.0, 150.0};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);

        binding = ActivityAddEditBookingBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        ViewCompat.setOnApplyWindowInsetsListener(binding.main, (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        databaseHelper = new DatabaseHelper(this);

        setupRoomTypeSpinner();
        setupDatePicker();

        if (getIntent().hasExtra(EXTRA_BOOKING_ID)) {
            bookingId = getIntent().getIntExtra(EXTRA_BOOKING_ID, -1);
        }

        if (bookingId > 0) {
            binding.textViewTitle.setText("Edit Booking");
            loadBookingDetails();
        } else {
            binding.textViewTitle.setText("New Booking");
            // Set default date to today
            Calendar cal = Calendar.getInstance();
            String today = String.format(Locale.getDefault(), "%04d-%02d-%02d",
                    cal.get(Calendar.YEAR), cal.get(Calendar.MONTH) + 1, cal.get(Calendar.DAY_OF_MONTH));
            binding.etCheckInDate.setText(today);
            binding.etNights.setText("1");
        }

        binding.btnSave.setOnClickListener(v -> saveBooking());
        binding.btnCancel.setOnClickListener(v -> finish());
    }

    private void setupRoomTypeSpinner() {
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, ROOM_TYPES);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        binding.spinnerRoomType.setAdapter(adapter);

        binding.spinnerRoomType.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                if (bookingId <= 0 || binding.etPricePerNight.getText().toString().trim().isEmpty()) {
                    binding.etPricePerNight.setText(String.valueOf(ROOM_PRICES[position]));
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });
    }

    private void setupDatePicker() {
        binding.etCheckInDate.setOnClickListener(v -> {
            final Calendar c = Calendar.getInstance();
            int year = c.get(Calendar.YEAR);
            int month = c.get(Calendar.MONTH);
            int day = c.get(Calendar.DAY_OF_MONTH);

            DatePickerDialog datePickerDialog = new DatePickerDialog(this,
                    (view, year1, monthOfYear, dayOfMonth) -> {
                        String selectedDate = String.format(Locale.getDefault(), "%04d-%02d-%02d",
                                year1, monthOfYear + 1, dayOfMonth);
                        binding.etCheckInDate.setText(selectedDate);
                    }, year, month, day);
            datePickerDialog.show();
        });
    }

    private void loadBookingDetails() {
        currentBooking = databaseHelper.getBookingById(bookingId);
        if (currentBooking == null) {
            Toast.makeText(this, "Booking not found", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        binding.etClientName.setText(currentBooking.getClientName());
        binding.etPhone.setText(currentBooking.getPhone());
        binding.etRoomNumber.setText(currentBooking.getRoomNumber());
        binding.etPricePerNight.setText(String.valueOf(currentBooking.getPricePerNight()));
        binding.etNights.setText(String.valueOf(currentBooking.getNights()));
        binding.etCheckInDate.setText(currentBooking.getCheckInDate());
        binding.switchIsPaid.setChecked(currentBooking.isPaid());

        // Room type spinner
        String type = currentBooking.getRoomType();
        if (type != null) {
            if (type.contains("Standard")) binding.spinnerRoomType.setSelection(0);
            else if (type.contains("Deluxe")) binding.spinnerRoomType.setSelection(1);
            else if (type.contains("Suite")) binding.spinnerRoomType.setSelection(2);
        }

        // Status radio buttons
        String status = currentBooking.getStatus();
        if ("Checked-In".equalsIgnoreCase(status)) {
            binding.rbCheckedIn.setChecked(true);
        } else if ("Checked-Out".equalsIgnoreCase(status)) {
            binding.rbCheckedOut.setChecked(true);
        } else {
            binding.rbReserved.setChecked(true);
        }

        // Extras checkboxes
        String extras = currentBooking.getExtras();
        if (extras != null) {
            binding.cbBreakfast.setChecked(extras.contains("Breakfast"));
            binding.cbParking.setChecked(extras.contains("Parking"));
            binding.cbSpa.setChecked(extras.contains("Spa"));
        }
    }

    private void saveBooking() {
        String name = binding.etClientName.getText().toString().trim();
        String phone = binding.etPhone.getText().toString().trim();
        String roomNum = binding.etRoomNumber.getText().toString().trim();
        String priceStr = binding.etPricePerNight.getText().toString().trim();
        String nightsStr = binding.etNights.getText().toString().trim();
        String checkInDate = binding.etCheckInDate.getText().toString().trim();

        // Validation
        if (TextUtils.isEmpty(name)) {
            binding.etClientName.setError("Client name is required");
            binding.etClientName.requestFocus();
            return;
        }

        if (TextUtils.isEmpty(roomNum)) {
            binding.etRoomNumber.setError("Room number is required");
            binding.etRoomNumber.requestFocus();
            return;
        }

        if (TextUtils.isEmpty(checkInDate)) {
            binding.etCheckInDate.setError("Check-in date is required");
            return;
        }

        double price = 0;
        try {
            price = Double.parseDouble(priceStr);
        } catch (NumberFormatException e) {
            binding.etPricePerNight.setError("Invalid price");
            binding.etPricePerNight.requestFocus();
            return;
        }

        int nights = 0;
        try {
            nights = Integer.parseInt(nightsStr);
        } catch (NumberFormatException e) {
            binding.etNights.setError("Invalid nights count");
            binding.etNights.requestFocus();
            return;
        }

        if (nights <= 0) {
            binding.etNights.setError("Nights must be greater than 0");
            binding.etNights.requestFocus();
            return;
        }

        // Get Room Type
        int spinnerPos = binding.spinnerRoomType.getSelectedItemPosition();
        String roomType = spinnerPos == 0 ? "Standard" : (spinnerPos == 1 ? "Deluxe" : "Suite");

        // Get Status
        int selectedStatusId = binding.rgStatus.getCheckedRadioButtonId();
        String status = "Reserved";
        if (selectedStatusId == R.id.rbCheckedIn) {
            status = "Checked-In";
        } else if (selectedStatusId == R.id.rbCheckedOut) {
            status = "Checked-Out";
        }

        // Get Extras
        List<String> extrasList = new ArrayList<>();
        if (binding.cbBreakfast.isChecked()) extrasList.add("Breakfast");
        if (binding.cbParking.isChecked()) extrasList.add("Parking");
        if (binding.cbSpa.isChecked()) extrasList.add("Spa");
        String extrasStr = extrasList.isEmpty() ? "None" : TextUtils.join(", ", extrasList);

        boolean isPaid = binding.switchIsPaid.isChecked();

        Booking booking = new Booking();
        booking.setClientName(name);
        booking.setPhone(phone);
        booking.setRoomNumber(roomNum);
        booking.setRoomType(roomType);
        booking.setPricePerNight(price);
        booking.setNights(nights);
        booking.setCheckInDate(checkInDate);
        booking.setStatus(status);
        booking.setExtras(extrasStr);
        booking.setPaid(isPaid);

        if (bookingId > 0) {
            booking.setId(bookingId);
            int rows = databaseHelper.updateBooking(booking);
            if (rows > 0) {
                Toast.makeText(this, "Booking updated successfully", Toast.LENGTH_SHORT).show();
                setResult(RESULT_OK);
                finish();
            } else {
                Toast.makeText(this, "Failed to update booking", Toast.LENGTH_SHORT).show();
            }
        } else {
            long newId = databaseHelper.addBooking(booking);
            if (newId != -1) {
                Toast.makeText(this, "Booking added successfully", Toast.LENGTH_SHORT).show();
                setResult(RESULT_OK);
                finish();
            } else {
                Toast.makeText(this, "Failed to add booking", Toast.LENGTH_SHORT).show();
            }
        }
    }
}
