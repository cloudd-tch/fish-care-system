package com.example.fish_care.zip.repository;

import com.example.fish_care.zip.model.Notification;

import java.util.List;
import java.util.Optional;

public interface NotificationRepository {

    Notification create(Notification notification);

    Optional<Notification> findById(int id);

    List<Notification> findByOwnerId(int ownerId);

    int countUnreadByOwnerId(int ownerId);

    boolean markAsRead(int id);

    int markAllAsRead(int ownerId);
}
