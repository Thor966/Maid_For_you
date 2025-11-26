package com.mfu.Entity;
import java.time.LocalDate;

import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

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
@Table(name="Subscriber")
@Data
public class Subscriber {

    @Id
    @SequenceGenerator(name="seq", sequenceName = "subscriber_seq", initialValue = 1, allocationSize = 1)
    @GeneratedValue(generator = "seq", strategy = GenerationType.SEQUENCE)
    private Integer subscriber_id;

    private String email;
    
    
    // Extra properties
    
    @Version
    private Integer updateCount;
    
    @CreationTimestamp
    @Column(updatable = false)
    private LocalDate insertedOn;
    
    @UpdateTimestamp
    @Column(insertable = false)
    private LocalDate updatedOn;


}
