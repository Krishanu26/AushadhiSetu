package in.aushadhisetu.pharmacy;

import java.time.LocalDateTime;

public class Pharmacy {
    private String id;
    private String ownerId;
    private String name;
    private String address;
    private String city;
    private String state;
    private String pincode;
    private Double latitude;
    private Double longitude;
    private boolean verified;
    private LocalDateTime createdAt;

    protected Pharmacy() {}
    public Pharmacy(String ownerId, String name, String address, String city, String state,
                    String pincode, Double latitude, Double longitude, boolean verified) {
        this.id = java.util.UUID.randomUUID().toString();
        this.ownerId = ownerId; this.name = name; this.address = address; this.city = city;
        this.state = state; this.pincode = pincode; this.latitude = latitude;
        this.longitude = longitude; this.verified = verified; this.createdAt = LocalDateTime.now();
    }
    public String getId() { return id; }
    public String getOwnerId() { return ownerId; }
    public String getName() { return name; }
    public String getAddress() { return address; }
    public String getCity() { return city; }
    public String getState() { return state; }
    public String getPincode() { return pincode; }
    public Double getLatitude() { return latitude; }
    public Double getLongitude() { return longitude; }
    public boolean isVerified() { return verified; }
}
