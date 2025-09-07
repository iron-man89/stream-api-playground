package com.example.playground.model;

public class Person {
    private int id;
    private String name;
    private int age;
    private String gender;
    private int departmentId;

    public Person() {}
    public Person(int id, String name, int age, String gender, int departmentId) {
        this.id = id;
        this.name = name;
        this.age = age;
        this.gender = gender;
        this.departmentId = departmentId;
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public int getAge() { return age; }
    public String getGender() { return gender; }
    public int getDepartmentId() { return departmentId; }

    @Override
    public String toString() {
        return name + "(" + age + ")";
    }
}
