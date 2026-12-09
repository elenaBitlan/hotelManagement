package com.example.hotelmanagement;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.hotelmanagement.databinding.ActivityMainBinding;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class MainActivity extends AppCompatActivity implements BookingAdapter.OnItemClickListener {

    private ActivityMainBinding binding;
    private DatabaseHelper databaseHelper;
    private BookingAdapter adapter;
    private List<Booking> allBookings = new ArrayList<>();

    private static final String[] FILTER_OPTIONS = {"All Statuses", "Reserved", "Checked-In", "Checked-Out"};

    // Activity Result Launcher to receive result back from AddEditBookingActivity (setResult(RESULT_OK))
    private final ActivityResultLauncher<Intent> addEditBookingLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == RESULT_OK) {
                    loadBookings();
                }
            }
    );

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);

        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        ViewCompat.setOnApplyWindowInsetsListener(binding.main, (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        setSupportActionBar(binding.toolbar);

        databaseHelper = new DatabaseHelper(this);

        setupRecyclerView();
        setupFilterSpinner();
        setupSearchEditText();

        binding.fab.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, AddEditBookingActivity.class);
            addEditBookingLauncher.launch(intent);
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadBookings();
    }

    private void setupRecyclerView() {
        adapter = new BookingAdapter(new ArrayList<>(), this);
        binding.contentMain.recyclerViewBookings.setLayoutManager(new LinearLayoutManager(this));
        binding.contentMain.recyclerViewBookings.setAdapter(adapter);
    }

    private void setupFilterSpinner() {
        ArrayAdapter<String> spinnerAdapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, FILTER_OPTIONS);
        spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        binding.contentMain.spinnerFilterStatus.setAdapter(spinnerAdapter);

        binding.contentMain.spinnerFilterStatus.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                applyFilterAndSearch();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });
    }

    private void setupSearchEditText() {
        binding.contentMain.etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                applyFilterAndSearch();
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });
    }

    private void loadBookings() {
        allBookings = databaseHelper.getAllBookings();
        updateSummaryStats(allBookings);
        applyFilterAndSearch();
    }

    private void updateSummaryStats(List<Booking> bookings) {
        int activeCount = 0;
        double totalRevenue = 0.0;

        for (Booking b : bookings) {
            String status = b.getStatus();
            if ("Reserved".equalsIgnoreCase(status) || "Checked-In".equalsIgnoreCase(status)) {
                activeCount++;
            }
            if (b.isPaid() || "Checked-Out".equalsIgnoreCase(status) || "Checked-In".equalsIgnoreCase(status)) {
                totalRevenue += (b.getNights() * b.getPricePerNight());
            }
        }

        String summaryText = String.format(Locale.getDefault(),
                "Active Bookings: %d | Total Revenue: $%.2f", activeCount, totalRevenue);
        binding.contentMain.textViewSummary.setText(summaryText);
    }

    private void applyFilterAndSearch() {
        String searchQuery = binding.contentMain.etSearch.getText() != null ?
                binding.contentMain.etSearch.getText().toString().trim().toLowerCase() : "";
        int selectedStatusIndex = binding.contentMain.spinnerFilterStatus.getSelectedItemPosition();
        String selectedStatusFilter = FILTER_OPTIONS[selectedStatusIndex];

        List<Booking> filteredList = new ArrayList<>();

        for (Booking b : allBookings) {
            boolean matchesSearch = searchQuery.isEmpty()
                    || (b.getClientName() != null && b.getClientName().toLowerCase().contains(searchQuery))
                    || (b.getRoomNumber() != null && b.getRoomNumber().toLowerCase().contains(searchQuery));

            boolean matchesStatus = selectedStatusIndex == 0
                    || (b.getStatus() != null && b.getStatus().equalsIgnoreCase(selectedStatusFilter));

            if (matchesSearch && matchesStatus) {
                filteredList.add(b);
            }
        }

        adapter.setBookingList(filteredList);

        if (filteredList.isEmpty()) {
            binding.contentMain.recyclerViewBookings.setVisibility(View.GONE);
            binding.contentMain.textViewEmpty.setVisibility(View.VISIBLE);
        } else {
            binding.contentMain.recyclerViewBookings.setVisibility(View.VISIBLE);
            binding.contentMain.textViewEmpty.setVisibility(View.GONE);
        }
    }

    @Override
    public void onItemClick(Booking booking) {
        Intent intent = new Intent(MainActivity.this, BookingDetailsActivity.class);
        intent.putExtra(BookingDetailsActivity.EXTRA_BOOKING_ID, booking.getId());
        startActivity(intent);
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_main, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();

        if (id == R.id.action_add_booking) {
            Intent intent = new Intent(MainActivity.this, AddEditBookingActivity.class);
            addEditBookingLauncher.launch(intent);
            return true;
        } else if (id == R.id.action_delete_checked_out) {
            confirmDeleteCheckedOut();
            return true;
        }

        return super.onOptionsItemSelected(item);
    }

    private void confirmDeleteCheckedOut() {
        new AlertDialog.Builder(this)
                .setTitle("Delete Checked-Out Bookings")
                .setMessage("Are you sure you want to delete all bookings with 'Checked-Out' status?")
                .setPositiveButton("Yes", (dialog, which) -> {
                    int rowsDeleted = databaseHelper.deleteCheckedOutBookings();
                    Toast.makeText(this, rowsDeleted + " checked-out booking(s) deleted.", Toast.LENGTH_SHORT).show();
                    loadBookings();
                })
                .setNegativeButton("No", null)
                .show();
    }
}
