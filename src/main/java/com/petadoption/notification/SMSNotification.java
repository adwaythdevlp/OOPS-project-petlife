package com.petadoption.notification;

import com.petadoption.model.User;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service("smsNotification")
public class SMSNotification implements Notification {

    private static final Logger logger = LoggerFactory.getLogger(SMSNotification.class);

    @Override
    public void sendNotification(User recipient, String message) {
        logger.info("[SMS NOTIFICATION] Sent to {} ({}) : {}", recipient.getName(), recipient.getPhone(), message);
    }
}
