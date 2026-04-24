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

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.yasir.smartdine.R;
import com.yasir.smartdine.models.Booking;
import com.yasir.smartdine.services.FirestoreService;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

import com.google.firebase.firestore.FirebaseFirestore;

public class EditEventBookingActivity extends AppCompatActivity {

    private ImageButton backBtn;
    private MaterialButton saveChangesBtn;
    private TextView eventType, eventDate, eventStartTime, eventEndTime;
    private TextView eventGuestCount;
    private MaterialButton guestMinus, guestPlus;
    private View basicPackage, standardPackage, premiumPackage, customPackage;
    private EditText specialRequirements;
    private TextInputEditText phoneNumber;
    private String selectedPackage = "";
    private String selectedEventType = "";
    private int guests = 5;
    
    private Calendar selectedDate;
    private Calendar selectedStartTime;
    private Calendar selectedEndTime;
    private SimpleDateFormat dateFormat;
    private SimpleDateFormat timeFormat;
    
    private FirestoreService firestoreService;
    private String bookingId;
    private Booking currentBooking;
    
    private static final String[] EVENT_TYPES = {"Wedding", "Birthday", "Corporate", "Conference", "Anniversary", "Graduation", "Other"};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_plan_event);

        firestoreService = FirestoreService.getInstance();
        
        // Get booking ID from intent
        bookingId = getIntent().getStringExtra("booking_id");
        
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
        saveChangesBtn = findViewById(R.id.request_booking_btn);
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

        // Change button text to "Save Changes"
        saveChangesBtn.setText("Save Changes");

        // Back button
        backBtn.setOnClickListener(v -> finish());

        // Event type picker
        eventType.setOnClickListener(v -> showEventTypePicker());

        // Date picker
        eventDate.setOnClickListener(v -> showDatePicker());

        // Time pickers
        eventStartTime.setOnClickListener(v -> showTimePicker(true));
        eventEndTime.setOnClickListener(v -> showTimePicker(false));

        // Guest controls (increment by 1, minimum 5)
        guestMinus.setOnClickListener(v -> changeGuests(-1));
        guestPlus.setOnClickListener(v -> changeGuests(1));

        // Package selection
        basicPackage.setOnClickListener(v -> selectPackage("Basic", basicPackage));
        standardPackage.setOnClickListener(v -> selectPackage("Standard", standardPackage));
        premiumPackage.setOnClickListener(v -> selectPackage("Premium", premiumPackage));
        customPackage.setOnClickListener(v -> selectPackage("Custom", customPackage));

        // Save changes button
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
                // Load additional fields from Firestore document
                loadBookingFieldsFromFirestore();
            }

            @Override
            public void onError(String error) {
                Toast.makeText(EditEventBookingActivity.this, "Error loading booking: " + error, Toast.LENGTH_SHORT).show();
                finish();
            }
        });
    }

    private void loadBookingFieldsFromFirestore() {
        if (bookingId == null) return;
        
        FirebaseFirestore.getInstance()
                .collection("bookings")
                .document(bookingId)
                .get()
                .addOnSuccessListener(documentSnapshot -> {
                    if (documentSnapshot.exists()) {
                        // Load event type
                        if (documentSnapshot.contains("eventType")) {
                            selectedEventType = documentSnapshot.getString("eventType");
                            if (selectedEventType != null) {
                                eventType.setText(selectedEventType);
                            }
                        }
                        
                        // Load package type
                        if (documentSnapshot.contains("packageType")) {
                            selectedPackage = documentSnapshot.getString("packageType");
                            if (selectedPackage != null) {
                                selectPackageByType(selectedPackage);
                            }
                        }
                        
                        // Load phone number
                        if (documentSnapshot.contains("phoneNumber") && phoneNumber != null) {
                            String phone = documentSnapshot.getString("phoneNumber");
                            if (phone != null) {
                                phoneNumber.setText(phone);
                            }
                        }
                        
                        // Load and parse date/time
                        populateFields();
                    }
                })
                .addOnFailureListener(e -> {
                    populateFields();
                });
    }

    private void populateFields() {
        if (currentBooking != null) {
            // Set date
            if (currentBooking.getDate() != null) {
                String dateStr = currentBooking.getDate();
                eventDate.setText(dateStr);
                // Try to parse date if in standard format "MMM dd, yyyy"
                try {
                    selectedDate.setTime(dateFormat.parse(dateStr));
                } catch (Exception e) {
                    // Date format might be different, try to parse from timestamp
                    if (currentBooking.getBookingDate() > 0) {
                        selectedDate.setTimeInMillis(currentBooking.getBookingDate());
                        eventDate.setText(dateFormat.format(selectedDate.getTime()));
                    }
                }
            } else if (currentBooking.getBookingDate() > 0) {
                // Use bookingDate timestamp if date is not set
                selectedDate.setTimeInMillis(currentBooking.getBookingDate());
                eventDate.setText(dateFormat.format(selectedDate.getTime()));
            }
            
            // Set time (parse start and end time from format like "7:00 AM - 11:00 PM")
            if (currentBooking.getTime() != null) {
                String timeStr = currentBooking.getTime();
                
                // Try to parse times
                if (timeStr.contains(" - ")) {
                    String[] times = timeStr.split(" - ");
                    if (times.length == 2) {
                        try {
                            String startTimeStr = times[0].trim();
                            String endTimeStr = times[1].trim();
                            eventStartTime.setText(startTimeStr);
                            eventEndTime.setText(endTimeStr);
                            
                            // Parse times
                            selectedStartTime.setTime(timeFormat.parse(startTimeStr));
                            selectedEndTime.setTime(timeFormat.parse(endTimeStr));
                        } catch (Exception e) {
                            // Time parsing failed, set default times
                            selectedStartTime.add(Calendar.HOUR_OF_DAY, 1);
                            selectedStartTime.set(Calendar.MINUTE, 0);
                            selectedEndTime.setTimeInMillis(selectedStartTime.getTimeInMillis());
                            selectedEndTime.add(Calendar.HOUR_OF_DAY, 4);
                            eventStartTime.setText(timeFormat.format(selectedStartTime.getTime()));
                            eventEndTime.setText(timeFormat.format(selectedEndTime.getTime()));
                        }
                    } else {
                        // Single time format, set both to same and add 4 hours to end
                        try {
                            selectedStartTime.setTime(timeFormat.parse(timeStr));
                            selectedEndTime.setTimeInMillis(selectedStartTime.getTimeInMillis());
                            selectedEndTime.add(Calendar.HOUR_OF_DAY, 4);
                            eventStartTime.setText(timeStr);
                            eventEndTime.setText(timeFormat.format(selectedEndTime.getTime()));
                        } catch (Exception e) {
                            // Parse failed, use defaults
                            selectedStartTime.add(Calendar.HOUR_OF_DAY, 1);
                            selectedStartTime.set(Calendar.MINUTE, 0);
                            selectedEndTime.setTimeInMillis(selectedStartTime.getTimeInMillis());
                            selectedEndTime.add(Calendar.HOUR_OF_DAY, 4);
                            eventStartTime.setText(timeFormat.format(selectedStartTime.getTime()));
                            eventEndTime.setText(timeFormat.format(selectedEndTime.getTime()));
                        }
                    }
                } else {
                    // No separator, treat as single time
                    try {
                        selectedStartTime.setTime(timeFormat.parse(timeStr));
                        selectedEndTime.setTimeInMillis(selectedStartTime.getTimeInMillis());
                        selectedEndTime.add(Calendar.HOUR_OF_DAY, 4);
                        eventStartTime.setText(timeStr);
                        eventEndTime.setText(timeFormat.format(selectedEndTime.getTime()));
                    } catch (Exception e) {
                        // Parse failed, use defaults
                        selectedStartTime.add(Calendar.HOUR_OF_DAY, 1);
                        selectedStartTime.set(Calendar.MINUTE, 0);
                        selectedEndTime.setTimeInMillis(selectedStartTime.getTimeInMillis());
                        selectedEndTime.add(Calendar.HOUR_OF_DAY, 4);
                        eventStartTime.setText(timeFormat.format(selectedStartTime.getTime()));
                        eventEndTime.setText(timeFormat.format(selectedEndTime.getTime()));
                    }
                }
            } else {
                // No time set, use defaults
                selectedStartTime.add(Calendar.HOUR_OF_DAY, 1);
                selectedStartTime.set(Calendar.MINUTE, 0);
                selectedEndTime.setTimeInMillis(selectedStartTime.getTimeInMillis());
                selectedEndTime.add(Calendar.HOUR_OF_DAY, 4);
                eventStartTime.setText(timeFormat.format(selectedStartTime.getTime()));
                eventEndTime.setText(timeFormat.format(selectedEndTime.getTime()));
            }
            
            // Set guests
            if (currentBooking.getNumberOfGuests() > 0) {
                guests = currentBooking.getNumberOfGuests();
                eventGuestCount.setText(String.valueOf(guests));
            }
            
            // Set special requests (extract from specialRequests if it contains event info)
            if (currentBooking.getSpecialRequests() != null) {
                String requests = currentBooking.getSpecialRequests();
                // Remove event type and package type from special requests if present
                if (requests.contains("Event Type:")) {
                    String[] parts = requests.split("\n");
                    StringBuilder reqBuilder = new StringBuilder();
                    for (String part : parts) {
                        if (!part.startsWith("Event Type:") && !part.startsWith("Package:")) {
                            if (part.startsWith("Requirements:")) {
                                reqBuilder.append(part.replace("Requirements:", "").trim());
                            } else {
                                if (reqBuilder.length() > 0) reqBuilder.append("\n");
                                reqBuilder.append(part.trim());
                            }
                        }
                    }
                    specialRequirements.setText(reqBuilder.toString());
                } else {
                    specialRequirements.setText(requests);
                }
            }
        }
    }

    private void selectPackageByType(String packageType) {
        switch (packageType.toLowerCase()) {
            case "basic":
                selectPackage("Basic", basicPackage);
                break;
            case "standard":
                selectPackage("Standard", standardPackage);
                break;
            case "premium":
                selectPackage("Premium", premiumPackage);
                break;
            case "custom":
                selectPackage("Custom", customPackage);
                break;
        }
    }

    private void showEventTypePicker() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Select Event Type");
        builder.setItems(EVENT_TYPES, (dialog, which) -> {
            selectedEventType = EVENT_TYPES[which];
            eventType.setText(selectedEventType);
        });
        builder.show();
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
        datePickerDialog.getDatePicker().setMinDate(System.currentTimeMillis() - 1000);
        datePickerDialog.show();
    }

    private void showTimePicker(boolean isStartTime) {
        Calendar initialTime = isStartTime ? selectedStartTime : selectedEndTime;
        TimePickerDialog timePickerDialog = new TimePickerDialog(
                this,
                (view, hourOfDay, minute) -> {
                    if (isStartTime) {
                        selectedStartTime.set(Calendar.HOUR_OF_DAY, hourOfDay);
                        selectedStartTime.set(Calendar.MINUTE, minute);
                        eventStartTime.setText(timeFormat.format(selectedStartTime.getTime()));
                        // Ensure end time is after start time
                        if (selectedEndTime.before(selectedStartTime)) {
                            selectedEndTime.setTime(selectedStartTime.getTime());
                            selectedEndTime.add(Calendar.HOUR_OF_DAY, 1);
                            eventEndTime.setText(timeFormat.format(selectedEndTime.getTime()));
                        }
                    } else {
                        selectedEndTime.set(Calendar.HOUR_OF_DAY, hourOfDay);
                        selectedEndTime.set(Calendar.MINUTE, minute);
                        if (selectedEndTime.before(selectedStartTime)) {
                            Toast.makeText(EditEventBookingActivity.this, "End time cannot be before start time", Toast.LENGTH_SHORT).show();
                            selectedEndTime.setTime(selectedStartTime.getTime());
                            selectedEndTime.add(Calendar.HOUR_OF_DAY, 1);
                        }
                        eventEndTime.setText(timeFormat.format(selectedEndTime.getTime()));
                    }
                },
                initialTime.get(Calendar.HOUR_OF_DAY),
                initialTime.get(Calendar.MINUTE),
                false
        );
        timePickerDialog.show();
    }

    private void changeGuests(int change) {
        guests += change;
        if (guests < 5) guests = 5;
        if (guests > 200) guests = 200;
        eventGuestCount.setText(String.valueOf(guests));
    }

    private void selectPackage(String packageType, View cardView) {
        selectedPackage = packageType;
        
        // Reset all package selections
        resetPackageSelection(basicPackage);
        resetPackageSelection(standardPackage);
        resetPackageSelection(premiumPackage);
        resetPackageSelection(customPackage);
        
        // Select the clicked package
        if (cardView instanceof com.google.android.material.card.MaterialCardView) {
            com.google.android.material.card.MaterialCardView card = (com.google.android.material.card.MaterialCardView) cardView;
            card.setStrokeWidth(4);
            card.setStrokeColor(getResources().getColor(R.color.red_dark, null));
            card.setCardBackgroundColor(getResources().getColor(R.color.bg_secondary, null));
        }
    }

    private void resetPackageSelection(View cardView) {
        if (cardView instanceof com.google.android.material.card.MaterialCardView) {
            com.google.android.material.card.MaterialCardView card = (com.google.android.material.card.MaterialCardView) cardView;
            card.setStrokeWidth(2);
            card.setStrokeColor(getResources().getColor(R.color.divider, null));
            card.setCardBackgroundColor(getResources().getColor(R.color.bg_card, null));
        }
    }

    private void saveChanges() {
        // Validation
        if (selectedEventType.isEmpty()) {
            Toast.makeText(this, "Please select an event type", Toast.LENGTH_SHORT).show();
            return;
        }
        if (eventDate.getText().toString().equals("Select Date")) {
            Toast.makeText(this, "Please select an event date", Toast.LENGTH_SHORT).show();
            return;
        }
        if (eventStartTime.getText().toString().equals("Select Time") || eventEndTime.getText().toString().equals("Select Time")) {
            Toast.makeText(this, "Please select event start and end times", Toast.LENGTH_SHORT).show();
            return;
        }
        if (selectedPackage.isEmpty()) {
            Toast.makeText(this, "Please select an event package", Toast.LENGTH_SHORT).show();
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
        
        if (phone.length() < 10) {
            Toast.makeText(this, "Please enter a valid phone number", Toast.LENGTH_SHORT).show();
            if (phoneNumber != null) {
                phoneNumber.requestFocus();
            }
            return;
        }

        // Date validation
        Calendar today = Calendar.getInstance();
        today.set(Calendar.HOUR_OF_DAY, 0);
        today.set(Calendar.MINUTE, 0);
        today.set(Calendar.SECOND, 0);
        today.set(Calendar.MILLISECOND, 0);

        Calendar eventDay = (Calendar) selectedDate.clone();
        eventDay.set(Calendar.HOUR_OF_DAY, 0);
        eventDay.set(Calendar.MINUTE, 0);
        eventDay.set(Calendar.SECOND, 0);
        eventDay.set(Calendar.MILLISECOND, 0);

        if (eventDay.before(today)) {
            Toast.makeText(this, "Event date cannot be in the past", Toast.LENGTH_SHORT).show();
            return;
        }

        // Time validation
        if (selectedEndTime.before(selectedStartTime) || selectedEndTime.equals(selectedStartTime)) {
            Toast.makeText(this, "Event end time must be after start time", Toast.LENGTH_SHORT).show();
            return;
        }

        saveChangesBtn.setEnabled(false);
        saveChangesBtn.setText("Saving...");

        // Prepare update data
        String fullEventTime = eventStartTime.getText().toString() + " - " + eventEndTime.getText().toString();
        String specialReqs = "Event Type: " + selectedEventType + "\n" +
                            "Package: " + selectedPackage + "\n" +
                            "Requirements: " + specialRequirements.getText().toString();

        // Update booking
        if (currentBooking != null) {
            currentBooking.setDate(eventDate.getText().toString());
            currentBooking.setTime(fullEventTime);
            currentBooking.setNumberOfGuests(guests);
            currentBooking.setSpecialRequests(specialReqs);
            currentBooking.setEventType(selectedEventType);
            currentBooking.setPackageType(selectedPackage);
            currentBooking.setEventBooking(true);

            // Update in Firebase with phone number
            Map<String, Object> updateData = new HashMap<>();
            updateData.put("date", currentBooking.getDate());
            updateData.put("time", fullEventTime);
            updateData.put("numberOfGuests", guests);
            updateData.put("specialRequests", specialReqs);
            updateData.put("eventType", selectedEventType);
            updateData.put("packageType", selectedPackage);
            updateData.put("phoneNumber", phone);
            updateData.put("bookingDate", selectedDate.getTimeInMillis());
            updateData.put("updatedAt", System.currentTimeMillis());

            FirebaseFirestore.getInstance()
                    .collection("bookings")
                    .document(bookingId)
                    .update(updateData)
                    .addOnSuccessListener(aVoid -> {
                        Toast.makeText(EditEventBookingActivity.this, "Event booking updated successfully!", Toast.LENGTH_SHORT).show();
                        finish();
                    })
                    .addOnFailureListener(e -> {
                        saveChangesBtn.setEnabled(true);
                        saveChangesBtn.setText("Save Changes");
                        Toast.makeText(EditEventBookingActivity.this, "Error updating booking: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                    });
        }
    }
}

