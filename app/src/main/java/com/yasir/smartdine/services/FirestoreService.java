package com.yasir.smartdine.services;

import android.util.Log;

import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import com.yasir.smartdine.models.Restaurant;
import com.yasir.smartdine.models.Booking;
import com.yasir.smartdine.models.User;
import com.yasir.smartdine.models.Offer;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class FirestoreService {
    private static final String TAG = "FirestoreService";
    private static FirestoreService instance;
    private FirebaseFirestore firestore;

    private FirestoreService() {
        firestore = FirebaseFirestore.getInstance();
    }

    public static synchronized FirestoreService getInstance() {
        if (instance == null) {
            instance = new FirestoreService();
        }
        return instance;
    }

    // Restaurant methods
    public void getAllRestaurants(RestaurantsCallback callback) {
        Log.d(TAG, "Fetching restaurants from Firestore...");
        // Get all restaurants without filter (avoids need for composite index)
        // Filter and sort in code instead
        firestore.collection("restaurants")
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    Log.d(TAG, "Firestore query successful. Total documents: " + queryDocumentSnapshots.size());
                    List<Restaurant> restaurants = new ArrayList<>();
                    int activeCount = 0;
                    int inactiveCount = 0;
                    
                    for (QueryDocumentSnapshot document : queryDocumentSnapshots) {
                        try {
                            Restaurant restaurant = document.toObject(Restaurant.class);
                            if (restaurant != null) {
                                restaurant.setRestaurantId(document.getId());
                                
                                // Check if isActive field exists in document
                                Boolean isActive = document.getBoolean("isActive");
                                if (isActive == null) {
                                    // Field doesn't exist, default to true
                                    restaurant.setActive(true);
                                    isActive = true;
                                    Log.d(TAG, "isActive field missing for " + document.getId() + ", defaulting to true");
                                }
                                
                                Log.d(TAG, "Parsed restaurant: " + restaurant.getName() + " (ID: " + document.getId() + ", Active: " + isActive + ")");
                                
                                // Filter active restaurants in code
                                if (isActive) {
                                    restaurants.add(restaurant);
                                    activeCount++;
                                } else {
                                    inactiveCount++;
                                }
                            } else {
                                Log.w(TAG, "Restaurant object is null for document: " + document.getId());
                            }
                        } catch (Exception e) {
                            Log.e(TAG, "Error parsing restaurant: " + document.getId(), e);
                        }
                    }
                    
                    Log.d(TAG, "Active restaurants: " + activeCount + ", Inactive: " + inactiveCount);
                    
                    // Sort by rating in code (descending)
                    restaurants.sort((r1, r2) -> Double.compare(r2.getRating(), r1.getRating()));
                    Log.d(TAG, "Returning " + restaurants.size() + " restaurants");
                    callback.onSuccess(restaurants);
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Error getting restaurants from Firestore", e);
                    callback.onError("Failed to load restaurants: " + e.getMessage());
                });
    }

    public void getRestaurantById(String restaurantId, RestaurantCallback callback) {
        firestore.collection("restaurants")
                .document(restaurantId)
                .get()
                .addOnSuccessListener(documentSnapshot -> {
                    if (documentSnapshot.exists()) {
                        Restaurant restaurant = documentSnapshot.toObject(Restaurant.class);
                        if (restaurant != null) {
                            restaurant.setRestaurantId(documentSnapshot.getId());
                        }
                        callback.onSuccess(restaurant);
                    } else {
                        callback.onError("Restaurant not found");
                    }
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Error getting restaurant", e);
                    callback.onError(e.getMessage());
                });
    }

    // Booking methods
    public void getUserBookings(String userId, BookingsCallback callback) {
        firestore.collection("bookings")
                .whereEqualTo("userId", userId)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    List<Booking> bookings = new ArrayList<>();
                    for (QueryDocumentSnapshot document : queryDocumentSnapshots) {
                        try {
                            Booking booking = document.toObject(Booking.class);
                            if (booking != null) {
                                booking.setBookingId(document.getId());
                                bookings.add(booking);
                            }
                        } catch (Exception e) {
                            Log.e(TAG, "Error parsing booking: " + document.getId(), e);
                        }
                    }
                    // Sort by bookingDate in descending order (newest first) on client side
                    bookings.sort((b1, b2) -> {
                        long date1 = b1.getBookingDate() != 0 ? b1.getBookingDate() : b1.getCreatedAt();
                        long date2 = b2.getBookingDate() != 0 ? b2.getBookingDate() : b2.getCreatedAt();
                        return Long.compare(date2, date1); // Descending order
                    });
                    Log.d(TAG, "Loaded " + bookings.size() + " bookings for user: " + userId);
                    callback.onSuccess(bookings);
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Error getting bookings for user: " + userId, e);
                    String errorMsg = e.getMessage();
                    if (errorMsg != null && errorMsg.contains("index")) {
                        callback.onError("Database configuration needed. Please contact support.");
                    } else {
                        callback.onError("Failed to load bookings: " + errorMsg);
                    }
                });
    }

    public void getBookingById(String bookingId, BookingCallback callback) {
        firestore.collection("bookings")
                .document(bookingId)
                .get()
                .addOnSuccessListener(documentSnapshot -> {
                    if (documentSnapshot.exists()) {
                        Booking booking = documentSnapshot.toObject(Booking.class);
                        if (booking != null) {
                            booking.setBookingId(documentSnapshot.getId());
                        }
                        callback.onSuccess(booking);
                    } else {
                        callback.onError("Booking not found");
                    }
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Error getting booking", e);
                    callback.onError(e.getMessage());
                });
    }

    public void createBooking(Booking booking, BookingCallback callback) {
        createBooking(booking, null, callback);
    }

    public void createBooking(Booking booking, String phoneNumber, BookingCallback callback) {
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
        bookingData.put("createdAt", System.currentTimeMillis());
        bookingData.put("updatedAt", System.currentTimeMillis());
        
        // Add event booking flag
        if (booking.isEventBooking() != null) {
            bookingData.put("isEventBooking", booking.isEventBooking());
        } else {
            bookingData.put("isEventBooking", false);
        }
        
        // Add phone number if provided
        if (phoneNumber != null && !phoneNumber.trim().isEmpty()) {
            bookingData.put("phoneNumber", phoneNumber.trim());
        }
        
        // Add event-specific fields if it's an event booking
        if (booking.isEventBooking() != null && booking.isEventBooking()) {
            if (booking.getEventType() != null) {
                bookingData.put("eventType", booking.getEventType());
            }
            if (booking.getPackageType() != null) {
                bookingData.put("packageType", booking.getPackageType());
            }
        }

        firestore.collection("bookings")
                .add(bookingData)
                .addOnSuccessListener(documentReference -> {
                    booking.setBookingId(documentReference.getId());
                    callback.onSuccess(booking);
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Error creating booking", e);
                    callback.onError(e.getMessage());
                });
    }

    public void updateBookingStatus(String bookingId, String status, BookingCallback callback) {
        firestore.collection("bookings")
                .document(bookingId)
                .update("status", status, "updatedAt", System.currentTimeMillis())
                .addOnSuccessListener(aVoid -> {
                    firestore.collection("bookings")
                            .document(bookingId)
                            .get()
                            .addOnSuccessListener(documentSnapshot -> {
                                Booking booking = documentSnapshot.toObject(Booking.class);
                                if (booking != null) {
                                    booking.setBookingId(documentSnapshot.getId());
                                }
                                callback.onSuccess(booking);
                            });
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Error updating booking", e);
                    callback.onError(e.getMessage());
                });
    }

    public void updateBooking(String bookingId, Booking booking, BookingCallback callback) {
        Map<String, Object> bookingData = new HashMap<>();
        bookingData.put("date", booking.getDate());
        bookingData.put("time", booking.getTime());
        bookingData.put("numberOfGuests", booking.getNumberOfGuests());
        bookingData.put("tableId", booking.getTableId());
        bookingData.put("specialRequests", booking.getSpecialRequests());
        bookingData.put("updatedAt", System.currentTimeMillis());

        firestore.collection("bookings")
                .document(bookingId)
                .update(bookingData)
                .addOnSuccessListener(aVoid -> {
                    firestore.collection("bookings")
                            .document(bookingId)
                            .get()
                            .addOnSuccessListener(documentSnapshot -> {
                                Booking updatedBooking = documentSnapshot.toObject(Booking.class);
                                if (updatedBooking != null) {
                                    updatedBooking.setBookingId(documentSnapshot.getId());
                                }
                                callback.onSuccess(updatedBooking);
                            });
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Error updating booking", e);
                    callback.onError(e.getMessage());
                });
    }

    // User methods
    public void getUserById(String userId, UserCallback callback) {
        firestore.collection("users")
                .document(userId)
                .get()
                .addOnSuccessListener(documentSnapshot -> {
                    if (documentSnapshot.exists()) {
                        User user = documentSnapshot.toObject(User.class);
                        if (user != null) {
                            user.setUserId(documentSnapshot.getId());
                        }
                        callback.onSuccess(user);
                    } else {
                        callback.onError("User not found");
                    }
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Error getting user", e);
                    callback.onError(e.getMessage());
                });
    }

    public void updateUser(String userId, User user, UserCallback callback) {
        user.setUpdatedAt(System.currentTimeMillis());
        firestore.collection("users")
                .document(userId)
                .set(user)
                .addOnSuccessListener(aVoid -> callback.onSuccess(user))
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Error updating user", e);
                    callback.onError(e.getMessage());
                });
    }

    // Offers methods
    public void getAllOffers(OffersCallback callback) {
        Log.d(TAG, "Fetching offers from Firestore...");
        firestore.collection("offers")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    Log.d(TAG, "Firestore query successful. Total documents: " + queryDocumentSnapshots.size());
                    List<Offer> offers = new ArrayList<>();
                    
                    for (QueryDocumentSnapshot document : queryDocumentSnapshots) {
                        try {
                            Offer offer = document.toObject(Offer.class);
                            if (offer != null) {
                                offer.setOfferId(document.getId());
                                offers.add(offer);
                            }
                        } catch (Exception e) {
                            Log.e(TAG, "Error parsing offer: " + document.getId(), e);
                        }
                    }
                    
                    Log.d(TAG, "Returning " + offers.size() + " offers");
                    callback.onSuccess(offers);
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Error getting offers from Firestore", e);
                    // Try without orderBy if it fails (in case index doesn't exist)
                    firestore.collection("offers")
                            .get()
                            .addOnSuccessListener(queryDocumentSnapshots -> {
                                List<Offer> offers = new ArrayList<>();
                                for (QueryDocumentSnapshot document : queryDocumentSnapshots) {
                                    try {
                                        Offer offer = document.toObject(Offer.class);
                                        if (offer != null) {
                                            offer.setOfferId(document.getId());
                                            offers.add(offer);
                                        }
                                    } catch (Exception ex) {
                                        Log.e(TAG, "Error parsing offer: " + document.getId(), ex);
                                    }
                                }
                                // Client-side sort
                                offers.sort((o1, o2) -> {
                                    // Sort by createdAt if available, otherwise by title
                                    return o1.getTitle().compareToIgnoreCase(o2.getTitle());
                                });
                                callback.onSuccess(offers);
                            })
                            .addOnFailureListener(err -> {
                                callback.onError("Failed to load offers: " + err.getMessage());
                            });
                });
    }

    // Callback interfaces
    public interface RestaurantsCallback {
        void onSuccess(List<Restaurant> restaurants);
        void onError(String error);
    }

    public interface RestaurantCallback {
        void onSuccess(Restaurant restaurant);
        void onError(String error);
    }

    public interface BookingsCallback {
        void onSuccess(List<Booking> bookings);
        void onError(String error);
    }

    public interface BookingCallback {
        void onSuccess(Booking booking);
        void onError(String error);
    }


    public interface UserCallback {
        void onSuccess(User user);
        void onError(String error);
    }

    public interface OffersCallback {
        void onSuccess(List<Offer> offers);
        void onError(String error);
    }
}

