package com.yasir.smartdine.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.yasir.smartdine.R;
import com.yasir.smartdine.models.Booking;

import java.util.List;

public class BookingAdapter extends RecyclerView.Adapter<BookingAdapter.BookingViewHolder> {
    private List<Booking> bookings;
    private OnBookingClickListener listener;

    public BookingAdapter(List<Booking> bookings, OnBookingClickListener listener) {
        this.bookings = bookings;
        this.listener = listener;
    }

    @NonNull
    @Override
    public BookingViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_booking, parent, false);
        return new BookingViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull BookingViewHolder holder, int position) {
        Booking booking = bookings.get(position);
        holder.bind(booking);
    }

    @Override
    public int getItemCount() {
        return bookings != null ? bookings.size() : 0;
    }

    public void updateBookings(List<Booking> newBookings) {
        this.bookings = newBookings;
        notifyDataSetChanged();
    }

    class BookingViewHolder extends RecyclerView.ViewHolder {
        private TextView bookingType;
        private TextView bookingStatus;
        private TextView bookingDate;
        private TextView bookingTime;
        private TextView bookingGuests;

        public BookingViewHolder(@NonNull View itemView) {
            super(itemView);
            bookingType = itemView.findViewById(R.id.booking_type);
            bookingStatus = itemView.findViewById(R.id.booking_status);
            bookingDate = itemView.findViewById(R.id.booking_date);
            bookingTime = itemView.findViewById(R.id.booking_time);
            bookingGuests = itemView.findViewById(R.id.booking_guests);

            // Card click listener - navigate to booking details
            itemView.setOnClickListener(v -> {
                if (listener != null && getAdapterPosition() != RecyclerView.NO_POSITION) {
                    listener.onBookingClick(bookings.get(getAdapterPosition()));
                }
            });
        }

        public void bind(Booking booking) {
            // Set booking type (Dine In or Event based on time format)
            String time = booking.getTime();
            if (time != null && time.contains("-")) {
                // Event booking (has time range)
                bookingType.setText("Event");
            } else {
                // Dine In booking
                bookingType.setText("Dine In");
            }

            // Set date
            if (booking.getDate() != null) {
                bookingDate.setText(booking.getDate());
            } else {
                bookingDate.setText("N/A");
            }

            // Set time
            if (time != null) {
                bookingTime.setText(time);
            } else {
                bookingTime.setText("N/A");
            }

            // Set guests
            bookingGuests.setText(String.valueOf(booking.getNumberOfGuests()));

            // Set status with color
            String status = booking.getStatus();
            if (status != null) {
                String statusText = status.substring(0, 1).toUpperCase() + status.substring(1);
                bookingStatus.setText(statusText);

                // Set different colors based on status
                if (status.equalsIgnoreCase("confirmed")) {
                    bookingStatus.setTextColor(itemView.getContext().getResources().getColor(R.color.success_green));
                } else if (status.equalsIgnoreCase("pending")) {
                    bookingStatus.setTextColor(itemView.getContext().getResources().getColor(R.color.warning_yellow));
                } else if (status.equalsIgnoreCase("cancelled")) {
                    bookingStatus.setTextColor(itemView.getContext().getResources().getColor(R.color.error_red));
                } else {
                    bookingStatus.setTextColor(itemView.getContext().getResources().getColor(R.color.text_secondary));
                }
            } else {
                bookingStatus.setText("Pending");
                bookingStatus.setTextColor(itemView.getContext().getResources().getColor(R.color.warning_yellow));
            }
        }
    }

    public interface OnBookingClickListener {
        void onBookingClick(Booking booking);
    }
}
