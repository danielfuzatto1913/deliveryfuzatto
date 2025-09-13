package service;

import model.*;

import java.util.*;
import java.util.stream.Collectors;

public class DeliveryService {
    private final List<User> users = new ArrayList<>();
    private final List<Restaurant> restaurants = new ArrayList<>();
    private final List<Order> orders = new ArrayList<>();

    public DeliveryService(){
        seedSample();
    }

    private void seedSample(){
        Restaurant r1 = new Restaurant("Pizzaria Boa Massa", "Av. Central, 100");
        r1.addMenuItem(new MenuItem("Margherita", 30.0));
        r1.addMenuItem(new MenuItem("Calabresa", 35.0));
        restaurants.add(r1);

        Restaurant r2 = new Restaurant("Hamburgueria XPTO", "Rua das Flores, 200");
        r2.addMenuItem(new MenuItem("X-Burguer", 22.0));
        r2.addMenuItem(new MenuItem("Batata Frita", 12.0));
        restaurants.add(r2);
    }

    public User registerUser(String name, String email, String phone, String city, String address){
        User u = new User(name, email, phone, city, address);
        users.add(u);
        return u;
    }

    public List<Restaurant> getRestaurants(){ return restaurants; }

    public Order createOrder(UUID userId, UUID restaurantId){
        Order o = new Order(userId, restaurantId);
        orders.add(o);
        return o;
    }

    public Optional<Restaurant> findRestaurant(UUID id){ return restaurants.stream().filter(r -> r.getId().equals(id)).findFirst(); }

    public List<Order> getOrdersByUser(UUID userId){ return orders.stream().filter(o -> o.getUserId().equals(userId)).collect(Collectors.toList()); }

    public void markAsDelivered(UUID orderId){
        orders.stream().filter(o -> o.getId().equals(orderId)).findFirst().ifPresent(Order::markDelivered);
    }
}
