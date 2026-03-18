package com.example.trust_track;

public class User {

    public String name, email, phone;

    // Empty constructor (IMPORTANT)
    public User(){}

    public User(String name, String email, String phone){
        this.name = name;
        this.email = email;
        this.phone = phone;
    }
}