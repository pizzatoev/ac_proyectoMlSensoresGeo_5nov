package com.example.inventariointeligente.ui;

import android.view.LayoutInflater;

import android.view.View;

import android.view.ViewGroup;

import android.widget.TextView;

import androidx.annotation.NonNull;

import androidx.recyclerview.widget.RecyclerView;

import com.example.inventariointeligente.R;

import com.example.inventariointeligente.data.Product;

import java.util.List;

public class ProductAdapter extends RecyclerView.Adapter<ProductAdapter.ViewHolder> {
    private final List<Product> items;
    public ProductAdapter(List<Product> items) {
        this.items = items;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_product, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Product p = items.get(position);
        holder.txtName.setText(p.getName());
        holder.txtQuantity.setText(String.format("%.2f", p.getQuantity()));
        String unit = p.getUnit();
        if (unit == null || unit.isEmpty()) {
            unit = "u";
        }
        holder.txtUnit.setText(unit);
        holder.txtUnitPrice.setText(String.format("Bs. %.2f", p.getUnitPrice()));
        holder.txtPrice.setText(String.format("Bs. %.2f", p.getTotalPrice()));
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView txtName, txtQuantity, txtUnit, txtUnitPrice, txtPrice;
        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            txtName = itemView.findViewById(R.id.txtName);
            txtQuantity = itemView.findViewById(R.id.txtQuantity);
            txtUnit = itemView.findViewById(R.id.txtUnit);
            txtUnitPrice = itemView.findViewById(R.id.txtUnitPrice);
            txtPrice = itemView.findViewById(R.id.txtPrice);
        }
    }
}
