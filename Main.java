import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

// // Main class for the Trendora – Smart Fashion E-Commerce Platform prototype
public class Main {

    private static final Scanner scanner = new Scanner(System.in);

    private static Customer loggedInCustomer = null;
    private static Seller loggedInSeller = null;

    private static final List<Customer> customers = new ArrayList<>();
    private static final List<Seller> sellers = new ArrayList<>();
    private static final List<Product> products = new ArrayList<>();
    private static final List<Order> orders = new ArrayList<>();

    public static void main(String[] args) {
        seedData();
        showStartMenu();
    }

    private static void seedData() {
        customers.add(new Customer(
                "U001", "C001", "Aisha Khan",
                "customer@example.com", "password123",
                "0400000000", "Adelaide, Australia"
        ));

        sellers.add(new Seller(
                "U002", "S001", "Rohan Fashion",
                "seller@example.com", "seller123",
                "0411111111", "Melbourne, Australia",
                "Rohan Fashion Store"
        ));

        products.add(new Product("P001", "Denim Jacket", "Jackets", "UrbanWear", 89.99, "M", "Blue",
                new Inventory("INV001", 10, 3), "S001"));

        products.add(new Product("P002", "Cotton T-Shirt", "Tops", "StyleHub", 29.99, "L", "White",
                new Inventory("INV002", 25, 5), "S001"));

        products.add(new Product("P003", "Slim Fit Jeans", "Jeans", "DenimCo", 69.99, "32", "Black",
                new Inventory("INV003", 15, 4), "S001"));

        products.add(new Product("P004", "Summer Dress", "Dresses", "VogueLine", 79.99, "S", "Red",
                new Inventory("INV004", 8, 2), "S001"));

        products.add(new Product("P005", "Sneakers", "Shoes", "StreetStep", 119.99, "9", "White",
                new Inventory("INV005", 12, 3), "S001"));
    }

    private static void showStartMenu() {
        boolean running = true;

        while (running) {
            System.out.println("\n==========================================");
            System.out.println(" Trendora – Smart Fashion E-Commerce Platform Prototype");
            System.out.println("==========================================");
            System.out.println("1. Customer Login");
            System.out.println("2. Seller Login");
            System.out.println("3. Exit");
            System.out.print("Enter your choice: ");

            String choice = scanner.nextLine();

            switch (choice) {
                case "1":
                    customerLogin();
                    break;
                case "2":
                    sellerLogin();
                    break;
                case "3":
                    running = false;
                    System.out.println("Thank you for using the Trendora – Smart Fashion E-Commerce Platform prototype.");
                    break;
                default:
                    System.out.println("Invalid option. Please select a valid menu option.");
            }
        }
    }

    // ---------------- CUSTOMER FUNCTIONS ----------------

    private static void customerLogin() {
        System.out.println("\n--- Customer Login ---");
        System.out.print("Email: ");
        String email = scanner.nextLine();

        System.out.print("Password: ");
        String password = scanner.nextLine();

        for (Customer customer : customers) {
            if (customer.login(email, password)) {
                loggedInCustomer = customer;
                System.out.println("Login successful. Welcome, " + customer.getName() + "!");
                showCustomerDashboard();
                return;
            }
        }

        System.out.println("Login failed. Invalid email or password.");
        System.out.println("Demo customer login: customer@example.com / password123");
    }

    private static void showCustomerDashboard() {
        boolean customerSession = true;

        while (customerSession) {
            System.out.println("\n--- Customer Dashboard ---");
            System.out.println("1. View Product Catalogue");
            System.out.println("2. Search Product");
            System.out.println("3. Add Product to Cart");
            System.out.println("4. View Cart");
            System.out.println("5. Checkout");
            System.out.println("6. View Order History");
            System.out.println("7. Logout");
            System.out.print("Enter your choice: ");

            String choice = scanner.nextLine();

            switch (choice) {
                case "1":
                    viewProducts();
                    break;
                case "2":
                    searchProducts();
                    break;
                case "3":
                    addProductToCart();
                    break;
                case "4":
                    viewCart();
                    break;
                case "5":
                    checkout();
                    break;
                case "6":
                    viewOrders();
                    break;
                case "7":
                    loggedInCustomer = null;
                    customerSession = false;
                    System.out.println("Customer logged out successfully.");
                    break;
                default:
                    System.out.println("Invalid option. Please select a valid menu option.");
            }
        }
    }

