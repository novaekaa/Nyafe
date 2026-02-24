package com.example.nyafe;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class MenuVerticalAdapter
        extends RecyclerView.Adapter<MenuVerticalAdapter.CategoryViewHolder> {

    private Context context;
    private List<MenuCategory> categories;
    private MenuHorizontalAdapter.OnAddClickListener addClickListener;

    public MenuVerticalAdapter(
            Context context,
            List<MenuCategory> categories,
            MenuHorizontalAdapter.OnAddClickListener listener
    ) {
        this.context = context;
        this.categories = categories;
        this.addClickListener = listener;
    }

    @NonNull
    @Override
    public CategoryViewHolder onCreateViewHolder(
            @NonNull ViewGroup parent,
            int viewType
    ) {
        View view = LayoutInflater.from(context)
                .inflate(R.layout.item_category_vertical, parent, false);
        return new CategoryViewHolder(view);
    }

    @Override
    public void onBindViewHolder(
            @NonNull CategoryViewHolder holder,
            int position
    ) {
        MenuCategory category = categories.get(position);

        holder.tvCategory.setText(category.getName());

        MenuHorizontalAdapter adapter =
                new MenuHorizontalAdapter(
                        context,
                        category.getMenuItems(),
                        addClickListener
                );

        holder.rvMenuHorizontal.setLayoutManager(
                new LinearLayoutManager(
                        context,
                        LinearLayoutManager.HORIZONTAL,
                        false
                )
        );

        holder.rvMenuHorizontal.setAdapter(adapter);
    }

    @Override
    public int getItemCount() {
        return categories.size();
    }

    static class CategoryViewHolder extends RecyclerView.ViewHolder {
        TextView tvCategory;
        RecyclerView rvMenuHorizontal;

        public CategoryViewHolder(@NonNull View itemView) {
            super(itemView);
            tvCategory = itemView.findViewById(R.id.tvCategoryTitle);
            rvMenuHorizontal = itemView.findViewById(R.id.rvMenuHorizontal);
        }
    }
}
