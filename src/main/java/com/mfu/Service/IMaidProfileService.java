package com.mfu.Service;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.multipart.MultipartFile;

import com.mfu.Entity.Bookings;
import com.mfu.Entity.Feedback;
import com.mfu.Entity.Maid;
import com.mfu.Entity.Notification;
import com.mfu.Entity.Payments;

public interface IMaidProfileService 
{
	
	// get the total bookings
	public long getTotalBookingsCount(Integer mid);
	
	// get maid monthly earning
	public double getMaidMonthlyEarnings(Integer mid);
	
	// get maid bookings by id
	public Iterable<Bookings> getAllMaidBookingById(Integer mid);
	
	// save maid profile image 
	public Maid saveMaidImageProfile(MultipartFile profileImageUrl, Integer mid);
	
	   // find maid by name
    public Maid getMaidByUsername(String username);

	
	// update the maid password
	public String updateMaidPassword(Integer mid, String currentPass, String newPass, String confirmPass);
	
	// get maid feedback data
	public List<Feedback> getMaidFeedbackById(Integer mid);
	
	// get payment by maid id
	public Payments getPaymentsDetailsById(Integer mid);

	
	/****************** Notification Opreations **********************/
	
	public Page<Notification> getMaidNotification(Integer mid, String type, Pageable pageable);
	
	public long notificationCount(Integer mid, String type);
	
	public String deleteNotification(Integer id);
}
