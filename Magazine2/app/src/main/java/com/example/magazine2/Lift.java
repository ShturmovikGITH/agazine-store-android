package com.example.magazine2;

public class Lift {
    private int id;
    private String name;
    private double capacity;
    private String description;

    public Lift(int id, String name, double capacity, String description) {
        this.id = id;
        this.name = name;
        this.capacity = capacity;
        this.description = description;
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public double getCapacity() { return capacity; }
    public String getDescription() { return description; }
}