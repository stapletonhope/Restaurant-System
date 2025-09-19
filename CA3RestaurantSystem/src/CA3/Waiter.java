package CA3;

import java.util.ArrayList; 

public class Waiter extends Thread { // thread to handle placing and receiving orders
    private final Object lock; // lock object for synchronisation
    private final Restaurant restaurant; // Reference to Restaurant for output
    private final ArrayList<OrderItem> orders; // Shared list of orders

    public Waiter(Object lock, Restaurant restaurant, ArrayList<OrderItem> orders) {
        this.lock = lock; 
        this.restaurant = restaurant; 
        this.orders = orders; 
    }

    public void placeOrder(OrderItem item) {
        synchronized (lock) { // Synchronise on the lock to safely change the orders list
            orders.add(item); // Add the order to the list
            restaurant.appendLog("Waiter placed order: " + item.fullDescription());
            lock.notify(); // Notify the chef thread that a new order is available
        }
    }

    public void run() {
        while (true) { // again infinite loop to keep the waiter running
            synchronized (lock) { // Lock to wait for chef to finish
                try {
                    while (!orders.isEmpty()) { // Wait while there are still unprepared items
                        restaurant.appendLog("Waiter waiting for chef to finish...");
                        lock.wait(); // Wait until notified by chef
                        restaurant.appendLog("Waiter received meal for table " + orders.get(0).getTableNumber());
                    }
                } catch (InterruptedException e) {
                    e.printStackTrace(); // Handle interruption
                }
            }
        }
    }
}
