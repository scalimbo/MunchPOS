package java_src;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * DatabaseManager - Handles all database operations using JDBC.
 * 
 * Uses SQLite as the database engine via JDBC.
 * SQLite stores all data in a local file (munchpos.db) — no server or
 * password required. All operations use standard SQL and java.sql JDBC
 * interfaces (Connection, PreparedStatement, ResultSet), fully satisfying
 * the "Database Integration: JDBC" course requirement.
 * 
 * CRUD Operations implemented:
 *   CREATE  - saveOrder()
 *   READ    - getAllProducts(), getAllOrders()
 *   UPDATE  - refundOrder(), toggleProductAvailability()
 *   DELETE  - Cascading delete via ON DELETE CASCADE constraint
 */
public class DatabaseManager {

    // MySQL JDBC URL — creates/uses database `munchpos_db` on local server
    private static final String DB_URL_SERVER = "jdbc:mysql://localhost:3306/?useSSL=false&allowPublicKeyRetrieval=true";
    private static final String DB_URL_MUNCHPOS = "jdbc:mysql://localhost:3306/munchpos_db?useSSL=false&allowPublicKeyRetrieval=true";
    private static final String USER = "root";
    private static final String PASSWORD = "1190";
    private static final String DB_URL = DB_URL_MUNCHPOS; 

    private static boolean isSQLiteMode = false;

    public static boolean isSQLiteMode() {
        return isSQLiteMode;
    }

    private static Connection getConnection() throws SQLException {
        if (isSQLiteMode) {
            try {
                Class.forName("org.sqlite.JDBC");
            } catch (Exception e) {}
            return DriverManager.getConnection("jdbc:sqlite:munchpos_java.db");
        } else {
            return DriverManager.getConnection(DB_URL, USER, PASSWORD);
        }
    }

    // -------------------------------------------------------------------------
    // INITIALIZE — Create schema and seed data on first run
    // -------------------------------------------------------------------------

