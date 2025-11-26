package com.mfu.Service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.mfu.Entity.Notification;
import com.mfu.Repository.NotificationRepository;

@Service
public class NotificationService {

    @Autowired
    private NotificationRepository notificationRepo;

    public void notifyAdmin(String message) {
        Notification note = new Notification();
        note.setMessage(message);
        note.setRecipientId(1);       
        note.setRecipientType("ADMIN");
        notificationRepo.save(note);
    }

    public void notifyMaid(Integer mid, String message) {
        Notification note = new Notification();
        note.setMessage(message);
        note.setRecipientId(mid);
        note.setRecipientType("MAID");
        notificationRepo.save(note);
    }
    
    
}

