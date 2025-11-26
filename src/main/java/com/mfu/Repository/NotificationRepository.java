package com.mfu.Repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import com.mfu.Entity.Notification;

public interface NotificationRepository extends JpaRepository<Notification, Integer> 
{
	 Page<Notification> findByRecipientIdAndRecipientType(Integer id, String type, Pageable pageable);
	 
	    long countByRecipientIdAndRecipientTypeAndIsRead(Integer aid, String type, boolean isRead);

}
