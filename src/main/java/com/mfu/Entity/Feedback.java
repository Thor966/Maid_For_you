package com.mfu.Entity;

import java.io.Serializable;
import java.time.LocalDateTime;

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
@Table(name="feedback")
@Data
public class Feedback  implements Serializable
{
	private static final long serialVersionUID = 1L;
	
	
	@Id
	@SequenceGenerator(name="rank",sequenceName = "ranking_seq",initialValue = 1, allocationSize = 1 )
	@GeneratedValue(generator = "rank", strategy = GenerationType.SEQUENCE)
	private Integer rid;
	
	@ManyToOne
	@JoinColumn(name="mid", nullable = false)
	private Maid maid;
	
	@ManyToOne
	@JoinColumn(name="userid", nullable = false)
	private User user;
	
	private Integer rating;
	
	
	private String comments;
	
	// Extra Properties
	
	@Version
	private Integer updatedCount;
	
	@Column(updatable = false)
	private LocalDateTime insertedON;
	
	@Column(insertable = false)
	private LocalDateTime updatedON;
}
