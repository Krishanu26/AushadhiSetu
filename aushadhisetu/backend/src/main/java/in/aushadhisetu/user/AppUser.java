package in.aushadhisetu.user;

import java.time.LocalDateTime;

public class AppUser {
    private String id;
    private String name;
    private String email;
    private String passwordHash;
    private Role role;
    private LocalDateTime createdAt;

    protected AppUser() {}
    public AppUser(String name, String email, String passwordHash, Role role) {
        this.id = java.util.UUID.randomUUID().toString();
        this.name = name;
        this.email = email.toLowerCase().trim();
        this.passwordHash = passwordHash;
        this.role = role;
        this.createdAt = LocalDateTime.now();
    }
    public String getId() { return id; }
    public String getName() { return name; }
    public String getEmail() { return email; }
    public String getPasswordHash() { return passwordHash; }
    public Role getRole() { return role; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}
