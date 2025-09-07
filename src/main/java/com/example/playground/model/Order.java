package com.example.playground.model;

import java.time.LocalDate;
import java.util.List;

public class Order {
    private int id;
    private int personId;
    private java.util.List<Integer> productIds;
    private java.time.LocalDate orderDate;
    private double totalAmount;

    public Order() {}
    public Order(int id, int personId, java.util.List<Integer> productIds, java.time.LocalDate orderDate, double totalAmount) {
        this.id = id;
        this.personId = personId;
        this.productIds = productIds;
        this.orderDate = orderDate;
        this.totalAmount = totalAmount;
    }

    public int getId() { return id; }
    public int getPersonId() { return personId; }
    public java.util.List<Integer> getProductIds() { return productIds; }
    public java.time.LocalDate getOrderDate() { return orderDate; }
    public double getTotalAmount() { return totalAmount; }

    @Override
    public String toString() {
        return "Order#" + id + "($" + totalAmount + ")";
    }
}
