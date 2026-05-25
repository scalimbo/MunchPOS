package java_src;

public class Dessert extends MenuItem {
    private int calories;

    public Dessert(String id, String name, double price, String description, String color, boolean available, String imagePath, int calories) {
        super(id, name, price, "Desserts", description, color, available, imagePath);
        this.calories = calories;
    }

    public int getCalories() { return calories; }
    public void setCalories(int calories) { this.calories = calories; }

    @Override
    public String getFormattedDetails() {
        return "Sweet Indulgent Dessert (" + calories + " kcal) - " + getDescription();
    }
}
