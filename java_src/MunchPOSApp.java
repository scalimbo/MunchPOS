package java_src;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.UUID;

public class MunchPOSApp extends JFrame {
    private static final String CASHIER_NAME = "A. Montoyo";
    
    // Core POS States
    private List<MenuItem> menuItems = new ArrayList<>();
    private List<CartItem> cart = new ArrayList<>();
    private List<Order> ordersList = new ArrayList<>();
    private String currentCategory = "All";
    private String searchQuery = "";
    
    // GUI Theme Colors
    private static final Color COLOR_BG = new Color(10, 10, 11);
    private static final Color COLOR_PANEL = new Color(22, 22, 24);
    private static final Color COLOR_CARD = new Color(30, 30, 33);
    private static final Color COLOR_TEXT_LIGHT = new Color(244, 244, 245);
    private static final Color COLOR_TEXT_MUTED = new Color(161, 161, 170);
    private static final Color COLOR_ACCENT = new Color(250, 204, 21); // Yellow-400
    private static final Color COLOR_BORDER = new Color(39, 39, 42);
    
    // GUI Components
    private JPanel gridPanel;
    private DefaultTableModel cartTableModel;
    private JLabel lblSubtotalVal, lblTaxVal, lblTotalVal;
    private JTextField txtCustomerName, txtTableNumber, txtAmountTendered;
    private JComboBox<String> cmbPaymentMethod;
    private JComboBox<String> cmbDiscount;
    private JPanel categoryNavPanel;
    
    // Ledger View Components
    private JPanel registerPanel, ledgerPanel;
    private JPanel mainContentPanel;
    private CardLayout mainLayout;
    private DefaultTableModel ledgerTableModel;
    private JButton btnNavRegister, btnNavLedger;

    public MunchPOSApp() {
        // Core initialization
        super("MUNCHPOS - Terminal POS v2.8 (Java Swing Edition)");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1300, 800);
        setLocationRelativeTo(null);
        getContentPane().setBackground(COLOR_BG);

        // Load database & seed files
        DatabaseManager.initializeDatabase();
        loadDataFromDatabase();

        // Layout initialization
        mainLayout = new CardLayout();
        mainContentPanel = new JPanel(mainLayout);
        mainContentPanel.setBackground(COLOR_BG);

        // Build views
        initHeaderBar();
        buildRegisterView();
        buildLedgerView();

        mainContentPanel.add(registerPanel, "register");
        mainContentPanel.add(ledgerPanel, "ledger");

        add(mainContentPanel, BorderLayout.CENTER);
        initFooterBar();