    private static void viewProducts() {
        System.out.println("\n--- Product Catalogue ---");

        if (products.isEmpty()) {
            System.out.println("No products available.");
            return;
        }

        for (Product product : products) {
            System.out.println(product.getProductDetails());
        }
    }

    private static void searchProducts() {
        System.out.println("\n--- Search Product ---");
        System.out.print("Enter search keyword: ");
        String keyword = scanner.nextLine().toLowerCase();

        boolean found = false;

        for (Product product : products) {
            if (product.matchesKeyword(keyword)) {
                System.out.println(product.getProductDetails());
                found = true;
            }
        }

        if (!found) {
            System.out.println("No matching products found.");
        }
    }

    private static void addProductToCart() {
        if (loggedInCustomer == null) {
            System.out.println("Please login as a customer first.");
            return;
        }

        System.out.println("\n--- Add Product to Cart ---");
        viewProducts();

        System.out.print("Enter Product ID: ");
        String productId = scanner.nextLine();

        Product selectedProduct = findProductById(productId);

        if (selectedProduct == null) {
            System.out.println("Product not found.");
            return;
        }

        int quantity = readInt("Enter quantity: ");

        if (quantity <= 0) {
            System.out.println("Quantity must be greater than zero.");
            return;
        }

        if (!selectedProduct.checkAvailability(quantity)) {
            System.out.println("Not enough stock available.");
            return;
        }

        loggedInCustomer.getShoppingCart().addItem(selectedProduct, quantity);
        System.out.println(selectedProduct.getProductName() + " added to cart successfully.");
    }

    private static void viewCart() {
        if (loggedInCustomer == null) {
            System.out.println("Please login as a customer first.");
            return;
        }

        System.out.println("\n--- Shopping Cart ---");
        loggedInCustomer.getShoppingCart().displayCart();
    }

    private static void checkout() {
        if (loggedInCustomer == null) {
            System.out.println("Please login as a customer first.");
            return;
        }

        ShoppingCart cart = loggedInCustomer.getShoppingCart();

        if (cart.isEmpty()) {
            System.out.println("Cart is empty. Please add products before checkout.");
            return;
        }

        System.out.println("\n--- Checkout ---");
        cart.displayCart();

        System.out.print("Proceed with checkout? (yes/no): ");
        String confirmation = scanner.nextLine();

        if (!confirmation.equalsIgnoreCase("yes")) {
            System.out.println("Checkout cancelled.");
            return;
        }

        double totalAmount = cart.calculateTotal();

        Payment payment = new Payment(
                "PAY" + (orders.size() + 1),
                LocalDate.now(),
                totalAmount,
                "Card",
                "Pending"
        );

        boolean paymentSuccess = payment.processPayment();

        if (!paymentSuccess) {
            System.out.println("Payment failed. Order was not created.");
            return;
        }

        Order order = new Order(
                "ORD" + (orders.size() + 1),
                loggedInCustomer,
                LocalDate.now(),
                "Confirmed"
        );

        for (CartItem cartItem : cart.getCartItems()) {
            Product product = cartItem.getProduct();
            int quantity = cartItem.getQuantity();

            product.getInventory().reduceStock(quantity);

            OrderItem orderItem = new OrderItem(
                    "OI" + (order.getOrderItems().size() + 1),
                    product,
                    quantity,
                    product.getPrice()
            );

            order.addOrderItem(orderItem);
        }

        order.setPayment(payment);
        order.setTotalAmount(totalAmount);

        Shipment shipment = new Shipment(
                "SHP" + (orders.size() + 1),
                "TRK100" + (orders.size() + 1),
                "Processing",
                LocalDate.now().plusDays(5)
        );

        order.setShipment(shipment);

        orders.add(order);
        cart.clearCart();

        System.out.println("\nOrder placed successfully.");
        System.out.println("Order ID: " + order.getOrderId());
        System.out.println("Payment Status: " + payment.getPaymentStatus());
        System.out.println("Shipment Tracking Number: " + shipment.getTrackingNumber());
        System.out.printf("Total Amount: $%.2f%n", order.getTotalAmount());
    }

