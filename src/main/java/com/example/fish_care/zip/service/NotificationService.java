package com.example.fish_care.zip.service;

import com.example.fish_care.zip.exception.ForbiddenActionException;
import com.example.fish_care.zip.exception.NotFoundException;
import com.example.fish_care.zip.model.Notification;
import com.example.fish_care.zip.repository.NotificationRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

@Service
public class NotificationService {

    private final NotificationRepository notificationRepository;

    public NotificationService(NotificationRepository notificationRepository) {
        this.notificationRepository = notificationRepository;
    }

    public void notifyOwner(Integer ownerId, String message) {
        Notification n = new Notification();
        n.setOwnerId(ownerId);
        n.setMessage(message);
        notificationRepository.create(n);
    }

    // for automatic reminders: skips the message if the same one is still unread
    // or was already created during the last 6 hours
    public void notifyOwnerOnce(Integer ownerId, String message) {
        LocalDateTime limit = LocalDateTime.now().minusHours(6);
        boolean exists = notificationRepository.findByOwnerId(ownerId).stream()
                .anyMatch(n -> n.getMessage().equals(message)
                        && (!n.isRead() || (n.getCreatedAt() != null && n.getCreatedAt().isAfter(limit))));
        if(!exists)
            notifyOwner(ownerId, message);
    }

    public List<Notification> getForOwner(int ownerId) {
        return notificationRepository.findByOwnerId(ownerId);
    }

    public int unreadCount(int ownerId) {
        return notificationRepository.countUnreadByOwnerId(ownerId);
    }

    public void markRead(int ownerId, int notificationId) {
        Notification n = notificationRepository.findById(notificationId)
                .orElseThrow(() -> new NotFoundException("Notification not found: " + notificationId));
        if(!Objects.equals(n.getOwnerId(), ownerId))
            throw new ForbiddenActionException("This notification belongs to another owner");

        notificationRepository.markAsRead(notificationId);
    }

    public int markAllRead(int ownerId) {
        return notificationRepository.markAllAsRead(ownerId);
    }
}