        setVisible(true);
    }

    private void loadDataFromDatabase() {
        menuItems = DatabaseManager.getAllProducts();
        ordersList = DatabaseManager.getAllOrders();
    }

    private void initHeaderBar() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(COLOR_PANEL);
        header.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 0, 1, 0, COLOR_BORDER),
            new EmptyBorder(10, 20, 10, 20)
        ));

        // Brand logo
        JPanel logoPanel = new JPanel(new GridLayout(2, 1));
        logoPanel.setBackground(COLOR_PANEL);
        JLabel lblLogo = new JLabel("MUNCHPOS");
        lblLogo.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblLogo.setForeground(COLOR_ACCENT);
        JLabel lblVersion = new JLabel("TERMINAL POS v2.8 (JAVA SWING)");
        lblVersion.setFont(new Font("Monospaced", Font.PLAIN, 10));
        lblVersion.setForeground(COLOR_TEXT_MUTED);
        logoPanel.add(lblLogo);
        logoPanel.add(lblVersion);
        header.add(logoPanel, BorderLayout.WEST);

        // Center Switch Tabs
        JPanel centerSwitch = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        centerSwitch.setBackground(COLOR_PANEL);
        
        btnNavRegister = new JButton("Register Terminal");
        btnNavLedger = new JButton("Orders Ledger & Audit (" + ordersList.size() + ")");
        
        styleTabButton(btnNavRegister, true);
        styleTabButton(btnNavLedger, false);

        btnNavRegister.addActionListener(e -> {
            mainLayout.show(mainContentPanel, "register");
            styleTabButton(btnNavRegister, true);
            styleTabButton(btnNavLedger, false);
        });

        btnNavLedger.addActionListener(e -> {
            refreshLedgerTable();
            mainLayout.show(mainContentPanel, "ledger");
            styleTabButton(btnNavRegister, false);
            styleTabButton(btnNavLedger, true);
        });

        centerSwitch.add(btnNavRegister);
        centerSwitch.add(btnNavLedger);
        header.add(centerSwitch, BorderLayout.CENTER);

        // Cashier Status
        JPanel cashierPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        cashierPanel.setBackground(COLOR_PANEL);
        JLabel lblCashier = new JLabel("● " + CASHIER_NAME);
        lblCashier.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblCashier.setForeground(new Color(16, 185, 129)); // Emerald-500
        cashierPanel.add(lblCashier);
        header.add(cashierPanel, BorderLayout.EAST);

        add(header, BorderLayout.NORTH);
    }

    private void styleTabButton(JButton btn, boolean active) {
        btn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btn.setFocusPainted(false);
        btn.setBorderPainted(true);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        if (active) {
            btn.setBackground(COLOR_CARD);
            btn.setForeground(COLOR_ACCENT);
            btn.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(COLOR_ACCENT, 1, true),
                new EmptyBorder(6, 12, 6, 12)
            ));
        } else {
            btn.setBackground(COLOR_BG);
            btn.setForeground(COLOR_TEXT_MUTED);
            btn.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(COLOR_BORDER, 1, true),
                new EmptyBorder(6, 12, 6, 12)
            ));
        }
    }

    private void buildRegisterView() {
        registerPanel = new JPanel(new BorderLayout(15, 0));
        registerPanel.setBackground(COLOR_BG);
        registerPanel.setBorder(new EmptyBorder(15, 15, 15, 15));

        // Left section (Search + Categories + Grid scroll)
        JPanel leftPanel = new JPanel(new BorderLayout(0, 15));
        leftPanel.setBackground(COLOR_BG);

        // Search Bar panel
        JPanel searchBarPanel = new JPanel(new BorderLayout(10, 0));
        searchBarPanel.setBackground(COLOR_PANEL);
        searchBarPanel.setBorder(BorderFactory.createCompoundBorder(
            new LineBorder(COLOR_BORDER, 1, true),
            new EmptyBorder(8, 12, 8, 12)
        ));
        
        JLabel lblSearchIcon = new JLabel("🔍");
        lblSearchIcon.setForeground(COLOR_TEXT_MUTED);
        JTextField txtSearch = new JTextField();
        txtSearch.setBackground(COLOR_PANEL);
        txtSearch.setForeground(COLOR_TEXT_LIGHT);
        txtSearch.setCaretColor(COLOR_TEXT_LIGHT);
        txtSearch.setBorder(null);
        txtSearch.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        txtSearch.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { updateSearch(); }
            public void removeUpdate(DocumentEvent e) { updateSearch(); }
            public void changedUpdate(DocumentEvent e) { updateSearch(); }
            private void updateSearch() {
                searchQuery = txtSearch.getText();
                renderFoodGrid();
            }
        });
        
        searchBarPanel.add(lblSearchIcon, BorderLayout.WEST);
        searchBarPanel.add(txtSearch, BorderLayout.CENTER);
        leftPanel.add(searchBarPanel, BorderLayout.NORTH);

        // Grid contents containing food card JButtons
        gridPanel = new JPanel(new GridLayout(0, 3, 12, 12));
        gridPanel.setBackground(COLOR_BG);
        JScrollPane gridScroll = new JScrollPane(gridPanel);
        gridScroll.setBorder(null);
        gridScroll.getVerticalScrollBar().setUnitIncrement(16);
        gridScroll.setBackground(COLOR_BG);
        gridScroll.getViewport().setBackground(COLOR_BG);

        // Categories list buttons block
        categoryNavPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        categoryNavPanel.setBackground(COLOR_BG);
        buildCategoryFilterNav();
        
        JPanel midContainer = new JPanel(new BorderLayout(0, 10));
        midContainer.setBackground(COLOR_BG);
        midContainer.add(categoryNavPanel, BorderLayout.NORTH);
        midContainer.add(gridScroll, BorderLayout.CENTER);

        leftPanel.add(midContainer, BorderLayout.CENTER);
        registerPanel.add(leftPanel, BorderLayout.CENTER);

        // Right side checkout cart
        buildCheckoutCartPanel();
        
        // Render initial food products
        renderFoodGrid();
    }

    private void buildCategoryFilterNav() {
        categoryNavPanel.removeAll();
        String[] categories = {"All", "Mains", "Sides", "Beverages", "Desserts"};
        for (String cat : categories) {
            JButton btnCat = new JButton(cat);
            btnCat.setFont(new Font("Segoe UI", Font.BOLD, 12));
            btnCat.setFocusPainted(false);
            btnCat.setCursor(new Cursor(Cursor.HAND_CURSOR));
            
            if (currentCategory.equals(cat)) {
                btnCat.setBackground(COLOR_ACCENT);
                btnCat.setForeground(COLOR_BG);
                btnCat.setBorder(BorderFactory.createCompoundBorder(
                    new LineBorder(COLOR_ACCENT, 1, true),
                    new EmptyBorder(6, 14, 6, 14)
                ));
            } else {
                btnCat.setBackground(COLOR_PANEL);
                btnCat.setForeground(COLOR_TEXT_LIGHT);
                btnCat.setBorder(BorderFactory.createCompoundBorder(
                    new LineBorder(COLOR_BORDER, 1, true),
                    new EmptyBorder(6, 14, 6, 14)
                ));
            }

            btnCat.addActionListener(e -> {
                currentCategory = cat;
                buildCategoryFilterNav();
                renderFoodGrid();
            });
            categoryNavPanel.add(btnCat);
        }
        categoryNavPanel.revalidate();
        categoryNavPanel.repaint();
    }

    private void renderFoodGrid() {
        gridPanel.removeAll();
        for (MenuItem item : menuItems) {
            // Category filter
            if (!currentCategory.equals("All") && !item.getCategory().equalsIgnoreCase(currentCategory)) {
                continue;
            }
            // Search text filter
            if (!searchQuery.isEmpty() && 
                !item.getName().toLowerCase().contains(searchQuery.toLowerCase()) && 
                !item.getDescription().toLowerCase().contains(searchQuery.toLowerCase())) {
                continue;
            }

            // Design product card button custom panel
            JPanel card = new JPanel(new BorderLayout());
            card.setBackground(COLOR_CARD);
            card.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(COLOR_BORDER, 1, true),
                new EmptyBorder(10, 10, 10, 10)
            ));

            // Image holder
            JLabel imgLabel = new JLabel(new ImageIcon());
            imgLabel.setPreferredSize(new Dimension(140, 110));
            imgLabel.setHorizontalAlignment(JLabel.CENTER);

            // Fetch image scale helper
            ImageIcon scaledIcon = ImageUtils.loadScaledImage(item.getImagePath(), 160, 110);
            if (scaledIcon != null) {
                imgLabel.setIcon(scaledIcon);
            } else {
                // Fallback elegant color box
                imgLabel.setOpaque(true);
                imgLabel.setBackground(COLOR_PANEL);
                imgLabel.setText("📷 " + item.getName().substring(0, Math.min(3, item.getName().length())));
                imgLabel.setForeground(COLOR_TEXT_MUTED);
                imgLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
            }

            card.add(imgLabel, BorderLayout.NORTH);

            // Item Details Label
            JPanel detailPanel = new JPanel(new GridLayout(3, 1, 2, 2));
            detailPanel.setBackground(COLOR_CARD);
            detailPanel.setBorder(new EmptyBorder(8, 0, 0, 0));

            JLabel lblName = new JLabel(item.getName());
            lblName.setFont(new Font("Segoe UI", Font.BOLD, 13));
            lblName.setForeground(COLOR_TEXT_LIGHT);
            
            JLabel lblDesc = new JLabel(item.getFormattedDetails());
            lblDesc.setFont(new Font("Segoe UI", Font.PLAIN, 10));
            lblDesc.setForeground(COLOR_TEXT_MUTED);

            JPanel priceAndStock = new JPanel(new BorderLayout());
            priceAndStock.setBackground(COLOR_CARD);
            JLabel lblPrice = new JLabel("₱" + String.format("%.2f", item.getPrice()));
            lblPrice.setFont(new Font("Segoe UI", Font.BOLD, 14));
            lblPrice.setForeground(COLOR_ACCENT);

            priceAndStock.add(lblPrice, BorderLayout.WEST);

            if (!item.isAvailable()) {
                JLabel lblOut = new JLabel("OUT OF STOCK");
                lblOut.setFont(new Font("Segoe UI", Font.BOLD, 9));
                lblOut.setForeground(new Color(239, 68, 68)); // Red-500
                priceAndStock.add(lblOut, BorderLayout.EAST);
            }

            detailPanel.add(lblName);
            detailPanel.add(lblDesc);
            detailPanel.add(priceAndStock);

            card.add(detailPanel, BorderLayout.CENTER);

            // Card Event Click Actions to Add Item to Tray
            if (item.isAvailable()) {
                card.setCursor(new Cursor(Cursor.HAND_CURSOR));
                card.addMouseListener(new MouseAdapter() {
                    @Override
                    public void mousePressed(MouseEvent e) {
                        handleAddItemToCart(item);
                    }
                    @Override
                    public void mouseEntered(MouseEvent e) {
                        card.setBorder(BorderFactory.createCompoundBorder(
                            new LineBorder(COLOR_ACCENT, 1, true),
                            new EmptyBorder(10, 10, 10, 10)
                        ));
                    }
                    @Override
                    public void mouseExited(MouseEvent e) {
                        card.setBorder(BorderFactory.createCompoundBorder(
                            new LineBorder(COLOR_BORDER, 1, true),
                            new EmptyBorder(10, 10, 10, 10)
                        ));
                    }
                });
            } else {
                card.setOpaque(true);
                card.setBackground(new Color(22, 22, 24, 150));
            }

            gridPanel.add(card);
        }
        
        gridPanel.revalidate();
        gridPanel.repaint();
    }

    private void handleAddItemToCart(MenuItem item) {
        // Search if item without special notes exists to increase quantity
        for (CartItem ci : cart) {
            if (ci.getItem().getId().equals(item.getId())) {
                ci.setQuantity(ci.getQuantity() + 1);
                refreshCartTable();
                calculateCartTotals();
                return;
            }
        }
        
        // Add new item to Cart list
        String cartId = item.getId() + "_" + System.currentTimeMillis();
        cart.add(new CartItem(cartId, item, 1));
        refreshCartTable();
        calculateCartTotals();
    }

    private void buildCheckoutCartPanel() {
        JPanel rightPanel = new JPanel(new BorderLayout(0, 15));
        rightPanel.setBackground(COLOR_PANEL);
        rightPanel.setPreferredSize(new Dimension(380, 0));
        rightPanel.setBorder(BorderFactory.createCompoundBorder(
            new LineBorder(COLOR_BORDER, 1, true),
            new EmptyBorder(15, 15, 15, 15)
        ));

        // Checkout label Header
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(COLOR_PANEL);
        JLabel lblTray = new JLabel("Active Order Tray");
        lblTray.setFont(new Font("Segoe UI", Font.BOLD, 15));
        lblTray.setForeground(COLOR_TEXT_LIGHT);
        JButton btnClear = new JButton("Clear");
        btnClear.setFont(new Font("Segoe UI", Font.BOLD, 11));
        btnClear.setBackground(new Color(39, 39, 42));
        btnClear.setForeground(COLOR_TEXT_LIGHT);
        btnClear.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));
        btnClear.addActionListener(e -> {
            handleClearCart();
        });
        headerPanel.add(lblTray, BorderLayout.WEST);
        headerPanel.add(btnClear, BorderLayout.EAST);
        rightPanel.add(headerPanel, BorderLayout.NORTH);

        // Cart items JTable list
        String[] columns = {"Item", "Qty", "Price"};
        cartTableModel = new DefaultTableModel(columns, 0) {
            public boolean isCellEditable(int row, int col) { return false; }
        };
        
        JTable cartTable = new JTable(cartTableModel);
        cartTable.setBackground(COLOR_PANEL);
        cartTable.setForeground(COLOR_TEXT_LIGHT);
        cartTable.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        cartTable.setRowHeight(32);
        cartTable.setGridColor(COLOR_BORDER);
        cartTable.setSelectionBackground(COLOR_CARD);
        cartTable.setSelectionForeground(COLOR_ACCENT);
        
        // Center text rendering for Qty column
        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(JLabel.CENTER);
        cartTable.getColumnModel().getColumn(1).setCellRenderer(centerRenderer);
        
        JScrollPane tableScroll = new JScrollPane(cartTable);
        tableScroll.setBorder(new LineBorder(COLOR_BORDER, 1));
        tableScroll.getViewport().setBackground(COLOR_PANEL);
        tableScroll.setBackground(COLOR_PANEL);
        
        // Add double click/mouse event listener to delete/modify cart items
        cartTable.addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                int row = cartTable.getSelectedRow();
                if (row >= 0 && e.getClickCount() == 2) {
                    // Ask to reduce qty, add notes, or remove
                    CartItem ci = cart.get(row);
                    String[] options = {"+1 Qty", "-1 Qty", "Add/Edit Note", "Remove Item", "Cancel"};
                    int choice = JOptionPane.showOptionDialog(MunchPOSApp.this, 
                        "Select action for " + ci.getItem().getName() + ":",
                        "Update Cart Item",
                        JOptionPane.DEFAULT_OPTION, JOptionPane.PLAIN_MESSAGE, null, options, options[0]);
                    
                    if (choice == 0) { // +1
                        ci.setQuantity(ci.getQuantity() + 1);
                    } else if (choice == 1) { // -1
                        if (ci.getQuantity() > 1) {
                            ci.setQuantity(ci.getQuantity() - 1);
                        } else {
                            cart.remove(row);
                        }
                    } else if (choice == 2) { // Note
                        String noteVal = JOptionPane.showInputDialog(MunchPOSApp.this, "Enter instructions/notes:", ci.getNotes());
                        if (noteVal != null) {
                            ci.setNotes(noteVal);
                        }
                    } else if (choice == 3) { // Delete
                        cart.remove(row);
                    }
                    refreshCartTable();
                    calculateCartTotals();
                }
            }
        });

        // Checkout Client inputs panel
        JPanel inputPanel = new JPanel(new GridLayout(4, 2, 8, 8));
        inputPanel.setBackground(COLOR_PANEL);

        JLabel lblCust = new JLabel("Customer Name:");
        lblCust.setFont(new Font("Segoe UI", Font.BOLD, 11));
        lblCust.setForeground(COLOR_TEXT_MUTED);
        txtCustomerName = new JTextField();
        styleTextField(txtCustomerName);

        JLabel lblTable = new JLabel("Table Number:");
        lblTable.setFont(new Font("Segoe UI", Font.BOLD, 11));
        lblTable.setForeground(COLOR_TEXT_MUTED);
        txtTableNumber = new JTextField();
        styleTextField(txtTableNumber);

        JLabel lblDisc = new JLabel("Apply Discount:");
        lblDisc.setFont(new Font("Segoe UI", Font.BOLD, 11));
        lblDisc.setForeground(COLOR_TEXT_MUTED);
        String[] discOptions = {"0% (None)", "5% Discount", "10% SC/PWD", "20% Promo"};
        cmbDiscount = new JComboBox<>(discOptions);
        styleComboBox(cmbDiscount);
        cmbDiscount.addActionListener(e -> calculateCartTotals());

        JLabel lblPay = new JLabel("Payment Mode:");
        lblPay.setFont(new Font("Segoe UI", Font.BOLD, 11));
        lblPay.setForeground(COLOR_TEXT_MUTED);
        String[] payOptions = {"Cash", "Credit Card", "E-Wallet"};
        cmbPaymentMethod = new JComboBox<>(payOptions);
        styleComboBox(cmbPaymentMethod);

        inputPanel.add(lblCust); inputPanel.add(txtCustomerName);
        inputPanel.add(lblTable); inputPanel.add(txtTableNumber);
        inputPanel.add(lblDisc); inputPanel.add(cmbDiscount);
        inputPanel.add(lblPay); inputPanel.add(cmbPaymentMethod);

        // Math totals display
        JPanel mathPanel = new JPanel(new GridLayout(3, 2, 4, 4));
        mathPanel.setBackground(COLOR_PANEL);
        mathPanel.setBorder(new EmptyBorder(8, 0, 8, 0));

        JLabel lblSub = new JLabel("Subtotal:");
        lblSub.setForeground(COLOR_TEXT_MUTED);
        lblSubtotalVal = new JLabel("₱0.00");
        lblSubtotalVal.setForeground(COLOR_TEXT_LIGHT);
        lblSubtotalVal.setHorizontalAlignment(JLabel.RIGHT);

        JLabel lblTax = new JLabel("Tax (12% VAT):");
        lblTax.setForeground(COLOR_TEXT_MUTED);
        lblTaxVal = new JLabel("₱0.00");
        lblTaxVal.setForeground(COLOR_TEXT_LIGHT);
        lblTaxVal.setHorizontalAlignment(JLabel.RIGHT);

        JLabel lblTotal = new JLabel("Grand Total:");
        lblTotal.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lblTotal.setForeground(COLOR_TEXT_LIGHT);
        lblTotalVal = new JLabel("₱0.00");
        lblTotalVal.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblTotalVal.setForeground(COLOR_ACCENT);
        lblTotalVal.setHorizontalAlignment(JLabel.RIGHT);

        mathPanel.add(lblSub); mathPanel.add(lblSubtotalVal);
        mathPanel.add(lblTax); mathPanel.add(lblTaxVal);
        mathPanel.add(lblTotal); mathPanel.add(lblTotalVal);

        // Payment input tender
        JPanel tenderPanel = new JPanel(new BorderLayout(8, 0));
        tenderPanel.setBackground(COLOR_PANEL);
        JLabel lblTender = new JLabel("Tender Cash:  ₱");
        lblTender.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblTender.setForeground(COLOR_TEXT_LIGHT);
        txtAmountTendered = new JTextField();
        styleTextField(txtAmountTendered);
        txtAmountTendered.setHorizontalAlignment(JTextField.RIGHT);
        
        tenderPanel.add(lblTender, BorderLayout.WEST);
        tenderPanel.add(txtAmountTendered, BorderLayout.CENTER);

        // Checkout Action button
        JButton btnCheckout = new JButton("PLACE ORDER & PRINT CHECK");
        btnCheckout.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btnCheckout.setBackground(COLOR_ACCENT);
        btnCheckout.setForeground(COLOR_BG);
        btnCheckout.setFocusPainted(false);
        btnCheckout.setBorder(BorderFactory.createEmptyBorder(12, 0, 12, 0));
        btnCheckout.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnCheckout.addActionListener(e -> {
            handlePlaceOrderCheckout();
        });

        // Assemble Right
        JPanel centerCartPanel = new JPanel(new BorderLayout(0, 10));
        centerCartPanel.setBackground(COLOR_PANEL);
        centerCartPanel.add(tableScroll, BorderLayout.CENTER);
        centerCartPanel.add(inputPanel, BorderLayout.SOUTH);

        JPanel southTotalsPanel = new JPanel(new BorderLayout(0, 10));
        southTotalsPanel.setBackground(COLOR_PANEL);
        southTotalsPanel.add(mathPanel, BorderLayout.NORTH);
        southTotalsPanel.add(tenderPanel, BorderLayout.CENTER);
        southTotalsPanel.add(btnCheckout, BorderLayout.SOUTH);

        rightPanel.add(centerCartPanel, BorderLayout.CENTER);
        rightPanel.add(southTotalsPanel, BorderLayout.SOUTH);

        registerPanel.add(rightPanel, BorderLayout.EAST);
    }

    private void styleTextField(JTextField tf) {
        tf.setBackground(COLOR_BG);
        tf.setForeground(COLOR_TEXT_LIGHT);
        tf.setCaretColor(COLOR_TEXT_LIGHT);
        tf.setBorder(BorderFactory.createCompoundBorder(
            new LineBorder(COLOR_BORDER, 1),
            BorderFactory.createEmptyBorder(4, 8, 4, 8)
        ));
        tf.setFont(new Font("Segoe UI", Font.PLAIN, 12));
    }

    private void styleComboBox(JComboBox<String> cb) {
        cb.setBackground(COLOR_BG);
        cb.setForeground(COLOR_TEXT_LIGHT);
        cb.setFocusable(false);
        cb.setFont(new Font("Segoe UI", Font.PLAIN, 12));
    }

    private void refreshCartTable() {
        cartTableModel.setRowCount(0);
        for (CartItem ci : cart) {
            String name = ci.getItem().getName();
            if (!ci.getNotes().isEmpty()) {
                name += " (" + ci.getNotes() + ")";
            }
            cartTableModel.addRow(new Object[]{
                name,
                ci.getQuantity(),
                "₱" + String.format("%.2f", ci.getItem().getPrice() * ci.getQuantity())
            });
        }
    }

    private void calculateCartTotals() {
        double subtotal = 0;
        for (CartItem ci : cart) {
            subtotal += ci.getItem().getPrice() * ci.getQuantity();
        }

        // Get discount percent
        double discRate = 0;
        int discSel = cmbDiscount.getSelectedIndex();
        if (discSel == 1) discRate = 5;
        else if (discSel == 2) discRate = 10;
        else if (discSel == 3) discRate = 20;

        double discAmount = subtotal * (discRate / 100);
        double discountedSub = subtotal - discAmount;
        double tax = discountedSub * 0.12; // 12% standard PH VAT
        double serviceCharge = cart.isEmpty() ? 0 : 3.00; // Flat charge
        double total = discountedSub + tax + serviceCharge;

        lblSubtotalVal.setText("₱" + String.format("%.2f", subtotal));
        lblTaxVal.setText("₱" + String.format("%.2f", tax));
        lblTotalVal.setText("₱" + String.format("%.2f", total));
    }

    private void handleClearCart() {
        cart.clear();
        refreshCartTable();
        calculateCartTotals();
        txtCustomerName.setText("");
        txtTableNumber.setText("");
        txtAmountTendered.setText("");
        cmbDiscount.setSelectedIndex(0);
        cmbPaymentMethod.setSelectedIndex(0);
    }

    private void handlePlaceOrderCheckout() {
        if (cart.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Order cart is empty! Add food items to proceed.", "POS Validation", JOptionPane.WARNING_MESSAGE);
            return;
        }

        // Calculate Totals again
        double subtotal = 0;
        for (CartItem ci : cart) {
            subtotal += ci.getItem().getPrice() * ci.getQuantity();
        }

        double discRate = 0;
        int discSel = cmbDiscount.getSelectedIndex();
        if (discSel == 1) discRate = 5;
        else if (discSel == 2) discRate = 10;
        else if (discSel == 3) discRate = 20;

        double discAmount = subtotal * (discRate / 100);
        double discountedSub = subtotal - discAmount;
        double tax = discountedSub * 0.12;
        double serviceCharge = 3.00;
        double total = discountedSub + tax + serviceCharge;

        // Tender validation
        String payment = (String) cmbPaymentMethod.getSelectedItem();
        double tendered = total;
        if ("Cash".equals(payment)) {
            String tenderStr = txtAmountTendered.getText().trim();
            if (tenderStr.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Enter the amount of cash tendered by the customer.", "POS Validation", JOptionPane.WARNING_MESSAGE);
                return;
            }
            try {
                tendered = Double.parseDouble(tenderStr);
                if (tendered < total) {
                    JOptionPane.showMessageDialog(this, "Tendered amount is less than the total balance of ₱" + String.format("%.2f", total), "Insufficient Cash", JOptionPane.WARNING_MESSAGE);
                    return;
                }
            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(this, "Invalid number formatted for cash tendered.", "POS Validation", JOptionPane.WARNING_MESSAGE);
                return;
            }
        }

        double change = tendered - total;

        // Sequence ID numbers
        int nextNo = 101;
        if (!ordersList.isEmpty()) {
            int maxNo = 0;
            for (Order o : ordersList) {
                if (o.getOrderNumber() > maxNo) maxNo = o.getOrderNumber();
            }
            nextNo = maxNo + 1;
        }

        String orderId = "ord_" + UUID.randomUUID().toString().substring(0, 8);
        String timestamp = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date());

        Order order = new Order(
            orderId,
            nextNo,
            new ArrayList<>(cart),
            subtotal,
            tax,
            discRate,
            discAmount,
            serviceCharge,
            total,
            tendered,
            change,
            payment,
            timestamp,
            CASHIER_NAME,
            txtCustomerName.getText().trim().isEmpty() ? "Walk-in Customer" : txtCustomerName.getText().trim(),
            txtTableNumber.getText().trim().isEmpty() ? "N/A" : txtTableNumber.getText().trim(),
            "Paid"
        );

        // CREATE SQL Database Persistence Query (CRUD: Create)
        boolean dbSaved = DatabaseManager.saveOrder(order);
        if (dbSaved) {
            ordersList.add(0, order); // Add to local memory history list at top
            btnNavLedger.setText("Orders Ledger & Audit (" + ordersList.size() + ")");
            
            // Open print preview receipt JDialog
            openReceiptViewModal(order);
            
            // Clear current register variables
            handleClearCart();
        } else {
            JOptionPane.showMessageDialog(this, "Failed to write ticket transaction to database server! Try again.", "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void buildLedgerView() {
        ledgerPanel = new JPanel(new BorderLayout(0, 15));
        ledgerPanel.setBackground(COLOR_BG);
        ledgerPanel.setBorder(new EmptyBorder(15, 15, 15, 15));

        // View Header bar
        JPanel ledgerHeader = new JPanel(new BorderLayout());
        ledgerHeader.setBackground(COLOR_BG);
        JLabel lblTitle = new JLabel("Audit Ledger - Completed SQL Transactions");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblTitle.setForeground(COLOR_TEXT_LIGHT);
        ledgerHeader.add(lblTitle, BorderLayout.WEST);
        
        JButton btnRefresh = new JButton("↻ Refresh JDBC Data");
        btnRefresh.setFont(new Font("Segoe UI", Font.BOLD, 11));
        btnRefresh.setBackground(COLOR_CARD);
        btnRefresh.setForeground(COLOR_TEXT_LIGHT);
        btnRefresh.setFocusPainted(false);
        btnRefresh.setBorder(BorderFactory.createEmptyBorder(6, 12, 6, 12));
        btnRefresh.addActionListener(e -> {
            loadDataFromDatabase();
            refreshLedgerTable();
            btnNavLedger.setText("Orders Ledger & Audit (" + ordersList.size() + ")");
        });
        ledgerHeader.add(btnRefresh, BorderLayout.EAST);
        ledgerPanel.add(ledgerHeader, BorderLayout.NORTH);

        // Tables layout showing list of orders
        String[] cols = {"Order #", "Timestamp", "Customer", "Table", "Method", "Total", "Status"};
        ledgerTableModel = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };

        JTable tableLedger = new JTable(ledgerTableModel);
        tableLedger.setBackground(COLOR_PANEL);
        tableLedger.setForeground(COLOR_TEXT_LIGHT);
        tableLedger.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        tableLedger.setRowHeight(36);
        tableLedger.setGridColor(COLOR_BORDER);
        tableLedger.setSelectionBackground(COLOR_CARD);
        tableLedger.setSelectionForeground(COLOR_ACCENT);

        JScrollPane scroll = new JScrollPane(tableLedger);
        scroll.setBorder(new LineBorder(COLOR_BORDER, 1));
        scroll.getViewport().setBackground(COLOR_PANEL);
        scroll.setBackground(COLOR_PANEL);

        // Double click to view details or refund transaction (CRUD: Update)
        tableLedger.addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                int row = tableLedger.getSelectedRow();
                if (row >= 0 && e.getClickCount() == 2) {
                    Order selectedOrder = ordersList.get(row);
                    openReceiptViewModal(selectedOrder);
                }
            }
        });

        ledgerPanel.add(scroll, BorderLayout.CENTER);
    }

    private void refreshLedgerTable() {
        ledgerTableModel.setRowCount(0);
        for (Order o : ordersList) {
            ledgerTableModel.addRow(new Object[]{
                "#" + o.getOrderNumber(),
                o.getTimestamp(),
                o.getCustomerName(),
                o.getTableNumber(),
                o.getPaymentMethod(),
                "₱" + String.format("%.2f", o.getTotal()),
                o.getStatus()
            });
        }
    }

    private void openReceiptViewModal(Order order) {
        JDialog dialog = new JDialog(this, "Order Receipt Check #" + order.getOrderNumber(), true);
        dialog.setSize(380, 520);
        dialog.setLocationRelativeTo(this);
        dialog.getContentPane().setBackground(COLOR_PANEL);
        
        JPanel container = new JPanel(new BorderLayout(0, 15));
        container.setBackground(COLOR_PANEL);
        container.setBorder(new EmptyBorder(20, 20, 20, 20));

        // Text area mimicking ticket roll
        JTextArea receiptText = new JTextArea();
        receiptText.setEditable(false);
        receiptText.setBackground(new Color(28, 28, 30));
        receiptText.setForeground(new Color(228, 228, 231));
        receiptText.setFont(new Font("Monospaced", Font.PLAIN, 12));
        receiptText.setMargin(new Insets(10, 10, 10, 10));

        // Formulating physical receipt layout
        StringBuilder sb = new StringBuilder();
        sb.append("         === MUNCHPOS RECEIPT ===\n");
        sb.append("   SM Mall, Butuan City, Philippines\n");
        sb.append("----------------------------------------\n");
        sb.append("Order Ref: ").append(order.getId()).append("\n");
        sb.append("Ticket No: #").append(order.getOrderNumber()).append("\n");
        sb.append("Timestamp: ").append(order.getTimestamp()).append("\n");
        sb.append("Cashier  : ").append(order.getCashierName()).append("\n");
        sb.append("Customer : ").append(order.getCustomerName()).append("\n");
        sb.append("Table No : ").append(order.getTableNumber()).append("\n");
        sb.append("Status   : ").append(order.getStatus().toUpperCase()).append("\n");
        sb.append("----------------------------------------\n");
        
        for (CartItem ci : order.getItems()) {
            String name = ci.getItem().getName();
            if (name.length() > 20) name = name.substring(0, 18) + "..";
            sb.append(String.format("%-22s %2d  ₱%6.2f\n", 
                name, 
                ci.getQuantity(), 
                ci.getItem().getPrice() * ci.getQuantity()));
            if (ci.getNotes() != null && !ci.getNotes().isEmpty()) {
                sb.append("  * Note: ").append(ci.getNotes()).append("\n");
            }
        }
        
        sb.append("----------------------------------------\n");
        sb.append(String.format("Subtotal:               ₱%12.2f\n", order.getSubtotal()));
        sb.append(String.format("Discount (%.0f%%):        -₱%12.2f\n", order.getDiscountRate(), order.getDiscountAmount()));
        sb.append(String.format("VAT Tax (12%%):          ₱%12.2f\n", order.getTax()));
        sb.append(String.format("Service Fee:            ₱%12.2f\n", order.getServiceCharge()));
        sb.append("----------------------------------------\n");
        sb.append(String.format("GRAND TOTAL:            ₱%12.2f\n", order.getTotal()));
        sb.append(String.format("Tendered:               ₱%12.2f\n", order.getAmountTendered()));
        sb.append(String.format("Change:                 ₱%12.2f\n", order.getChange()));
        sb.append("----------------------------------------\n");
        sb.append("    Thank you for eating with us!\n");

        receiptText.setText(sb.toString());
        JScrollPane scroll = new JScrollPane(receiptText);
        scroll.setBorder(new LineBorder(COLOR_BORDER, 1));
        container.add(scroll, BorderLayout.CENTER);

        // Modal Action Button Controls (Refund audit, Close)
        JPanel buttonRow = new JPanel(new GridLayout(1, 2, 10, 0));
        buttonRow.setBackground(COLOR_PANEL);

        JButton btnClose = new JButton("Close Receipt");
        styleDialogButton(btnClose, COLOR_CARD, COLOR_TEXT_LIGHT);
        btnClose.addActionListener(e -> dialog.dispose());

        JButton btnRefund = new JButton("Refund Order Ticket");
        if ("Refunded".equals(order.getStatus())) {
            btnRefund.setEnabled(false);
            styleDialogButton(btnRefund, COLOR_CARD, COLOR_TEXT_MUTED);
        } else {
            styleDialogButton(btnRefund, new Color(185, 28, 28), COLOR_TEXT_LIGHT); // Red-700
            btnRefund.addActionListener(e -> {
                int confirm = JOptionPane.showConfirmDialog(dialog, 
                    "Are you sure you want to refund this order transaction?",
                    "Confirm SQL Database Refund", JOptionPane.YES_NO_OPTION);
                if (confirm == JOptionPane.YES_OPTION) {
                    boolean success = DatabaseManager.refundOrder(order.getId());
                    if (success) {
                        order.setStatus("Refunded");
                        refreshLedgerTable();
                        JOptionPane.showMessageDialog(dialog, "Order refund updated successfully in SQL server database!", "DB Update", JOptionPane.INFORMATION_MESSAGE);
                        dialog.dispose();
                    } else {
                        JOptionPane.showMessageDialog(dialog, "Failed to update record on MySQL server.", "DB Error", JOptionPane.ERROR_MESSAGE);
                    }
                }
            });
        }

        buttonRow.add(btnRefund);
        buttonRow.add(btnClose);
        container.add(buttonRow, BorderLayout.SOUTH);

        dialog.add(container);
        dialog.setVisible(true);
    }

    private void styleDialogButton(JButton btn, Color bg, Color fg) {
        btn.setBackground(bg);
        btn.setForeground(fg);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btn.setFocusPainted(false);
        btn.setBorder(BorderFactory.createEmptyBorder(10, 0, 10, 0));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
    }

    private void initFooterBar() {
        JPanel footer = new JPanel(new BorderLayout());
        footer.setBackground(COLOR_PANEL);
        footer.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(1, 0, 0, 0, COLOR_BORDER),
            new EmptyBorder(8, 20, 8, 20)
        ));

        JLabel lblCopy = new JLabel("© 2026 MunchPOS Group. Real-world Object-Oriented Final Semester Course Project.");
        lblCopy.setFont(new Font("Segoe UI", Font.PLAIN, 10));
        lblCopy.setForeground(COLOR_TEXT_MUTED);

        JLabel lblHealth = new JLabel();
        lblHealth.setFont(new Font("Segoe UI", Font.BOLD, 10));
        if (DatabaseManager.isSQLiteMode()) {
            lblHealth.setText("Offline Database Status: Running (SQLite Fallback)");
            lblHealth.setForeground(new Color(245, 158, 11)); // Amber-500
        } else {
            lblHealth.setText("MySQL JDBC Status: Connected (Active Localhost)");
            lblHealth.setForeground(new Color(16, 185, 129)); // Emerald-500
        }

        footer.add(lblCopy, BorderLayout.WEST);
        footer.add(lblHealth, BorderLayout.EAST);
        add(footer, BorderLayout.SOUTH);
    }

    public static void main(String[] args) {
        // Run with cross-platform native Look & Feel to preserve dark backgrounds cleanly
        try {
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }
        
        // Launch Swing Application Thread
        SwingUtilities.invokeLater(MunchPOSApp::new);
    }
}
