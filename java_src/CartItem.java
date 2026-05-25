package java_src;

public class CartItem {
    private String id;
    private MenuItem item;
    private int quantity;
    private String notes;

    public CartItem(String id, MenuItem item, int quantity) {
        this(id, item, quantity, "");
    }

    public CartItem(String id, MenuItem item, int quantity, String notes) {
        this.id = id;
        this.item = item;
        this.quantity = quantity;
        this.notes = notes;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public MenuItem getItem() { return item; }
    public void setItem(MenuItem item) { this.item = item; }

    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }
}