    private static void viewOrders() {
        if (loggedInCustomer == null) {
            System.out.println("Please login as a customer first.");
            return;
        }

        System.out.println("\n--- Order History ---");

        boolean found = false;

        for (Order order : orders) {
            if (order.getCustomer().equals(loggedInCustomer)) {
                order.displayOrderDetails();
                found = true;
            }
        }

        if (!found) {
            System.out.println("No orders found.");
        }
    }

    // ---------------- SELLER FUNCTIONS ----------------

    private static void sellerLogin() {
        System.out.println("\n--- Seller Login ---");
        System.out.print("Email: ");
        String email = scanner.nextLine();

        System.out.print("Password: ");
        String password = scanner.nextLine();

        for (Seller seller : sellers) {
            if (seller.login(email, password)) {
                loggedInSeller = seller;
                System.out.println("Login successful. Welcome, " + seller.getName() + "!");
                showSellerDashboard();
                return;
            }
        }

        System.out.println("Login failed. Invalid email or password.");
        System.out.println("Demo seller login: seller@example.com / seller123");
    }

    private static void showSellerDashboard() {
        boolean sellerSession = true;

        while (sellerSession) {
            System.out.println("\n--- Seller Dashboard ---");
            System.out.println("1. Add Product");
            System.out.println("2. View Inventory");
            System.out.println("3. Update Stock");
            System.out.println("4. Remove Product");
            System.out.println("5. Logout");
            System.out.print("Enter your choice: ");

            String choice = scanner.nextLine();

            switch (choice) {
                case "1":
                    addProductBySeller();
                    break;
                case "2":
                    viewSellerInventory();
                    break;
                case "3":
                    updateStockBySeller();
                    break;
                case "4":
                    removeProductBySeller();
                    break;
                case "5":
                    loggedInSeller = null;
                    sellerSession = false;
                    System.out.println("Seller logged out successfully.");
                    break;
                default:
                    System.out.println("Invalid option. Please select a valid menu option.");
            }
        }
    }

    private static void addProductBySeller() {
        if (loggedInSeller == null) {
            System.out.println("Please login as a seller first.");
            return;
        }

        System.out.println("\n--- Add Product ---");

        String productId = "P" + String.format("%03d", products.size() + 1);

        System.out.print("Product Name: ");
        String name = scanner.nextLine();

        System.out.print("Category: ");
        String category = scanner.nextLine();

        System.out.print("Brand: ");
        String brand = scanner.nextLine();

        double price = readDouble("Price: ");

        System.out.print("Size: ");
        String size = scanner.nextLine();

        System.out.print("Colour: ");
        String colour = scanner.nextLine();

        int stock = readInt("Initial Stock: ");

        Product newProduct = new Product(
                productId,
                name,
                category,
                brand,
                price,
                size,
                colour,
                new Inventory("INV" + String.format("%03d", products.size() + 1), stock, 3),
                loggedInSeller.getSellerId()
        );

        products.add(newProduct);

        System.out.println("Product added successfully.");
        System.out.println(newProduct.getProductDetails());
    }

