package com.example.fish_care.zip.model;

import java.time.LocalDateTime;
import java.util.Objects;

public class Notification {
    private Integer id;
    private Integer ownerId;
    private String message;
    private LocalDateTime createdAt;
    private boolean read;

    public Notification(Integer id,  Integer ownerId, String message, LocalDateTime createdAt, boolean read) {
        this.id = id;
        this.ownerId = ownerId;
        this.message = message;
        this.createdAt = createdAt;
        this.read = read;
    }

    public Notification() {}

    public Integer getId() { return id; }
    public Integer getOwnerId() { return ownerId; }
    public String getMessage() { return message; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public boolean isRead() { return read; }

    public void setId(Integer id) { this.id = id; }
    public void setOwnerId(Integer ownerId) { this.ownerId = ownerId; }
    public void setMessage(String message) { this.message = message; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public  void setRead(boolean read) { this.read = read; }


    @Override
    public boolean equals(Object o) {
        if(this == o)
            return true;
        if (o == null || getClass() != o.getClass()) return false;
        Notification that = (Notification) o;
        return id != null && id.equals(that.id);
    }
    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }

    @Override
    public String toString() {
        return "Notification {id=" + getId() + ", owner id=" + ownerId + ", message=" + message + ", createdAt=" + createdAt + ", read=" + read + "}";
    }
}
