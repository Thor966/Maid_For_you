package com.mfu.Service;

import java.time.LocalDate;
import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.mfu.Entity.Admin;
import com.mfu.Entity.AuthandAutho;
import com.mfu.Entity.Bookings;
import com.mfu.Entity.Maid;
import com.mfu.Entity.Notification;
import com.mfu.Entity.User;
import com.mfu.Repository.AdminRepository;
import com.mfu.Repository.AuthRepository;
import com.mfu.Repository.BookingRepository;
import com.mfu.Repository.MaidRepository;
import com.mfu.Repository.NotificationRepository;
import com.mfu.Repository.PaymentRepository;
import com.mfu.Repository.UserRepository;
import com.mfu.controller.AdminController;

@Service
public class AdminService implements IAdminService 
{
	private static Logger logger = LoggerFactory.getLogger(AdminController.class);
	
	@Autowired
	private AdminRepository adminRepo;
	
	@Value("${ADMIN_DEFAULT_USERNAME}")
    private String defaultUsername;
	
	@Value("${ADMIN_DEFAULT_NAME}")
	private String defaultName;

    @Value("${ADMIN_DEFAULT_PASSWORD}")
    private String defaultPassword;

    @Value("${ADMIN_DEFAULT_EMAIL}")
    private String defaultEmail;
    
    @Value("${ADMIN_DEFAULT_PHNO}")
    private Long defaultPhno;

	@Autowired
	private MaidRepository maidRepo;
	
	@Autowired
	private UserRepository userRepo;
	
	@Autowired
	private BookingRepository bookRepo;
	
	@Autowired
	private AuthRepository authRepo;
	
	@Autowired
	private FileStorageService fileService;
	
	@Autowired
	private NotificationRepository noteRepo;
	
	@Autowired
	private BCryptPasswordEncoder passwordEncoder;
	
	@Autowired
	private PaymentRepository payRepo;
	
	
	/************** Admin Operations *************/
	
	
	// save the admin details
	@Override
	@CacheEvict(value = "adminCache", allEntries = true)
	public void saveAdminData() {
		logger.info("saveAdminData() method started... Checking if admin exists.");
		
	    if (adminRepo.count() == 0) {
	        logger.debug("No admin found. Creating default admin...");
	        
	        Admin admin = new Admin();
	        admin.setUsername(defaultUsername);
	        admin.setName(defaultName);
	        admin.setEmail(defaultEmail);
	        admin.setPhno(defaultPhno);

	        String rawPassword = defaultPassword; 
	        if (rawPassword == null || rawPassword.isBlank()) {
	            logger.error("Default admin password is missing!");
	            throw new IllegalStateException("Default admin password is missing! Set it via environment variable ADMIN_DEFAULT_PASSWORD.");
	        }

	        String encodedPassword = passwordEncoder.encode(rawPassword);
	        admin.setPassword(encodedPassword);

	        AuthandAutho auth = new AuthandAutho();
	        auth.setUsername(admin.getUsername());
	        auth.setPassword(encodedPassword);
	        auth.setRole("ADMIN");

	        Optional<AuthandAutho> existingAuth = authRepo.findByUsername(auth.getUsername());
	        if (existingAuth.isPresent()) {
	            logger.error("Admin username already registered: {}", auth.getUsername());
	            throw new RuntimeException("Admin username already registered!");
	        }

	        AuthandAutho savedAuth = authRepo.save(auth);
	        admin.setAuth(savedAuth);

	        adminRepo.save(admin);
	        logger.info("Default admin created successfully.");

	    } else {
	        logger.info("Admin already exists. Skipping creation.");
	    }
	}
	
	
	@Override
	@Cacheable(value = "adminCache", key = "'admin_username_' + #username")
	public Admin getAdminByUsername(String username) {
		logger.info("Fetching admin by username: {}", username);
	    
		return adminRepo.findByUsername(username)
	        .orElseThrow(() -> {
	        	logger.warn("Admin not found with username: {}", username);
	        	return new IllegalArgumentException("Admin not found for username: " + username);
	        });
	}


	@Override
	@Cacheable(value = "adminCache", key = "'admin_id_' + #aid")
	public Admin getAdminDetailsById(Integer aid) {
		logger.debug("Fetching admin details by ID: {}", aid);

		return adminRepo.findById(aid)
				.orElseThrow(() -> {
					logger.warn("Admin not found with ID: {}", aid);
					return new IllegalArgumentException("Admin Details Are Not Found....");
				});
	}
	
	
	@Override
	@CachePut(value = "adminCache", key = "'admin_id_' + #admin.aid")
	public Admin updateAdminDetails(Admin admin) {
		logger.info("Updating admin details for ID: {}", admin.getAid());
		return adminRepo.save(admin);
	}
	
	
	@Override
	@CachePut(value = "adminCache", key = "'admin_id_' + #aid")
	public String updateAdminPassword(Integer aid, String currentPassword, String newPassword, String confirmPassword) {
		
		logger.info("Admin password update requested for ID: {}", aid);

	    Admin admin = getAdminDetailsById(aid);
	    String encodedCurrent = admin.getAuth().getPassword();

	    if (!passwordEncoder.matches(currentPassword, encodedCurrent)) {
	    	logger.warn("Incorrect current password for admin ID: {}", aid);
	        return "Current password is incorrect!";
	    }

	    if (!newPassword.equals(confirmPassword)) {
	    	logger.warn("Password mismatch for admin ID: {}", aid);
	        return "New password and confirm password do not match!";
	    }

	    String encodedNewPass = passwordEncoder.encode(newPassword);
	    admin.getAuth().setPassword(encodedNewPass);
	    adminRepo.save(admin);

	    logger.info("Password updated successfully for admin ID: {}", aid);
	    return "Password updated successfully!";
	}
	
	
	/************** Admin Dashboard *************/
	
