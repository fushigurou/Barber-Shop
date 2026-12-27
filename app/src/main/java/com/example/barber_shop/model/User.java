package com.example.barber_shop.model;

import java.io.Serializable;

public class User implements Serializable {
    private int id;
    private String fullName, phone, password;

    public User(String fullName, String phone, String password) {
        this.id = 0;
        this.fullName = fullName;
        this.phone = phone;
        this.password = password;
    }

    public User(int id, String fullName) {
        this.id = id;
        this.fullName = fullName;
        this.phone = null;
        this.password = null;
    }

    public int getId() { return id; }
    public String getFullName() { return fullName; }
    public String getPhone() { return phone; }
    public String getPassword() { return password; }

    public void setId(int id) { this.id = id; }
    public void setFullName(String fullName) { this.fullName = fullName; }
    public void setPhone(String phone) { this.phone = phone; }
    public void setPassword(String password) { this.password = password; }
}
