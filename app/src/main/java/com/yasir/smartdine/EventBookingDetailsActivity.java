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

public class EventBookingDetailsActivity extends AppCompatActivity {

    private MaterialButton btnModifyBooking, btnCancelBooking, btnContactRestaurant;
    private TextView bookingStatus, bookingId;
    private TextView detailEventType, detailEventDate, detailStartTime, detailEndTime;
    private TextView detailGuests, detailPackage, detailPhone, detailRequests;
    private View specialRequestsContainer, phoneContainer, packageContainer;
    private String currentBookingId;
    private Booking currentBooking;
    private FirestoreService firestoreService;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_event_booking_details);

        firestoreService = FirestoreService.getInstance();

        // Get booking ID from intent
        currentBookingId = getIntent().getStringExtra("booking_id");

        // Initialize views
        ImageButton backBtn = findViewById(R.id.back_btn);
        backBtn.setOnClickListener(v -> finish());

        bookingStatus = findViewById(R.id.booking_status);
        bookingId = findViewById(R.id.booking_id);
        detailEventType = findViewById(R.id.detail_event_type);
        detailEventDate = findViewById(R.id.detail_event_date);
        detailStartTime = findViewById(R.id.detail_start_time);
        detailEndTime = findViewById(R.id.detail_end_time);
        detailGuests = findViewById(R.id.detail_guests);
        detailPackage = findViewById(R.id.detail_package);
        detailPhone = findViewById(R.id.detail_phone);
        detailRequests = findViewById(R.id.detail_requests);
        phoneContainer = findViewById(R.id.phone_container);
        packageContainer = findViewById(R.id.package_container);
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
                    Intent intent = new Intent(EventBookingDetailsActivity.this, EditEventBookingActivity.class);
                    intent.putExtra("booking_id", currentBookingId);
                    startActivity(intent);
                } else {
                    Toast.makeText(EventBookingDetailsActivity.this, "Booking not found", Toast.LENGTH_SHORT).show();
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

    @Override
    protected void onResume() {
        super.onResume();
        if (currentBookingId != null) {
            loadBookingData();
        }
    }

    private void loadBookingData() {
        // Load booking and event-specific fields from Firestore
        firestoreService.getBookingById(currentBookingId, new FirestoreService.BookingCallback() {
            @Override
            public void onSuccess(Booking booking) {
                currentBooking = booking;
                // Load event-specific fields and phone number from Firestore document
                loadEventBookingFieldsFromFirestore();
                loadPhoneNumberFromFirestore();
                updateUI();
            }

            @Override
            public void onError(String error) {
                Toast.makeText(EventBookingDetailsActivity.this, "Error loading booking: " + error, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void loadEventBookingFieldsFromFirestore() {
        if (currentBookingId == null || currentBooking == null) return;
        
        FirebaseFirestore.getInstance()
                .collection("bookings")
                .document(currentBookingId)
                .get()
                .addOnSuccessListener(documentSnapshot -> {
                    if (documentSnapshot.exists()) {
                        // Load event type
                        if (documentSnapshot.contains("eventType")) {
                            String eventType = documentSnapshot.getString("eventType");
                            if (eventType != null && !eventType.isEmpty()) {
                                currentBooking.setEventType(eventType);
                                if (detailEventType != null) {
                                    detailEventType.setText(eventType);
                                }
                            }
                        }
                        
                        // Load package type
                        if (documentSnapshot.contains("packageType")) {
                            String packageType = documentSnapshot.getString("packageType");
                            if (packageType != null && !packageType.isEmpty()) {
                                currentBooking.setPackageType(packageType);
                                if (detailPackage != null && packageContainer != null) {
                                    detailPackage.setText(packageType);
                                    packageContainer.setVisibility(View.VISIBLE);
                                }
                            }
                        }
                    }
                })
                .addOnFailureListener(e -> {
                    // Field loading failed, continue without it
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
        if (currentBooking == null) return;

        // Set booking ID
        if (currentBookingId != null) {
            bookingId.setText("Booking #" + currentBookingId.substring(0, Math.min(8, currentBookingId.length())));
        }

        // Set status
        String status = currentBooking.getStatus();
        if (status != null) {
            String statusText = status.substring(0, 1).toUpperCase() + status.substring(1);
            bookingStatus.setText(statusText);
        } else {
            bookingStatus.setText("Pending");
        }

        // Set event type (already loaded from Firestore)
        if (currentBooking.getEventType() != null && detailEventType != null) {
            detailEventType.setText(currentBooking.getEventType());
        }

        // Set date
        if (currentBooking.getDate() != null && detailEventDate != null) {
            detailEventDate.setText(currentBooking.getDate());
        }

        // Set time (parse start and end time from format like "7:00 AM - 11:00 PM")
        if (currentBooking.getTime() != null) {
            String timeStr = currentBooking.getTime();
            if (timeStr.contains(" - ")) {
                String[] times = timeStr.split(" - ");
                if (times.length == 2) {
                    if (detailStartTime != null) {
                        detailStartTime.setText(times[0].trim());
                    }
                    if (detailEndTime != null) {
                        detailEndTime.setText(times[1].trim());
                    }
                }
            } else {
                // Single time, show in both or just start time
                if (detailStartTime != null) {
                    detailStartTime.setText(timeStr);
                }
                if (detailEndTime != null) {
                    detailEndTime.setText("");
                }
            }
        }

        // Set guests
        int guests = currentBooking.getNumberOfGuests();
        if (guests > 0 && detailGuests != null) {
            detailGuests.setText(guests + " Guests");
        }

        // Set package (already loaded from Firestore)
        if (currentBooking.getPackageType() != null && detailPackage != null && packageContainer != null) {
            detailPackage.setText(currentBooking.getPackageType());
            packageContainer.setVisibility(View.VISIBLE);
        }

        // Set special requests (extract from specialRequests if it contains event info)
        if (currentBooking.getSpecialRequests() != null && detailRequests != null) {
            String requests = currentBooking.getSpecialRequests();
            // Remove event type and package type from special requests if present
            if (requests.contains("Event Type:")) {
                String[] parts = requests.split("\n");
                StringBuilder reqBuilder = new StringBuilder();
                for (String part : parts) {
                    if (!part.startsWith("Event Type:") && !part.startsWith("Package:")) {
                        if (part.startsWith("Requirements:")) {
                            String reqText = part.replace("Requirements:", "").trim();
                            if (!reqText.isEmpty()) {
                                if (reqBuilder.length() > 0) reqBuilder.append("\n");
                                reqBuilder.append(reqText);
                            }
                        } else if (!part.trim().isEmpty()) {
                            if (reqBuilder.length() > 0) reqBuilder.append("\n");
                            reqBuilder.append(part.trim());
                        }
                    }
                }
                String finalRequests = reqBuilder.toString().trim();
                if (!finalRequests.isEmpty()) {
                    specialRequestsContainer.setVisibility(View.VISIBLE);
                    detailRequests.setText(finalRequests);
                } else {
                    specialRequestsContainer.setVisibility(View.GONE);
                }
            } else {
                if (!requests.isEmpty()) {
                    specialRequestsContainer.setVisibility(View.VISIBLE);
                    detailRequests.setText(requests);
                } else {
                    specialRequestsContainer.setVisibility(View.GONE);
                }
            }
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
                        cancelBooking();
                        dialog.dismiss();
                    }
                });
            }
        } catch (Exception e) {
            // If dialog layout doesn't exist, show simple alert
            new android.app.AlertDialog.Builder(this)
                .setTitle("Cancel Event Booking")
                .setMessage("Are you sure you want to cancel this event booking?")
                .setPositiveButton("Yes", (dialog, which) -> cancelBooking())
                .setNegativeButton("No", null)
                .show();
        }
    }

    private void cancelBooking() {
        if (currentBookingId == null) return;

        firestoreService.updateBookingStatus(currentBookingId, "cancelled", new FirestoreService.BookingCallback() {
            @Override
            public void onSuccess(Booking booking) {
                Toast.makeText(EventBookingDetailsActivity.this, "Event booking cancelled successfully", Toast.LENGTH_SHORT).show();
                finish();
            }

            @Override
            public void onError(String error) {
                Toast.makeText(EventBookingDetailsActivity.this, "Error cancelling booking: " + error, Toast.LENGTH_SHORT).show();
            }
        });
    }
}

