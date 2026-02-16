package com.zygrospsgen.passwordmanager;

public class PasswordEntry {
    private int passId;
    private int userId;
    private String siteName;
    private String siteUsername;
    private String password;
    private String createdAt;

    // Constructor
    public PasswordEntry(int passId, int userId, String siteName,
                         String siteUsername, String password, String createdAt) {
        this.passId = passId;
        this.userId = userId;
        this.siteName = siteName;
        this.siteUsername = siteUsername;
        this.password = password;
        this.createdAt = createdAt;
    }

    // Getters (important for JavaFX TableView binding)
    public int getPassId() { return passId; }
    public int getUserId() { return userId; }
    public String getSiteName() { return siteName; }
    public String getSiteUsername() { return siteUsername; }
    public String getPassword() { return password; }
    public String getCreatedAt() { return createdAt; }

    @Override
    public String toString() {
        return "Site: " + siteName +
                ", Username: " + siteUsername +
                ", Password: " + password +
                ", Created: " + createdAt;
    }
}
