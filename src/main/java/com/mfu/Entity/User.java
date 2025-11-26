package com.mfu.Entity;

import java.io.Serializable;
import java.time.LocalDateTime;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.SQLRestriction;
import jakarta.persistence.CascadeType;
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
@Table(name="User")
@Data
@SQLDelete(sql="update User set status='DELETED' where userid=? AND update_count =?")
@SQLRestriction(value="status <> 'DELETED'")
public class User  implements Serializable
{
    private static final long serialVersionUID = 1L;
	
	
	@Id
	@SequenceGenerator(name="user1",sequenceName = "user_seq",initialValue = 1,allocationSize = 1)
	@GeneratedValue(generator = "user1",strategy = GenerationType.SEQUENCE)
	private Integer userid;
	
	@Column(length=50)
	private String name;
	
	private Long userPhno;
	
	@Column(length=80)
	private String email;
	
	
	private String profileImgUrl;
	
	@Column(length=255)
	private String userPassword;
	
	@Column(length=300)
	private String address;
	
	@Column(length=10)
	private String status="ACTIVE";
	
	@OneToOne(cascade = CascadeType.ALL)
	@JoinColumn(name="auth_id",nullable = false)
	 private AuthandAutho auth;
	
	
	// Extra Properties
	@Version
	private Integer updateCount;
	
	@CreationTimestamp
	@Column(updatable = false)
	private LocalDateTime insertedON;
	
	@CreationTimestamp
	@Column(insertable = false)
	private LocalDateTime updateON;

}
