package in.aushadhisetu.medicine;


public class Medicine {
    private String id;
    private String name;
    private String brand;
    private String strength;
    private String dosageForm;
    private boolean prescriptionRequired;

    protected Medicine() {}
    public Medicine(String name, String brand, String strength, String dosageForm, boolean prescriptionRequired) {
        this.id = java.util.UUID.randomUUID().toString();
        this.name = name; this.brand = brand; this.strength = strength;
        this.dosageForm = dosageForm; this.prescriptionRequired = prescriptionRequired;
    }
    public String getId() { return id; }
    public String getName() { return name; }
    public String getBrand() { return brand; }
    public String getStrength() { return strength; }
    public String getDosageForm() { return dosageForm; }
    public boolean isPrescriptionRequired() { return prescriptionRequired; }
}
