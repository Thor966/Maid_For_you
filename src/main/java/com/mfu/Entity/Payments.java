package com.mfu.Entity;

import java.time.LocalDateTime;
import org.hibernate.annotations.CreationTimestamp;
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
@Table(name="payments")
@Data
public class Payments 
{
	
	@Id
	@SequenceGenerator(name="pay", sequenceName = "payment_seq", initialValue = 1000)
	@GeneratedValue(generator = "pay", strategy = GenerationType.AUTO)
	private Long paymentId;
	
	@ManyToOne
	@JoinColumn(name="user_id",nullable=false)
	private User user;
	
	@ManyToOne
	@JoinColumn(name="mid",nullable = false)
	private Maid maid;
	
	
	@ManyToOne
	@JoinColumn(name="booking_id", nullable= false)
	private Bookings book;
	
	private Double amount;
	
	private String paymentMethod;
	
	@CreationTimestamp
	@DateTimeFormat(pattern="dd-MM-yyyy")
	private LocalDateTime paymentDate;
	
	private String paymentStatus;
	
	private Long transaction_id;
	
	private String remarks;
	
	private String systemUser;
	
	
	// Extra properties
	@Version
	private Integer updateCount;

	@CreationTimestamp
	@Column(updatable = false)
	private LocalDateTime insertedOn;

	@UpdateTimestamp
	@Column(insertable = false)
	private LocalDateTime updatedOn;

	
	

}
