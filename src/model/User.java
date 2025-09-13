package model;

import java.util.UUID;

public class User {
    private final UUID id;
    private String name;
    private String email;
    private String phone;
    private String city;
    private String address;

    public User(String name, String email, String phone, String city, String address) {
        this.id = UUID.randomUUID();
        this.name = name;
        this.email = email;
        this.phone = phone;
        this.city = city;
        this.address = address;
    }

    public UUID getId() { return id; }
    public String getName() { return name; }
    public String getEmail() { return email; }
    public String getPhone() { return phone; }
    public String getCity() { return city; }
    public String getAddress() { return address; }

    @Override
    public String toString() {
        return String.format("%s (%s) - %s - %s", name, email, phone, city);
    }
}
