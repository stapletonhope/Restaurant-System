package CA3; 

import javax.swing.*; 
import java.awt.*; 
import java.awt.event.*;
import java.util.ArrayList; 

public class Restaurant {
    // GUI components
    private JFrame frame; // Main window frame
    private JPanel mainPanel; // Panel with different screens (card layout)
    private CardLayout cardLayout; // Manages switching between panels

    private JPanel mainMenuPanel; // Panel for main menu
    private JPanel itemDetailPanel; // Panel for showing item details

    private JLabel detailTitle; // Label for detail panel title
    private JPanel variantPanel; // Panel for buttons
    private JButton backButton; // Button to go back to menu

    private JTextArea threadOutputArea; // Text area for thread output
    private JComboBox<Integer> tableSelector; // Drop down for table selection

    private ArrayList<FoodCategory> foodCategories; // List of all food categories
    private final Object lock = new Object(); // Lock for thread synchronization
    private Chef chef; // Chef thread
    private Waiter waiter; // Waiter thread
    private ArrayList<OrderItem> currentOrderList; // List of currently selected orders
    private ArrayList<OrderItem> sharedOrders = new ArrayList<OrderItem>(); // Shared list accessed by threads

    private boolean chefStarted = false; // Flags to ensure threads start only once
    private boolean waiterStarted = false;

    public static void main(String[] args) {
        SwingUtilities.invokeLater(new Runnable() {
            public void run() {
                new Restaurant().createAndShowGUI(); // Start GUI
            }
        });
    }

    public void createAndShowGUI() {
        // Setup the main frame
        frame = new JFrame("Restaurant Ordering System");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(900, 600);

        // Setup card layout for switching the screen 
        cardLayout = new CardLayout();
        mainPanel = new JPanel(cardLayout);
        currentOrderList = new ArrayList<OrderItem>();

        // Initialize components
        setupFoodCategories(); // Set up menu categories
        createMainMenuPanel(); // Build main screen
        createItemDetailPanel(); // Build detail screen

        // Create chef and waiter threads with shared order list
        chef = new Chef(lock, this, sharedOrders);
        waiter = new Waiter(lock, this, sharedOrders);

        // Setup text area for the thread output to display
        threadOutputArea = new JTextArea(10, 80);
        threadOutputArea.setEditable(false);
        JScrollPane scrollPane = new JScrollPane(threadOutputArea);

        // Add main content and output area to the frame
        frame.add(mainPanel, BorderLayout.CENTER);
        frame.add(scrollPane, BorderLayout.SOUTH);
        frame.setVisible(true);
    }

    private void setupFoodCategories() {
        foodCategories = new ArrayList<FoodCategory>(); // Initialize list

        // Create burger category
        ArrayList<FoodItem> burgers = new ArrayList<FoodItem>();
        burgers.add(new FoodItem("Cheeseburger", "images/cheeseBurger.jpg", 8.00));
        burgers.add(new FoodItem("Hotdog", "images/hotdog.jpg", 7.50));
        burgers.add(new FoodItem("Chicken Burger", "images/chickenBurger.jpg", 7.80));
        foodCategories.add(new FoodCategory("Burgers", burgers, "images/burgers.jpg"));

        // Create sides category
        ArrayList<FoodItem> sides = new ArrayList<FoodItem>();
        sides.add(new FoodItem("Fries", "images/chips.jpg", 2.50));
        sides.add(new FoodItem("Onion Rings", "images/onionRings.jpg", 3.00));
        foodCategories.add(new FoodCategory("Sides", sides, "images/sides.jpg"));

        // Create drinks category
        ArrayList<FoodItem> drinks = new ArrayList<FoodItem>();
        drinks.add(new FoodItem("Coke", "images/coke.jpg", 1.80));
        drinks.add(new FoodItem("Water", "images/waterbottle.jpg", 2.20));
        foodCategories.add(new FoodCategory("Drinks", drinks, "images/drinks.jpeg"));

        // Create desserts category
        ArrayList<FoodItem> desserts = new ArrayList<FoodItem>();
        desserts.add(new FoodItem("Ice Cream", "images/iceCreamSundae.jpg", 2.50));
        desserts.add(new FoodItem("Apple Pie", "images/applePie.jpg", 3.00));
        foodCategories.add(new FoodCategory("Desserts", desserts, "images/desserts.jpeg"));
    }

