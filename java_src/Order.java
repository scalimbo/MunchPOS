package java_src;

import java.util.ArrayList;
import java.util.List;

public class Order {
    private String id;
    private int orderNumber;
    private List<CartItem> items;
    private double subtotal;
    private double tax;
    private double discountRate;
    private double discountAmount;
    private double serviceCharge;
    private double total;
    private double amountTendered;
    private double change;
    private String paymentMethod;
    private String timestamp;
    private String cashierName;
    private String customerName;
    private String tableNumber;
    private String status; // e.g. "Paid", "Refunded"

    public Order() {
        this.items = new ArrayList<>();
    }

    public Order(String id, int orderNumber, List<CartItem> items, double subtotal, double tax, 
                 double discountRate, double discountAmount, double serviceCharge, double total, 
                 double amountTendered, double change, String paymentMethod, String timestamp, 
                 String cashierName, String customerName, String tableNumber, String status) {
        this.id = id;
        this.orderNumber = orderNumber;
        this.items = items;
        this.subtotal = subtotal;
        this.tax = tax;
        this.discountRate = discountRate;
        this.discountAmount = discountAmount;
        this.serviceCharge = serviceCharge;
        this.total = total;
        this.amountTendered = amountTendered;
        this.change = change;
        this.paymentMethod = paymentMethod;
        this.timestamp = timestamp;
        this.cashierName = cashierName;
        this.customerName = customerName;
        this.tableNumber = tableNumber;
        this.status = status;
    }

    // Getters and Setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public int getOrderNumber() { return orderNumber; }
    public void setOrderNumber(int orderNumber) { this.orderNumber = orderNumber; }

    public List<CartItem> getItems() { return items; }
    public void setItems(List<CartItem> items) { this.items = items; }

    public double getSubtotal() { return subtotal; }
    public void setSubtotal(double subtotal) { this.subtotal = subtotal; }

    public double getTax() { return tax; }
    public void setTax(double tax) { this.tax = tax; }

    public double getDiscountRate() { return discountRate; }
    public void setDiscountRate(double discountRate) { this.discountRate = discountRate; }

    public double getDiscountAmount() { return discountAmount; }
    public void setDiscountAmount(double discountAmount) { this.discountAmount = discountAmount; }

    public double getServiceCharge() { return serviceCharge; }
    public void setServiceCharge(double serviceCharge) { this.serviceCharge = serviceCharge; }

    public double getTotal() { return total; }
    public void setTotal(double total) { this.total = total; }

    public double getAmountTendered() { return amountTendered; }
    public void setAmountTendered(double amountTendered) { this.amountTendered = amountTendered; }

    public double getChange() { return change; }
    public void setChange(double change) { this.change = change; }

    public String getPaymentMethod() { return paymentMethod; }
    public void setPaymentMethod(String paymentMethod) { this.paymentMethod = paymentMethod; }

    public String getTimestamp() { return timestamp; }
    public void setTimestamp(String timestamp) { this.timestamp = timestamp; }

    public String getCashierName() { return cashierName; }
    public void setCashierName(String cashierName) { this.cashierName = cashierName; }

    public String getCustomerName() { return customerName; }
    public void setCustomerName(String customerName) { this.customerName = customerName; }

    public String getTableNumber() { return tableNumber; }
    public void setTableNumber(String tableNumber) { this.tableNumber = tableNumber; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}
