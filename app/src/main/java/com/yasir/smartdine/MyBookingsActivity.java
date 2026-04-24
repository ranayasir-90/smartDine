package com.yasir.smartdine;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.yasir.smartdine.R;
import com.yasir.smartdine.adapters.BookingAdapter;
import com.yasir.smartdine.models.Booking;
import com.yasir.smartdine.services.FirestoreService;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class MyBookingsActivity extends AppCompatActivity {

    private ImageButton backBtn;
    private RecyclerView bookingsRecycler;
    private LinearLayout emptyState;
    private BookingAdapter bookingAdapter;
    private FirestoreService firestoreService;
    private List<Booking> allBookings;
    private String currentUserId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_my_bookings);

        backBtn = findViewById(R.id.back_btn);
        bookingsRecycler = findViewById(R.id.bookings_recycler);
        emptyState = findViewById(R.id.empty_state);

        firestoreService = FirestoreService.getInstance();
        allBookings = new ArrayList<>();

        // Get current user ID
        SharedPreferences prefs = getSharedPreferences("AppPrefs", MODE_PRIVATE);
        currentUserId = prefs.getString("user_id", null);

        // Back button
        backBtn.setOnClickListener(v -> finish());

        // Setup RecyclerView
        bookingAdapter = new BookingAdapter(allBookings, new BookingAdapter.OnBookingClickListener() {
            @Override
            public void onBookingClick(Booking booking) {
                // Check if booking is event booking or table booking
                // Check from time format or isEventBooking flag
                String time = booking.getTime();
                boolean isEventBooking = false;
                
                // Check if time contains " - " (event booking format)
                if (time != null && time.contains(" - ")) {
                    isEventBooking = true;
                }
                
                // Also check isEventBooking flag if available
                if (booking.isEventBooking() != null && booking.isEventBooking()) {
                    isEventBooking = true;
                }
                
                // Navigate to appropriate booking details page
                if (isEventBooking) {
                    // Open EventBookingDetailsActivity for event bookings
                    Intent intent = new Intent(MyBookingsActivity.this, EventBookingDetailsActivity.class);
                    intent.putExtra("booking_id", booking.getBookingId());
                    startActivity(intent);
                } else {
                    // Open BookingDetailsActivity for table bookings
                    Intent intent = new Intent(MyBookingsActivity.this, BookingDetailsActivity.class);
                    intent.putExtra("booking_id", booking.getBookingId());
                    startActivity(intent);
                }
            }
        });

        bookingsRecycler.setLayoutManager(new LinearLayoutManager(this));
        bookingsRecycler.setAdapter(bookingAdapter);

        // Load bookings
        if (currentUserId != null) {
            loadBookings();
        } else {
            // User not logged in, show empty state
            updateUI();
        }
    }

    private void loadBookings() {
        firestoreService.getUserBookings(currentUserId, new FirestoreService.BookingsCallback() {
            @Override
            public void onSuccess(List<Booking> bookings) {
                if (bookings != null && !bookings.isEmpty()) {
                    allBookings.clear();
                    allBookings.addAll(bookings);
                    // Load isEventBooking flag from Firestore for each booking
                    loadEventBookingFlags();
                    updateUI();
                } else {
                    // No bookings found, show empty state
                    allBookings.clear();
                    updateUI();
                }
            }

            @Override
            public void onError(String error) {
                // Show error and empty state
                allBookings.clear();
                updateUI();
                Toast.makeText(MyBookingsActivity.this, "Unable to load bookings: " + error, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void loadEventBookingFlags() {
        // Load isEventBooking flag from Firestore for each booking
        for (Booking booking : allBookings) {
            if (booking.getBookingId() != null) {
                com.google.firebase.firestore.FirebaseFirestore.getInstance()
                        .collection("bookings")
                        .document(booking.getBookingId())
                        .get()
                        .addOnSuccessListener(documentSnapshot -> {
                            if (documentSnapshot.exists() && documentSnapshot.contains("isEventBooking")) {
                                Boolean isEventBooking = documentSnapshot.getBoolean("isEventBooking");
                                if (isEventBooking != null) {
                                    booking.setEventBooking(isEventBooking);
                                }
                            }
                        });
            }
        }
    }

    private void updateUI() {
        bookingAdapter.updateBookings(allBookings);
        
        if (allBookings.isEmpty()) {
            bookingsRecycler.setVisibility(View.GONE);
            emptyState.setVisibility(View.VISIBLE);
        } else {
            bookingsRecycler.setVisibility(View.VISIBLE);
            emptyState.setVisibility(View.GONE);
        }
    }


    @Override
    protected void onResume() {
        super.onResume();
        // Reload bookings when returning to this activity
        if (currentUserId != null) {
            loadBookings();
        }
    }
}