	@Override
	@Cacheable(value = "adminStatsCache", key = "'maid_count'")
	public long getAllMaidCount() {
		logger.debug("Fetching maid count...");
		return maidRepo.count();
	}

	
	@Override
	@Cacheable(value = "adminStatsCache", key = "'user_count'")
	public long getAllUserCount() {
		logger.debug("Fetching user count...");
		return userRepo.count();
	}

	
	@Override
	@Cacheable(value = "adminStatsCache", key = "'monthly_booking'")
	public long getMonthlyBooking() {
		logger.debug("Calculating monthly booking count...");

		LocalDate start = LocalDate.now().withDayOfMonth(1);
		LocalDate end = start.plusMonths(1).minusDays(1);
		
		return bookRepo.countByServiceDateBetween(start, end);
	}
	
	
	@Override
	public double getMonthlyEarnings() {
		logger.info("Fetching monthly earnings...");
		return payRepo.getTotalPaymentsOfMonth();
	}

	
	
	@Override
	public Page<Bookings> getBookingData(Pageable pageable) {
		logger.debug("Fetching booking data with pagination...");
		return bookRepo.findAll(pageable);
	}
	
	
	/**************** Maid Operations ******************/
	
	@Override
	@Cacheable(value = "maidCache", key = "'all_maids'")
	public Iterable<Maid> getAllMaid() {
		logger.info("Fetching all maids...");
		return maidRepo.findAll();
	}
	
	
	@Override
	public Page<Maid> getAllMaid(Pageable pageable) {
		logger.debug("Fetching maid data with pagination...");
		return maidRepo.findAll(pageable);
	}
	

	@Override
	@CacheEvict(value = "maidCache", allEntries = true)
	public Maid addMaidData(Maid maid, MultipartFile profileImg,
							MultipartFile aadhar,
							MultipartFile noc, 
							MultipartFile cert)
	{
		logger.info("Adding new maid data...");

		String profileImageUrl = fileService.saveFile(profileImg);
		String aadharImageUrl = fileService.saveFile(aadhar);
		String nocFileUrl = fileService.saveFile(noc);
		String trainingcertUrl = fileService.saveFile(cert);

		maid.setProfileImageUrl(profileImageUrl);
		maid.setAadharImageUrl(aadharImageUrl);
		maid.setNocFileUrl(nocFileUrl);
		maid.setTrainingFileUrl(trainingcertUrl);

		String encodedPass = passwordEncoder.encode(maid.getPassword());
		maid.setPassword(encodedPass);

		AuthandAutho auth = new AuthandAutho();
		auth.setUsername(String.valueOf(maid.getPhno()));
		auth.setPassword(maid.getPassword());
		auth.setRole("MAID");

		Optional<AuthandAutho> existingAuth = authRepo.findByUsername(auth.getUsername());
		if (existingAuth.isPresent()) {
			logger.error("Phone number already registered for maid: {}", auth.getUsername());
			throw new RuntimeException("Phone number already registered!");
		}

		AuthandAutho authData = authRepo.save(auth);

		maid.setAuth(authData);

		logger.info("Maid added successfully.");
		return maidRepo.save(maid);
	}
	
	
	@Override
	@Cacheable(value = "maidCache", key = "'maid_id_' + #mid")
	public Maid getMaidBbyId(int mid) {
		logger.debug("Fetching maid by ID: {}", mid);

		return maidRepo.findById(mid)
				.orElseThrow(() -> {
					logger.warn("Maid not found with ID: {}", mid);
					return new IllegalArgumentException("Maid Data is not found...");
				});
	}
	
	
	@Override
	@CachePut(value = "maidCache", key = "'maid_id_' + #maid.mid")
	public Maid updateMaidData(Maid maid) {
		logger.info("Updating maid data with ID: {}", maid.getMid());
		return maidRepo.save(maid);
	}
	
	
	@Override
	@CacheEvict(value = "maidCache", key = "'maid_id_' + #mid")
	public String deleteMaidData(int mid) {
		logger.warn("Deleting maid with ID: {}", mid);
		maidRepo.deleteById(mid);
		return "Maid Are Deleted Successfully with id "+mid;
	}
	
	
	/**************** Users Operation ********************/

