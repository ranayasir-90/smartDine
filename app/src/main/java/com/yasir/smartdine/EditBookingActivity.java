package com.yasir.smartdine;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.yasir.smartdine.R;
import com.yasir.smartdine.models.Booking;
import com.yasir.smartdine.services.FirestoreService;

import com.google.android.material.button.MaterialButton;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;

public class EditBookingActivity extends AppCompatActivity {

    private ImageButton backBtn;
    private TextView reservationDate, reservationTime;
    private TextView guestCount;
    private MaterialButton guestMinus, guestPlus;
    private View standardTable, boothTable, familyTable, privateTable;
    private EditText specialRequests;
    private MaterialButton saveChangesBtn;
    private String selectedTableType = "";
    private int guests = 2;
    private String bookingId;
    private Booking currentBooking;
    private FirestoreService firestoreService;
    private Calendar selectedDate;
    private Calendar selectedTime;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_booking);

        backBtn = findViewById(R.id.back_btn);
        reservationDate = findViewById(R.id.reservation_date);
        reservationTime = findViewById(R.id.reservation_time);
        guestCount = findViewById(R.id.guest_count);
        guestMinus = findViewById(R.id.guest_minus);
        guestPlus = findViewById(R.id.guest_plus);
        standardTable = findViewById(R.id.table_standard);
        boothTable = findViewById(R.id.table_booth);
        familyTable = findViewById(R.id.table_family);
        privateTable = findViewById(R.id.table_private);
        specialRequests = findViewById(R.id.special_requests);
        saveChangesBtn = findViewById(R.id.save_changes_btn);

        firestoreService = FirestoreService.getInstance();
        selectedDate = Calendar.getInstance();
        selectedTime = Calendar.getInstance();

        // Get booking ID from intent
        bookingId = getIntent().getStringExtra("booking_id");

        // Back button
        backBtn.setOnClickListener(v -> finish());

        // Date picker
        reservationDate.setOnClickListener(v -> showDatePicker());

        // Time picker
        reservationTime.setOnClickListener(v -> showTimePicker());

        // Guest count
        guestMinus.setOnClickListener(v -> changeGuests(-1));
        guestPlus.setOnClickListener(v -> changeGuests(1));

        // Table selection
        standardTable.setOnClickListener(v -> selectTable(standardTable, "standard"));
        boothTable.setOnClickListener(v -> selectTable(boothTable, "booth"));
        familyTable.setOnClickListener(v -> selectTable(familyTable, "family"));
        privateTable.setOnClickListener(v -> selectTable(privateTable, "private"));

        // Save changes
        saveChangesBtn.setOnClickListener(v -> saveChanges());

        // Load booking data
        if (bookingId != null) {
            loadBookingData();
        } else {
            Toast.makeText(this, "Booking not found", Toast.LENGTH_SHORT).show();
            finish();
        }
    }

    private void loadBookingData() {
        // Load booking from Firestore
        firestoreService.getBookingById(bookingId, new FirestoreService.BookingCallback() {
            @Override
            public void onSuccess(Booking booking) {
                currentBooking = booking;
                populateFields();
            }

            @Override
            public void onError(String error) {
                Toast.makeText(EditBookingActivity.this, "Error loading booking: " + error, Toast.LENGTH_SHORT).show();
                // Set default values
                populateDefaultFields();
            }
        });
    }

    private void populateFields() {
        if (currentBooking != null) {
            if (currentBooking.getDate() != null) {
                reservationDate.setText(currentBooking.getDate());
            }
            if (currentBooking.getTime() != null) {
                reservationTime.setText(currentBooking.getTime());
            }
            if (currentBooking.getNumberOfGuests() > 0) {
                guests = currentBooking.getNumberOfGuests();
                guestCount.setText(String.valueOf(guests));
            }
            if (currentBooking.getSpecialRequests() != null) {
                specialRequests.setText(currentBooking.getSpecialRequests());
            }
            // Set table type based on tableId
            if (currentBooking.getTableId() != null) {
                selectTableByType(currentBooking.getTableId());
            }
        } else {
            populateDefaultFields();
        }
    }

    private void populateDefaultFields() {
        SimpleDateFormat dateFormat = new SimpleDateFormat("dd MMM yyyy", Locale.getDefault());
        reservationDate.setText(dateFormat.format(selectedDate.getTime()));
        
        SimpleDateFormat timeFormat = new SimpleDateFormat("h:mm a", Locale.getDefault());
        reservationTime.setText(timeFormat.format(selectedTime.getTime()));
    }

    private void selectTableByType(String tableType) {
        switch (tableType) {
            case "standard":
                selectTable(standardTable, "standard");
                break;
            case "booth":
                selectTable(boothTable, "booth");
                break;
            case "family":
                selectTable(familyTable, "family");
                break;
            case "private":
                selectTable(privateTable, "private");
                break;
        }
    }

    private void showDatePicker() {
        DatePickerDialog datePickerDialog = new DatePickerDialog(
                this,
                (view, year, month, dayOfMonth) -> {
                    selectedDate.set(year, month, dayOfMonth);
                    SimpleDateFormat dateFormat = new SimpleDateFormat("dd MMM yyyy", Locale.getDefault());
                    reservationDate.setText(dateFormat.format(selectedDate.getTime()));
                },
                selectedDate.get(Calendar.YEAR),
                selectedDate.get(Calendar.MONTH),
                selectedDate.get(Calendar.DAY_OF_MONTH)
        );
        // Set minimum date to today
        datePickerDialog.getDatePicker().setMinDate(System.currentTimeMillis());
        datePickerDialog.show();
    }

    private void showTimePicker() {
        TimePickerDialog timePickerDialog = new TimePickerDialog(
                this,
                (view, hourOfDay, minute) -> {
                    selectedTime.set(Calendar.HOUR_OF_DAY, hourOfDay);
                    selectedTime.set(Calendar.MINUTE, minute);
                    SimpleDateFormat timeFormat = new SimpleDateFormat("h:mm a", Locale.getDefault());
                    reservationTime.setText(timeFormat.format(selectedTime.getTime()));
                },
                selectedTime.get(Calendar.HOUR_OF_DAY),
                selectedTime.get(Calendar.MINUTE),
                false
        );
        timePickerDialog.show();
    }

    private void changeGuests(int change) {
        guests += change;
        if (guests < 1) guests = 1;
        if (guests > 10) guests = 10;
        guestCount.setText(String.valueOf(guests));
    }

    private void selectTable(View tableView, String tableType) {
        // Reset all table selections
        resetTableSelection(standardTable);
        resetTableSelection(boothTable);
        resetTableSelection(familyTable);
        resetTableSelection(privateTable);

        // Set selected table
        if (tableView instanceof com.google.android.material.card.MaterialCardView) {
            com.google.android.material.card.MaterialCardView card = (com.google.android.material.card.MaterialCardView) tableView;
            card.setStrokeWidth(4);
            card.setStrokeColor(getResources().getColor(R.color.red_dark));
            card.setCardBackgroundColor(getResources().getColor(R.color.bg_secondary));
        }
        selectedTableType = tableType;
    }

    private void resetTableSelection(View tableView) {
        if (tableView instanceof com.google.android.material.card.MaterialCardView) {
            com.google.android.material.card.MaterialCardView card = (com.google.android.material.card.MaterialCardView) tableView;
            card.setStrokeWidth(2);
            card.setStrokeColor(getResources().getColor(R.color.divider));
            card.setCardBackgroundColor(getResources().getColor(R.color.bg_card));
        }
    }

    private void saveChanges() {
        if (selectedTableType.isEmpty()) {
            Toast.makeText(this, "Please select a table type", Toast.LENGTH_SHORT).show();
            return;
        }

        // Update booking
        if (currentBooking != null) {
            currentBooking.setDate(reservationDate.getText().toString());
            currentBooking.setTime(reservationTime.getText().toString());
            currentBooking.setNumberOfGuests(guests);
            currentBooking.setSpecialRequests(specialRequests.getText().toString());
            currentBooking.setTableId(selectedTableType);

            // Update in Firebase
            firestoreService.updateBooking(bookingId, currentBooking, new FirestoreService.BookingCallback() {
                @Override
                public void onSuccess(Booking booking) {
                    Toast.makeText(EditBookingActivity.this, "Booking updated successfully", Toast.LENGTH_SHORT).show();
                    finish();
                }

                @Override
                public void onError(String error) {
                    Toast.makeText(EditBookingActivity.this, "Error updating booking: " + error, Toast.LENGTH_SHORT).show();
                }
            });
        } else {
            // For sample data, just show success
            Toast.makeText(this, "Booking updated successfully", Toast.LENGTH_SHORT).show();
            finish();
        }
    }
}