    private static void viewSellerInventory() {
        if (loggedInSeller == null) {
            System.out.println("Please login as a seller first.");
            return;
        }

        System.out.println("\n--- Seller Inventory ---");

        boolean found = false;

        for (Product product : products) {
            if (product.getSellerId().equals(loggedInSeller.getSellerId())) {
                System.out.println(product.getProductDetails());
                found = true;
            }
        }

        if (!found) {
            System.out.println("No products found for this seller.");
        }
    }

    private static void updateStockBySeller() {
        if (loggedInSeller == null) {
            System.out.println("Please login as a seller first.");
            return;
        }

        System.out.println("\n--- Update Stock ---");
        viewSellerInventory();

        System.out.print("Enter Product ID to update: ");
        String productId = scanner.nextLine();

        Product product = findProductById(productId);

        if (product == null || !product.getSellerId().equals(loggedInSeller.getSellerId())) {
            System.out.println("Product not found in seller inventory.");
            return;
        }

        int newStock = readInt("Enter new stock quantity: ");

        if (newStock < 0) {
            System.out.println("Stock quantity cannot be negative.");
            return;
        }

        product.getInventory().setStockQuantity(newStock);
        System.out.println("Stock updated successfully.");
        System.out.println(product.getProductDetails());
    }

    private static void removeProductBySeller() {
        if (loggedInSeller == null) {
            System.out.println("Please login as a seller first.");
            return;
        }

        System.out.println("\n--- Remove Product ---");
        viewSellerInventory();

        System.out.print("Enter Product ID to remove: ");
        String productId = scanner.nextLine();

        Product product = findProductById(productId);

        if (product == null || !product.getSellerId().equals(loggedInSeller.getSellerId())) {
            System.out.println("Product not found in seller inventory.");
            return;
        }

        products.remove(product);
        System.out.println("Product removed successfully.");
    }

    // ---------------- HELPER METHODS ----------------

    private static Product findProductById(String productId) {
        for (Product product : products) {
            if (product.getProductId().equalsIgnoreCase(productId)) {
                return product;
            }
        }
        return null;
    }

    private static int readInt(String prompt) {
        try {
            System.out.print(prompt);
            return Integer.parseInt(scanner.nextLine());
        } catch (NumberFormatException error) {
            return -1;
        }
    }

    private static double readDouble(String prompt) {
        try {
            System.out.print(prompt);
            return Double.parseDouble(scanner.nextLine());
        } catch (NumberFormatException error) {
            return 0.0;
        }
    }
}

// ---------------- MODEL CLASSES ----------------

class User {
    private String userId;
    private String name;
    private String email;
    private String password;
    private String phone;
    private String address;

    public User(String userId, String name, String email, String password, String phone, String address) {
        this.userId = userId;
        this.name = name;
        this.email = email;
        this.password = password;
        this.phone = phone;
        this.address = address;
    }

    public boolean login(String email, String password) {
        return this.email.equalsIgnoreCase(email) && this.password.equals(password);
    }

    public void updateProfile(String phone, String address) {
        this.phone = phone;
        this.address = address;
    }

    public String getName() {
        return name;
    }
}

class Customer extends User {
    private String customerId;
    private ShoppingCart shoppingCart;

    public Customer(String userId, String customerId, String name, String email, String password, String phone, String address) {
        super(userId, name, email, password, phone, address);
        this.customerId = customerId;
        this.shoppingCart = new ShoppingCart("CART" + customerId, LocalDate.now());
    }

    public ShoppingCart getShoppingCart() {
        return shoppingCart;
    }
}

class Seller extends User {
    private String sellerId;
    private String storeName;

    public Seller(String userId, String sellerId, String name, String email, String password,
                  String phone, String address, String storeName) {
        super(userId, name, email, password, phone, address);
        this.sellerId = sellerId;
        this.storeName = storeName;
    }

    public String getSellerId() {
        return sellerId;
    }

    public String getStoreName() {
        return storeName;
    }
}

class Product {
    private String productId;
    private String productName;
    private String category;
    private String brand;
    private double price;
    private String size;
    private String colour;
    private Inventory inventory;
    private String sellerId;

