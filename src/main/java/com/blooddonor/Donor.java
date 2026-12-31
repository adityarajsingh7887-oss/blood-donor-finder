package com.blooddonor;

/**
 * JavaBean model representing a row from the `donors` table.
 */
public class Donor {

    private final int id;
    private final String name;
    private final String bloodGroup;
    private final int age;
    private final String city;
    private final String phone;
    private final boolean available;

    public Donor(int id, String name, String bloodGroup, int age,
                 String city, String phone, boolean available) {
        this.id = id;
        this.name = name;
        this.bloodGroup = bloodGroup;
        this.age = age;
        this.city = city;
        this.phone = phone;
        this.available = available;
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getBloodGroup() {
        return bloodGroup;
    }

    public int getAge() {
        return age;
    }

    public String getCity() {
        return city;
    }

    public String getPhone() {
        return phone;
    }

    public boolean isAvailable() {
        return available;
    }
}
