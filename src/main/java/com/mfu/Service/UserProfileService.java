package com.mfu.Service;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.mfu.Entity.Bookings;
import com.mfu.Entity.Feedback;
import com.mfu.Entity.Payments;
import com.mfu.Entity.User;
import com.mfu.Repository.BookingRepository;
import com.mfu.Repository.FeedbackRepository;
import com.mfu.Repository.PaymentRepository;
import com.mfu.Repository.UserRepository;

@Service
public class UserProfileService implements IUserProfileService {

    private static final Logger logger = LoggerFactory.getLogger(UserProfileService.class);

    @Autowired
    private UserRepository userRepo;

    @Autowired
    private FileStorageService fileRepo;

    @Autowired
    private BookingRepository bookRepo;

    @Autowired
    private FeedbackRepository feedbackRepo;

    @Autowired
    private PaymentRepository payRepo;

    @Autowired
    private BCryptPasswordEncoder passwordEncoder;


    // get booking count
    @Override
    @Cacheable(value = "userProfileCountCache", key = "'booking_count_' + #userid")
    public long getbookingCount(Integer userid) {
        logger.info("Fetching booking count for userId: {}", userid);
        long count = bookRepo.countByUser_Userid(userid);
        logger.info("Booking count for userId {} is {}", userid, count);
        return count;
    }


    // get user by username
    @Override
    @Cacheable(value = "userProfileCache", key = "'user_username_' + #username")
    public User getUserByUsername(String username) {
        logger.info("Fetching user profile by username: {}", username);

        User user = userRepo.findByAuth_Username(username)
                .orElseThrow(() -> {
                    logger.error("User not found for username: {}", username);
                    return new IllegalArgumentException("user Data are not found");
                });

        logger.info("User profile fetched successfully for username: {}", username);
        return user;
    }


    // update the user profile Image
    @Override
    @CacheEvict(value = "userProfileCache", allEntries = true)
    public User updateUserImage(MultipartFile profileImgUrl, Integer userid) {
        logger.info("Updating profile image for userId: {}", userid);

        User user = userRepo.findById(userid)
                .orElseThrow(() -> {
                    logger.error("User not found while updating profile image, userId: {}", userid);
                    return new IllegalArgumentException("user data is not found...");
                });

        String profileImage = fileRepo.saveFile(profileImgUrl);
        logger.info("Profile image saved. File name: {}", profileImage);

        user.setProfileImgUrl(profileImage);
        userRepo.save(user);
        logger.info("Profile image updated successfully for userId: {}", userid);

        return user;
    }


    // get user bookings by id
    @Override
    @Cacheable(value = "userProfileCache", key = "'user_bookings_' + #userid")
    public List<Bookings> getAllUserBookingById(Integer userid) {
        logger.info("Fetching all bookings for userId: {}", userid);
        return bookRepo.findAllByUser_UseridOrderByBookingDateDesc(userid);
    }


    // get last booking
    @Override
    public Bookings getUserBookings(Integer userid) {
        logger.info("Fetching latest booking for userId: {}", userid);
        return bookRepo.findTopByUserUseridOrderByBookingIdDesc(userid);
    }


    // save user feedback
    @Override
    @CacheEvict(value = {"userProfileCache", "feedbackProfileCache"}, allEntries = true)
    public String saveUserFeedback(Feedback fd) {
        logger.info("Saving feedback for userId: {}", fd.getUser().getUserid());
        feedbackRepo.save(fd);
        logger.info("Feedback saved successfully for userId: {}", fd.getUser().getUserid());
        return "Reviews Saved Successfully";
    }


    // update user password
    @Override
    @CachePut(value = "userProfileCache", key = "#userid")
    public String updateUserPassword(Integer userid, String currentPass, String newPass, String confirmPass) {

        logger.info("Updating password for userId: {}", userid);

        User user = userRepo.findById(userid)
                .orElseThrow(() -> {
                    logger.error("User not found while updating password, userId: {}", userid);
                    return new IllegalArgumentException("user data are not found...");
                });

        String oldPass = user.getAuth().getPassword();

        // validate old password
        if (!passwordEncoder.matches(currentPass, oldPass)) {
            logger.warn("Password update failed: Current password invalid for userId {}", userid);
            return "Current Password are Not Valid! Try Another Password.";
        }

        // validate new pass and confirm pass
        if (!newPass.equals(confirmPass)) {
            logger.warn("Password update failed: newPass and confirmPass mismatch for userId {}", userid);
            return "New Password and Confirm Password Not Matches! Please Try Again.";
        }

        // encode & save
        String encodedPass = passwordEncoder.encode(newPass);
        user.getAuth().setPassword(encodedPass);
        userRepo.save(user);

        logger.info("Password updated successfully for userId {}", userid);
        return "Password Updated Successfully";
    }


    // get feedback data
    @Override
    @Cacheable(value = "feedbackProfileCache", key = "'user_feedback_' + #userid")
    public List<Feedback> getMaidFeedbackById(Integer userid) {
        logger.info("Fetching feedback for userId: {}", userid);
        return feedbackRepo.findByUser_Userid(userid);
    }


    // get payment details
    @Override
    public Payments getPaymentsDetails(Integer userid) {
        logger.info("Fetching payment details for userId: {}", userid);
        return payRepo.getPaymentByUserId(userid);
    }

}
