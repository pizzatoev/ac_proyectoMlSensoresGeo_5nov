package com.example.inventariointeligente.data;

import com.example.inventariointeligente.models.LocationModel;
import java.util.ArrayList;
import java.util.List;

public class LocationData {
    private static final List<LocationModel> locations = new ArrayList<>();

    public static void add(LocationModel location) {
        locations.add(location);
    }

    public static List<LocationModel> getAll() {
        return locations;
    }

    public static void clear() {
        locations.clear();
    }
}

