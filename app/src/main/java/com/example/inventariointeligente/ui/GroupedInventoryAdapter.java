package com.example.inventariointeligente.ui;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.inventariointeligente.R;
import com.example.inventariointeligente.data.Product;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class GroupedInventoryAdapter extends RecyclerView.Adapter<GroupedInventoryAdapter.ViewHolder> {

    private final Map<String, List<Product>> groupedProducts;
    private final List<String> ubicaciones;

    public GroupedInventoryAdapter(List<Product> products) {
        this.groupedProducts = new HashMap<>();
        this.ubicaciones = new ArrayList<>();

        // Agrupar productos por ubicación
        for (Product p : products) {
            String ubicacion = p.getUbicacion() != null ? p.getUbicacion() : "General";
            
            if (!groupedProducts.containsKey(ubicacion)) {
                groupedProducts.put(ubicacion, new ArrayList<>());
                ubicaciones.add(ubicacion);
            }
            
            groupedProducts.get(ubicacion).add(p);
        }
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_location_group, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        String ubicacion = ubicaciones.get(position);
        List<Product> products = groupedProducts.get(ubicacion);

        holder.txtUbicacion.setText(ubicacion);
        holder.txtCantidad.setText(products.size() + " producto(s)");

        // Configurar RecyclerView interno para productos
        ProductAdapter adapter = new ProductAdapter(products);
        holder.recyclerProductos.setLayoutManager(new LinearLayoutManager(holder.itemView.getContext()));
        holder.recyclerProductos.setAdapter(adapter);
    }

    @Override
    public int getItemCount() {
        return ubicaciones.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView txtUbicacion, txtCantidad;
        RecyclerView recyclerProductos;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            txtUbicacion = itemView.findViewById(R.id.txtUbicacion);
            txtCantidad = itemView.findViewById(R.id.txtCantidad);
            recyclerProductos = itemView.findViewById(R.id.recyclerProductos);
        }
    }
}

