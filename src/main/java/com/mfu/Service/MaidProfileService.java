package com.mfu.Service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.mfu.Entity.Bookings;
import com.mfu.Entity.Feedback;
import com.mfu.Entity.Maid;
import com.mfu.Entity.Notification;
import com.mfu.Entity.Payments;
import com.mfu.Repository.BookingRepository;
import com.mfu.Repository.FeedbackRepository;
import com.mfu.Repository.MaidRepository;
import com.mfu.Repository.NotificationRepository;
import com.mfu.Repository.PaymentRepository;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Service
public class MaidProfileService implements IMaidProfileService {

	private static final Logger logger = LogManager.getLogger(MaidProfileService.class);

	@Autowired
	private MaidRepository maidProfileRepo;

	@Autowired
	private BookingRepository bookRepo;

	@Autowired
	private FileStorageService fileRepo;

	@Autowired
	private BCryptPasswordEncoder passwordEncoder;

	@Autowired
	private FeedbackRepository feedbackRepo;

	@Autowired
	private NotificationRepository noteRepo;

	@Autowired
	private PaymentRepository payRepo;

	// get the total maid booking count
	@Override
	@Cacheable(value = "maidProfileCountCache", key = "'booking_count_' + #mid")
	public long getTotalBookingsCount(Integer mid) {

		logger.info("Fetching total booking count for maid ID: {}", mid);
		long count = bookRepo.countByMaid_Mid(mid);
		logger.debug("Total bookings for maid {} = {}", mid, count);

		return count;
	}

	// get maid monthly booking
	@Override
	public double getMaidMonthlyEarnings(Integer mid) {

		logger.info("Fetching monthly earnings for maid ID: {}", mid);
		double earnings = payRepo.getMaidMonthlyEarnings(mid);
		logger.debug("Monthly earnings for maid {} = {}", mid, earnings);

		return earnings;
	}

	// get maid booking by id
	@Override
	@Cacheable(value = "maidAllProfileCache", key = "'maid_bookings_' + #mid")
	public Iterable<Bookings> getAllMaidBookingById(Integer mid) {

		logger.info("Fetching all bookings for maid ID: {}", mid);
		return bookRepo.findAllByMaid_MidOrderByBookingDateDesc(mid);
	}

	// find maid by name
	@Override
	@Cacheable(value = "maidProfileCache", key = "'maid_username_' + #username")
	public Maid getMaidByUsername(String username) {

		logger.info("Fetching maid profile by username: {}", username);
		return maidProfileRepo.findByAuth_Username(username)
				.orElseThrow(() -> {
					logger.error("Maid not found with username {}", username);
					return new IllegalArgumentException("Maid not found with username: " + username);
				});
	}

	// save the profileImageUrl
	@Override
	@CacheEvict(value = {"maidProfileCache", "maidAllProfileCache"}, allEntries = true)
	public Maid saveMaidImageProfile(MultipartFile profileImageUrl, Integer mid) {

		logger.info("Saving maid profile image for maid ID: {}", mid);

		Maid maid = maidProfileRepo.findById(mid).orElseThrow(() -> {
			logger.error("Maid not found with id {}", mid);
			return new RuntimeException("Maid not found");
		});

		String profileImage = fileRepo.saveFile(profileImageUrl);
		logger.debug("Profile image saved: {}", profileImage);

		maid.setProfileImageUrl(profileImage);

		Maid savedMaid = maidProfileRepo.save(maid);
		logger.info("Profile image updated successfully for maid ID: {}", mid);

		return savedMaid;
	}

	// update the maid password
	@Override
	@CachePut(value = "maidProfileCache", key = "'maid_id_' + #mid")
	public String updateMaidPassword(Integer mid, String currentPass, String newPass, String confirmPass) {

		logger.info("Updating password for maid ID: {}", mid);

		Maid maid = maidProfileRepo.findById(mid).orElseThrow(() -> {
			logger.error("Maid not found with ID {}", mid);
			return new IllegalAccessError("Maid data are not found...");
		});

		String encodedOldPass = maid.getAuth().getPassword();

		if (!passwordEncoder.matches(currentPass, encodedOldPass)) {
			logger.warn("Password update failed: incorrect current password for maid ID {}", mid);
			return "Current Password is Not Valid...";
		}

		if (!newPass.equals(confirmPass)) {
			logger.warn("Password update failed: new and confirm password mismatch for maid ID {}", mid);
			return "New Password and Confirm Password is Not Matches...";
		}

		String encodedNewPass = passwordEncoder.encode(newPass);
		maid.getAuth().setPassword(encodedNewPass);
		maidProfileRepo.save(maid);

		logger.info("Password updated successfully for maid ID {}", mid);

		return "Password Updated Successfully";
	}

	// get maid feedback by id
	@Override
	@Cacheable(value = "feedbackProfileCache", key = "'maid_feedback_' + #mid")
	public List<Feedback> getMaidFeedbackById(Integer mid) {

		logger.info("Fetching feedback for maid ID: {}", mid);
		return feedbackRepo.findByMaid_Mid(mid);
	}

	// get payment by maid id
	@Override
	public Payments getPaymentsDetailsById(Integer mid) {

		logger.info("Fetching payment details for maid ID: {}", mid);
		return payRepo.getPaymentByMaidId(mid);
	}

	/******************* Notification Operations **************************/

	@Override
	public Page<Notification> getMaidNotification(Integer mid, String type, Pageable pageable) {

		logger.info("Fetching notifications for maid ID: {} with type {}", mid, type);
		return noteRepo.findByRecipientIdAndRecipientType(mid, type, pageable);
	}

	@Override
	public long notificationCount(Integer mid, String type) {

		logger.info("Counting unread notifications for maid ID: {} and type {}", mid, type);
		long count = noteRepo.countByRecipientIdAndRecipientTypeAndIsRead(mid, type, false);
		logger.debug("Unread notifications count: {}", count);

		return count;
	}

	@Override
	public String deleteNotification(Integer id) {

		logger.info("Deleting notification ID: {}", id);
		noteRepo.deleteById(id);

		logger.debug("Notification {} deleted successfully", id);
		return "notification are deleted";
	}
}
