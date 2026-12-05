package com.verity.verity.models;

import java.io.Serializable;

public class User implements Serializable {
    private String uid;
    private String displayName;
    private String email;
    private long createdAt;
    private int totalVerifications;
    private boolean isGuest;

    public User() {}

    public User(String uid, String displayName, String email, long createdAt, int totalVerifications, boolean isGuest) {
        this.uid = uid;
        this.displayName = displayName;
        this.email = email;
        this.createdAt = createdAt;
        this.totalVerifications = totalVerifications;
        this.isGuest = isGuest;
    }

    public String getUid() { return uid; }
    public void setUid(String uid) { this.uid = uid; }

    public String getDisplayName() { return displayName; }
    public void setDisplayName(String displayName) { this.displayName = displayName; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public long getCreatedAt() { return createdAt; }
    public void setCreatedAt(long createdAt) { this.createdAt = createdAt; }

    public int getTotalVerifications() { return totalVerifications; }
    public void setTotalVerifications(int totalVerifications) { this.totalVerifications = totalVerifications; }

    public boolean isGuest() { return isGuest; }
    public void setGuest(boolean guest) { isGuest = guest; }
}