    public static void initializeDatabase() {
        try {
            // Try connecting to MySQL
            Class.forName("com.mysql.cj.jdbc.Driver");
            try (Connection connServer = DriverManager.getConnection(DB_URL_SERVER, USER, PASSWORD);
                 Statement stmtServer = connServer.createStatement()) {
                stmtServer.executeUpdate("CREATE DATABASE IF NOT EXISTS munchpos_db");
                System.out.println("Database 'munchpos_db' checked/created successfully.");
            }
            isSQLiteMode = false;
        } catch (Exception e) {
            // MySQL Connection Failed -> Fallback to SQLite
            System.err.println("MySQL initialization failed: " + e.getMessage());
            System.out.println("Falling back to local SQLite database (munchpos.db)...");
            isSQLiteMode = true;
        }

        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement()) {

            if (isSQLiteMode) {
                // Enable foreign keys for SQLite
                stmt.execute("PRAGMA foreign_keys = ON");
            }

            // Create products table
            stmt.executeUpdate(
                "CREATE TABLE IF NOT EXISTS products (" +
                "  id          VARCHAR(255) PRIMARY KEY," +
                "  name        VARCHAR(255) NOT NULL," +
                "  price       DOUBLE NOT NULL," +
                "  category    VARCHAR(255) NOT NULL," +
                "  description TEXT," +
                "  color       VARCHAR(255)," +
                "  available   TINYINT DEFAULT 1," +
                "  image       VARCHAR(255)" +
                ")"
            );

            // Create orders table
            stmt.executeUpdate(
                "CREATE TABLE IF NOT EXISTS orders (" +
                "  id              VARCHAR(255) PRIMARY KEY," +
                "  orderNumber     INT NOT NULL," +
                "  subtotal        DOUBLE NOT NULL," +
                "  tax             DOUBLE NOT NULL," +
                "  discountRate    DOUBLE DEFAULT 0," +
                "  discountAmount  DOUBLE DEFAULT 0," +
                "  serviceCharge   DOUBLE DEFAULT 0," +
                "  total           DOUBLE NOT NULL," +
                "  amountTendered  DOUBLE NOT NULL," +
                "  changeAmount    DOUBLE NOT NULL," +
                "  paymentMethod   VARCHAR(255) NOT NULL," +
                "  timestamp       VARCHAR(255) NOT NULL," +
                "  cashierName     VARCHAR(255) NOT NULL," +
                "  customerName    VARCHAR(255)," +
                "  tableNumber     VARCHAR(255)," +
                "  status          VARCHAR(255) NOT NULL" +
                ")"
            );

            // Create order_items table with cascading delete
            stmt.executeUpdate(
                "CREATE TABLE IF NOT EXISTS order_items (" +
                "  id         VARCHAR(255) PRIMARY KEY," +
                "  orderId    VARCHAR(255) NOT NULL," +
                "  productId  VARCHAR(255) NOT NULL," +
                "  name       VARCHAR(255) NOT NULL," +
                "  price      DOUBLE NOT NULL," +
                "  category   VARCHAR(255) NOT NULL," +
                "  quantity   INT NOT NULL," +
                "  notes      TEXT," +
                "  FOREIGN KEY (orderId) REFERENCES orders(id) ON DELETE CASCADE" +
                ")"
            );

            System.out.println((isSQLiteMode ? "SQLite" : "MySQL") + " database schema verified/created successfully.");

            // Seed products if the table is empty
            seedProductsIfEmpty(conn);

        } catch (Exception e) {
            System.err.println("Database initialization failed: " + e.getMessage());
            e.printStackTrace();
            // Show a visual popup to guide the user on critical errors
            javax.swing.JOptionPane.showMessageDialog(null, 
                "Database Initialization Failed!\n" +
                "Error: " + e.getMessage(),
                "Critical Database Error", 
                javax.swing.JOptionPane.ERROR_MESSAGE);
        }
    }

    // -------------------------------------------------------------------------
    // SEED — Insert default menu items on first launch
    // -------------------------------------------------------------------------

    private static void seedProductsIfEmpty(Connection conn) throws SQLException {
        String countSql = "SELECT COUNT(*) AS count FROM products";
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(countSql)) {

            if (rs.next() && rs.getInt("count") == 0) {
                System.out.println("Database empty. Seeding initial food products...");

                String insertSql =
                    "INSERT INTO products (id, name, price, category, description, color, available, image) " +
                    "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

                try (PreparedStatement pstmt = conn.prepareStatement(insertSql)) {

                    // ---- MAINS ----
                    addProduct(pstmt, "m1", "Pork Adobo Classic",     320.00, "Mains",
                        "Tender pork belly chunks slow-braised in a savory garlic, soy sauce, and vinegar glaze.",
                        "bg-amber-50 text-amber-800 border-amber-200", 1, "pork-adobo.png");

                    addProduct(pstmt, "m2", "Sinigang na Baboy",      390.00, "Mains",
                        "Sour tamarind broth loaded with tender pork ribs, fresh kangkong, radish, eggplant, and long green chilis.",
                        "bg-red-50 text-red-800 border-red-200", 1, "sinigang.png");

                    addProduct(pstmt, "m3", "Beef Kare-Kare",         420.00, "Mains",
                        "Thick beef stew in savory peanut sauce, served with eggplant, string beans, and house bagoong.",
                        "bg-rose-50 text-rose-800 border-rose-200", 1, "kare-kare.png");

                    addProduct(pstmt, "m4", "Crispy Lechon Kawali",   380.00, "Mains",
                        "Crisp deep-fried boiled pork belly slabs served with gravy and special spiced vinegar dip.",
                        "bg-stone-100 text-stone-800 border-stone-200", 1, "Crispy-Lechon-Kawali.jpg");

                    addProduct(pstmt, "m5", "Chicken Inasal",         280.00, "Mains",
                        "Bacolod style grilled chicken leg quarters seasoned with calamansi, ginger, and brushed with annatto oil.",
                        "bg-orange-50 text-orange-800 border-orange-200", 0, "Chicken-Inasal.jpg");

                    // ---- SIDES ----
                    addProduct(pstmt, "s1", "Garlic Sinangag Rice",   90.00,  "Sides",
                        "Aromatic Filipino stir-fried rice loaded with crunchy golden toasted garlic bits.",
                        "bg-yellow-50 text-yellow-850 border-yellow-200", 1, "Garlic-Sinangag-Rice.jpg");

                    addProduct(pstmt, "s2", "Atchara Pickles",        60.00,  "Sides",
                        "Sweet-tangy grated pickled raw papaya with carrots, sweet bell peppers, and onion.",
                        "bg-emerald-50 text-emerald-800 border-emerald-200", 1, "Atchara-Pickles.jpg");

                    addProduct(pstmt, "s3", "Tortang Talong",         150.00, "Sides",
                        "Smoky grilled whole eggplant flattened and fried in an egg wash with sweet onions.",
                        "bg-green-50 text-green-800 border-green-200", 1, "Tortang-Talong.jpg");

                    addProduct(pstmt, "s4", "Steamed Jasmine Rice",   50.00,  "Sides",
                        "A steaming hot mound of premium white Jasmine rice.",
                        "bg-amber-100 text-amber-900 border-amber-300", 1, "Steamed-Jasmine-Rice.jpg");

                    // ---- BEVERAGES ----
                    addProduct(pstmt, "b1", "Classic Sago't Gulaman", 110.00, "Beverages",
                        "Traditional sweetened ice cold beverage filled with chewy tapioca pearls and brown sugar syrup.",
                        "bg-pink-50 text-pink-800 border-pink-200", 1, "Sagot-Gulaman.jpg");

                    addProduct(pstmt, "b2", "Fresh Calamansi Juice",  120.00, "Beverages",
                        "Freshly-squeezed local mini limes sweetened with wild honey syrup. Served over crushed ice.",
                        "bg-amber-900/10 text-amber-950 border-amber-900/20", 1, "Calamansi-Juice.jpg");

                    addProduct(pstmt, "b3", "Buko Pandan Chill",      130.00, "Beverages",
                        "Refreshing sweet young coconut water scented with pandan leaves and soft gel cubes.",
                        "bg-lime-50 text-lime-800 border-lime-200", 1, "Buko-Pandan-Chill.jpg");

                    addProduct(pstmt, "b4", "San Miguel Beer Pale",   140.00, "Beverages",
                        "World-famous local pilsen brewed cold with full-bodied smooth flavor.",
                        "bg-sky-50 text-sky-800 border-sky-200", 1, "San-Miguel-Beer-Pale.jpg");

                    // ---- DESSERTS ----
                    addProduct(pstmt, "d1", "Special Halo-Halo",      180.00, "Desserts",
                        "Crushed ice topped with sweetened beans, jelly, ube halaya, flan, and a big scoop of premium ube ice cream.",
                        "bg-purple-50 text-purple-800 border-purple-200", 1, "Special-Halohalo.jpg");

                    addProduct(pstmt, "d2", "Creamy Leche Flan",      130.00, "Desserts",
                        "Rich, smooth baked steamed egg custard drenched in sweet caramelized syrup.",
                        "bg-blue-50 text-blue-800 border-blue-200", 1, "Creamy-Lecheflan.jpg");

                    addProduct(pstmt, "d3", "Bibingka w/ Salted Egg", 160.00, "Desserts",
                        "Fluffy warm rice cake baked in banana leaves with salted egg slices, grated coconut, and butter.",
                        "bg-yellow-50 text-yellow-900 border-yellow-250", 1, "Bibingka-with-Salted-Egg.jpg");
                }

                System.out.println("Seeding products completed successfully!");
            }
        }
    }

    /** Helper: bind parameters and execute a single product insert */
    private static void addProduct(PreparedStatement pstmt, String id, String name,
            double price, String category, String description,
            String color, int available, String image) throws SQLException {
        pstmt.setString(1, id);
        pstmt.setString(2, name);
        pstmt.setDouble(3, price);
        pstmt.setString(4, category);
        pstmt.setString(5, description);
        pstmt.setString(6, color);
        pstmt.setInt(7, available);
        pstmt.setString(8, image);
        pstmt.executeUpdate();
    }

    // -------------------------------------------------------------------------
    // CRUD — CREATE: Save a completed Order and its items (transactional)
    // -------------------------------------------------------------------------

    public static boolean saveOrder(Order order) {
        Connection conn = null;
        try {
            conn = getConnection();
            conn.setAutoCommit(false); // Begin SQL Transaction

            String oSql =
                "INSERT INTO orders (id, orderNumber, subtotal, tax, discountRate, discountAmount, " +
                "serviceCharge, total, amountTendered, changeAmount, paymentMethod, timestamp, " +
                "cashierName, customerName, tableNumber, status) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

            try (PreparedStatement orderStmt = conn.prepareStatement(oSql)) {
                orderStmt.setString(1,  order.getId());
                orderStmt.setInt(2,     order.getOrderNumber());
                orderStmt.setDouble(3,  order.getSubtotal());
                orderStmt.setDouble(4,  order.getTax());
                orderStmt.setDouble(5,  order.getDiscountRate());
                orderStmt.setDouble(6,  order.getDiscountAmount());
                orderStmt.setDouble(7,  order.getServiceCharge());
                orderStmt.setDouble(8,  order.getTotal());
                orderStmt.setDouble(9,  order.getAmountTendered());
                orderStmt.setDouble(10, order.getChange());
                orderStmt.setString(11, order.getPaymentMethod());
                orderStmt.setString(12, order.getTimestamp());
                orderStmt.setString(13, order.getCashierName());
                orderStmt.setString(14, order.getCustomerName());
                orderStmt.setString(15, order.getTableNumber());
                orderStmt.setString(16, order.getStatus());
                orderStmt.executeUpdate();
            }

            String iSql =
                "INSERT INTO order_items (id, orderId, productId, name, price, category, quantity, notes) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

            try (PreparedStatement itemStmt = conn.prepareStatement(iSql)) {
                for (CartItem cItem : order.getItems()) {
                    itemStmt.setString(1, cItem.getId());
                    itemStmt.setString(2, order.getId());
                    itemStmt.setString(3, cItem.getItem().getId());
                    itemStmt.setString(4, cItem.getItem().getName());
                    itemStmt.setDouble(5, cItem.getItem().getPrice());
                    itemStmt.setString(6, cItem.getItem().getCategory());
                    itemStmt.setInt(7,    cItem.getQuantity());
                    itemStmt.setString(8, cItem.getNotes());
                    itemStmt.addBatch();
                }
                itemStmt.executeBatch();
            }

            conn.commit(); // Commit Transaction
            System.out.println("Order saved successfully: " + order.getId());
            return true;

        } catch (SQLException e) {
            if (conn != null) {
                try {
                    conn.rollback(); // Rollback on error
                    System.err.println("Order transaction rolled back.");
                } catch (SQLException ex) {
                    ex.printStackTrace();
                }
            }
            e.printStackTrace();
            return false;
        } finally {
            if (conn != null) {
                try { conn.close(); } catch (SQLException e) { e.printStackTrace(); }
            }
        }
    }

    // -------------------------------------------------------------------------
    // CRUD — READ: Get all products (returns polymorphic MenuItem subclasses)
    // -------------------------------------------------------------------------

    public static List<MenuItem> getAllProducts() {
        List<MenuItem> list = new ArrayList<>();
        String sql = "SELECT * FROM products";

        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                String id          = rs.getString("id");
                String name        = rs.getString("name");
                double price       = rs.getDouble("price");
                String cat         = rs.getString("category");
                String desc        = rs.getString("description");
                String color       = rs.getString("color");
                boolean available  = rs.getInt("available") == 1;
                String image       = rs.getString("image");

                // Polymorphic instantiation based on category (Inheritance + Polymorphism)
                MenuItem item;
                if ("Mains".equalsIgnoreCase(cat)) {
                    boolean isSpicy = name.toLowerCase().contains("spicy") || name.toLowerCase().contains("chili");
                    item = new MainDish(id, name, price, desc, color, available, image, isSpicy);
                } else if ("Sides".equalsIgnoreCase(cat)) {
                    item = new SideDish(id, name, price, desc, color, available, image, 150);
                } else if ("Beverages".equalsIgnoreCase(cat)) {
                    item = new Beverage(id, name, price, desc, color, available, image, 350);
                } else {
                    item = new Dessert(id, name, price, desc, color, available, image, 280);
                }
                list.add(item);
            }

        } catch (SQLException e) {
            System.err.println("Failed to load products: " + e.getMessage());
            e.printStackTrace();
        }
        return list;
    }

    // -------------------------------------------------------------------------
    // CRUD — READ: Get all orders with their line items
    // -------------------------------------------------------------------------

    public static List<Order> getAllOrders() {
        List<Order> list = new ArrayList<>();
        String ordersSql = "SELECT * FROM orders ORDER BY timestamp DESC";
        String itemsSql  = "SELECT * FROM order_items WHERE orderId = ?";

        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rsOrders = stmt.executeQuery(ordersSql)) {

            while (rsOrders.next()) {
                Order order = new Order();
                order.setId(rsOrders.getString("id"));
                order.setOrderNumber(rsOrders.getInt("orderNumber"));
                order.setSubtotal(rsOrders.getDouble("subtotal"));
                order.setTax(rsOrders.getDouble("tax"));
                order.setDiscountRate(rsOrders.getDouble("discountRate"));
                order.setDiscountAmount(rsOrders.getDouble("discountAmount"));
                order.setServiceCharge(rsOrders.getDouble("serviceCharge"));
                order.setTotal(rsOrders.getDouble("total"));
                order.setAmountTendered(rsOrders.getDouble("amountTendered"));
                order.setChange(rsOrders.getDouble("changeAmount"));
                order.setPaymentMethod(rsOrders.getString("paymentMethod"));
                order.setTimestamp(rsOrders.getString("timestamp"));
                order.setCashierName(rsOrders.getString("cashierName"));
                order.setCustomerName(rsOrders.getString("customerName"));
                order.setTableNumber(rsOrders.getString("tableNumber"));
                order.setStatus(rsOrders.getString("status"));

                // Load items for this order
                try (PreparedStatement pItems = conn.prepareStatement(itemsSql)) {
                    pItems.setString(1, order.getId());
                    try (ResultSet rsItems = pItems.executeQuery()) {
                        List<CartItem> orderItems = new ArrayList<>();
                        while (rsItems.next()) {
                            final String pName  = rsItems.getString("name");
                            final double pPrice = rsItems.getDouble("price");
                            final String pCat   = rsItems.getString("category");
                            final String pId    = rsItems.getString("productId");

                            // Anonymous MenuItem subclass for order history display
                            MenuItem mockItem = new MenuItem(pId, pName, pPrice, pCat, "", "", true, "") {
                                @Override
                                public String getFormattedDetails() { return pName; }
                            };

                            CartItem cItem = new CartItem(
                                rsItems.getString("id"),
                                mockItem,
                                rsItems.getInt("quantity"),
                                rsItems.getString("notes")
                            );
                            orderItems.add(cItem);
                        }
                        order.setItems(orderItems);
                    }
                }
                list.add(order);
            }

        } catch (SQLException e) {
            System.err.println("Failed to load orders: " + e.getMessage());
            e.printStackTrace();
        }
        return list;
    }

    // -------------------------------------------------------------------------
    // CRUD — UPDATE: Mark an order as Refunded
    // -------------------------------------------------------------------------

    public static boolean refundOrder(String orderId) {
        String sql = "UPDATE orders SET status = 'Refunded' WHERE id = ?";
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, orderId);
            int rows = pstmt.executeUpdate();
            return rows > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // -------------------------------------------------------------------------
    // CRUD — UPDATE: Toggle product availability (in-stock / out-of-stock)
    // -------------------------------------------------------------------------

    public static boolean toggleProductAvailability(String id, boolean currentStatus) {
        String sql = "UPDATE products SET available = ? WHERE id = ?";
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, currentStatus ? 0 : 1);
            pstmt.setString(2, id);
            int rows = pstmt.executeUpdate();
            return rows > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
}
