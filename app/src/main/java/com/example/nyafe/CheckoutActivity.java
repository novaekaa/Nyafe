package com.example.nyafe;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatImageView;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class CheckoutActivity extends AppCompatActivity {

    private RecyclerView rvCart;
    private TextView tvSubtotal, tvDeliveryFee, tvTotal;
    private Button btnCheckout;
    private AppCompatImageView btnBack;

    private CartAdapter cartAdapter;
    private List<CartItem> cartList;

    private static final double DELIVERY_FEE = 10000;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_checkout);

        rvCart = findViewById(R.id.rvCart);
        tvSubtotal = findViewById(R.id.tvSubtotal);
        tvDeliveryFee = findViewById(R.id.tvDeliveryFee);
        tvTotal = findViewById(R.id.tvTotal);
        btnCheckout = findViewById(R.id.btnCheckout);
        btnBack = findViewById(R.id.btnBack);

        cartList = (ArrayList<CartItem>) getIntent().getSerializableExtra("cartList");
        if (cartList == null) cartList = new ArrayList<>();

        rvCart.setLayoutManager(new LinearLayoutManager(this));
        cartAdapter = new CartAdapter(cartList, new CartAdapter.OnQuantityChangeListener() {
            @Override
            public void onQuantityChanged() {
                updateTotal();
            }

            @Override
            public void onItemRemoved() {
                updateTotal();
                if (cartList.isEmpty()) {
                    Toast.makeText(CheckoutActivity.this, "Keranjang kosong", Toast.LENGTH_SHORT).show();
                }
            }
        });
        rvCart.setAdapter(cartAdapter);

        updateTotal();

        btnBack.setOnClickListener(v -> {
            sendResultBack(false);
            finish();
        });

        // ✅ CHECKOUT dengan pilihan metode pembayaran
        btnCheckout.setOnClickListener(v -> {
            if (cartList.isEmpty()) {
                Toast.makeText(this, "Keranjang kosong", Toast.LENGTH_SHORT).show();
                return;
            }

            showPaymentMethodDialog(); // tampilkan pilihan COD / Dana
        });
    }

    @Override
    public void onBackPressed() {
        sendResultBack(false);
        super.onBackPressed();
    }

    private void sendResultBack(boolean isCheckout) {
        Intent intent = new Intent();
        intent.putExtra("updatedCart", new ArrayList<>(cartList));
        intent.putExtra("isCheckout", isCheckout);
        setResult(RESULT_OK, intent);
    }

    private void updateTotal() {
        double subtotal = calculateSubtotal();
        double deliveryFee = cartList.isEmpty() ? 0 : DELIVERY_FEE;
        double total = subtotal + deliveryFee;

        tvSubtotal.setText(formatCurrency(subtotal));
        tvDeliveryFee.setText(formatCurrency(deliveryFee));
        tvTotal.setText(formatCurrency(total));
    }

    private double calculateSubtotal() {
        double subtotal = 0;
        for (CartItem item : cartList) {
            subtotal += item.getTotalPrice();
        }
        return subtotal;
    }

    private String formatCurrency(double amount) {
        NumberFormat formatter =
                NumberFormat.getCurrencyInstance(new Locale("id", "ID"));
        return formatter.format(amount);
    }

    // =========================
    // METODE PEMBAYARAN
    // =========================
    private void showPaymentMethodDialog() {
        String[] methods = {"COD", "Dana"};

        androidx.appcompat.app.AlertDialog.Builder builder = new androidx.appcompat.app.AlertDialog.Builder(this);
        builder.setTitle("Pilih Metode Pembayaran");
        builder.setItems(methods, (dialog, which) -> {
            if (which == 0) {
                // COD
                cartList.clear();
                sendResultBack(true);
                Toast.makeText(this, "Pembayaran COD berhasil!", Toast.LENGTH_SHORT).show();
                finish();
            } else if (which == 1) {
                // Dana
                showDanaPaymentDialog();
            }
        });
        builder.show();
    }

    private void showDanaPaymentDialog() {
        androidx.appcompat.app.AlertDialog.Builder builder = new androidx.appcompat.app.AlertDialog.Builder(this);
        builder.setTitle("Bayar dengan Dana");

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(50, 40, 50, 10);

        // Nomor Dana
        EditText edtDanaNumber = new EditText(this);
        edtDanaNumber.setHint("Nomor Dana");
        edtDanaNumber.setInputType(android.text.InputType.TYPE_CLASS_NUMBER);
        layout.addView(edtDanaNumber);

        // Nominal otomatis sesuai total
        EditText edtAmount = new EditText(this);
        edtAmount.setInputType(android.text.InputType.TYPE_CLASS_NUMBER);
        edtAmount.setText(String.valueOf((int)(calculateSubtotal() + (cartList.isEmpty() ? 0 : DELIVERY_FEE))));
        edtAmount.setEnabled(false); // read-only supaya tidak bisa diubah
        layout.addView(edtAmount);

        builder.setView(layout);

        builder.setPositiveButton("Bayar", (dialog, which) -> {
            String danaNumber = edtDanaNumber.getText().toString().trim();

            if (danaNumber.isEmpty()) {
                Toast.makeText(this, "Nomor Dana harus diisi", Toast.LENGTH_SHORT).show();
                return;
            }

            // Pembayaran berhasil
            cartList.clear();
            sendResultBack(true);
            Toast.makeText(this, "Pembayaran Dana berhasil!", Toast.LENGTH_SHORT).show();
            finish();
        });

        builder.setNegativeButton("Batal", (dialog, which) -> dialog.dismiss());

        builder.show();
    }
}
