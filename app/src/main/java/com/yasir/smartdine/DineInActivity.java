package com.yasir.smartdine;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.content.Intent;
import android.content.SharedPreferences;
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
import com.google.android.material.textfield.TextInputEditText;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;

public class DineInActivity extends AppCompatActivity {

    private ImageButton backBtn;
    private MaterialButton continueBtn;
    private TextView reservationDate, reservationTime;
    private TextView guestCount;
    private MaterialButton guestMinus, guestPlus;
    private View standardTable, boothTable, familyTable, privateTable;
    private EditText specialRequests;
    private TextInputEditText phoneNumber;
    private String selectedTableType = "";
    private int guests = 2;
    
    private Calendar selectedDate;
    private Calendar selectedTime;
    private SimpleDateFormat dateFormat;
    private SimpleDateFormat timeFormat;
    
    private FirestoreService firestoreService;
    private String currentUserId;
    private String restaurantId = "default_restaurant"; // Default restaurant ID
    private String restaurantName = "Delicious Bites"; // Default restaurant name

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dine_in);

        firestoreService = FirestoreService.getInstance();
        
        // Get current user ID
        SharedPreferences prefs = getSharedPreferences("AppPrefs", MODE_PRIVATE);
        currentUserId = prefs.getString("user_id", null);
        
        // Get restaurant info from preferences or intent
        restaurantId = prefs.getString("restaurant_id", "default_restaurant");
        restaurantName = prefs.getString("restaurant_name", "Delicious Bites");
        
        // Initialize date and time formatters
        dateFormat = new SimpleDateFormat("MMM dd, yyyy", Locale.getDefault());
        timeFormat = new SimpleDateFormat("h:mm a", Locale.getDefault());
        
        // Initialize calendars
        selectedDate = Calendar.getInstance();
        selectedTime = Calendar.getInstance();
        
        // Set default time to next hour
        selectedTime.add(Calendar.HOUR_OF_DAY, 1);
        selectedTime.set(Calendar.MINUTE, 0);

        backBtn = findViewById(R.id.back_btn);
        continueBtn = findViewById(R.id.continue_btn);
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
        phoneNumber = findViewById(R.id.phone_number);

        // Load user phone from SharedPreferences if available
        String savedPhone = prefs.getString("user_phone", "");
        if (!savedPhone.isEmpty() && phoneNumber != null) {
            phoneNumber.setText(savedPhone);
        }

        // Set default date and time
        reservationDate.setText(dateFormat.format(selectedDate.getTime()));
        reservationTime.setText(timeFormat.format(selectedTime.getTime()));
        guestCount.setText(String.valueOf(guests));

        // Back button
        backBtn.setOnClickListener(v -> finish());

        // Date picker
        reservationDate.setOnClickListener(v -> showDatePicker());

        // Time picker
        reservationTime.setOnClickListener(v -> showTimePicker());

        // Guest controls
        guestMinus.setOnClickListener(v -> {
            if (guests > 1) {
                guests--;
                guestCount.setText(String.valueOf(guests));
            }
        });

        guestPlus.setOnClickListener(v -> {
            if (guests < 10) {
                guests++;
                guestCount.setText(String.valueOf(guests));
            }
        });

        // Table selection
        standardTable.setOnClickListener(v -> selectTable("standard", standardTable));
        boothTable.setOnClickListener(v -> selectTable("booth", boothTable));
        familyTable.setOnClickListener(v -> selectTable("family", familyTable));
        privateTable.setOnClickListener(v -> selectTable("private", privateTable));

        // Continue button
        continueBtn.setOnClickListener(v -> confirmBooking());
    }

    private void showDatePicker() {
        DatePickerDialog datePickerDialog = new DatePickerDialog(
                this,
                (view, year, month, dayOfMonth) -> {
                    selectedDate.set(year, month, dayOfMonth);
                    reservationDate.setText(dateFormat.format(selectedDate.getTime()));
                },
                selectedDate.get(Calendar.YEAR),
                selectedDate.get(Calendar.MONTH),
                selectedDate.get(Calendar.DAY_OF_MONTH)
        );
        // Set minimum date to today
        datePickerDialog.getDatePicker().setMinDate(System.currentTimeMillis() - 1000);
        datePickerDialog.show();
    }

    private void showTimePicker() {
        TimePickerDialog timePickerDialog = new TimePickerDialog(
                this,
                (view, hourOfDay, minute) -> {
                    selectedTime.set(Calendar.HOUR_OF_DAY, hourOfDay);
                    selectedTime.set(Calendar.MINUTE, minute);
                    reservationTime.setText(timeFormat.format(selectedTime.getTime()));
                },
                selectedTime.get(Calendar.HOUR_OF_DAY),
                selectedTime.get(Calendar.MINUTE),
                false // 12-hour format
        );
        timePickerDialog.show();
    }

    private void selectTable(String tableType, View view) {
        selectedTableType = tableType.toLowerCase();
        
        // Reset all table selections
        resetTableSelection(standardTable);
        resetTableSelection(boothTable);
        resetTableSelection(familyTable);
        resetTableSelection(privateTable);
        
        // Select the clicked table
        if (view instanceof com.google.android.material.card.MaterialCardView) {
            com.google.android.material.card.MaterialCardView card = (com.google.android.material.card.MaterialCardView) view;
            card.setStrokeWidth(4);
            card.setStrokeColor(getResources().getColor(R.color.red_dark, null));
            card.setCardBackgroundColor(getResources().getColor(R.color.bg_secondary, null));
        }
    }

    private void resetTableSelection(View view) {
        if (view instanceof com.google.android.material.card.MaterialCardView) {
            com.google.android.material.card.MaterialCardView card = (com.google.android.material.card.MaterialCardView) view;
            card.setStrokeWidth(2);
            card.setStrokeColor(getResources().getColor(R.color.divider, null));
            card.setCardBackgroundColor(getResources().getColor(R.color.bg_card, null));
        }
    }

    private void confirmBooking() {
        // Validation
        if (selectedTableType.isEmpty()) {
            Toast.makeText(this, "Please select a table type", Toast.LENGTH_SHORT).show();
            return;
        }

        if (currentUserId == null || currentUserId.isEmpty()) {
            Toast.makeText(this, "Please login to make a booking", Toast.LENGTH_SHORT).show();
            Intent intent = new Intent(this, LoginActivity.class);
            startActivity(intent);
            finish();
            return;
        }

        // Validate phone number
        String phone = phoneNumber != null ? phoneNumber.getText().toString().trim() : "";
        if (phone.isEmpty()) {
            Toast.makeText(this, "Please enter your phone number", Toast.LENGTH_SHORT).show();
            if (phoneNumber != null) {
                phoneNumber.requestFocus();
            }
            return;
        }
        
        // Basic phone number validation
        if (phone.length() < 10) {
            Toast.makeText(this, "Please enter a valid phone number", Toast.LENGTH_SHORT).show();
            if (phoneNumber != null) {
                phoneNumber.requestFocus();
            }
            return;
        }

        // Validate date (should not be in the past)
        Calendar now = Calendar.getInstance();
        if (selectedDate.before(now) && selectedDate.get(Calendar.DAY_OF_YEAR) != now.get(Calendar.DAY_OF_YEAR)) {
            Toast.makeText(this, "Please select a valid date", Toast.LENGTH_SHORT).show();
            return;
        }

        // Disable button to prevent multiple clicks
        continueBtn.setEnabled(false);
        continueBtn.setText("Booking...");

        // Create booking object
        Booking booking = new Booking();
        booking.setUserId(currentUserId);
        booking.setRestaurantId(restaurantId);
        booking.setRestaurantName(restaurantName);
        booking.setDate(reservationDate.getText().toString());
        booking.setTime(reservationTime.getText().toString());
        booking.setNumberOfGuests(guests);
        booking.setTableId(selectedTableType);
        
        String requests = specialRequests.getText().toString().trim();
        if (!requests.isEmpty()) {
            booking.setSpecialRequests(requests);
        }
        
        booking.setStatus("pending");
        
        // Set booking date as timestamp for sorting
        Calendar bookingDateTime = Calendar.getInstance();
        bookingDateTime.set(
            selectedDate.get(Calendar.YEAR),
            selectedDate.get(Calendar.MONTH),
            selectedDate.get(Calendar.DAY_OF_MONTH),
            selectedTime.get(Calendar.HOUR_OF_DAY),
            selectedTime.get(Calendar.MINUTE)
        );
        booking.setBookingDate(bookingDateTime.getTimeInMillis());
        booking.setEventBooking(false); // Flag to distinguish table bookings from event bookings

        // Save to Firebase with phone number
        firestoreService.createBooking(booking, phone, new FirestoreService.BookingCallback() {
            @Override
            public void onSuccess(Booking savedBooking) {
                continueBtn.setEnabled(true);
                continueBtn.setText("Confirm Booking");
                
                Toast.makeText(DineInActivity.this, "Booking confirmed successfully!", Toast.LENGTH_SHORT).show();
                
                // Navigate to My Bookings
                Intent intent = new Intent(DineInActivity.this, MyBookingsActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                startActivity(intent);
                finish();
            }

            @Override
            public void onError(String error) {
                continueBtn.setEnabled(true);
                continueBtn.setText("Confirm Booking");
                
                Toast.makeText(DineInActivity.this, "Failed to create booking: " + error, Toast.LENGTH_LONG).show();
            }
        });
    }
}
