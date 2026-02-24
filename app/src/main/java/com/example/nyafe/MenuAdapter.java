package com.example.nyafe;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;

public class MenuAdapter extends RecyclerView.Adapter<MenuAdapter.MenuViewHolder> {

    private List<MenuItem> menuList;
    private OnItemClickListener listener;

    // INTERFACE CLICK (ADD TO CART)
    public interface OnItemClickListener {
        void onItemClick(MenuItem item);
    }

    // CONSTRUCTOR
    public MenuAdapter(List<MenuItem> menuList, OnItemClickListener listener) {
        this.menuList = menuList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public MenuViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_menu, parent, false);
        return new MenuViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull MenuViewHolder holder, int position) {
        MenuItem item = menuList.get(position);

        holder.tvName.setText(item.getName());

        NumberFormat formatter =
                NumberFormat.getCurrencyInstance(new Locale("id", "ID"));
        holder.tvPrice.setText(formatter.format(item.getPrice()));

        holder.imgMenu.setImageResource(item.getImageResource());

        // TOMBOL +
        holder.btnAdd.setOnClickListener(v -> {
            if (listener != null) {
                listener.onItemClick(item);
            }
        });
    }

    @Override
    public int getItemCount() {
        return menuList.size();
    }

    static class MenuViewHolder extends RecyclerView.ViewHolder {

        ImageView imgMenu;
        TextView tvName, tvPrice;
        ImageButton btnAdd;

        public MenuViewHolder(@NonNull View itemView) {
            super(itemView);

            imgMenu = itemView.findViewById(R.id.ivMenu);
            tvName  = itemView.findViewById(R.id.tvName);
            tvPrice = itemView.findViewById(R.id.tvPrice);
            btnAdd  = itemView.findViewById(R.id.btnAdd);
        }
    }
}
