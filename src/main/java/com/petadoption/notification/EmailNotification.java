package com.petadoption.notification;

import com.petadoption.model.User;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service("emailNotification")
public class EmailNotification implements Notification {

    private static final Logger logger = LoggerFactory.getLogger(EmailNotification.class);

    @Override
    public void sendNotification(User recipient, String message) {
        logger.info("[EMAIL NOTIFICATION] Sent to {} <{}>: {}", recipient.getName(), recipient.getEmail(), message);
    }
}
