package com.example.inventariointeligente.data;

import java.util.ArrayList;
import java.util.List;

public class InventoryData {
    private static final List<Product> items = new ArrayList<>();
    public static void add(Product p) {
        items.add(p);
    }

    public static List<Product> getAll() {
        return items;
    }

    public static void clear() {
        items.clear();
    }
}

