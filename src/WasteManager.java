import java.util.ArrayList;
import java.util.Locale;
import java.util.Scanner;

public class WasteManager {
    // Illustrative rates only; these are not guaranteed market prices.
    private static final double PLASTIC_RATE_PER_KG = 15.0;
    private static final double PAPER_RATE_PER_KG = 10.0;
    private static final double METAL_RATE_PER_KG = 30.0;
    private static final double E_WASTE_RATE_PER_KG = 50.0;
    private static final double OTHER_RATE_PER_KG = 5.0;

    private final ArrayList<WasteMaterial> wasteMaterials = new ArrayList<>();
    private final Scanner scanner;
    private final UserManager userManager;
    private int nextMaterialId = 1;

    public WasteManager(Scanner scanner, UserManager userManager) {
        this.scanner = scanner;
        this.userManager = userManager;
    }

    public void addWasteMaterials() {
        int userId = readRegisteredUserId();
        if (userId == -1) {
            return;
        }

        String addAnother;
        do {
            addOneMaterial(userId);
            addAnother = readYesOrNo("Add another material for this user? (Y/N): ");
        } while (addAnother.equalsIgnoreCase("Y"));
    }

    public void displayWasteRecordsForUser() {
        int userId = readRegisteredUserId();
        if (userId == -1) {
            return;
        }

        ArrayList<WasteMaterial> materialSnapshot = getWasteMaterials();
        double totalWeight = 0;
        double totalEstimatedValue = 0;
        boolean foundMaterials = false;

        System.out.println("\nEstimated values use illustrative rates, not guaranteed market prices.");
        System.out.println("Waste materials for User ID " + userId + ":");
        for (WasteMaterial material : materialSnapshot) {
            if (material.getUserId() == userId) {
                foundMaterials = true;
                double pricePerKg = getPricePerKg(material.getWasteCategory());
                double estimatedValue = material.getWeightInKilograms() * pricePerKg;

                displayMaterialDetails(material, pricePerKg, estimatedValue);

                totalWeight += material.getWeightInKilograms();
                totalEstimatedValue += estimatedValue;
            }
        }

        if (!foundMaterials) {
            System.out.println("No waste materials found for User ID " + userId + ".");
            return;
        }

        System.out.println("------------------------------");
        System.out.printf(Locale.US, "Total weight: %.2f kg%n", totalWeight);
        System.out.printf(Locale.US, "Total estimated value: ₹%.2f%n", totalEstimatedValue);
    }

    public void updateWasteRecord() {
        WasteMaterial material = readMaterialById();
        if (material == null) {
            return;
        }

        System.out.println("Current material details:");
        displayMaterialDetails(material, getPricePerKg(material.getWasteCategory()),
                material.getWeightInKilograms() * getPricePerKg(material.getWasteCategory()));

        String updatedName = readMaterialName();
        String updatedCategory = readWasteCategory();
        double updatedWeight = readPositiveWeight();

        synchronized (wasteMaterials) {
            material.setMaterialName(updatedName);
            material.setWasteCategory(updatedCategory);
            material.setWeightInKilograms(updatedWeight);
        }
        System.out.println("Waste record updated successfully.");
    }

    public void deleteWasteRecord() {
        WasteMaterial material = readMaterialById();
        if (material == null) {
            return;
        }

        System.out.println("Selected material details:");
        double pricePerKg = getPricePerKg(material.getWasteCategory());
        double estimatedValue = material.getWeightInKilograms() * pricePerKg;
        displayMaterialDetails(material, pricePerKg, estimatedValue);

        String confirmation = readYesOrNo("Delete this waste record? (Y/N): ");
        if (confirmation.equalsIgnoreCase("Y")) {
            synchronized (wasteMaterials) {
                wasteMaterials.remove(material);
            }
            System.out.println("Waste record deleted successfully.");
        } else {
            System.out.println("Deletion cancelled.");
        }
    }

    private int readRegisteredUserId() {
        System.out.print("Enter the registered User ID: ");
        String userIdInput = scanner.nextLine().trim();
        int userId;

        try {
            userId = Integer.parseInt(userIdInput);
        } catch (NumberFormatException exception) {
            System.out.println("Invalid User ID. Please enter a number.");
            return -1;
        }

        if (!userManager.hasUserId(userId)) {
            System.out.println("No user found with ID " + userId + ". Register a user first.");
            return -1;
        }
        return userId;
    }

