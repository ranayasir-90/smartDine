package com.yasir.smartdine.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.yasir.smartdine.R;
import com.yasir.smartdine.models.MenuItem;

import java.text.DecimalFormat;
import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;

public class MenuItemAdapter extends RecyclerView.Adapter<MenuItemAdapter.MenuItemViewHolder> {
    private List<MenuItem> menuItems;
    private OnMenuItemClickListener listener;

    public MenuItemAdapter(List<MenuItem> menuItems, OnMenuItemClickListener listener) {
        this.menuItems = menuItems;
        this.listener = listener;
    }

    @NonNull
    @Override
    public MenuItemViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_menu, parent, false);
        return new MenuItemViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull MenuItemViewHolder holder, int position) {
        MenuItem menuItem = menuItems.get(position);
        holder.bind(menuItem);
    }

    @Override
    public int getItemCount() {
        return menuItems != null ? menuItems.size() : 0;
    }

    class MenuItemViewHolder extends RecyclerView.ViewHolder {
        private ImageView menuItemImage;
        private TextView menuItemName;
        private TextView menuItemDescription;
        private TextView menuItemPrice;

        public MenuItemViewHolder(@NonNull View itemView) {
            super(itemView);
            menuItemImage = itemView.findViewById(R.id.menu_item_img);
            menuItemName = itemView.findViewById(R.id.menu_item_name);
            menuItemDescription = itemView.findViewById(R.id.menu_item_description);
            menuItemPrice = itemView.findViewById(R.id.menu_item_price);
        }

        public void bind(MenuItem menuItem) {
            menuItemName.setText(menuItem.getName());
            menuItemDescription.setText(menuItem.getDescription());
            // Format price in Pakistani style with comma separator
            NumberFormat numberFormat = NumberFormat.getNumberInstance(Locale.US);
            String formattedPrice = numberFormat.format(menuItem.getPrice());
            menuItemPrice.setText("Rs " + formattedPrice);

            if (menuItem.getImageUrl() != null && !menuItem.getImageUrl().isEmpty()) {
                Glide.with(itemView.getContext())
                        .load(menuItem.getImageUrl())
                        .placeholder(R.mipmap.ic_launcher)
                        .error(R.mipmap.ic_launcher)
                        .into(menuItemImage);
            } else {
                menuItemImage.setImageResource(R.mipmap.ic_launcher);
            }
        }
    }

    public interface OnMenuItemClickListener {
        void onMenuItemClick(MenuItem menuItem);
    }
}

