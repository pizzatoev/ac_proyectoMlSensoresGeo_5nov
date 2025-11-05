package com.example.inventariointeligente.ui.dialogs;

import android.app.AlertDialog;
import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.inventariointeligente.R;
import com.example.inventariointeligente.data.InventoryData;
import com.example.inventariointeligente.data.LocationData;
import com.example.inventariointeligente.data.Product;
import com.example.inventariointeligente.models.LocationModel;
import com.example.inventariointeligente.ui.DetectedProductAdapter;

import java.util.ArrayList;
import java.util.List;

public class ProductFormDialog {

    public interface OnProductsSavedListener {
        void onSaved();
    }

    // Método para múltiples productos
    public static void showMultiple(Context context, List<Product> products, OnProductsSavedListener listener) {
        if (products == null || products.isEmpty()) {
            Toast.makeText(context, "No se detectaron productos", Toast.LENGTH_SHORT).show();
            return;
        }

        // Siempre mostrar lista (incluso con un solo producto)
        View view = LayoutInflater.from(context).inflate(R.layout.dialog_product_form, null);
        
        LinearLayout containerList = view.findViewById(R.id.containerProductList);
        LinearLayout containerForm = view.findViewById(R.id.containerEditForm);
        LinearLayout containerSingle = view.findViewById(R.id.containerSingleForm);
        
        RecyclerView recyclerProducts = view.findViewById(R.id.recyclerDetectedProducts);
        TextView txtEmpty = view.findViewById(R.id.txtEmptyMessage);
        Button btnConfirmAll = view.findViewById(R.id.btnConfirmAll);
        
        // Ocultar formularios simples
        containerForm.setVisibility(View.GONE);
        containerSingle.setVisibility(View.GONE);
        containerList.setVisibility(View.VISIBLE);

        // Crear copia mutable de la lista
        List<Product> productsList = new ArrayList<>(products);
        
        DetectedProductAdapter adapter = new DetectedProductAdapter(productsList);
        recyclerProducts.setLayoutManager(new LinearLayoutManager(context));
        recyclerProducts.setAdapter(adapter);
        
        updateEmptyMessage(txtEmpty, recyclerProducts, productsList.size());

        AlertDialog dialog = new AlertDialog.Builder(context)
                .setView(view)
                .setCancelable(true)
                .create();

        // Editar producto
        adapter.setOnEditClickListener((position, product) -> {
            showEditForm(context, view, productsList, position, adapter, txtEmpty, recyclerProducts);
        });

        // Eliminar producto
        adapter.setOnDeleteClickListener(position -> {
            productsList.remove(position);
            adapter.notifyItemRemoved(position);
            adapter.notifyItemRangeChanged(position, productsList.size());
            updateEmptyMessage(txtEmpty, recyclerProducts, productsList.size());
            
            if (productsList.isEmpty()) {
                Toast.makeText(context, "No hay productos para guardar", Toast.LENGTH_SHORT).show();
            }
        });

        // Confirmar todos
        btnConfirmAll.setOnClickListener(v -> {
            if (productsList.isEmpty()) {
                Toast.makeText(context, "No hay productos para guardar", Toast.LENGTH_SHORT).show();
                return;
            }

            for (Product p : productsList) {
                // Asegurar que tenga ubicación
                if (p.getUbicacion() == null || p.getUbicacion().isEmpty()) {
                    p.setUbicacion("General");
                }
                InventoryData.add(p);
            }

            Toast.makeText(context, productsList.size() + " producto(s) agregado(s) al inventario", Toast.LENGTH_SHORT).show();
            dialog.dismiss();
            if (listener != null) listener.onSaved();
        });

        dialog.show();
    }

