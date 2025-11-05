package com.example.inventariointeligente;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.example.inventariointeligente.data.LocationData;
import com.example.inventariointeligente.models.LocationModel;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.BitmapDescriptorFactory;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.Marker;
import com.google.android.gms.maps.model.MarkerOptions;

public class LocacionActivity extends AppCompatActivity implements OnMapReadyCallback {

    private GoogleMap myMap;
    private Marker currentMarker;
    private LatLng selectedLocation;
    private EditText txtNombreSucursal;
    private Button btnGuardarSucursal;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_location);

        txtNombreSucursal = findViewById(R.id.txtNombreSucursal);
        btnGuardarSucursal = findViewById(R.id.btnGuardarSucursal);

        SupportMapFragment mapFragment = (SupportMapFragment) getSupportFragmentManager()
                .findFragmentById(R.id.map);
        if (mapFragment != null) {
            mapFragment.getMapAsync(this);
        }

        btnGuardarSucursal.setOnClickListener(v -> guardarSucursal());
    }

    @Override
    public void onMapReady(@NonNull GoogleMap googleMap) {
        myMap = googleMap;

        // Ubicación por defecto (Santa Cruz, Bolivia)
        LatLng santaCruz = new LatLng(-17.8146, -63.1561);
        myMap.moveCamera(CameraUpdateFactory.newLatLngZoom(santaCruz, 12f));

        // Configurar listener para cuando el usuario mantiene presionado
        myMap.setOnMapLongClickListener(latLng -> {
            selectedLocation = latLng;

            // Eliminar marcador anterior si existe
            if (currentMarker != null) {
                currentMarker.remove();
            }

            // Agregar nuevo marcador
            MarkerOptions markerOptions = new MarkerOptions()
                    .position(latLng)
                    .title("Nueva Sucursal")
                    .icon(BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_BLUE));

            currentMarker = myMap.addMarker(markerOptions);

            Toast.makeText(this, "Ubicación seleccionada", Toast.LENGTH_SHORT).show();
        });
    }

    private void guardarSucursal() {
        String nombre = txtNombreSucursal.getText().toString().trim();

        if (nombre.isEmpty()) {
            Toast.makeText(this, "Ingrese un nombre para la sucursal", Toast.LENGTH_SHORT).show();
            return;
        }

        if (selectedLocation == null) {
            Toast.makeText(this, "Seleccione una ubicación en el mapa (mantenga presionado)", Toast.LENGTH_SHORT).show();
            return;
        }

        // Crear y guardar la ubicación
        LocationModel location = new LocationModel(
                nombre,
                selectedLocation.latitude,
                selectedLocation.longitude
        );

        LocationData.add(location);

        Toast.makeText(this, "Sucursal registrada", Toast.LENGTH_SHORT).show();
        finish(); // Cerrar la Activity
    }
}

