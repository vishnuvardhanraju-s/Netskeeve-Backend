package com.netskeeve.service;

import com.netskeeve.notification.Notification;
import com.netskeeve.notification.NotificationRepository;
import com.netskeeve.notification.NotificationType;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class NotificationService {
    
    private static final Logger logger = LoggerFactory.getLogger(NotificationService.class);

    @Autowired
    private NotificationRepository notificationRepository;

    public void sendNotification(Long userId, String title, String message, NotificationType type) {
        Notification notification = new Notification();
        notification.setUserId(userId);
        notification.setTitle(title);
        notification.setMessage(message);
        notification.setType(type);
        notification.setRead(false);
        
        notificationRepository.save(notification);
        
        // Mock sending Email and Push
        logger.info("[MOCK EMAIL/PUSH] To User {}: [{}] {}", userId, title, message);
    }
}
