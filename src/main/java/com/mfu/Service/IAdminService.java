 package com.mfu.Service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.multipart.MultipartFile;
import com.mfu.Entity.Admin;
import com.mfu.Entity.Bookings;
import com.mfu.Entity.Maid;
import com.mfu.Entity.Notification;
import com.mfu.Entity.User;


public interface IAdminService 
{
	
	/***************** Admin Operations ****************/
	
	// save the default admin data
	public void saveAdminData();
	
	// get the admin name
	public Admin getAdminByUsername(String username);
	
	// get the admin details by id
	public Admin getAdminDetailsById(Integer aid);
	
	// update the admin details
	public Admin updateAdminDetails(Admin admin);
	
	// update Admin password
	public String updateAdminPassword(Integer aid, String currentPassword, String newPassword, String confirmPassword);
	
	// get total Earnings
	public double getMonthlyEarnings();
	
	
	
	
	/************** Maid Operations **************/
	
		// get Total Maid Count
		public long getAllMaidCount();
		
		// get Total User Count
		public long getAllUserCount();
		
		// get the monthly bookings
		public long getMonthlyBooking();
		
		// get the booking data
		public Page<Bookings> getBookingData(Pageable pageable);
		
		// get the All Maid Data
		public Iterable<Maid> getAllMaid();
		
		// get the All Maid Data by pagination
		public Page<Maid> getAllMaid(Pageable pageable);
		
		// add the maid
		public Maid addMaidData(Maid maid, MultipartFile profileImageUrl,
				  						   MultipartFile aadharImageUrl,
				  						   MultipartFile nocFileUrl,
				  						   MultipartFile trainingFileUrl);
		
		// get the maid data by id
		public Maid getMaidBbyId(int mid);
		
		// update the maid data By admin
		public Maid updateMaidData(Maid maid); 
		
		// delete maid by id
		public String deleteMaidData(int mid);
		
		
		
		
		
		
		/************** Users Operations *********************/
		
		// get all the users 
		public Iterable<User> getAllUsers();	
		
		// get all the users by pagination
		public Page<User> getAllUsers(Pageable pageable);	
		
		// add user details
		public User addUserData(User user, MultipartFile profileImage);
		
		// get the user data
		public User getUserDataById(Integer id);
		
		// update the user details
		public User updateUserDetails(User user);
		
		// delete the user details
		public String deleteUserDetails(Integer id);
		
		
		
		
		/*********** Booking Operations ***********/
		
		// get all bookings
		public Page<Bookings> getAllBookingData(Pageable pageable);
		
		public Iterable<Bookings> getAllBookingData();
		
		// add bookings
		public Bookings addBookings(Bookings adminBook);
		
		// get the booking data by id
		public Bookings getBookingDataById(Integer bid);
		
		// update bookings
		public Bookings updateBookingsData(Bookings adminBook);
		
		// delete bookings
		public String deleteBookings(Integer bid);
		
		
		
		
		/************************ Filter Bookings ********************/
		
		public Page<Bookings> searchBookings(String keyword, Pageable pageable);
		
		
		/****************** Notification Opreations **********************/
		
		public Page<Notification> getAdminNotification(Integer aid, String type, Pageable pageable);
		
		public long notificationCount(Integer aid, String type);
		
		public String deleteAdminNotifications(Integer id);
		
		
}


