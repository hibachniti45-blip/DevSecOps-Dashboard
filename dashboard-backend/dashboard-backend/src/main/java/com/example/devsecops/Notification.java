package com.example.devsecops;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "notifications")
public class Notification {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String title;

    @Column(length = 1000)
    private String message;

    private String type; // success, warning, error, info

    private String username; // null = global

    private LocalDateTime timestamp;

    // ================= CONSTRUCTEURS =================

    public Notification() {}

    public Notification(String title, String message, String type, String username, LocalDateTime timestamp) {
        this.title = title;
        this.message = message;
        this.type = type;
        this.username = username;
        this.timestamp = timestamp;
    }

    // ================= GETTERS & SETTERS =================

    public Long getId() { return id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public LocalDateTime getTimestamp() { return timestamp; }
    public void setTimestamp(LocalDateTime timestamp) { this.timestamp = timestamp; }
}