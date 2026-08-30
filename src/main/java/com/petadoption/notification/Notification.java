package com.petadoption.notification;

import com.petadoption.model.User;

public interface Notification {
    void sendNotification(User recipient, String message);
}
