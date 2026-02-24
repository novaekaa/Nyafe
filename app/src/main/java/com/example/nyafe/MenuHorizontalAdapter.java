package com.example.nyafe;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;

public class MenuHorizontalAdapter
        extends RecyclerView.Adapter<MenuHorizontalAdapter.MenuViewHolder> {

    private Context context;
    private List<MenuItem> menuList;
    private OnAddClickListener addClickListener;

    public interface OnAddClickListener {
        void onAddClick(MenuItem item);
    }

    public MenuHorizontalAdapter(
            Context context,
            List<MenuItem> menuList,
            OnAddClickListener listener
    ) {
        this.context = context;
        this.menuList = menuList;
        this.addClickListener = listener;
    }

    @NonNull
    @Override
    public MenuViewHolder onCreateViewHolder(
            @NonNull ViewGroup parent,
            int viewType
    ) {
        View view = LayoutInflater.from(context)
                .inflate(R.layout.item_menu_horizontal, parent, false);
        return new MenuViewHolder(view);
    }

    @Override
    public void onBindViewHolder(
            @NonNull MenuViewHolder holder,
            int position
    ) {
        if (menuList == null || menuList.isEmpty()) return;

        // ❌ HAPUS looping
        MenuItem item = menuList.get(position);

        holder.tvName.setText(item.getName());

        NumberFormat formatter =
                NumberFormat.getInstance(new Locale("id", "ID"));
        holder.tvPrice.setText("Rp " + formatter.format(item.getPrice()));

        holder.ivMenu.setImageResource(item.getImageRes());

        holder.btnAdd.setOnClickListener(v -> {
            if (addClickListener != null) {
                addClickListener.onAddClick(item);
            }
            Toast.makeText(
                    context,
                    item.getName() + " ditambahkan ke keranjang",
                    Toast.LENGTH_SHORT
            ).show();
        });
    }

    @Override
    public int getItemCount() {
        return menuList == null ? 0 : menuList.size();
    }

    static class MenuViewHolder extends RecyclerView.ViewHolder {
        ImageView ivMenu;
        TextView tvName, tvPrice;
        ImageButton btnAdd;

        public MenuViewHolder(@NonNull View itemView) {
            super(itemView);
            ivMenu = itemView.findViewById(R.id.ivMenu);
            tvName = itemView.findViewById(R.id.tvName);
            tvPrice = itemView.findViewById(R.id.tvPrice);
            btnAdd = itemView.findViewById(R.id.btnAdd);
        }
    }
}
