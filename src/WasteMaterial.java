public class WasteMaterial {
    private int materialId;
    private int userId;
    private String materialName;
    private String wasteCategory;
    private double weightInKilograms;

    public WasteMaterial(int materialId, int userId, String materialName,
                         String wasteCategory, double weightInKilograms) {
        this.materialId = materialId;
        this.userId = userId;
        this.materialName = materialName;
        this.wasteCategory = wasteCategory;
        this.weightInKilograms = weightInKilograms;
    }

    public int getMaterialId() {
        return materialId;
    }

    public void setMaterialId(int materialId) {
        this.materialId = materialId;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public String getMaterialName() {
        return materialName;
    }

    public void setMaterialName(String materialName) {
        this.materialName = materialName;
    }

    public String getWasteCategory() {
        return wasteCategory;
    }

    public void setWasteCategory(String wasteCategory) {
        this.wasteCategory = wasteCategory;
    }

    public double getWeightInKilograms() {
        return weightInKilograms;
    }

    public void setWeightInKilograms(double weightInKilograms) {
        this.weightInKilograms = weightInKilograms;
    }
}
