package model;

import java.util.*;

public class Restaurant {
    private final UUID id;
    private final String name;
    private final String address;
    private final List<MenuItem> menu = new ArrayList<>();

    public Restaurant(String name, String address){
        this.id = UUID.randomUUID();
        this.name = name;
        this.address = address;
    }
    public UUID getId(){return id;}
    public String getName(){return name;}
    public String getAddress(){return address;}
    public List<MenuItem> getMenu(){return menu;}
    public void addMenuItem(MenuItem m){ menu.add(m); }

    @Override
    public String toString(){ return name + " - " + address; }
}
