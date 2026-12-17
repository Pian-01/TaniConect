package com.taniconnect.backend.service;

import com.taniconnect.backend.dto.NotificationResponse;
import com.taniconnect.backend.entity.Notification;
import com.taniconnect.backend.entity.User;
import com.taniconnect.backend.repository.NotificationRepository;
import com.taniconnect.backend.repository.UserRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class NotificationService {

    private final NotificationRepository notificationRepository;
    private final UserRepository userRepository;

    public NotificationService(
            NotificationRepository notificationRepository,
            UserRepository userRepository
    ) {
        this.notificationRepository = notificationRepository;
        this.userRepository = userRepository;
    }

    @Transactional(readOnly = true)
    public List<NotificationResponse> getMyNotifications(String username) {
        User user = getUser(username);

        return notificationRepository
                .findByUserIdOrderByCreatedAtDesc(user.getId())
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public long getUnreadCount(String username) {
        User user = getUser(username);
        return notificationRepository.countByUserIdAndIsReadFalse(user.getId());
    }

    @Transactional
    public NotificationResponse markAsRead(String username, Long notificationId) {
        User user = getUser(username);

        Notification notification = notificationRepository
                .findByIdAndUserId(notificationId, user.getId())
                .orElseThrow(() -> new IllegalArgumentException(
                        "Notifikasi tidak ditemukan"
                ));

        notification.setIsRead(true);
        return toResponse(notificationRepository.save(notification));
    }

    @Transactional
    public int markAllAsRead(String username) {
        User user = getUser(username);

        List<Notification> unreadNotifications = notificationRepository
                .findByUserIdAndIsReadFalse(user.getId());

        unreadNotifications.forEach(notification -> notification.setIsRead(true));
        notificationRepository.saveAll(unreadNotifications);

        return unreadNotifications.size();
    }

    @Transactional
    public NotificationResponse createNotification(
            Long userId,
            String title,
            String message,
            String type,
            Long referenceId,
            String referenceType
    ) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Penerima notifikasi tidak ditemukan"
                ));

        if (title == null || title.isBlank() || title.length() > 150) {
            throw new IllegalArgumentException("Judul notifikasi wajib diisi (maksimal 150 karakter)");
        }
        if (message == null || message.isBlank()) {
            throw new IllegalArgumentException("Pesan notifikasi wajib diisi");
        }
        if (type == null || type.isBlank() || type.length() > 30) {
            throw new IllegalArgumentException("Tipe notifikasi wajib diisi (maksimal 30 karakter)");
        }
        if (referenceType != null && referenceType.length() > 30) {
            throw new IllegalArgumentException("Reference type maksimal 30 karakter");
        }

        Notification notification = new Notification();
        notification.setUser(user);
        notification.setTitle(title.trim());
        notification.setMessage(message.trim());
        notification.setType(type.trim().toUpperCase());
        notification.setReferenceId(referenceId);
        notification.setReferenceType(
                referenceType == null || referenceType.isBlank()
                        ? null
                        : referenceType.trim().toUpperCase()
        );

        Notification saved = notificationRepository.save(notification);
        return toResponse(saved);
    }

    private User getUser(String username) {
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new IllegalArgumentException(
                        "User tidak ditemukan"
                ));
    }

    private NotificationResponse toResponse(Notification notification) {
        return new NotificationResponse(
                notification.getId(),
                notification.getTitle(),
                notification.getMessage(),
                notification.getType(),
                notification.getReferenceId(),
                notification.getReferenceType(),
                notification.getIsRead(),
                notification.getCreatedAt()
        );
    }
}
