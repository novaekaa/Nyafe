package com.example.nyafe;

import android.app.Dialog;
import android.content.Intent;
import android.graphics.Rect;
import android.os.Bundle;
import android.os.Handler;
import android.view.View;
import android.view.Window;
import android.widget.EditText;
import android.widget.TextView;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.PagerSnapHelper;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    private RecyclerView rvMenu, rvBanner;
    private BannerAdapter bannerAdapter;

    private List<MenuItem> menuList;
    private List<CartItem> cartList;
    private List<Integer> bannerList;

    private FloatingActionButton fabCart;
    private TextView tvCartBadge;
    private EditText etSearch;

    private ActivityResultLauncher<Intent> checkoutLauncher;

    // ===== Banner auto-scroll =====
    private Handler bannerHandler = new Handler();
    private LinearLayoutManager bannerLayoutManager;
    private int currentBannerPosition = 0;

    private boolean isSearching = false;

    private Runnable bannerRunnable = new Runnable() {
        @Override
        public void run() {
            if (bannerList != null && !bannerList.isEmpty() && !isSearching) {
                currentBannerPosition++;
                currentBannerPosition = currentBannerPosition % bannerList.size();
                rvBanner.smoothScrollToPosition(currentBannerPosition);
                bannerHandler.postDelayed(this, 3000);
            }
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // ===== INIT VIEW =====
        rvMenu = findViewById(R.id.rvMenu);
        rvBanner = findViewById(R.id.rvBanner);
        fabCart = findViewById(R.id.fabCart);
        tvCartBadge = findViewById(R.id.tvCartBadge);
        etSearch = findViewById(R.id.etSearch);

        cartList = new ArrayList<>();

        // ===== BANNER =====
        bannerLayoutManager = new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false);
        rvBanner.setLayoutManager(bannerLayoutManager);

        rvBanner.addItemDecoration(new RecyclerView.ItemDecoration() {
            @Override
            public void getItemOffsets(
                    @NonNull Rect outRect,
                    @NonNull View view,
                    @NonNull RecyclerView parent,
                    @NonNull RecyclerView.State state) {
                outRect.right = dp(16);
            }
        });

        bannerList = new ArrayList<>();
        bannerList.add(R.drawable.banner_promo);
        bannerList.add(R.drawable.ciskek);
        bannerList.add(R.drawable.bundling);

        bannerAdapter = new BannerAdapter(bannerList);
        rvBanner.setAdapter(bannerAdapter);
        new PagerSnapHelper().attachToRecyclerView(rvBanner);

        bannerHandler.postDelayed(bannerRunnable, 3000);

        // ===== MENU =====
        menuList = generateMenuData();
        displayMenu(menuList); // tampilkan menu awal

        updateCartBadge();

        // ===== SEARCH =====
        etSearch.addTextChangedListener(new android.text.TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void afterTextChanged(android.text.Editable s) {}
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                String keyword = s.toString().trim();
                isSearching = !keyword.isEmpty();

                if (isSearching) {
                    bannerHandler.removeCallbacks(bannerRunnable); // pause banner
                } else {
                    bannerHandler.postDelayed(bannerRunnable, 3000); // resume banner
                }

                filterMenu(keyword);
            }
        });

        // ===== FAB CART =====
        fabCart.setOnClickListener(v -> {
            Intent intent = new Intent(this, CheckoutActivity.class);
            intent.putExtra("cartList", new ArrayList<>(cartList));
            checkoutLauncher.launch(intent);
        });

        // ===== ACTIVITY RESULT =====
        checkoutLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == RESULT_OK && result.getData() != null) {

                        boolean isCheckout =
                                result.getData().getBooleanExtra("isCheckout", false);

                        ArrayList<CartItem> updatedCart =
                                (ArrayList<CartItem>) result.getData()
                                        .getSerializableExtra("updatedCart");

                        if (updatedCart != null) {
                            cartList.clear();
                            cartList.addAll(updatedCart);
                            updateCartBadge();
                        }

                        if (isCheckout) {
                            showProcessingPopup();
                        }
                    }
                }
        );
    }

    // ===== DISPLAY MENU METHOD =====
    private void displayMenu(List<MenuItem> items) {
        List<MenuItem> drinks = new ArrayList<>();
        List<MenuItem> snacks = new ArrayList<>();
        List<MenuItem> desserts = new ArrayList<>();

        for(MenuItem item : items) {
            switch(item.getCategory()) {
                case "coffee": drinks.add(item); break;
                case "snack": snacks.add(item); break;
                case "dessert": desserts.add(item); break;
            }
        }

        List<MenuCategory> categories = new ArrayList<>();
        if(!drinks.isEmpty()) categories.add(new MenuCategory("Drinks", drinks));
        if(!snacks.isEmpty()) categories.add(new MenuCategory("Snack", snacks));
        if(!desserts.isEmpty()) categories.add(new MenuCategory("Dessert", desserts));

        MenuVerticalAdapter verticalAdapter =
                new MenuVerticalAdapter(this, categories, this::addToCart);

        rvMenu.setLayoutManager(new LinearLayoutManager(this));
        rvMenu.setAdapter(verticalAdapter);
    }

    // ===== FILTER MENU =====
    private void filterMenu(String keyword) {
        if(keyword.isEmpty()) {
            displayMenu(menuList); // reset menu ke semua item
            return;
        }

        List<MenuItem> filtered = new ArrayList<>();
        for(MenuItem item : menuList) {
            if(item.getName().toLowerCase().contains(keyword.toLowerCase())) {
                filtered.add(item);
            }
        }

        displayMenu(filtered); // tampilkan hasil filter
    }

    // ===== POPUP PESANAN =====
    private void showProcessingPopup() {
        Dialog dialog = new Dialog(this);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setContentView(R.layout.dialog_processing);

        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
        }

        dialog.setCancelable(false);
        dialog.show();

        new Handler().postDelayed(dialog::dismiss, 3000);
    }

    // ===== CART =====
    private void addToCart(MenuItem item) {
        cartList.add(new CartItem(item, 1));
        updateCartBadge();
    }

    private void updateCartBadge() {
        int total = cartList.size();
        if (total > 0) {
            tvCartBadge.setText(String.valueOf(total));
            tvCartBadge.setVisibility(View.VISIBLE);
        } else {
            tvCartBadge.setVisibility(View.GONE);
        }
    }

    private int dp(int v) {
        return (int) (v * getResources().getDisplayMetrics().density);
    }

    // ===== DATA MENU =====
    private List<MenuItem> generateMenuData() {
        List<MenuItem> items = new ArrayList<>();

        // Coffee
        items.add(new MenuItem(1, "Espresso", "coffee", 15000, "Kopi hitam", R.drawable.espresso));
        items.add(new MenuItem(2, "Cappuccino", "coffee", 20000, "Foam susu", R.drawable.cappuccino));
        items.add(new MenuItem(3, "Latte", "coffee", 22000, "Susu", R.drawable.latte));
        items.add(new MenuItem(4, "Americano", "coffee", 18000, "Air panas", R.drawable.americano));
        items.add(new MenuItem(9, "Milkshake", "coffee", 25000, "Milkshake favorit", R.drawable.milkshake));

        // Dessert
        items.add(new MenuItem(5, "Tiramisu", "dessert", 35000, "Italia", R.drawable.tiramisu));
        items.add(new MenuItem(6, "Cheesecake", "dessert", 30000, "Keju", R.drawable.cheesecake));
        items.add(new MenuItem(10, "Donat", "dessert", 12000, "Manis & lembut", R.drawable.donat));

        // Snack
        items.add(new MenuItem(7, "Croissant", "snack", 20000, "Pastry", R.drawable.croissant));
        items.add(new MenuItem(8, "Sandwich", "snack", 28000, "Telur", R.drawable.sandwich));
        items.add(new MenuItem(11, "Mix Platter", "snack", 45000, "Combo snack", R.drawable.mixplatter));
        items.add(new MenuItem(12, "Hamburger", "snack", 35000, "Daging & sayur", R.drawable.hamburger));
        items.add(new MenuItem(13, "Dimsum Keju", "snack", 22000, "Dimsum isi keju", R.drawable.dimsumkeju));

        return items;
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        bannerHandler.removeCallbacks(bannerRunnable);
    }
}