    private static void showEditForm(Context context, View rootView, List<Product> productsList, 
                                     int position, DetectedProductAdapter adapter, 
                                     TextView txtEmpty, RecyclerView recycler) {
        LinearLayout containerList = rootView.findViewById(R.id.containerProductList);
        LinearLayout containerForm = rootView.findViewById(R.id.containerEditForm);
        
        containerList.setVisibility(View.GONE);
        containerForm.setVisibility(View.VISIBLE);

        Product product = productsList.get(position);
        
        EditText edtName = rootView.findViewById(R.id.edtName);
        EditText edtQuantity = rootView.findViewById(R.id.edtQuantity);
        EditText edtUnit = rootView.findViewById(R.id.edtUnit);
        EditText edtUnitPrice = rootView.findViewById(R.id.edtUnitPrice);
        EditText edtTotalPrice = rootView.findViewById(R.id.edtTotalPrice);
        Spinner spnUbicacion = rootView.findViewById(R.id.spnUbicacion);
        
        Button btnCancel = rootView.findViewById(R.id.btnCancelEdit);
        Button btnSave = rootView.findViewById(R.id.btnConfirmEdit);

        // Cargar ubicaciones en el Spinner
        cargarUbicacionesEnSpinner(context, spnUbicacion, product.getUbicacion());

        // Llenar campos
        edtName.setText(product.getName());
        edtQuantity.setText(String.format("%.2f", product.getQuantity()));
        edtUnit.setText(product.getUnit() != null ? product.getUnit() : "");
        edtUnitPrice.setText(String.format("%.2f", product.getUnitPrice()));
        edtTotalPrice.setText(String.format("%.2f", product.getTotalPrice()));

        btnCancel.setOnClickListener(v -> {
            containerForm.setVisibility(View.GONE);
            containerList.setVisibility(View.VISIBLE);
        });

        btnSave.setOnClickListener(v -> {
            try {
                String n = edtName.getText().toString().trim();
                double q = edtQuantity.getText().toString().isEmpty() ? 0 : Double.parseDouble(edtQuantity.getText().toString());
                String u = edtUnit.getText().toString().trim();
                double up = edtUnitPrice.getText().toString().isEmpty() ? 0 : Double.parseDouble(edtUnitPrice.getText().toString());
                double tp = edtTotalPrice.getText().toString().isEmpty() ? 0 : Double.parseDouble(edtTotalPrice.getText().toString());

                if (n.isEmpty()) {
                    Toast.makeText(context, "Ingrese un nombre", Toast.LENGTH_SHORT).show();
                    return;
                }

                // Calcular valores faltantes
                if (up == 0 && q > 0 && tp > 0) up = tp / q;
                if (tp == 0 && q > 0 && up > 0) tp = q * up;

                // Obtener ubicación seleccionada
                String ubicacion = "General";
                if (spnUbicacion.getSelectedItem() != null) {
                    ubicacion = spnUbicacion.getSelectedItem().toString();
                }

                // Actualizar producto en la lista
                productsList.set(position, new Product(n, q, u, up, tp, ubicacion));
                
                // Actualizar adapter
                adapter.notifyItemChanged(position);
                
                // Volver a la lista
                containerForm.setVisibility(View.GONE);
                containerList.setVisibility(View.VISIBLE);
                
                Toast.makeText(context, "Producto actualizado", Toast.LENGTH_SHORT).show();

            } catch (Exception e) {
                Toast.makeText(context, "Error al guardar: " + e.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private static void updateEmptyMessage(TextView txtEmpty, RecyclerView recycler, int count) {
        if (count == 0) {
            txtEmpty.setVisibility(View.VISIBLE);
            recycler.setVisibility(View.GONE);
        } else {
            txtEmpty.setVisibility(View.GONE);
            recycler.setVisibility(View.VISIBLE);
        }
    }

    // Método para un solo producto (compatibilidad hacia atrás)
    public static void show(Context context, String name, String quantity, String unit, String unitPrice, String totalPrice, OnProductsSavedListener listener) {
        View view = LayoutInflater.from(context).inflate(R.layout.dialog_product_form, null);

        LinearLayout containerList = view.findViewById(R.id.containerProductList);
        LinearLayout containerForm = view.findViewById(R.id.containerEditForm);
        LinearLayout containerSingle = view.findViewById(R.id.containerSingleForm);

        // Ocultar lista y formulario de edición
        containerList.setVisibility(View.GONE);
        containerForm.setVisibility(View.GONE);
        containerSingle.setVisibility(View.VISIBLE);

        EditText edtName = view.findViewById(R.id.edtSingleName);
        EditText edtQuantity = view.findViewById(R.id.edtSingleQuantity);
        EditText edtUnit = view.findViewById(R.id.edtSingleUnit);
        EditText edtUnitPrice = view.findViewById(R.id.edtSingleUnitPrice);
        EditText edtTotalPrice = view.findViewById(R.id.edtSingleTotalPrice);
        Spinner spnUbicacion = view.findViewById(R.id.spnSingleUbicacion);
        Button btnConfirm = view.findViewById(R.id.btnConfirmSingle);

        // Cargar ubicaciones en el Spinner
        cargarUbicacionesEnSpinner(context, spnUbicacion, "General");

        // Rellenar campos
        edtName.setText(name);
        edtQuantity.setText(quantity);
        edtUnit.setText(unit);
        edtUnitPrice.setText(unitPrice);
        edtTotalPrice.setText(totalPrice);

        AlertDialog dialog = new AlertDialog.Builder(context)
                .setView(view)
                .setCancelable(true)
                .create();

        btnConfirm.setOnClickListener(v -> {
            try {
                String n = edtName.getText().toString().trim();
                double q = edtQuantity.getText().toString().isEmpty() ? 0 : Double.parseDouble(edtQuantity.getText().toString());
                String u = edtUnit.getText().toString().trim();
                double up = edtUnitPrice.getText().toString().isEmpty() ? 0 : Double.parseDouble(edtUnitPrice.getText().toString());
                double tp = edtTotalPrice.getText().toString().isEmpty() ? 0 : Double.parseDouble(edtTotalPrice.getText().toString());

                if (n.isEmpty()) {
                    Toast.makeText(context, "Ingrese un nombre", Toast.LENGTH_SHORT).show();
                    return;
                }

                // Calcular precio faltante si corresponde
                if (up == 0 && q > 0 && tp > 0) up = tp / q;
                if (tp == 0 && q > 0 && up > 0) tp = q * up;

                // Obtener ubicación seleccionada
                String ubicacion = "General";
                if (spnUbicacion.getSelectedItem() != null) {
                    ubicacion = spnUbicacion.getSelectedItem().toString();
                }

                InventoryData.add(new Product(n, q, u, up, tp, ubicacion));

                Toast.makeText(context, "Producto agregado al inventario", Toast.LENGTH_SHORT).show();
                dialog.dismiss();
                if (listener != null) listener.onSaved();

            } catch (Exception e) {
                Toast.makeText(context, "Error al guardar: " + e.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });

        dialog.show();
    }

    private static void cargarUbicacionesEnSpinner(Context context, Spinner spinner, String ubicacionSeleccionada) {
        List<String> ubicaciones = new ArrayList<>();
        ubicaciones.add("General"); // Opción por defecto
        
        // Agregar ubicaciones guardadas
        for (LocationModel loc : LocationData.getAll()) {
            ubicaciones.add(loc.getName());
        }
        
        ArrayAdapter<String> adapter = new ArrayAdapter<>(context, 
                android.R.layout.simple_spinner_item, ubicaciones);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinner.setAdapter(adapter);
        
        // Seleccionar la ubicación indicada
        int posicion = 0;
        for (int i = 0; i < ubicaciones.size(); i++) {
            if (ubicaciones.get(i).equals(ubicacionSeleccionada)) {
                posicion = i;
                break;
            }
        }
        spinner.setSelection(posicion);
    }
}
