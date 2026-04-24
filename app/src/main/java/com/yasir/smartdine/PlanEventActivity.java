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

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.yasir.smartdine.R;
import com.yasir.smartdine.models.Booking;
import com.yasir.smartdine.services.FirestoreService;
import com.google.android.material.button.MaterialButton;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

import com.google.firebase.firestore.FirebaseFirestore;

public class PlanEventActivity extends AppCompatActivity {

    private ImageButton backBtn;
    private MaterialButton requestBookingBtn;
    private TextView eventType, eventDate, eventStartTime, eventEndTime;
    private TextView eventGuestCount;
    private MaterialButton guestMinus, guestPlus;
    private View basicPackage, standardPackage, premiumPackage, customPackage;
    private EditText specialRequirements;
    private EditText phoneNumber;
    private String selectedPackage = "";
    private String selectedEventType = "";
    private int guests = 5;
    
    private Calendar selectedDate;
    private Calendar selectedStartTime;
    private Calendar selectedEndTime;
    private SimpleDateFormat dateFormat;
    private SimpleDateFormat timeFormat;
    
    private FirestoreService firestoreService;
    private String currentUserId;
    private String restaurantId = "default_restaurant";
    private String restaurantName = "Delicious Bites";

    private static final String[] EVENT_TYPES = {"Wedding", "Birthday", "Corporate", "Conference", "Anniversary", "Graduation", "Other"};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_plan_event);

        firestoreService = FirestoreService.getInstance();
        
        // Get current user ID
        SharedPreferences prefs = getSharedPreferences("AppPrefs", MODE_PRIVATE);
        currentUserId = prefs.getString("user_id", null);
        
        // Get restaurant info from preferences
        restaurantId = prefs.getString("restaurant_id", "default_restaurant");
        restaurantName = prefs.getString("restaurant_name", "Delicious Bites");
        
        // Initialize date and time formatters
        dateFormat = new SimpleDateFormat("MMM dd, yyyy", Locale.getDefault());
        timeFormat = new SimpleDateFormat("h:mm a", Locale.getDefault());
        
        // Initialize calendars
        selectedDate = Calendar.getInstance();
        selectedStartTime = Calendar.getInstance();
        selectedEndTime = Calendar.getInstance();
        
        // Set default times (start: next hour, end: 4 hours later)
        selectedStartTime.add(Calendar.HOUR_OF_DAY, 1);
        selectedStartTime.set(Calendar.MINUTE, 0);
        selectedEndTime.setTimeInMillis(selectedStartTime.getTimeInMillis());
        selectedEndTime.add(Calendar.HOUR_OF_DAY, 4);

        backBtn = findViewById(R.id.back_btn);
        requestBookingBtn = findViewById(R.id.request_booking_btn);
        eventType = findViewById(R.id.event_type);
        eventDate = findViewById(R.id.event_date);
        eventStartTime = findViewById(R.id.event_start);
        eventEndTime = findViewById(R.id.event_end);
        eventGuestCount = findViewById(R.id.event_guest_count);
        guestMinus = findViewById(R.id.guest_minus);
        guestPlus = findViewById(R.id.guest_plus);
        basicPackage = findViewById(R.id.package_basic);
        standardPackage = findViewById(R.id.package_standard);
        premiumPackage = findViewById(R.id.package_premium);
        customPackage = findViewById(R.id.package_custom);
        specialRequirements = findViewById(R.id.special_requirements);
        phoneNumber = findViewById(R.id.phone_number);

        // Set default values
        eventType.setText("Select Event Type");
        eventDate.setText(dateFormat.format(selectedDate.getTime()));
        eventStartTime.setText(timeFormat.format(selectedStartTime.getTime()));
        eventEndTime.setText(timeFormat.format(selectedEndTime.getTime()));
        eventGuestCount.setText(String.valueOf(guests));
        
        // Load user phone from SharedPreferences if available
        if (phoneNumber != null) {
            String savedPhone = prefs.getString("user_phone", "");
            if (!savedPhone.isEmpty()) {
                phoneNumber.setText(savedPhone);
            }
        }

        // Back button
        backBtn.setOnClickListener(v -> finish());

        // Event type picker
        eventType.setOnClickListener(v -> showEventTypePicker());

        // Date picker
        eventDate.setOnClickListener(v -> showDatePicker());

        // Start time picker
        eventStartTime.setOnClickListener(v -> showStartTimePicker());

        // End time picker
        eventEndTime.setOnClickListener(v -> showEndTimePicker());

        // Guest controls (increment by 1, minimum 5)
        guestMinus.setOnClickListener(v -> {
            if (guests > 5) {
                guests -= 1;
                eventGuestCount.setText(String.valueOf(guests));
            }
        });

        guestPlus.setOnClickListener(v -> {
            if (guests < 200) {
                guests += 1;
                eventGuestCount.setText(String.valueOf(guests));
            }
        });

        // Package selection
        basicPackage.setOnClickListener(v -> selectPackage("Basic", basicPackage));
        standardPackage.setOnClickListener(v -> selectPackage("Standard", standardPackage));
        premiumPackage.setOnClickListener(v -> selectPackage("Premium", premiumPackage));
        customPackage.setOnClickListener(v -> selectPackage("Custom", customPackage));

        // Request booking button
        requestBookingBtn.setOnClickListener(v -> confirmEvent());
    }

    private void showEventTypePicker() {
        new AlertDialog.Builder(this)
                .setTitle("Select Event Type")
                .setItems(EVENT_TYPES, (dialog, which) -> {
                    selectedEventType = EVENT_TYPES[which];
                    eventType.setText(selectedEventType);
                })
                .show();
    }

    private void showDatePicker() {
        DatePickerDialog datePickerDialog = new DatePickerDialog(
                this,
                (view, year, month, dayOfMonth) -> {
                    selectedDate.set(year, month, dayOfMonth);
                    eventDate.setText(dateFormat.format(selectedDate.getTime()));
                },
                selectedDate.get(Calendar.YEAR),
                selectedDate.get(Calendar.MONTH),
                selectedDate.get(Calendar.DAY_OF_MONTH)
        );
        // Set minimum date to today
        datePickerDialog.getDatePicker().setMinDate(System.currentTimeMillis() - 1000);
        datePickerDialog.show();
    }

    private void showStartTimePicker() {
        TimePickerDialog timePickerDialog = new TimePickerDialog(
                this,
                (view, hourOfDay, minute) -> {
                    selectedStartTime.set(Calendar.HOUR_OF_DAY, hourOfDay);
                    selectedStartTime.set(Calendar.MINUTE, minute);
                    eventStartTime.setText(timeFormat.format(selectedStartTime.getTime()));
                    
                    // Auto-update end time if it's before start time
                    if (selectedEndTime.before(selectedStartTime) || selectedEndTime.equals(selectedStartTime)) {
                        selectedEndTime.setTimeInMillis(selectedStartTime.getTimeInMillis());
                        selectedEndTime.add(Calendar.HOUR_OF_DAY, 4);
                        eventEndTime.setText(timeFormat.format(selectedEndTime.getTime()));
                    }
                },
                selectedStartTime.get(Calendar.HOUR_OF_DAY),
                selectedStartTime.get(Calendar.MINUTE),
                false // 12-hour format
        );
        timePickerDialog.show();
    }

    private void showEndTimePicker() {
        TimePickerDialog timePickerDialog = new TimePickerDialog(
                this,
                (view, hourOfDay, minute) -> {
                    selectedEndTime.set(Calendar.HOUR_OF_DAY, hourOfDay);
                    selectedEndTime.set(Calendar.MINUTE, minute);
                    
                    // Validate end time is after start time
                    if (selectedEndTime.before(selectedStartTime) || selectedEndTime.equals(selectedStartTime)) {
                        Toast.makeText(this, "End time must be after start time", Toast.LENGTH_SHORT).show();
                        selectedEndTime.setTimeInMillis(selectedStartTime.getTimeInMillis());
                        selectedEndTime.add(Calendar.HOUR_OF_DAY, 4);
                    }
                    eventEndTime.setText(timeFormat.format(selectedEndTime.getTime()));
                },
                selectedEndTime.get(Calendar.HOUR_OF_DAY),
                selectedEndTime.get(Calendar.MINUTE),
                false // 12-hour format
        );
        timePickerDialog.show();
    }

    private void selectPackage(String packageType, View view) {
        selectedPackage = packageType;
        
        // Reset all package selections
        resetPackageSelection(basicPackage);
        resetPackageSelection(standardPackage);
        resetPackageSelection(premiumPackage);
        resetPackageSelection(customPackage);
        
        // Select the clicked package
        if (view instanceof com.google.android.material.card.MaterialCardView) {
            com.google.android.material.card.MaterialCardView card = (com.google.android.material.card.MaterialCardView) view;
            card.setStrokeWidth(4);
            card.setStrokeColor(getResources().getColor(R.color.red_dark, null));
            card.setCardBackgroundColor(getResources().getColor(R.color.bg_secondary, null));
        }
    }

    private void resetPackageSelection(View view) {
        if (view instanceof com.google.android.material.card.MaterialCardView) {
            com.google.android.material.card.MaterialCardView card = (com.google.android.material.card.MaterialCardView) view;
            card.setStrokeWidth(2);
            card.setStrokeColor(getResources().getColor(R.color.divider, null));
            card.setCardBackgroundColor(getResources().getColor(R.color.bg_card, null));
        }
    }

    private void confirmEvent() {
        // Validation
        if (selectedEventType.isEmpty() || eventType.getText().toString().equals("Select Event Type")) {
            Toast.makeText(this, "Please select an event type", Toast.LENGTH_SHORT).show();
            return;
        }

        if (selectedPackage.isEmpty()) {
            Toast.makeText(this, "Please select an event package", Toast.LENGTH_SHORT).show();
            return;
        }

        if (currentUserId == null || currentUserId.isEmpty()) {
            Toast.makeText(this, "Please login to make a booking", Toast.LENGTH_SHORT).show();
            Intent intent = new Intent(this, LoginActivity.class);
            startActivity(intent);
            finish();
            return;
        }

        // Validate date (should not be in the past)
        Calendar now = Calendar.getInstance();
        if (selectedDate.before(now) && selectedDate.get(Calendar.DAY_OF_YEAR) != now.get(Calendar.DAY_OF_YEAR)) {
            Toast.makeText(this, "Please select a valid date", Toast.LENGTH_SHORT).show();
            return;
        }

        // Validate end time is after start time
        if (selectedEndTime.before(selectedStartTime) || selectedEndTime.equals(selectedStartTime)) {
            Toast.makeText(this, "End time must be after start time", Toast.LENGTH_SHORT).show();
            return;
        }

        // Validate phone number
        String phone = phoneNumber.getText().toString().trim();
        if (phone.isEmpty()) {
            Toast.makeText(this, "Please enter your phone number", Toast.LENGTH_SHORT).show();
            phoneNumber.requestFocus();
            return;
        }
        
        // Basic phone number validation
        if (phone.length() < 10) {
            Toast.makeText(this, "Please enter a valid phone number", Toast.LENGTH_SHORT).show();
            phoneNumber.requestFocus();
            return;
        }

        // Disable button to prevent multiple clicks
        requestBookingBtn.setEnabled(false);
        requestBookingBtn.setText("Submitting...");

        // Create event booking object
        Booking booking = new Booking();
        booking.setUserId(currentUserId);
        booking.setRestaurantId(restaurantId);
        booking.setRestaurantName(restaurantName);
        booking.setDate(eventDate.getText().toString());
        
        // Format time as "startTime - endTime" for event bookings
        String timeRange = eventStartTime.getText().toString() + " - " + eventEndTime.getText().toString();
        booking.setTime(timeRange);
        
        booking.setNumberOfGuests(guests);
        
        // For event bookings, tableId can be empty or contain package info
        booking.setTableId(null); // Events don't have table assignments
        
        // Combine special requirements with package info
        String requirements = specialRequirements.getText().toString().trim();
        String fullRequirements = "Event Type: " + selectedEventType + 
                                  "\nPackage: " + selectedPackage;
        if (!requirements.isEmpty()) {
            fullRequirements += "\nRequirements: " + requirements;
        }
        booking.setSpecialRequests(fullRequirements);
        
        booking.setStatus("pending");
        
        // Set booking date as timestamp for sorting
        Calendar bookingDateTime = Calendar.getInstance();
        bookingDateTime.set(
            selectedDate.get(Calendar.YEAR),
            selectedDate.get(Calendar.MONTH),
            selectedDate.get(Calendar.DAY_OF_MONTH),
            selectedStartTime.get(Calendar.HOUR_OF_DAY),
            selectedStartTime.get(Calendar.MINUTE)
        );
        booking.setBookingDate(bookingDateTime.getTimeInMillis());

        // Save to Firebase with event-specific fields
        Map<String, Object> bookingData = new HashMap<>();
        bookingData.put("userId", booking.getUserId());
        bookingData.put("restaurantId", booking.getRestaurantId());
        bookingData.put("restaurantName", booking.getRestaurantName());
        bookingData.put("date", booking.getDate());
        bookingData.put("time", booking.getTime());
        bookingData.put("numberOfGuests", booking.getNumberOfGuests());
        bookingData.put("tableId", booking.getTableId());
        bookingData.put("specialRequests", booking.getSpecialRequests());
        bookingData.put("status", booking.getStatus());
        bookingData.put("bookingDate", booking.getBookingDate());
        
        // Event-specific fields
        bookingData.put("eventType", selectedEventType);
        bookingData.put("packageType", selectedPackage);
        bookingData.put("isEventBooking", true);
        bookingData.put("phoneNumber", phone); // Add phone number to booking
        
        bookingData.put("createdAt", System.currentTimeMillis());
        bookingData.put("updatedAt", System.currentTimeMillis());

        // Save to Firebase with event-specific fields
        FirebaseFirestore firestore = FirebaseFirestore.getInstance();
        firestore.collection("bookings")
                .add(bookingData)
                .addOnSuccessListener(documentReference -> {
                    requestBookingBtn.setEnabled(true);
                    requestBookingBtn.setText("Request Booking");
                    
                    booking.setBookingId(documentReference.getId());
                    
                    Toast.makeText(PlanEventActivity.this, 
                        "Your event booking request has been submitted! We will contact you shortly.", 
                        Toast.LENGTH_LONG).show();
                    
                    // Navigate to My Bookings
                    Intent intent = new Intent(PlanEventActivity.this, MyBookingsActivity.class);
                    intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                    startActivity(intent);
                    finish();
                })
                .addOnFailureListener(e -> {
                    requestBookingBtn.setEnabled(true);
                    requestBookingBtn.setText("Request Booking");
                    
                    Toast.makeText(PlanEventActivity.this, 
                        "Failed to submit event booking: " + e.getMessage(), 
                        Toast.LENGTH_LONG).show();
                });
    }
}
