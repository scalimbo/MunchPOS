package java_src;

public abstract class MenuItem {
    private String id;
    private String name;
    private double price;
    private String category;
    private String description;
    private String color;
    private boolean available;
    private String imagePath;

    public MenuItem(String id, String name, double price, String category, String description, String color, boolean available, String imagePath) {
        this.id = id;
        this.name = name;
        this.price = price;
        this.category = category;
        this.description = description;
        this.color = color;
        this.available = available;
        this.imagePath = imagePath;
    }

    // Getters and Setters (Encapsulation)
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public double getPrice() { return price; }
    public void setPrice(double price) { this.price = price; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getColor() { return color; }
    public void setColor(String color) { this.color = color; }

    public boolean isAvailable() { return available; }
    public void setAvailable(boolean available) { this.available = available; }

    public String getImagePath() { return imagePath; }
    public void setImagePath(String imagePath) { this.imagePath = imagePath; }

    // Polymorphic abstract method
    public abstract String getFormattedDetails();
}
