package com.example.devsecops;

import java.time.LocalDateTime;
import java.util.UUID;

public class NotificationDTO {

    private String id;
    private String title;
    private String message;
    private String type;
    private String username;
    private LocalDateTime timestamp;

    public NotificationDTO(String title, String message, String type, String username) {
        this.id = UUID.randomUUID().toString(); // ✅ unique
        this.title = title;
        this.message = message;
        this.type = type;
        this.username = username;
        this.timestamp = LocalDateTime.now();
    }

    public String getId() { return id; }
    public String getTitle() { return title; }
    public String getMessage() { return message; }
    public String getType() { return type; }
    public String getUsername() { return username; }
    public LocalDateTime getTimestamp() { return timestamp; }
}