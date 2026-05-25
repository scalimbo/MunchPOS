package java_src;

public class Beverage extends MenuItem {
    private int volumeMl;

    public Beverage(String id, String name, double price, String description, String color, boolean available, String imagePath, int volumeMl) {
        super(id, name, price, "Beverages", description, color, available, imagePath);
        this.volumeMl = volumeMl;
    }

    public int getVolumeMl() { return volumeMl; }
    public void setVolumeMl(int volumeMl) { this.volumeMl = volumeMl; }

    @Override
    public String getFormattedDetails() {
        return "Refreshing Beverage (" + volumeMl + "ml) - " + getDescription();
    }
}
