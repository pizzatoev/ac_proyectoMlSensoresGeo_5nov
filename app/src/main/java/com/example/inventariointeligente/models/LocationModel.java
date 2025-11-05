package com.example.inventariointeligente.models;

public class LocationModel {
    private String name;
    private double latitude;
    private double longitude;

    public LocationModel(String name, double latitude, double longitude) {
        this.name = name;
        this.latitude = latitude;
        this.longitude = longitude;
    }

    public String getName() {
        return name;
    }


    @Override
    public String toString() {
        return name;
    }
}

