package com.example.playground.util;

import com.example.playground.model.Person;
import com.example.playground.model.Product;
import com.example.playground.model.Order;
import com.example.playground.model.Department;

import java.util.List;

public class DataStore {
    public List<Person> persons;
    public List<Product> products;
    public List<Order> orders;
    public List<Department> departments;

    public List<Person> getPersons() { return persons; }
    public List<Product> getProducts() { return products; }
    public List<Order> getOrders() { return orders; }
    public List<Department> getDepartments() { return departments; }
}
