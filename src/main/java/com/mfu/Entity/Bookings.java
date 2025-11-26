package com.mfu.Entity;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalDateTime;

import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.SQLRestriction;
import org.hibernate.annotations.UpdateTimestamp;
import org.springframework.format.annotation.DateTimeFormat;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.SequenceGenerator;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import lombok.Data;

@Entity
@Table(name="bookings")
@Data
@SQLDelete(sql = "UPDATE bookings SET status = 'DELETED' WHERE booking_id = ? AND update_count = ?")
@SQLRestriction(value="status <> 'DELETED'")
public class Bookings implements Serializable
{
	
	private static final long serialVersionUID = 1L;
	
	
	@Id
	@SequenceGenerator(name="booking1",sequenceName = "booking_seq",initialValue = 1,allocationSize = 1)
	@GeneratedValue(generator = "booking1",strategy = GenerationType.SEQUENCE)
	@Column(name="booking_id")  
	private Integer bookingId;
	
	@ManyToOne
	@JoinColumn(name="user_id",nullable=false)
	private User user;
	
	@ManyToOne
	@JoinColumn(name="mid",nullable = false)
	private Maid maid;
	
	@CreationTimestamp
	private LocalDate bookingDate;
	
	@DateTimeFormat(pattern="dd-MM-yyyy")
	private LocalDate serviceDate;
	
	private Double amt;
	
	private String duration;
	
	private String status="PENDING";
	
	
	// Extra properties
	@Version
	private Integer updateCount;
	
	@CreationTimestamp
	@Column(updatable = false)
	private LocalDateTime insertedON;
	
	@UpdateTimestamp
	@Column(insertable = false)
	private LocalDateTime updatedON;
	
	

}
