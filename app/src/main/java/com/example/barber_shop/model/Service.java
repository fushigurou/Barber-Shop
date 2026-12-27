package com.example.barber_shop.model;

import java.io.Serializable;

public class Service implements Serializable {
    private final int id, durationMin;
    private final double price;
    private final String name;

    public Service(int id, String name, double price, int durationMin) {
        this.id = id;
        this.name = name;
        this.price = price;
        this.durationMin = durationMin;
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public double getPrice() { return price; }
    public int getDurationMin() { return durationMin; }

    @Override
    public String toString() {
        return name;
    }
}
