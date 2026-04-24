package com.yasir.smartdine;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.yasir.smartdine.R;
import android.widget.ImageButton;
import com.yasir.smartdine.models.Booking;
import com.yasir.smartdine.services.FirestoreService;
import com.google.firebase.firestore.FirebaseFirestore;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

public class BookingDetailsActivity extends AppCompatActivity {

    private MaterialButton btnModifyBooking, btnCancelBooking, btnContactRestaurant;
    private TextView bookingStatus, bookingId, detailDatetime, detailGuests, detailTable, detailRequests, detailPhone;
    private View specialRequestsContainer, phoneContainer;
    private String currentBookingId;
    private Booking currentBooking;
    private FirestoreService firestoreService;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_booking_details);

        firestoreService = FirestoreService.getInstance();

        // Get booking ID from intent
        currentBookingId = getIntent().getStringExtra("booking_id");

        // Initialize views
        ImageButton backBtn = findViewById(R.id.back_btn);
        backBtn.setOnClickListener(v -> finish());

        bookingStatus = findViewById(R.id.booking_status);
        bookingId = findViewById(R.id.booking_id);
        detailDatetime = findViewById(R.id.detail_datetime);
        detailGuests = findViewById(R.id.detail_guests);
        detailTable = findViewById(R.id.detail_table);
        detailRequests = findViewById(R.id.detail_requests);
        detailPhone = findViewById(R.id.detail_phone);
        phoneContainer = findViewById(R.id.phone_container);
        specialRequestsContainer = findViewById(R.id.special_requests_container);

        btnModifyBooking = findViewById(R.id.btn_modify_booking);
        btnCancelBooking = findViewById(R.id.btn_cancel_booking);
        btnContactRestaurant = findViewById(R.id.btn_contact_restaurant);

        // Load booking data
        if (currentBookingId != null) {
            loadBookingData();
        } else {
            Toast.makeText(this, "Booking not found", Toast.LENGTH_SHORT).show();
            finish();
        }

        btnModifyBooking.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (currentBookingId != null) {
                    // Check if booking is event booking or table booking
                    if (currentBooking != null && currentBooking.isEventBooking() != null && currentBooking.isEventBooking()) {
                        // Open EditEventBookingActivity for event bookings
                        Intent intent = new Intent(BookingDetailsActivity.this, EditEventBookingActivity.class);
                        intent.putExtra("booking_id", currentBookingId);
                        startActivity(intent);
                    } else {
                        // Open EditBookingActivity for table bookings
                        Intent intent = new Intent(BookingDetailsActivity.this, EditBookingActivity.class);
                        intent.putExtra("booking_id", currentBookingId);
                        startActivity(intent);
                    }
                } else {
                    Toast.makeText(BookingDetailsActivity.this, "Booking not found", Toast.LENGTH_SHORT).show();
                }
            }
        });

        btnCancelBooking.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showCancelDialog();
            }
        });

        btnContactRestaurant.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Open phone dialer with restaurant number
                Intent intent = new Intent(Intent.ACTION_DIAL);
                intent.setData(Uri.parse("tel:03258746680"));
                startActivity(intent);
            }
        });
    }

    private void loadBookingData() {
        // Load booking and phone number from Firestore
        firestoreService.getBookingById(currentBookingId, new FirestoreService.BookingCallback() {
            @Override
            public void onSuccess(Booking booking) {
                currentBooking = booking;
                // Load event booking flag and phone number from Firestore document directly
                loadEventBookingFlagFromFirestore();
                loadPhoneNumberFromFirestore();
                updateUI();
            }

            @Override
            public void onError(String error) {
                Toast.makeText(BookingDetailsActivity.this, "Error loading booking: " + error, Toast.LENGTH_SHORT).show();
                finish();
            }
        });
    }

    private void loadEventBookingFlagFromFirestore() {
        if (currentBookingId == null || currentBooking == null) return;
        
        com.google.firebase.firestore.FirebaseFirestore.getInstance()
                .collection("bookings")
                .document(currentBookingId)
                .get()
                .addOnSuccessListener(documentSnapshot -> {
                    if (documentSnapshot.exists() && documentSnapshot.contains("isEventBooking")) {
                        Boolean isEventBooking = documentSnapshot.getBoolean("isEventBooking");
                        if (isEventBooking != null) {
                            currentBooking.setEventBooking(isEventBooking);
                            // Also load event type and package type if available
                            if (isEventBooking) {
                                if (documentSnapshot.contains("eventType")) {
                                    currentBooking.setEventType(documentSnapshot.getString("eventType"));
                                }
                                if (documentSnapshot.contains("packageType")) {
                                    currentBooking.setPackageType(documentSnapshot.getString("packageType"));
                                }
                            }
                        }
                    }
                })
                .addOnFailureListener(e -> {
                    // Event flag loading failed, continue without it
                });
    }

    private void loadPhoneNumberFromFirestore() {
        if (currentBookingId == null || detailPhone == null || phoneContainer == null) return;
        
        FirebaseFirestore.getInstance()
                .collection("bookings")
                .document(currentBookingId)
                .get()
                .addOnSuccessListener(documentSnapshot -> {
                    if (documentSnapshot.exists() && documentSnapshot.contains("phoneNumber")) {
                        String phone = documentSnapshot.getString("phoneNumber");
                        if (phone != null && !phone.isEmpty()) {
                            phoneContainer.setVisibility(View.VISIBLE);
                            detailPhone.setText(phone);
                        } else {
                            phoneContainer.setVisibility(View.GONE);
                        }
                    } else {
                        phoneContainer.setVisibility(View.GONE);
                    }
                })
                .addOnFailureListener(e -> {
                    // Phone number loading failed, hide phone container
                    if (phoneContainer != null) {
                        phoneContainer.setVisibility(View.GONE);
                    }
                });
    }

    private void updateUI() {
        if (currentBooking == null) {
            Toast.makeText(this, "Booking data not available", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // Set booking ID
        if (currentBooking.getBookingId() != null) {
            bookingId.setText("Booking #" + currentBooking.getBookingId());
        }

        // Set status
        String status = currentBooking.getStatus();
        if (status != null) {
            String statusText = status.substring(0, 1).toUpperCase() + status.substring(1);
            bookingStatus.setText(statusText);
        } else {
            bookingStatus.setText("Pending");
        }

        // Set date and time
        String date = currentBooking.getDate();
        String time = currentBooking.getTime();
        if (date != null && time != null) {
            detailDatetime.setText(date + " at " + time);
        } else if (date != null) {
            detailDatetime.setText(date);
        } else {
            detailDatetime.setText("Not specified");
        }

        // Set guests
        int guests = currentBooking.getNumberOfGuests();
        if (guests > 0) {
            detailGuests.setText(guests + " Guests");
        } else {
            detailGuests.setText("Not specified");
        }

        // Set table
        String tableId = currentBooking.getTableId();
        if (tableId != null && !tableId.isEmpty()) {
            String tableDisplay = tableId.substring(0, 1).toUpperCase() + tableId.substring(1) + " Table";
            detailTable.setText(tableDisplay);
        } else {
            detailTable.setText("To be assigned");
        }


        // Set special requests
        String requests = currentBooking.getSpecialRequests();
        if (requests != null && !requests.isEmpty()) {
            specialRequestsContainer.setVisibility(View.VISIBLE);
            detailRequests.setText(requests);
        } else {
            specialRequestsContainer.setVisibility(View.GONE);
        }
    }

    private void showCancelDialog() {
        try {
            View dialogView = getLayoutInflater().inflate(R.layout.dialog_cancel_booking, null);
            
            final androidx.appcompat.app.AlertDialog dialog = new MaterialAlertDialogBuilder(this)
                .setView(dialogView)
                .setCancelable(true)
                .create();

            dialog.show();

            View btnKeep = dialogView.findViewById(R.id.btn_keep_booking);
            if (btnKeep != null) {
                btnKeep.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        dialog.dismiss();
                    }
                });
            }

            View btnCancel = dialogView.findViewById(R.id.btn_cancel_booking);
            if (btnCancel != null) {
                btnCancel.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        // TODO: Cancel booking API call
                        dialog.dismiss();
                        finish();
                    }
                });
            }
        } catch (Exception e) {
            e.printStackTrace();
            // Fallback: Simple confirmation dialog
            new MaterialAlertDialogBuilder(this)
                .setTitle("Cancel Booking")
                .setMessage("Are you sure you want to cancel this booking?")
                .setPositiveButton("Cancel Booking", new android.content.DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(android.content.DialogInterface d, int w) {
                        finish();
                    }
                })
                .setNegativeButton("Keep Booking", null)
                .show();
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Reload booking data when returning to this activity
        // This ensures status changes from admin panel are reflected
        if (currentBookingId != null) {
            loadBookingData();
        }
    }
}

