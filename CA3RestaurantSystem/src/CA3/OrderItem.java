package CA3;

public class OrderItem {
    private String itemName;
    private String variant; 
    private double price; 
    private int tableNumber; 

    public OrderItem(String itemName, String variant, double price, int tableNumber) {
        this.itemName = itemName; 
        this.variant = variant; 
        this.price = price; 
        this.tableNumber = tableNumber;
    }

    public int getTableNumber() {
        return tableNumber; 
    }

    public String toString() {
        return variant + " " + itemName + " - €" + price; 
    }

    public String fullDescription() {
        return toString() + " (Table " + tableNumber + ")"; 
    }
}

	


