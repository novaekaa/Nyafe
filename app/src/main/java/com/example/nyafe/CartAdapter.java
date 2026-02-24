package com.example.nyafe;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;

public class CartAdapter extends RecyclerView.Adapter<CartAdapter.CartViewHolder> {

    private List<CartItem> cartList;
    private OnQuantityChangeListener listener;

    public interface OnQuantityChangeListener {
        void onQuantityChanged();
        void onItemRemoved();
    }

    public CartAdapter(List<CartItem> cartList, OnQuantityChangeListener listener) {
        this.cartList = cartList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public CartViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_cart, parent, false);
        return new CartViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull CartViewHolder holder, int position) {
        holder.bind(cartList.get(position));
    }

    @Override
    public int getItemCount() {
        return cartList.size();
    }

    class CartViewHolder extends RecyclerView.ViewHolder {

        ImageView ivCartImage;
        TextView tvCartItemName, tvCartItemPrice, tvCartQuantity;
        TextView btnMinus, btnPlus, btnRemove;

        public CartViewHolder(@NonNull View itemView) {
            super(itemView);

            ivCartImage = itemView.findViewById(R.id.ivCartImage);
            tvCartItemName = itemView.findViewById(R.id.tvCartItemName);
            tvCartItemPrice = itemView.findViewById(R.id.tvCartItemPrice);
            tvCartQuantity = itemView.findViewById(R.id.tvCartQuantity);

            btnMinus = itemView.findViewById(R.id.btnMinus);
            btnPlus = itemView.findViewById(R.id.btnPlus);
            btnRemove = itemView.findViewById(R.id.btnRemove);
        }

        void bind(CartItem item) {
            NumberFormat rupiah = NumberFormat.getCurrencyInstance(new Locale("id", "ID"));
            MenuItem menuItem = item.getMenuItem();

            ivCartImage.setImageResource(menuItem.getImageRes());
            tvCartItemName.setText(menuItem.getName());
            tvCartQuantity.setText(String.valueOf(item.getQuantity()));

            // TOTAL HARGA (qty × harga)
            tvCartItemPrice.setText(
                    rupiah.format(item.getTotalPrice())
            );

            btnPlus.setOnClickListener(v -> {
                item.setQuantity(item.getQuantity() + 1);
                notifyItemChanged(getAdapterPosition());
                if (listener != null) listener.onQuantityChanged();
            });

            btnMinus.setOnClickListener(v -> {
                if (item.getQuantity() > 1) {
                    item.setQuantity(item.getQuantity() - 1);
                    notifyItemChanged(getAdapterPosition());
                    if (listener != null) listener.onQuantityChanged();
                }
            });

            btnRemove.setOnClickListener(v -> {
                int pos = getAdapterPosition();
                if (pos != RecyclerView.NO_POSITION) {
                    cartList.remove(pos);
                    notifyItemRemoved(pos);
                    if (listener != null) listener.onItemRemoved();
                }
            });
        }
    }
}
