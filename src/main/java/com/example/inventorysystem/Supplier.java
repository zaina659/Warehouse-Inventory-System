package com.example.inventorysystem;
public class Supplier {
    private final String name;
    private final String contact;
    private final String email;
    private final String address;

    public Supplier(String name, String contact, String email, String address) {
        this.name = name;
        this.contact = contact;
        this.email = email;
        this.address = address;
    }

    public String getName() { return name; }
    public String getContact() { return contact; }
    public String getEmail() { return email; }
    public String getAddress() { return address; }
}

