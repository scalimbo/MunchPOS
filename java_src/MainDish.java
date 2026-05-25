package java_src;

public class MainDish extends MenuItem {
    private boolean isSpicy;

    public MainDish(String id, String name, double price, String description, String color, boolean available, String imagePath, boolean isSpicy) {
        super(id, name, price, "Mains", description, color, available, imagePath);
        this.isSpicy = isSpicy;
    }

    public boolean isSpicy() { return isSpicy; }
    public void setSpicy(boolean spicy) { isSpicy = spicy; }

    @Override
    public String getFormattedDetails() {
        return "Gourmet Main Course" + (isSpicy ? " [🌶️ Spicy]" : "") + " - " + getDescription();
    }
}
