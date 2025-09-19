package CA3; // Package declaration

import java.util.ArrayList; // Import ArrayList

public class Chef extends Thread { // thread to handle food preparation
	//these are all private final to ensure thread safety and ensure it can't be changed
    private final Object lock; // lock object for synchronisation - makes sure only one thread at a time accesses
    private final Restaurant restaurant; // Reference to the main Restaurant object for the threads output
    private final ArrayList<OrderItem> orders; // Shared list of orders

    public Chef(Object lock, Restaurant restaurant, ArrayList<OrderItem> orders) {
        this.lock = lock; 
        this.restaurant = restaurant; 
        this.orders = orders; 
    }

    public void run() {
        while (true) { // infinite loop ensures that the chef never stops checking for new orders
            synchronized (lock) { // Synchronise on the lock
                try {
                    while (orders.isEmpty()) { // Wait if there are no orders
                        restaurant.appendLog("\nChef waiting for order...");
                        lock.wait(); // Wait for a new order to be added
                    }

                    OrderItem item = orders.remove(0); // Take the first order from the queue
                    restaurant.appendLog("\nChef is preparing meal: " + item.fullDescription());
                    Thread.sleep(4000); // Simulate time to cook (4 seconds)
                    restaurant.appendLog("Chef finished meal: " + item.fullDescription());

                    lock.notify(); // Notify waiter thread that cooking is done
                } catch (InterruptedException e) {
                    e.printStackTrace(); // Print any interruption errors
                }
            }
        }
    }
}
