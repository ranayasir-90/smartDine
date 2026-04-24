package com.yasir.smartdine;

import android.os.Bundle;
import android.view.View;
import android.widget.ImageButton;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.yasir.smartdine.adapters.OfferAdapter;
import com.yasir.smartdine.models.Offer;

import java.util.ArrayList;
import java.util.List;

public class OffersActivity extends AppCompatActivity {

    private ImageButton backButton;
    private RecyclerView offersRecyclerView;
    private OfferAdapter offerAdapter;
    private List<Offer> offersList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_offers);

        backButton = findViewById(R.id.btn_back);
        offersRecyclerView = findViewById(R.id.offers_recycler_view);

        backButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });

        setupRecyclerView();
        loadOffers();
    }

    private void setupRecyclerView() {
        offersList = new ArrayList<>();
        offerAdapter = new OfferAdapter(offersList);
        offersRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        offersRecyclerView.setAdapter(offerAdapter);
    }

    private void loadOffers() {
        // Load offers from Firebase
        com.yasir.smartdine.services.FirestoreService firestoreService = com.yasir.smartdine.services.FirestoreService.getInstance();
        
        firestoreService.getAllOffers(new com.yasir.smartdine.services.FirestoreService.OffersCallback() {
            @Override
            public void onSuccess(List<Offer> offers) {
                offersList.clear();
                if (offers != null && !offers.isEmpty()) {
                    offersList.addAll(offers);
                }
                offerAdapter.notifyDataSetChanged();
            }

            @Override
            public void onError(String error) {
                android.widget.Toast.makeText(OffersActivity.this, "Unable to load offers: " + error, android.widget.Toast.LENGTH_SHORT).show();
                offersList.clear();
                offerAdapter.notifyDataSetChanged();
            }
        });
    }
}

