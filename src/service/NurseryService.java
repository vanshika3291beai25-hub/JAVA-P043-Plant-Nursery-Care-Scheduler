package service;

import db.DatabaseManager;
import model.Plant;
import util.Repository;

import java.io.*;
import java.sql.SQLException;
import java.util.*;
import java.util.stream.Collectors;

public class NurseryService {
    private final DatabaseManager db = new DatabaseManager();
    private final Repository<Plant> plantCache = new Repository<>();
    // HashMap storing category-wise default schedules: [Watering, Fertilizing, Inspection]
    private final Map<String, int[]> categoryRules = new HashMap<>();

    public NurseryService() {
        categoryRules.put("Succulent", new int[]{10, 30, 14});
        categoryRules.put("Tropical", new int[]{2, 14, 7});
        categoryRules.put("Flowering", new int[]{3, 10, 5});
    }

    public int[] getScheduleForCategory(String category) {
        return categoryRules.getOrDefault(category, new int[]{4, 15, 7});
    }

    public void syncCache() throws SQLException {
        plantCache.clear();
        for (Plant p : db.getAllPlants()) {
            plantCache.add(p);
        }
    }

    // Requirement 3 & 5: Daily Care Task List using Stream API + Comparator + Method Reference
    public List<Plant> getCarePendingPlants() {
        return plantCache.getAll().stream()
                .filter(Plant::isCarePending)
                .sorted(Comparator.comparingInt(Plant::getDaysSinceLastCare).reversed())
                .collect(Collectors.toList());
    }

    // Requirement 5: Low-Stock Report using Stream filter() + limit()
    public List<Plant> getLowStockPlants(int threshold) {
        return plantCache.getAll().stream()
                .filter(p -> p.getQuantity() < threshold)
                .sorted(Comparator.comparingInt(Plant::getQuantity))
                .limit(10)
                .collect(Collectors.toList());
    }

    // Requirement 5: Plant Survival Rate Report using Stream mapToInt()
    public double calculateSurvivalRate() {
        List<Plant> all = plantCache.getAll();
        int healthy = all.stream().mapToInt(Plant::getQuantity).sum();
        int damaged = all.stream().mapToInt(Plant::getDamagedCount).sum();
        int total = healthy + damaged;
        return total == 0 ? 100.0 : (healthy * 100.0) / total;
    }

    // Lectures 49-54: Exception-safe CSV Export using FileWriter & BufferedWriter
    public void exportInventoryToCSV(String filePath) throws IOException {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(filePath))) {
            writer.write("ID,Species,Category,Quantity,PurchaseCost,SellingPrice,DaysSinceCare,Damaged\n");
            for (Plant p : plantCache.getAll()) {
                writer.write(String.format("%d,%s,%s,%d,%.2f,%.2f,%d,%d\n",
                        p.getId(), p.getSpecies(), p.getCategory(), p.getQuantity(),
                        p.getPurchaseCost(), p.getSellingPrice(),
                        p.getDaysSinceLastCare(), p.getDamagedCount()));
            }
        }
    }

    // Lectures 49-54: Exception-safe CSV Import with Validation using FileReader & BufferedReader
    public int importPlantsFromCSV(String filePath) throws IOException, SQLException {
        int imported = 0;
        try (BufferedReader reader = new BufferedReader(new FileReader(filePath))) {
            String line = reader.readLine(); // Skip header
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts.length < 6) continue; // Basic validation
                String species = parts[0].trim();
                String category = parts[1].trim();
                int qty = Integer.parseInt(parts[2].trim());
                double buy = Double.parseDouble(parts[3].trim());
                double sell = Double.parseDouble(parts[4].trim());
                int daysNoCare = Integer.parseInt(parts[5].trim());

                int[] rules = getScheduleForCategory(category);
                db.addPlant(new Plant(0, species, category, qty, buy, sell, rules[0], rules[1], rules[2], daysNoCare, 0));
                imported++;
            }
        }
        syncCache();
        return imported;
    }
}