    private void createMainMenuPanel() {
        mainMenuPanel = new JPanel(new BorderLayout()); // Main panel for menu

        // Top: Table selector
        JPanel topPanel = new JPanel(new FlowLayout());
        topPanel.add(new JLabel("Select Table:"));
        tableSelector = new JComboBox<Integer>();
        for (int i = 1; i <= 10; i++) {
            tableSelector.addItem(Integer.valueOf(i));
        }
        topPanel.add(tableSelector);
        mainMenuPanel.add(topPanel, BorderLayout.NORTH);

        // Title
        JLabel title = new JLabel("Menu Categories", JLabel.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 24));
        mainMenuPanel.add(title, BorderLayout.CENTER);

        // Category buttons
        JPanel categoryPanel = new JPanel(new GridLayout(2, 2, 10, 10));
        for (int i = 0; i < foodCategories.size(); i++) {
            final FoodCategory category = foodCategories.get(i);

            // Scale image so buttons don't shift in the layout
            ImageIcon originalIcon = new ImageIcon(category.getImagePath());
            Image scaledImage = originalIcon.getImage().getScaledInstance(120, 80, Image.SCALE_SMOOTH);
            ImageIcon scaledIcon = new ImageIcon(scaledImage);

            // Button for each category
            JButton categoryButton = new JButton(category.getName(), scaledIcon);
            categoryButton.setVerticalTextPosition(SwingConstants.BOTTOM);
            categoryButton.setHorizontalTextPosition(SwingConstants.CENTER);
            categoryButton.setFont(new Font("Arial", Font.PLAIN, 18));
            categoryButton.addActionListener(new ActionListener() {
                public void actionPerformed(ActionEvent e) {
                    updateItemDetailPanel(category); // Show items for selected category
                }
            });
            categoryPanel.add(categoryButton);
        }

        // Scroll pane in case categories overflow
        JScrollPane scrollPane = new JScrollPane(categoryPanel);
        mainMenuPanel.add(scrollPane, BorderLayout.CENTER);

