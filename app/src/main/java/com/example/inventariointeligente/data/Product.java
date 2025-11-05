package com.example.inventariointeligente.data;

public class Product {
    private String name;
    private double quantity;
    private String unit;
    private double unitPrice;
    private double totalPrice;
    private String ubicacion;

    public Product(String name, double quantity, String unit, double unitPrice, double totalPrice) {
        this.name = name;
        this.quantity = quantity;
        this.unit = unit;
        this.unitPrice = unitPrice;
        this.totalPrice = totalPrice;
        this.ubicacion = "General";
    }

    public Product(String name, double quantity, String unit, double unitPrice, double totalPrice, String ubicacion) {
        this.name = name;
        this.quantity = quantity;
        this.unit = unit;
        this.unitPrice = unitPrice;
        this.totalPrice = totalPrice;
        this.ubicacion = ubicacion != null ? ubicacion : "General";
    }

    public String getName() { return name; }
    public double getQuantity() { return quantity; }
    public String getUnit() { return unit; }
    public double getUnitPrice() { return unitPrice; }
    public double getTotalPrice() { return totalPrice; }
    public String getUbicacion() { return ubicacion; }
    public void setUbicacion(String ubicacion) { this.ubicacion = ubicacion != null ? ubicacion : "General"; }

}

