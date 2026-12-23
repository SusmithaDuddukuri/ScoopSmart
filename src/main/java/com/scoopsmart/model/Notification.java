package com.scoopsmart.model;

import jakarta.persistence.*;

@Entity
public class Notification {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String email;
    private String message;
    private long createdAt;
    private boolean seen;

    protected Notification() {}

    public Notification(String email, String message) {
        this.email = email;
        this.message = message;
        this.createdAt = System.currentTimeMillis();
    }

    public Long getId() { return id; }
    public String getMessage() { return message; }
    public long getCreatedAt() { return createdAt; }
    public boolean isSeen() { return seen; }
    public void markSeen() { seen = true; }
}
