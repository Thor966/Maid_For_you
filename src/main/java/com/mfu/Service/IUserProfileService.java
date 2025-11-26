package com.mfu.Service;

import java.util.List;

import org.springframework.web.multipart.MultipartFile;

import com.mfu.Entity.Bookings;
import com.mfu.Entity.Feedback;
import com.mfu.Entity.Payments;
import com.mfu.Entity.User;

public interface IUserProfileService {

	
	public long getbookingCount(Integer userid);
	
	// get user by name
	public User getUserByUsername(String userName);
	
	// update the user image
	public User updateUserImage(MultipartFile profileImgUrl, Integer userid);
	
	// get the all user booking by id
	public List<Bookings> getAllUserBookingById(Integer userid);
	
	// get user booking by user id
	public Bookings getUserBookings(Integer userid);
	
	// save the user feedback
	public String saveUserFeedback(Feedback fd);
	
	// update the user password
	public String updateUserPassword(Integer userid, String currentPass, String newPass, String confirmPass);
	
	// get the feedback data
	public List<Feedback> getMaidFeedbackById(Integer userid);
	
	// get payment details
	public Payments getPaymentsDetails(Integer userid);
	
}
