package com.yasir.smartdine;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import android.widget.ImageButton;

import com.yasir.smartdine.R;
import com.yasir.smartdine.models.User;
import com.yasir.smartdine.models.Offer;
import com.yasir.smartdine.adapters.OfferAdapter;
import com.yasir.smartdine.services.FirestoreService;

import com.google.android.material.navigation.NavigationView;
import com.google.android.material.card.MaterialCardView;
import com.bumptech.glide.Glide;
import android.widget.ImageView;

import java.util.ArrayList;
import java.util.List;

public class HomeActivity extends AppCompatActivity {

    private DrawerLayout drawerLayout;
    private NavigationView navigationView;
    private ImageButton hamburgerBtn;
    private MaterialCardView cardDineIn, cardPlanEvent;
    private FirestoreService firestoreService;
    private String currentUserId;
    private RecyclerView offersRecyclerView;
    private OfferAdapter offerAdapter;
    private List<Offer> offersList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);

        drawerLayout = findViewById(R.id.drawer_layout);
        navigationView = findViewById(R.id.nav_view);
        hamburgerBtn = findViewById(R.id.toolbar);
        cardDineIn = findViewById(R.id.card_dine_in);
        cardPlanEvent = findViewById(R.id.card_plan_event);

        firestoreService = FirestoreService.getInstance();
        
        // Get current user ID
        SharedPreferences prefs = getSharedPreferences("AppPrefs", MODE_PRIVATE);
        currentUserId = prefs.getString("user_id", null);
        
        setupToolbar();
        setupDrawerNavigation();
        highlightCurrentPage();
        loadUserName();
        setupOffersRecyclerView();
        setupClickListeners();
        loadTodaysSpecialImages();
    }

    @Override
    protected void onResume() {
        super.onResume();
        highlightCurrentPage(); // Update highlight when returning to HomeActivity
        loadOffers();
    }

    private void setupOffersRecyclerView() {
        offersRecyclerView = findViewById(R.id.offers_recycler_view);
        offersList = new ArrayList<>();
        offerAdapter = new OfferAdapter(offersList);
        offersRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        offersRecyclerView.setAdapter(offerAdapter);
    }

    private void loadOffers() {
        // Load only first 2 offers for homepage
        firestoreService.getAllOffers(new FirestoreService.OffersCallback() {
            @Override
            public void onSuccess(List<Offer> offers) {
                offersList.clear();
                if (offers != null && !offers.isEmpty()) {
                    // Show only first 2 offers on homepage
                    int maxOffers = Math.min(offers.size(), 2);
                    offersList.addAll(offers.subList(0, maxOffers));
                }
                offerAdapter.notifyDataSetChanged();
            }

            @Override
            public void onError(String error) {
                // Silently fail - don't show offers if error
                offersList.clear();
                offerAdapter.notifyDataSetChanged();
            }
        });
    }

    private void loadUserName() {
        // Get the header view from NavigationView
        View headerView = navigationView.getHeaderView(0);
        TextView navGreeting = headerView.findViewById(R.id.nav_greeting);
        
        if (currentUserId != null) {
            // Load from Firestore
            firestoreService.getUserById(currentUserId, new FirestoreService.UserCallback() {
                @Override
                public void onSuccess(User user) {
                    if (user != null && user.getName() != null) {
                        String name = user.getName();
                        // Extract first name if full name is provided
                        String firstName = name.split(" ")[0];
                        navGreeting.setText("Hi, " + firstName);
                    } else {
                        // Fallback to SharedPreferences
                        loadNameFromSharedPreferences(navGreeting);
                    }
                }

                @Override
                public void onError(String error) {
                    // Fallback to SharedPreferences
                    loadNameFromSharedPreferences(navGreeting);
                }
            });
        } else {
            // Load from SharedPreferences
            loadNameFromSharedPreferences(navGreeting);
        }
    }

    private void loadNameFromSharedPreferences(TextView navGreeting) {
        SharedPreferences prefs = getSharedPreferences("AppPrefs", MODE_PRIVATE);
        String name = prefs.getString("user_name", "User");
        // Extract first name if full name is provided
        String firstName = name.split(" ")[0];
        navGreeting.setText("Hi, " + firstName);
    }

    private void setupToolbar() {
        hamburgerBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                highlightCurrentPage(); // Update highlight before opening drawer
                drawerLayout.openDrawer(GravityCompat.START);
            }
        });
    }

    private void setupDrawerNavigation() {
        navigationView.setNavigationItemSelectedListener(item -> {
            int itemId = item.getItemId();
            
            // Close drawer
            drawerLayout.closeDrawer(GravityCompat.START);
            
            if (itemId == R.id.nav_home) {
                // Already on home
                highlightCurrentPage();
                return true;
            } else if (itemId == R.id.nav_menu) {
                Intent intent = new Intent(HomeActivity.this, MenuActivity.class);
                startActivity(intent);
                return true;
            } else if (itemId == R.id.nav_bookings) {
                Intent intent = new Intent(HomeActivity.this, MyBookingsActivity.class);
                startActivity(intent);
                return true;
            } else if (itemId == R.id.nav_profile) {
                Intent intent = new Intent(HomeActivity.this, ProfileActivity.class);
                startActivity(intent);
                return true;
            }
            return false;
        });
        
        // Set home as selected by default
        navigationView.setCheckedItem(R.id.nav_home);
    }

    private void highlightCurrentPage() {
        // Since drawer is only on HomeActivity, always highlight Home
        // Clear all selections first
        navigationView.getMenu().findItem(R.id.nav_home).setChecked(false);
        navigationView.getMenu().findItem(R.id.nav_menu).setChecked(false);
        navigationView.getMenu().findItem(R.id.nav_bookings).setChecked(false);
        navigationView.getMenu().findItem(R.id.nav_profile).setChecked(false);
        
        // Highlight Home since we're on HomeActivity
        navigationView.getMenu().findItem(R.id.nav_home).setChecked(true);
    }

    private void setupClickListeners() {
        // Dine In card click
        cardDineIn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(HomeActivity.this, DineInActivity.class);
                startActivity(intent);
            }
        });

        // Plan Event card click
        cardPlanEvent.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(HomeActivity.this, PlanEventActivity.class);
                startActivity(intent);
            }
        });

        // View All Offers click
        findViewById(R.id.view_all_offers).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(HomeActivity.this, OffersActivity.class);
                startActivity(intent);
            }
        });
    }

    private void loadTodaysSpecialImages() {
        // Load images for today's special section using the same URLs from MenuActivity
        ImageView specialImage1 = findViewById(R.id.special_image_1);
        ImageView specialImage2 = findViewById(R.id.special_image_2);
        ImageView specialImage3 = findViewById(R.id.special_image_3);

        // Grilled Salmon image - Proper salmon image
        String salmonImageUrl = "https://images.unsplash.com/photo-1467003909585-2f8a72700288?ixlib=rb-4.0.3&auto=format&fit=crop&w=800&q=80";
        Glide.with(this)
                .load(salmonImageUrl)
                .placeholder(R.drawable.image_background)
                .error(R.drawable.image_background)
                .into(specialImage1);

        // Truffle Pasta image - Proper pasta image
        String pastaImageUrl = "https://images.unsplash.com/photo-1621996346565-e3dbc646d9a9?ixlib=rb-4.0.3&auto=format&fit=crop&w=800&q=80";
        Glide.with(this)
                .load(pastaImageUrl)
                .placeholder(R.drawable.image_background)
                .error(R.drawable.image_background)
                .into(specialImage2);

        // Chocolate Lava Cake image - Proper cake image
        String cakeImageUrl = "https://images.unsplash.com/photo-1606313564200-e75d5e30476c?ixlib=rb-4.0.3&auto=format&fit=crop&w=800&q=80";
        Glide.with(this)
                .load(cakeImageUrl)
                .placeholder(R.drawable.image_background)
                .error(R.drawable.image_background)
                .into(specialImage3);

        // Load images for popular dishes section
        loadPopularDishesImages();
    }

    private void loadPopularDishesImages() {
        ImageView popularImage1 = findViewById(R.id.popular_image_1);
        ImageView popularImage2 = findViewById(R.id.popular_image_2);

        // Margherita Pizza image - Better quality Margherita Pizza image
        String pizzaImageUrl = "https://images.unsplash.com/photo-1574071318508-1cdbab80d002?ixlib=rb-4.0.3&auto=format&fit=crop&w=800&q=80";
        Glide.with(this)
                .load(pizzaImageUrl)
                .placeholder(R.drawable.image_background)
                .error(R.drawable.image_background)
                .into(popularImage1);

        // Caesar Salad image - Proper Caesar salad image
        String saladImageUrl = "https://images.unsplash.com/photo-1546793665-c74683f339c1?ixlib=rb-4.0.3&auto=format&fit=crop&w=800&q=80";
        Glide.with(this)
                .load(saladImageUrl)
                .placeholder(R.drawable.image_background)
                .error(R.drawable.image_background)
                .into(popularImage2);
    }
}

