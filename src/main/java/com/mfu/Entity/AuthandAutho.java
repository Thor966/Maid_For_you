package com.mfu.Entity;

import java.io.Serializable;
import java.time.LocalDateTime;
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
@Table(name="Auth_Autho")
@Data
public class AuthandAutho  implements Serializable
{
	
    private static final long serialVersionUID = 1L;
	
	@Id
	@SequenceGenerator(name="auth1", sequenceName = "auth_seq",initialValue = 100,allocationSize = 1)
	@GeneratedValue(generator = "auth1",strategy = GenerationType.SEQUENCE)
	private Integer authid;
	
	
	private String username;
	
	@Column(nullable = false)
	private String password;
	
	@Column(length=5)
	private String role;
	

	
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
