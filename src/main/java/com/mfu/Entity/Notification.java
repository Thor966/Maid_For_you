package com.mfu.Entity;

import java.time.LocalDate;
import java.time.LocalDateTime;

import org.hibernate.annotations.CreationTimestamp;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.SequenceGenerator;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import lombok.Data;

@Entity
@Table(name="notification")
@Data
public class Notification {

    @Id
    @SequenceGenerator(name="ntify", sequenceName = "notify_seq", initialValue = 1, allocationSize = 1)
    @GeneratedValue(generator = "notify", strategy = GenerationType.SEQUENCE)
    private Integer id;

    private String message;
    private String recipientType; // ADMIN or MAID
    private Integer recipientId;     // adminId or maidId
    private boolean isRead = false;

    private LocalDateTime timestamp = LocalDateTime.now();

    
    
    // Extra properties
    
    @Version
    private Integer updatedCount;
    
    @CreationTimestamp
    @Column(updatable = false)
    private LocalDate insertedOn;
    
    @CreationTimestamp
    @Column(insertable = false)
    private LocalDate updatedOn;
}