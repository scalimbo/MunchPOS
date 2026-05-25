package java_src;

public class SideDish extends MenuItem {
    private int portionWeightGrams;

    public SideDish(String id, String name, double price, String description, String color, boolean available, String imagePath, int portionWeightGrams) {
        super(id, name, price, "Sides", description, color, available, imagePath);
        this.portionWeightGrams = portionWeightGrams;
    }

    public int getPortionWeightGrams() { return portionWeightGrams; }
    public void setPortionWeightGrams(int portionWeightGrams) { this.portionWeightGrams = portionWeightGrams; }

    @Override
    public String getFormattedDetails() {
        return "Signature Side Portion (" + portionWeightGrams + "g) - " + getDescription();
    }
}