    private WasteMaterial readMaterialById() {
        System.out.print("Enter the Material ID: ");
        String materialIdInput = scanner.nextLine().trim();
        int materialId;

        try {
            materialId = Integer.parseInt(materialIdInput);
        } catch (NumberFormatException exception) {
            System.out.println("Invalid Material ID. Please enter a number.");
            return null;
        }

        synchronized (wasteMaterials) {
            for (WasteMaterial material : wasteMaterials) {
                if (material.getMaterialId() == materialId) {
                    return material;
                }
            }
        }

        System.out.println("No waste record found with Material ID " + materialId + ".");
        return null;
    }

    private void addOneMaterial(int userId) {
        String materialName = readMaterialName();
        String wasteCategory = readWasteCategory();
        double weight = readPositiveWeight();

        int registeredMaterialId;
        synchronized (wasteMaterials) {
            registeredMaterialId = nextMaterialId;
            WasteMaterial material = new WasteMaterial(
                    registeredMaterialId, userId, materialName, wasteCategory, weight);
            wasteMaterials.add(material);
            nextMaterialId++;
        }
        System.out.println("Waste material added successfully. Material ID: " + registeredMaterialId);
    }

    private String readMaterialName() {
        String materialName;
        do {
            System.out.print("Enter material name: ");
            materialName = scanner.nextLine().trim();
            if (materialName.isEmpty()) {
                System.out.println("Material name cannot be empty.");
            }
        } while (materialName.isEmpty());
        return materialName;
    }

    private String readWasteCategory() {
        while (true) {
            System.out.println("Select waste category:");
            System.out.println("1. Plastic");
            System.out.println("2. Paper");
            System.out.println("3. Metal");
            System.out.println("4. E-Waste");
            System.out.println("5. Other");
            System.out.print("Enter category choice: ");

            String choice = scanner.nextLine().trim();
            switch (choice) {
                case "1":
                    return "Plastic";
                case "2":
                    return "Paper";
                case "3":
                    return "Metal";
                case "4":
                    return "E-Waste";
                case "5":
                    return "Other";
                default:
                    System.out.println("Invalid category. Please choose from 1 to 5.");
            }
        }
    }

    private double readPositiveWeight() {
        while (true) {
            System.out.print("Enter weight in kilograms: ");
            String weightInput = scanner.nextLine().trim();

            try {
                double weight = Double.parseDouble(weightInput);
                if (Double.isFinite(weight) && weight > 0) {
                    return weight;
                }
            } catch (NumberFormatException exception) {
                // Show the same validation message for text and non-positive numbers.
            }

            System.out.println("Weight must be a number greater than zero.");
        }
    }

    private String readYesOrNo(String prompt) {
        while (true) {
            System.out.print(prompt);
            String answer = scanner.nextLine().trim();
            if (answer.equalsIgnoreCase("Y") || answer.equalsIgnoreCase("N")) {
                return answer;
            }
            System.out.println("Please enter Y or N.");
        }
    }

    private void displayMaterialDetails(WasteMaterial material, double pricePerKg,
                                        double estimatedValue) {
        System.out.println("------------------------------");
        System.out.println("Material ID: " + material.getMaterialId());
        System.out.println("User ID: " + material.getUserId());
        System.out.println("Material name: " + material.getMaterialName());
        System.out.println("Category: " + material.getWasteCategory());
        System.out.printf(Locale.US, "Weight in kg: %.2f%n",
                material.getWeightInKilograms());
        System.out.printf(Locale.US, "Price per kg: ₹%.2f%n", pricePerKg);
        System.out.printf(Locale.US, "Estimated value: ₹%.2f%n", estimatedValue);
    }

    private double getPricePerKg(String category) {
        switch (category) {
            case "Plastic":
                return PLASTIC_RATE_PER_KG;
            case "Paper":
                return PAPER_RATE_PER_KG;
            case "Metal":
                return METAL_RATE_PER_KG;
            case "E-Waste":
                return E_WASTE_RATE_PER_KG;
            case "Other":
                return OTHER_RATE_PER_KG;
            default:
                throw new IllegalArgumentException("Unknown waste category: " + category);
        }
    }

    public double getPricePerKgForCategory(String category) {
        return getPricePerKg(category);
    }

    public double calculateEstimatedValue(WasteMaterial material) {
        return material.getWeightInKilograms() * getPricePerKg(material.getWasteCategory());
    }

    public ArrayList<WasteMaterial> getWasteMaterials() {
        ArrayList<WasteMaterial> materialSnapshot = new ArrayList<>();
        synchronized (wasteMaterials) {
            for (WasteMaterial material : wasteMaterials) {
                materialSnapshot.add(new WasteMaterial(
                        material.getMaterialId(),
                        material.getUserId(),
                        material.getMaterialName(),
                        material.getWasteCategory(),
                        material.getWeightInKilograms()));
            }
        }
        return materialSnapshot;
    }
}
