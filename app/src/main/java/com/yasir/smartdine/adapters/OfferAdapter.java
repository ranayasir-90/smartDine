package com.yasir.smartdine.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.yasir.smartdine.R;
import com.yasir.smartdine.models.Offer;

import java.util.List;

public class OfferAdapter extends RecyclerView.Adapter<OfferAdapter.OfferViewHolder> {
    private List<Offer> offers;

    public OfferAdapter(List<Offer> offers) {
        this.offers = offers;
    }

    @NonNull
    @Override
    public OfferViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_offer, parent, false);
        return new OfferViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull OfferViewHolder holder, int position) {
        Offer offer = offers.get(position);
        holder.bind(offer);
    }

    @Override
    public int getItemCount() {
        return offers != null ? offers.size() : 0;
    }

    class OfferViewHolder extends RecyclerView.ViewHolder {
        private TextView offerIcon;
        private TextView offerTitle;
        private TextView offerDescription;

        public OfferViewHolder(@NonNull View itemView) {
            super(itemView);
            offerIcon = itemView.findViewById(R.id.offer_icon);
            offerTitle = itemView.findViewById(R.id.offer_title);
            offerDescription = itemView.findViewById(R.id.offer_description);
        }

        public void bind(Offer offer) {
            offerTitle.setText(offer.getTitle());
            offerDescription.setText(offer.getDescription());
            offerIcon.setText(offer.getIcon());
        }
    }
}