    public Product(String productId, String productName, String category, String brand,
                   double price, String size, String colour, Inventory inventory, String sellerId) {
        this.productId = productId;
        this.productName = productName;
        this.category = category;
        this.brand = brand;
        this.price = price;
        this.size = size;
        this.colour = colour;
        this.inventory = inventory;
        this.sellerId = sellerId;
    }

    public String getProductDetails() {
        return String.format(
                "%s | %s | Category: %s | Brand: %s | Price: $%.2f | Size: %s | Colour: %s | Stock: %d",
                productId, productName, category, brand, price, size, colour, inventory.checkStock()
        );
    }

    public boolean checkAvailability(int quantity) {
        return inventory.checkStock() >= quantity;
    }

    public boolean matchesKeyword(String keyword) {
        return productName.toLowerCase().contains(keyword)
                || category.toLowerCase().contains(keyword)
                || brand.toLowerCase().contains(keyword)
                || colour.toLowerCase().contains(keyword)
                || size.toLowerCase().contains(keyword);
    }

    public String getProductId() {
        return productId;
    }

    public String getProductName() {
        return productName;
    }

    public double getPrice() {
        return price;
    }

    public Inventory getInventory() {
        return inventory;
    }

    public String getSellerId() {
        return sellerId;
    }
}

class Inventory {
    private String inventoryId;
    private int stockQuantity;
    private int reorderLevel;

    public Inventory(String inventoryId, int stockQuantity, int reorderLevel) {
        this.inventoryId = inventoryId;
        this.stockQuantity = stockQuantity;
        this.reorderLevel = reorderLevel;
    }

    public int checkStock() {
        return stockQuantity;
    }

    public boolean reduceStock(int quantity) {
        if (quantity <= stockQuantity) {
            stockQuantity -= quantity;
            return true;
        }
        return false;
    }

    public void setStockQuantity(int stockQuantity) {
        this.stockQuantity = stockQuantity;
    }
}

class ShoppingCart {
    private String cartId;
    private LocalDate createdDate;
    private List<CartItem> cartItems;

    public ShoppingCart(String cartId, LocalDate createdDate) {
        this.cartId = cartId;
        this.createdDate = createdDate;
        this.cartItems = new ArrayList<>();
    }

    public void addItem(Product product, int quantity) {
        for (CartItem item : cartItems) {
            if (item.getProduct().getProductId().equalsIgnoreCase(product.getProductId())) {
                item.increaseQuantity(quantity);
                return;
            }
        }

        cartItems.add(new CartItem("CI" + (cartItems.size() + 1), product, quantity, product.getPrice()));
    }

    public double calculateTotal() {
        double total = 0;

        for (CartItem item : cartItems) {
            total += item.calculateSubtotal();
        }

        return total;
    }

    public void displayCart() {
        if (cartItems.isEmpty()) {
            System.out.println("Cart is empty.");
            return;
        }

        for (CartItem item : cartItems) {
            System.out.println(item.getItemDetails());
        }

        System.out.printf("Cart Total: $%.2f%n", calculateTotal());
    }

    public void clearCart() {
        cartItems.clear();
    }

    public boolean isEmpty() {
        return cartItems.isEmpty();
    }

    public List<CartItem> getCartItems() {
        return cartItems;
    }
}

class CartItem {
    private String cartItemId;
    private Product product;
    private int quantity;
    private double itemPrice;

    public CartItem(String cartItemId, Product product, int quantity, double itemPrice) {
        this.cartItemId = cartItemId;
        this.product = product;
        this.quantity = quantity;
        this.itemPrice = itemPrice;
    }

    public double calculateSubtotal() {
        return quantity * itemPrice;
    }

    public String getItemDetails() {
        return String.format(
                "%s | %s | Quantity: %d | Unit Price: $%.2f | Subtotal: $%.2f",
                cartItemId, product.getProductName(), quantity, itemPrice, calculateSubtotal()
        );
    }

