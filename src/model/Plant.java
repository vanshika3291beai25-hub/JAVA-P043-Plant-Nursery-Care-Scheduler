package model;

public class Plant {
    private int id;
    private String species;
    private String category; // e.g., Succulent, Tropical, Flowering
    private int quantity;
    private double purchaseCost;
    private double sellingPrice;
    private int wateringInterval;
    private int fertilizingInterval;
    private int inspectionInterval;
    private int daysSinceLastCare;
    private int damagedCount;

    public Plant(int id, String species, String category, int quantity,
                 double purchaseCost, double sellingPrice,
                 int wateringInterval, int fertilizingInterval, int inspectionInterval,
                 int daysSinceLastCare, int damagedCount) {
        this.id = id;
        this.species = species;
        this.category = category;
        this.quantity = quantity;
        this.purchaseCost = purchaseCost;
        this.sellingPrice = sellingPrice;
        this.wateringInterval = wateringInterval;
        this.fertilizingInterval = fertilizingInterval;
        this.inspectionInterval = inspectionInterval;
        this.daysSinceLastCare = daysSinceLastCare;
        this.damagedCount = damagedCount;
    }

    // Getters & Setters
    public int getId() { return id; }
    public String getSpecies() { return species; }
    public String getCategory() { return category; }
    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }
    public double getPurchaseCost() { return purchaseCost; }
    public double getSellingPrice() { return sellingPrice; }
    public int getWateringInterval() { return wateringInterval; }
    public int getFertilizingInterval() { return fertilizingInterval; }
    public int getInspectionInterval() { return inspectionInterval; }
    public int getDaysSinceLastCare() { return daysSinceLastCare; }
    public void setDaysSinceLastCare(int days) { this.daysSinceLastCare = days; }
    public int getDamagedCount() { return damagedCount; }
    public void setDamagedCount(int damagedCount) { this.damagedCount = damagedCount; }

    public boolean isCarePending() {
        return daysSinceLastCare >= wateringInterval ||
               daysSinceLastCare >= fertilizingInterval ||
               daysSinceLastCare >= inspectionInterval;
    }

    @Override
    public String toString() {
        return String.format("ID:%d | %-15s | Cat:%-10s | Qty:%d | Buy:₹%.1f | Sell:₹%.1f | DaysNoCare:%d",
                id, species, category, quantity, purchaseCost, sellingPrice, daysSinceLastCare);
    }
}