package com.example.magazine2;

public class Order {
    private int id;
    private String date, statusName, details;

    public Order(int id, String date, String statusName, String details) {
        this.id = id;
        this.date = date;
        this.statusName = statusName;
        this.details = details;
    }

    public int getId() { return id; }
    public String getDate() { return date; }
    public String getStatusName() { return statusName; }
    public String getDetails() { return details; }
}