    public void increaseQuantity(int quantity) {
        this.quantity += quantity;
    }

    public Product getProduct() {
        return product;
    }

    public int getQuantity() {
        return quantity;
    }
}

class Order {
    private String orderId;
    private Customer customer;
    private LocalDate orderDate;
    private String orderStatus;
    private double totalAmount;
    private List<OrderItem> orderItems;
    private Payment payment;
    private Shipment shipment;

    public Order(String orderId, Customer customer, LocalDate orderDate, String orderStatus) {
        this.orderId = orderId;
        this.customer = customer;
        this.orderDate = orderDate;
        this.orderStatus = orderStatus;
        this.orderItems = new ArrayList<>();
    }

    public void addOrderItem(OrderItem orderItem) {
        orderItems.add(orderItem);
    }

    public void displayOrderDetails() {
        System.out.println("\nOrder ID: " + orderId);
        System.out.println("Customer: " + customer.getName());
        System.out.println("Order Date: " + orderDate);
        System.out.println("Order Status: " + orderStatus);
        System.out.printf("Total Amount: $%.2f%n", totalAmount);

        if (payment != null) {
            System.out.println("Payment Status: " + payment.getPaymentStatus());
        }

        if (shipment != null) {
            System.out.println("Tracking Number: " + shipment.getTrackingNumber());
            System.out.println("Shipment Status: " + shipment.getShipmentStatus());
            System.out.println("Estimated Delivery: " + shipment.getEstimatedDeliveryDate());
        }
    }

    public String getOrderId() {
        return orderId;
    }

    public Customer getCustomer() {
        return customer;
    }

    public List<OrderItem> getOrderItems() {
        return orderItems;
    }

    public void setPayment(Payment payment) {
        this.payment = payment;
    }

    public void setShipment(Shipment shipment) {
        this.shipment = shipment;
    }

    public void setTotalAmount(double totalAmount) {
        this.totalAmount = totalAmount;
    }

    public double getTotalAmount() {
        return totalAmount;
    }
}

class OrderItem {
    private String orderItemId;
    private Product product;
    private int quantity;
    private double itemPrice;

    public OrderItem(String orderItemId, Product product, int quantity, double itemPrice) {
        this.orderItemId = orderItemId;
        this.product = product;
        this.quantity = quantity;
        this.itemPrice = itemPrice;
    }

    public double calculateSubtotal() {
        return quantity * itemPrice;
    }
}

class Payment {
    private String paymentId;
    private LocalDate paymentDate;
    private double amount;
    private String paymentMethod;
    private String paymentStatus;

    public Payment(String paymentId, LocalDate paymentDate, double amount, String paymentMethod, String paymentStatus) {
        this.paymentId = paymentId;
        this.paymentDate = paymentDate;
        this.amount = amount;
        this.paymentMethod = paymentMethod;
        this.paymentStatus = paymentStatus;
    }

    public boolean processPayment() {
        if (amount > 0) {
            paymentStatus = "Successful";
            return true;
        }

        paymentStatus = "Failed";
        return false;
    }

    public String getPaymentStatus() {
        return paymentStatus;
    }
}

class Shipment {
    private String shipmentId;
    private String trackingNumber;
    private String shipmentStatus;
    private LocalDate estimatedDeliveryDate;

    public Shipment(String shipmentId, String trackingNumber, String shipmentStatus, LocalDate estimatedDeliveryDate) {
        this.shipmentId = shipmentId;
        this.trackingNumber = trackingNumber;
        this.shipmentStatus = shipmentStatus;
        this.estimatedDeliveryDate = estimatedDeliveryDate;
    }

    public String getTrackingNumber() {
        return trackingNumber;
    }

    public String getShipmentStatus() {
        return shipmentStatus;
    }

    public LocalDate getEstimatedDeliveryDate() {
        return estimatedDeliveryDate;
    }
}
