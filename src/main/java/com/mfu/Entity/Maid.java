package com.mfu.Entity;


import java.io.Serializable;
import java.time.LocalDateTime;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.SQLRestriction;
import org.hibernate.annotations.UpdateTimestamp;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.SequenceGenerator;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import lombok.Data;

@Entity
@Table(name="maid")
@Data
@SQLDelete(sql = "UPDATE maid SET status = 'DELETED' WHERE mid = ? AND updated_count = ?")
@SQLRestriction(value = "status <> 'DELETED'")
public class Maid  implements Serializable
{
	
    private static final long serialVersionUID = 1L;
	
	@Id
	@SequenceGenerator(name="m1", sequenceName = "maid_seq",initialValue = 100, allocationSize = 1)
	@GeneratedValue(generator = "m1",strategy = GenerationType.SEQUENCE)
	private Integer mid;
	
	@Column(length=30)
	private String name;
	
	private Long phno;
	
	@Column(length=80)
	private String addrs;
	
	@Column(length=20)
	private String area;
	
	@Column(length=20)
	private String service;
	
	@Column(length=8)
	private String gender;
	
	private String profileImageUrl;
	
	private String aadharImageUrl;
	
	private String nocFileUrl;
	
	private String trainingFileUrl;
	
	@Column(nullable = false,length = 255)
	private String password;
	
	private String status ="ACTIVE";
	
	
	@OneToOne
	@JoinColumn(name="auth_id",nullable = false)
	 private AuthandAutho auth;
	
	
	// Extra Properties 
	
	@Version
	private Integer updatedCount;
	
	@CreationTimestamp
	@Column(updatable = false)
	private LocalDateTime insertedOn;
	
	@UpdateTimestamp
	@Column(insertable = false)
	private LocalDateTime updateOn;

	
	

}
