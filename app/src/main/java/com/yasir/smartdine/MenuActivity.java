package com.yasir.smartdine;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.yasir.smartdine.R;
import com.yasir.smartdine.adapters.MenuItemAdapter;
import com.yasir.smartdine.models.MenuItem;

import android.widget.ImageButton;

import java.util.ArrayList;
import java.util.List;

public class MenuActivity extends AppCompatActivity {

    private RecyclerView menuItemsRecycler;
    private TextView pageTitle;
    private ImageButton backBtn;
    private MenuItemAdapter menuItemAdapter;
    private List<MenuItem> menuItems;
    private List<MenuItem> allMenuItems;
    private String selectedCategory = "All";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_menu);

        pageTitle = findViewById(R.id.page_title);
        backBtn = findViewById(R.id.back_btn);
        menuItemsRecycler = findViewById(R.id.menu_items_recycler);

        menuItems = new ArrayList<>();
        allMenuItems = new ArrayList<>();

        // Setup categories
        setupCategories();

        // Setup menu items RecyclerView
        menuItemAdapter = new MenuItemAdapter(menuItems, null);

        menuItemsRecycler.setLayoutManager(new LinearLayoutManager(this));
        menuItemsRecycler.setAdapter(menuItemAdapter);

        // Back button
        backBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });

        // Load menu items
        loadMenuItems();
    }

    private void setupCategories() {
        // Set up category click listeners
        findViewById(R.id.category_all).setOnClickListener(this::onCategoryClick);
        findViewById(R.id.category_starters).setOnClickListener(this::onCategoryClick);
        findViewById(R.id.category_main).setOnClickListener(this::onCategoryClick);
        findViewById(R.id.category_pizza).setOnClickListener(this::onCategoryClick);
        findViewById(R.id.category_pasta).setOnClickListener(this::onCategoryClick);
        findViewById(R.id.category_desserts).setOnClickListener(this::onCategoryClick);
        findViewById(R.id.category_drinks).setOnClickListener(this::onCategoryClick);
    }

    private void loadMenuItems() {
        // Menu items - replace with actual data from Firebase
        allMenuItems.clear();
        
        // ========== STARTERS ==========
        allMenuItems.add(new MenuItem("1", "Caesar Salad", "Crisp romaine lettuce with Caesar dressing, croutons and parmesan", 2000, "https://images.unsplash.com/photo-1546793665-c74683f339c1?w=800&q=80", "Starters"));
        allMenuItems.add(new MenuItem("3", "Chicken Wings", "Crispy fried chicken wings with buffalo sauce and blue cheese dip", 2500, "https://images.unsplash.com/photo-1527477396000-e27137b33c7f?w=800&q=80", "Starters"));
        allMenuItems.add(new MenuItem("4", "Spring Rolls", "Crispy vegetable spring rolls with sweet chili sauce", 1500, "https://images.unsplash.com/photo-1585032226651-759b368d7246?w=800&q=80", "Starters"));
        allMenuItems.add(new MenuItem("5", "Garlic Bread", "Fresh baked bread with garlic butter and herbs", 1200, "https://images.unsplash.com/photo-1509440159596-0249088772ff?w=800&q=80", "Starters"));
        allMenuItems.add(new MenuItem("6", "Onion Rings", "Golden crispy onion rings served with tangy dipping sauce", 1600, "https://images.unsplash.com/photo-1615367423057-4b93c28d1e1c?w=800&q=80", "Starters"));
        allMenuItems.add(new MenuItem("7", "Mozzarella Sticks", "Breaded mozzarella cheese sticks with marinara sauce", 2200, "https://images.unsplash.com/photo-1628088062854-d1870b89375c?w=800&q=80", "Starters"));
        allMenuItems.add(new MenuItem("8", "Soup of the Day", "Chef's special soup made with fresh seasonal ingredients", 1800, "https://images.unsplash.com/photo-1547592166-23ac45744acd?w=800&q=80", "Starters"));
        
        // ========== MAIN COURSE ==========
        allMenuItems.add(new MenuItem("9", "Grilled Salmon", "Fresh Atlantic salmon with lemon butter sauce and seasonal vegetables", 5000, "https://images.unsplash.com/photo-1467003909585-2f8a72700288?w=800&q=80", "Main Course"));
        allMenuItems.add(new MenuItem("10", "Beef Steak", "Premium ribeye steak cooked to perfection with mashed potatoes", 6500, "https://images.unsplash.com/photo-1546838599-877b37e91aa4?w=800&q=80", "Main Course"));
        allMenuItems.add(new MenuItem("11", "Grilled Chicken", "Marinated grilled chicken breast with herb butter and roasted vegetables", 4200, "https://images.unsplash.com/photo-1532550907401-a5c34e8d4e55?w=800&q=80", "Main Course"));
        allMenuItems.add(new MenuItem("12", "Fish & Chips", "Beer-battered fish with crispy fries and tartar sauce", 3800, "https://images.unsplash.com/photo-1559339352-11d035aa65de?w=800&q=80", "Main Course"));
        allMenuItems.add(new MenuItem("13", "Lamb Chops", "Tender lamb chops with mint sauce and roasted vegetables", 5800, "https://images.unsplash.com/photo-1604503468506-a8da13d82791?w=800&q=80", "Main Course"));
        allMenuItems.add(new MenuItem("14", "BBQ Ribs", "Slow-cooked pork ribs with BBQ sauce and coleslaw", 4800, "https://images.unsplash.com/photo-1529692236671-f1f6cf9683ba?w=800&q=80", "Main Course"));
        allMenuItems.add(new MenuItem("15", "Chicken Curry", "Aromatic chicken curry with basmati rice and naan bread", 3500, "https://images.unsplash.com/photo-1585937421612-70a008356fbe?w=800&q=80", "Main Course"));
        allMenuItems.add(new MenuItem("16", "Vegetable Stir Fry", "Fresh mixed vegetables stir-fried in savory sauce with jasmine rice", 3200, "https://images.unsplash.com/photo-1603133872878-684f208fb84b?w=800&q=80", "Main Course"));
        allMenuItems.add(new MenuItem("17", "Biryani", "Fragrant basmati rice with spiced meat and raita", 4000, "https://images.unsplash.com/photo-1589302168068-964664d93dc0?w=800&q=80", "Main Course"));
        allMenuItems.add(new MenuItem("18", "Seafood Platter", "Assorted fresh seafood with lemon and butter sauce", 7200, "https://images.unsplash.com/photo-1559339352-11d035aa65de?w=800&q=80", "Main Course"));
        
        // ========== PIZZA ==========
        allMenuItems.add(new MenuItem("19", "Margherita Pizza", "Classic pizza with tomato, mozzarella and fresh basil", 2800, "https://images.unsplash.com/photo-1574071318508-1cdbab80d002?w=800&q=80", "Pizza"));
        allMenuItems.add(new MenuItem("20", "Pepperoni Pizza", "Classic pepperoni with mozzarella cheese and tomato sauce", 3200, "https://images.unsplash.com/photo-1628840042765-356cda07504e?w=800&q=80", "Pizza"));
        allMenuItems.add(new MenuItem("21", "BBQ Chicken Pizza", "Grilled chicken, red onions, and BBQ sauce on crispy crust", 3600, "https://images.unsplash.com/photo-1628840042765-356cda07504e?w=800&q=80", "Pizza"));
        allMenuItems.add(new MenuItem("22", "Hawaiian Pizza", "Ham, pineapple, and mozzarella cheese", 3400, "https://images.unsplash.com/photo-1574071318508-1cdbab80d002?w=800&q=80", "Pizza"));
        allMenuItems.add(new MenuItem("23", "Vegetarian Pizza", "Mixed vegetables, olives, and mozzarella cheese", 3000, "https://images.unsplash.com/photo-1574071318508-1cdbab80d002?w=800&q=80", "Pizza"));
        allMenuItems.add(new MenuItem("24", "Supreme Pizza", "Pepperoni, sausage, mushrooms, peppers, and onions", 3800, "https://images.unsplash.com/photo-1628840042765-356cda07504e?w=800&q=80", "Pizza"));
        allMenuItems.add(new MenuItem("25", "Four Cheese Pizza", "Mozzarella, cheddar, parmesan, and gorgonzola", 3500, "https://images.unsplash.com/photo-1574071318508-1cdbab80d002?w=800&q=80", "Pizza"));
        allMenuItems.add(new MenuItem("26", "Meat Lovers Pizza", "Pepperoni, sausage, ham, and bacon", 4000, "https://images.unsplash.com/photo-1628840042765-356cda07504e?w=800&q=80", "Pizza"));
        
        // ========== PASTA ==========
        allMenuItems.add(new MenuItem("27", "Truffle Pasta", "Handmade fettuccine with black truffle and parmesan cream sauce", 3800, "https://images.unsplash.com/photo-1621996346565-e3dbc646d9a9?w=800&q=80", "Pasta"));
        allMenuItems.add(new MenuItem("28", "Spaghetti Carbonara", "Classic Italian pasta with bacon, eggs, and parmesan", 3200, "https://images.unsplash.com/photo-1621996346565-e3dbc646d9a9?w=800&q=80", "Pasta"));
        allMenuItems.add(new MenuItem("29", "Penne Arrabbiata", "Spicy penne pasta with tomato and chili sauce", 2800, "https://images.unsplash.com/photo-1621996346565-e3dbc646d9a9?w=800&q=80", "Pasta"));
        allMenuItems.add(new MenuItem("30", "Chicken Alfredo", "Creamy fettuccine with grilled chicken and parmesan", 3500, "https://images.unsplash.com/photo-1621996346565-e3dbc646d9a9?w=800&q=80", "Pasta"));
        allMenuItems.add(new MenuItem("31", "Lasagna", "Layered pasta with meat sauce, cheese, and béchamel", 3600, "https://images.unsplash.com/photo-1621996346565-e3dbc646d9a9?w=800&q=80", "Pasta"));
        allMenuItems.add(new MenuItem("32", "Seafood Pasta", "Mixed seafood in white wine and garlic sauce", 4200, "https://images.unsplash.com/photo-1621996346565-e3dbc646d9a9?w=800&q=80", "Pasta"));
        allMenuItems.add(new MenuItem("33", "Penne Vodka", "Penne pasta in creamy tomato vodka sauce", 3000, "https://images.unsplash.com/photo-1621996346565-e3dbc646d9a9?w=800&q=80", "Pasta"));
        allMenuItems.add(new MenuItem("34", "Mac & Cheese", "Creamy macaroni with three cheese blend", 2500, "https://images.unsplash.com/photo-1543339494-b4cd4f7ba686?w=800&q=80", "Pasta"));
        
        // ========== DESSERTS ==========
        allMenuItems.add(new MenuItem("35", "Chocolate Lava Cake", "Warm chocolate cake with a molten center, served with vanilla ice cream", 1400, "https://images.unsplash.com/photo-1606313564200-e75d5e30476c?w=800&q=80", "Desserts"));
        allMenuItems.add(new MenuItem("36", "Tiramisu", "Classic Italian dessert with coffee, mascarpone, and cocoa", 1800, "https://images.unsplash.com/photo-1571877227200-a0d98ea607e9?w=800&q=80", "Desserts"));
        allMenuItems.add(new MenuItem("37", "Cheesecake", "New York style cheesecake with berry compote", 1600, "https://images.unsplash.com/photo-1524351199678-941a58a3df50?w=800&q=80", "Desserts"));
        allMenuItems.add(new MenuItem("38", "Ice Cream Sundae", "Three scoops of ice cream with chocolate sauce and whipped cream", 1200, "https://images.unsplash.com/photo-1563805042-7684c019e1cb?w=800&q=80", "Desserts"));
        allMenuItems.add(new MenuItem("39", "Brownie", "Warm chocolate brownie with vanilla ice cream", 1300, "https://images.unsplash.com/photo-1606313564200-e75d5e30476c?w=800&q=80", "Desserts"));
        allMenuItems.add(new MenuItem("40", "Apple Pie", "Homemade apple pie with cinnamon and vanilla ice cream", 1500, "https://images.unsplash.com/photo-1571115177098-24ec42ed204d?w=800&q=80", "Desserts"));
        allMenuItems.add(new MenuItem("41", "Chocolate Mousse", "Rich chocolate mousse topped with fresh berries", 1400, "https://images.unsplash.com/photo-1606313564200-e75d5e30476c?w=800&q=80", "Desserts"));
        allMenuItems.add(new MenuItem("42", "Creme Brulee", "Classic French dessert with caramelized sugar top", 1700, "https://images.unsplash.com/photo-1571877227200-a0d98ea607e9?w=800&q=80", "Desserts"));
        allMenuItems.add(new MenuItem("43", "Strawberry Shortcake", "Layers of cake, fresh strawberries, and whipped cream", 1600, "https://images.unsplash.com/photo-1524351199678-941a58a3df50?w=800&q=80", "Desserts"));
        
        // ========== DRINKS ==========
        allMenuItems.add(new MenuItem("44", "Fresh Orange Juice", "Freshly squeezed orange juice", 800, "https://images.unsplash.com/photo-1600271886742-f049cd451bba?w=800&q=80", "Drinks"));
        allMenuItems.add(new MenuItem("45", "Mango Smoothie", "Fresh mango blended with yogurt and ice", 1200, "https://images.unsplash.com/photo-1600271886742-f049cd451bba?w=800&q=80", "Drinks"));
        allMenuItems.add(new MenuItem("46", "Iced Coffee", "Cold brew coffee with ice and cream", 1000, "https://images.unsplash.com/photo-1517487881594-2787fef5ebf7?w=800&q=80", "Drinks"));
        allMenuItems.add(new MenuItem("47", "Lemonade", "Fresh lemonade with mint leaves", 900, "https://images.unsplash.com/photo-1600271886742-f049cd451bba?w=800&q=80", "Drinks"));
        allMenuItems.add(new MenuItem("48", "Coca Cola", "Chilled Coca Cola", 600, "https://images.unsplash.com/photo-1554866585-cd94860890b7?w=800&q=80", "Drinks"));
        allMenuItems.add(new MenuItem("49", "Fresh Lime Soda", "Refreshing lime soda with mint", 800, "https://images.unsplash.com/photo-1600271886742-f049cd451bba?w=800&q=80", "Drinks"));
        allMenuItems.add(new MenuItem("50", "Milkshake", "Chocolate, vanilla, or strawberry milkshake", 1400, "https://images.unsplash.com/photo-1572490122747-3968b75cc699?w=800&q=80", "Drinks"));
        allMenuItems.add(new MenuItem("51", "Hot Chocolate", "Rich hot chocolate with whipped cream", 1100, "https://images.unsplash.com/photo-1517487881594-2787fef5ebf7?w=800&q=80", "Drinks"));
        allMenuItems.add(new MenuItem("52", "Green Tea", "Premium green tea", 700, "https://images.unsplash.com/photo-1556679343-c7306c1976bc?w=800&q=80", "Drinks"));
        allMenuItems.add(new MenuItem("53", "Fresh Watermelon Juice", "Freshly blended watermelon juice", 1000, "https://images.unsplash.com/photo-1600271886742-f049cd451bba?w=800&q=80", "Drinks"));
        
        menuItems.addAll(allMenuItems);
        menuItemAdapter.notifyDataSetChanged();
    }

    public void onCategoryClick(View view) {
        // Handle category selection
        selectedCategory = view.getTag().toString();
        
        // Update category backgrounds
        updateCategorySelection(view);
        
        // Filter menu items
        filterMenuItems();
    }

    private void updateCategorySelection(View selectedView) {
        // Reset all categories
        int[] categoryIds = {
            R.id.category_all, R.id.category_starters, R.id.category_main,
            R.id.category_pizza, R.id.category_pasta, R.id.category_desserts, R.id.category_drinks
        };
        
        for (int id : categoryIds) {
            TextView categoryView = findViewById(id);
            if (categoryView != null) {
                if (categoryView == selectedView) {
                    categoryView.setBackgroundResource(R.drawable.category_active_background);
                    categoryView.setTextColor(getResources().getColor(R.color.white, null));
                } else {
                    categoryView.setBackgroundResource(R.drawable.category_background);
                    categoryView.setTextColor(getResources().getColor(R.color.text_primary, null));
                }
            }
        }
    }

    private void filterMenuItems() {
        // Filter menu items by selected category
        List<MenuItem> filteredItems = new ArrayList<>();
        if (selectedCategory.equals("All")) {
            filteredItems.addAll(allMenuItems);
        } else {
            for (MenuItem item : allMenuItems) {
                if (item.getCategory().equals(selectedCategory)) {
                    filteredItems.add(item);
                }
            }
        }
        
        // Update adapter with filtered items
        menuItemAdapter = new MenuItemAdapter(filteredItems, null);
        menuItemsRecycler.setAdapter(menuItemAdapter);
    }
}