        // Bottom: Place order button
        JPanel buttonPanel = new JPanel(new GridLayout(1, 2));
        JButton placeAllButton = new JButton("Order All");
        placeAllButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                if (!currentOrderList.isEmpty()) {
                    clearOutput(); // Clear old output

                    // Start threads if not started
                    if (!waiterStarted) {
                        waiter.start();
                        waiterStarted = true;
                    }
                    if (!chefStarted) {
                        chef.start();
                        chefStarted = true;
                    }

                    // Place each order
                    for (int i = 0; i < currentOrderList.size(); i++) {
                        waiter.placeOrder(currentOrderList.get(i));
                    }
                    currentOrderList.clear(); // Clear list after ordering
                } else {
                    appendLog("No items selected."); // Warn if list is empty
                }
            }
        });
        buttonPanel.add(placeAllButton);
        mainMenuPanel.add(buttonPanel, BorderLayout.SOUTH);

        mainPanel.add(mainMenuPanel, "MainMenu"); // Add to card layout
    }

    private void createItemDetailPanel() {
        itemDetailPanel = new JPanel(new BorderLayout());

        detailTitle = new JLabel("", JLabel.CENTER);
        detailTitle.setFont(new Font("Arial", Font.BOLD, 20));
        itemDetailPanel.add(detailTitle, BorderLayout.NORTH);

        variantPanel = new JPanel(new GridLayout(0, 2, 20, 20));
        itemDetailPanel.add(variantPanel, BorderLayout.CENTER);

        // Back button to return to main menu
        backButton = new JButton("Back");
        backButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                cardLayout.show(mainPanel, "MainMenu");
            }
        });
        itemDetailPanel.add(backButton, BorderLayout.SOUTH);

        mainPanel.add(itemDetailPanel, "ItemDetail");
    }

    private void updateItemDetailPanel(FoodCategory category) {
        detailTitle.setText(category.getName()); // Set title
        variantPanel.removeAll(); // Clear previous buttons

        final String categoryName = category.getName();
        ArrayList<FoodItem> items = category.getItems();
        final int selectedTable = ((Integer) tableSelector.getSelectedItem()).intValue();

        for (int i = 0; i < items.size(); i++) {
            final FoodItem item = items.get(i);

            ImageIcon originalIcon = new ImageIcon(item.getImagePath());
            Image scaledImage = originalIcon.getImage().getScaledInstance(150, 100, Image.SCALE_SMOOTH);
            ImageIcon scaledIcon = new ImageIcon(scaledImage);

            // Regular button
            JButton regular = new JButton("Regular " + item.getName() + " - €" + item.getPrice());
            regular.setIcon(scaledIcon);
            regular.setVerticalTextPosition(SwingConstants.BOTTOM);
            regular.setHorizontalTextPosition(SwingConstants.CENTER);
            regular.addActionListener(new ActionListener() {
                public void actionPerformed(ActionEvent e) {
                    OrderItem order = new OrderItem(item.getName(), "Regular", item.getPrice(), selectedTable);
                    currentOrderList.add(order);
                    appendLog("Added to order: " + order.fullDescription());
                }
            });
            variantPanel.add(regular);

            // Determine if it's a 'Double' or 'Large' upgrade
            final String variantLabel;
            double newPrice = item.getPrice() + 2;
            
            if (categoryName.equals("Burgers")) {
                variantLabel = "Double";
            } else {
                variantLabel = "Large";
            }
            
            // Upgrade button
            JButton upgrade = new JButton(variantLabel + " " + item.getName() + " - €" + newPrice);
            upgrade.setIcon(scaledIcon);
            upgrade.setVerticalTextPosition(SwingConstants.BOTTOM);
            upgrade.setHorizontalTextPosition(SwingConstants.CENTER);
            upgrade.addActionListener(new ActionListener() {
                public void actionPerformed(ActionEvent e) {
                    OrderItem order = new OrderItem(item.getName(), variantLabel, newPrice, selectedTable);
                    currentOrderList.add(order);
                    appendLog("Added to order: " + order.fullDescription());
                }
            });
            variantPanel.add(upgrade);
        }

        itemDetailPanel.revalidate();//so that the layout updates correctly after alteration
        itemDetailPanel.repaint();// re-do the layout just in case
        cardLayout.show(mainPanel, "ItemDetail"); // switch to detail screen
    }

    // Appends message to the output area on the GUI thread
    public void appendLog(final String message) {
        SwingUtilities.invokeLater(new Runnable() {
            public void run() {
                threadOutputArea.append(message + "\n");
                threadOutputArea.setCaretPosition(threadOutputArea.getDocument().getLength());
            }
        });
    }

    // Clears the output area
    public void clearOutput() {
        SwingUtilities.invokeLater(new Runnable() {
            public void run() {
                threadOutputArea.setText("");
            }
        });
    }

    // food item inner class for the menu buttons
    class FoodItem {
        private String name;
        private String imagePath;
        private double price;

        public FoodItem(String name, String imagePath, double price) {
            this.name = name;
            this.imagePath = imagePath;
            this.price = price;
        }

        public String getName() { return name; }
        public String getImagePath() { return imagePath; }
        public double getPrice() { return price; }
    }

    // food category inner class for the menu buttons
    class FoodCategory {
        private String name;
        private ArrayList<FoodItem> items;
        private String imagePath;

        public FoodCategory(String name, ArrayList<FoodItem> items, String imagePath) {
            this.name = name;
            this.items = items;
            this.imagePath = imagePath;
        }

        public String getName() { return name; }
        public ArrayList<FoodItem> getItems() { return items; }
        public String getImagePath() { return imagePath; }
    }
}
