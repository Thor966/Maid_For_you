package com.mfu.Repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.mfu.Entity.Feedback;

public interface FeedbackRepository extends JpaRepository<Feedback, Integer>
{
	
	List<Feedback> findByUser_Userid(Integer userid);

	List<Feedback> findByMaid_Mid(Integer mid);
}