	@Override
	@Cacheable(value = "userCache", key = "'all_users'")
	public Iterable<User> getAllUsers() {
		logger.info("Fetching all users...");
		return userRepo.findAll();
	}

	
	@Override
	public Page<User> getAllUsers(Pageable pageable) {
		logger.debug("Fetching user data with pagination...");
		return userRepo.findAll(pageable);
	}
	
	
	@Override
	@CacheEvict(value = "userCache", allEntries = true)
	public User addUserData(User user, MultipartFile profileImage) {
		logger.info("Adding new user...");

		String profileImageUrl = fileService.saveFile(profileImage);
		user.setProfileImgUrl(profileImageUrl);

		String encodedPassword = passwordEncoder.encode(user.getUserPassword());
		user.setUserPassword(encodedPassword);

		AuthandAutho auth_autho = new AuthandAutho();
		auth_autho.setUsername(user.getName());
		auth_autho.setPassword(encodedPassword);
		auth_autho.setRole("USER");

		AuthandAutho auth = authRepo.save(auth_autho);
		user.setAuth(auth);

		logger.info("User added successfully.");
		return userRepo.save(user);
	}
	
	
	@Override
	@Cacheable(value = "userCache", key = "'user_id_' + #id")
	public User getUserDataById(Integer id) {
		logger.debug("Fetching user by ID: {}", id);
		
		return userRepo.findById(id)
				.orElseThrow(() -> {
					logger.warn("User not found with ID: {}", id);
					return new IllegalArgumentException("Invalid ID...");
				});
	}
	
	
	@Override
	@CachePut(value = "userCache", key = "'user_id_' + #user.userid")
	public User updateUserDetails(User user) {
		logger.info("Updating user details ID: {}", user.getUserid());
		return userRepo.save(user);
	}
	
	
	@Override
	@CacheEvict(value = "userCache", key = "'user_id_' + #id")
	public String deleteUserDetails(Integer id) {
		logger.warn("Deleting user ID: {}", id);
		userRepo.deleteById(id);
		return "User are Deleted SuccessFully..."+id;
	}
	
	
	/*********** Booking Operations ***********/
	
	@Override
	public Page<Bookings> getAllBookingData(Pageable pageable) {
		logger.debug("Fetching bookings with pagination...");
		return bookRepo.findAll(pageable);
	}
	
	
	@Override
	@Cacheable(value = "bookingCache", key = "'all_bookings'")
	public Iterable<Bookings> getAllBookingData() {
		logger.info("Fetching all booking data...");
		return bookRepo.findAll();
	}
	
	
	@Override
	@CacheEvict(value = "bookingCache", allEntries = true)
	public Bookings addBookings(Bookings adminBook) {
		logger.info("Adding new booking...");
		return bookRepo.save(adminBook);
	}
	
	
	@Override
	@Cacheable(value = "bookingCache", key = "'booking_id_' + #bid")
	public Bookings getBookingDataById(Integer bid) {
		logger.debug("Fetching booking with ID: {}", bid);

		return bookRepo.findById(bid)
				.orElseThrow(() -> {
					logger.warn("Booking not found with ID: {}", bid);
					return new IllegalArgumentException("Booking Data is not found...");
				});
	}
	
	
	@Override
	@CachePut(value = "bookingCache", key = "'bookingId_' + #adminBook.bookingId")
	public Bookings updateBookingsData(Bookings adminBook) {
		logger.info("Updating booking with ID: {}", adminBook.getBookingId());
		return bookRepo.save(adminBook);
	}
	
	
	@Override
	@CacheEvict(value = "bookingCache", key = "'booking_id_' + #bid")
	public String deleteBookings(Integer bid) {
		logger.warn("Deleting booking ID: {}", bid);
		bookRepo.deleteById(bid);
		return "Bookings are deleted..."+bid;
	}
	
	
	/************************ Filter Bookings ********************/
	
	@Override
	@Cacheable(value = "bookingCache", key = "'search_' + #keyword")
	public Page<Bookings> searchBookings(String keyword, Pageable pageable) {
		logger.info("Searching bookings with keyword: {}", keyword);
		return bookRepo.searchByKeyword(keyword, pageable);
	}
	
	
	/******************* Notification Operations **************************/
	
	@Override
	public Page<Notification> getAdminNotification(Integer aid, String type, Pageable pageable) {
		logger.info("Fetching notifications for admin ID: {}", aid);
		return noteRepo.findByRecipientIdAndRecipientType(aid, type, pageable);
	}
	
	@Override
	public long notificationCount(Integer aid, String type) {
		logger.debug("Counting unread notifications for admin ID: {}", aid);
		return noteRepo.countByRecipientIdAndRecipientTypeAndIsRead(aid, type, false);
	}
	
	@Override
	public String deleteAdminNotifications(Integer id) {
		logger.warn("Deleting notification with ID: {}", id);
		noteRepo.deleteById(id);
		return "Notification are deleted";
	}
}
