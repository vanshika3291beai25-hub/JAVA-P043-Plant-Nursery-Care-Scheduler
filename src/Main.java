import db.DatabaseManager;
import model.Plant;
import service.CareAlertMonitor;
import service.NurseryService;
import util.Repository;

import java.util.List;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        DatabaseManager db = new DatabaseManager();
        NurseryService service = new NurseryService();
        CareAlertMonitor monitor = new CareAlertMonitor();

        // Start Consumer Thread for Real-time Care Alerts (Lectures 32-33)
        Thread alertWorker = new Thread(() -> {
            try {
                while (true) {
                    String msg = monitor.consumeAlert();
                    if (msg == null) break;
                    System.out.println("\n[URGENT CARE ALERT] >>> " + msg);
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        });
        alertWorker.setDaemon(true);
        alertWorker.start();

        Scanner sc = new Scanner(System.in);
        System.out.println("=== JAVA-P043: Plant Nursery Care Scheduler (CA-3 Prototype) ===");

        while (true) {
            System.out.println("\n1. Add New Plant Species");
            System.out.println("2. View All Inventory & Trigger Care Alerts");
            System.out.println("3. Record Completed Care Activity");
            System.out.println("4. Record Plant Sale / Damaged Stock");
            System.out.println("5. Generate Reports (Care-Pending, Low-Stock, Survival, Sales)");
            System.out.println("6. Export Inventory to CSV");
            System.out.println("0. Exit");
            System.out.print("Select option: ");

            int choice = sc.nextInt();
            sc.nextLine();

            try {
                if (choice == 0) {
                    monitor.shutdown();
                    break;
                }
                switch (choice) {
                    case 1 -> {
                        System.out.print("Species Name: ");
                        String species = sc.nextLine();
                        System.out.print("Category (Succulent/Tropical/Flowering): ");
                        String cat = sc.nextLine();
                        System.out.print("Quantity: ");
                        int qty = sc.nextInt();
                        System.out.print("Purchase Cost: ");
                        double buy = sc.nextDouble();
                        System.out.print("Selling Price: ");
                        double sell = sc.nextDouble();
                        System.out.print("Days Since Last Care: ");
                        int days = sc.nextInt();

                        int[] rules = service.getScheduleForCategory(cat);
                        db.addPlant(new Plant(0, species, cat, qty, buy, sell, rules[0], rules[1], rules[2], days, 0));
                        System.out.println("Plant added with category schedule: Water every " + rules[0] + "d.");
                    }
                    case 2 -> {
                        service.syncCache();
                        List<Plant> all = db.getAllPlants();
                        Repository.printAllItems(all);
                        // Producer pushes pending care tasks to monitor
                        for (Plant p : all) {
                            if (p.isCarePending()) {
                                monitor.publishAlert(p.getSpecies() + " (ID:" + p.getId() + ") needs care! (" + p.getDaysSinceLastCare() + " days overdue)");
                            }
                        }
                        Thread.sleep(200); // Allow consumer thread to print alert cleanly
                    }
                    case 3 -> {
                        System.out.print("Enter Plant ID cared for: ");
                        int id = sc.nextInt();
                        db.recordCareCompleted(id);
                        System.out.println("Maintenance recorded. Days since last care reset to 0.");
                    }
                    case 4 -> {
                        System.out.print("Enter Plant ID: ");
                        int id = sc.nextInt();
                        sc.nextLine();
                        System.out.print("Type (SALE / DAMAGE): ");
                        String type = sc.nextLine().toUpperCase();
                        System.out.print("Quantity: ");
                        int qty = sc.nextInt();
                        double price = 0;
                        if (type.equals("SALE")) {
                            System.out.print("Unit Selling Price: ");
                            price = sc.nextDouble();
                        }
                        db.recordStockChange(id, type, qty, price);
                        System.out.println(type + " recorded and inventory updated.");
                    }
                    case 5 -> {
                        service.syncCache();
                        System.out.println("\n--- CARE-PENDING REPORT ---");
                        service.getCarePendingPlants().forEach(System.out::println);

                        System.out.println("\n--- LOW-STOCK REPORT (Qty less than 10) ---");
                        service.getLowStockPlants(10).forEach(System.out::println);

                        System.out.printf("\n--- NURSERY METRICS ---\nPlant Survival Rate: %.2f%%\nTotal Sales Revenue: ₹%.2f\n",
                                service.calculateSurvivalRate(), db.getTotalSalesRevenue());
                    }
                    case 6 -> {
                        service.syncCache();
                        service.exportInventoryToCSV("nursery_inventory_backup.csv");
                        System.out.println("Exported successfully to nursery_inventory_backup.csv");
                    }
                }
            } catch (Exception e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
        sc.close();
    }
}