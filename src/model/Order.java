package model;

import java.util.*;

public class Order {
    private final UUID id;
    private final UUID userId;
    private final UUID restaurantId;
    private final List<OrderItem> items = new ArrayList<>();
    private boolean delivered = false;

    public Order(UUID userId, UUID restaurantId){
        this.id = UUID.randomUUID();
        this.userId = userId;
        this.restaurantId = restaurantId;
    }

    public UUID getId(){return id;}
    public UUID getUserId(){return userId;}
    public UUID getRestaurantId(){return restaurantId;}
    public List<OrderItem> getItems(){return items;}
    public boolean isDelivered(){return delivered;}
    public void markDelivered(){ delivered = true; }

    public void addItem(MenuItem item, int qty){ items.add(new OrderItem(item, qty)); }
    public double getTotal(){ return items.stream().mapToDouble(OrderItem::subtotal).sum(); }

    @Override
    public String toString(){
        StringBuilder sb = new StringBuilder();
        sb.append("Pedido ").append(id).append(" - ").append(delivered? "ENTREGUE":"EM ROTA").append("\n");
        for(OrderItem it : items) sb.append("  ").append(it).append("\n");
        sb.append("Total: R$ ").append(String.format("%.2f", getTotal()));
        return sb.toString();
    }

    public static class OrderItem {
        private final MenuItem item;
        private final int qty;
        public OrderItem(MenuItem item, int qty){ this.item = item; this.qty = qty; }
        public double subtotal(){ return item.getPrice() * qty; }
        @Override public String toString(){ return item.getName() + " x" + qty + " = R$ " + String.format("%.2f", subtotal()); }
    }
}
