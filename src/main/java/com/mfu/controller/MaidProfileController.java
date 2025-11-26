package com.mfu.controller;

import java.util.List;
import java.util.Map;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort.Direction;
import org.springframework.data.web.PageableDefault;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import com.mfu.Entity.Bookings;
import com.mfu.Entity.Feedback;
import com.mfu.Entity.Maid;
import com.mfu.Entity.Notification;
import com.mfu.Entity.Payments;
import com.mfu.Service.IMaidProfileService;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Controller
public class MaidProfileController {

    private static final Logger logger = LogManager.getLogger(MaidProfileController.class);


    @Autowired
    private IMaidProfileService profileService;
    
    

    // ----------------- Get Logged-in Maid ------------------
    private Maid getLoggedMaid() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        return profileService.getMaidByUsername(username);
    }
    

    // get maid data
    @GetMapping("/maid_profile")
    @PreAuthorize("hasAuthority('MAID')")
    public String fetchMaidData(Map<String, Object> map, @PageableDefault(sort = "id", direction = Direction.DESC) Pageable pageable) {

        logger.info("Accessing /maid_profile page");
        
        // get logged in maid
        Maid maidData = getLoggedMaid();

        Page<Notification> note = profileService.getMaidNotification(maidData.getMid(), "MAID", pageable);
        long notificationCount = profileService.notificationCount(maidData.getMid(), "MAID");

        long maidBookingCount = profileService.getTotalBookingsCount(maidData.getMid());
        double maidEarnings = profileService.getMaidMonthlyEarnings(maidData.getMid());
        Iterable<Bookings> bookingData = profileService.getAllMaidBookingById(maidData.getMid());
        List<Feedback> maidFeedback = profileService.getMaidFeedbackById(maidData.getMid());

        logger.info("Maid profile data prepared successfully for MID: {}", maidData.getMid());

        map.put("maidData", maidData);
        map.put("bookingCount", maidBookingCount);
        map.put("maidEarnings", maidEarnings);
        map.put("bookingData", bookingData);
        map.put("maidFeedback", maidFeedback);
        map.put("notifications", note);
        map.put("Count", notificationCount);

        return "profiles/maid/maid_profile";
    }

    // get maid booking data
    @GetMapping("/maid_profile_booking")
    @PreAuthorize("hasAuthority('MAID')")
    public String fetchMaidBookingData(Map<String, Object> map, @PageableDefault(sort = "id", direction = Direction.DESC) Pageable pageable) {

        logger.info("Accessing /maid_profile_booking page");

        // get logged in maid
        Maid maidData = getLoggedMaid();
        
        Iterable<Bookings> bookingData = profileService.getAllMaidBookingById(maidData.getMid());

        Page<Notification> note = profileService.getMaidNotification(maidData.getMid(), "MAID", pageable);
        long notificationCount = profileService.notificationCount(maidData.getMid(), "MAID");

        logger.info("Booking data loaded for MID: {}", maidData.getMid());

        map.put("maidData", maidData);
        map.put("bookingData", bookingData);
        map.put("notifications", note);
        map.put("Count", notificationCount);

        return "profiles/maid/maid_profile_booking";
    }

    // edit maid image
    @PostMapping("/editImage")
    @PreAuthorize("hasAuthority('MAID')")
    public String editMaidImageProfile(@RequestParam("mid") Integer mid,
                                       @RequestParam("profileImageUrl") MultipartFile profileImageUrl,
                                       RedirectAttributes attr) {

        logger.info("Updating maid profile image for MID: {}", mid);

        try {
            profileService.saveMaidImageProfile(profileImageUrl, mid);
            attr.addFlashAttribute("successMsg", "Maid Profile Details are Updated Successfully!");
            logger.info("Profile image updated successfully for MID: {}", mid);
        } catch (Exception e) {
            logger.error("Error updating profile image for MID {}: {}", mid, e.getMessage());
            attr.addFlashAttribute("errorMsg", "Something Went Wrong, Please try again.");
        }

        return "redirect:/maid_profile";
    }

    // get the earnings page
    @GetMapping("/maid_profile_earnings")
    @PreAuthorize("hasAuthority('MAID')")
    public String getMaidProfileEarningsPage(Map<String, Object> map, @PageableDefault(sort = "id", direction = Direction.DESC) Pageable pageable) {

        logger.info("Accessing /maid_profile_earnings page");

        // get logged in maid
        Maid maidData = getLoggedMaid();

        Page<Notification> note = profileService.getMaidNotification(maidData.getMid(), "MAID", pageable);
        long notificationCount = profileService.notificationCount(maidData.getMid(), "MAID");
        double maidEarnings = profileService.getMaidMonthlyEarnings(maidData.getMid());
        Payments payData = profileService.getPaymentsDetailsById(maidData.getMid());

        logger.info("Loaded earnings page data for MID: {}", maidData.getMid());

        map.put("maidData", maidData);
        map.put("notifications", note);
        map.put("Count", notificationCount);
        map.put("maidEarning", maidEarnings);
        map.put("payData", payData);

        return "profiles/maid/maid_profile_earnings";
    }

    // get the review page
    @GetMapping("/maid_profile_review")
    @PreAuthorize("hasAuthority('MAID')")
    public String getMaidProfileReviewPage(Map<String, Object> map, @PageableDefault(sort = "id", direction = Direction.DESC) Pageable pageable) {

        logger.info("Accessing /maid_profile_review page");

        // get logged in maid
        Maid maidData = getLoggedMaid();
        
        List<Feedback> maidFeedback = profileService.getMaidFeedbackById(maidData.getMid());

        Page<Notification> note = profileService.getMaidNotification(maidData.getMid(), "MAID", pageable);
        long notificationCount = profileService.notificationCount(maidData.getMid(), "MAID");

        logger.info("Loaded review page data for MID: {}", maidData.getMid());

        map.put("maidData", maidData);
        map.put("maidFeedback", maidFeedback);
        map.put("notifications", note);
        map.put("Count", notificationCount);

        return "profiles/maid/maid_profile_review";
    }

    // get the settings page
    @GetMapping("/maid_profile_settings")
    @PreAuthorize("hasAuthority('MAID')")
    public String getMaidProfileSettingsPage(Map<String, Object> map, @PageableDefault(sort = "id", direction = Direction.DESC) Pageable pageable) {

        logger.info("Accessing /maid_profile_settings page");

        // get logged in maid
        Maid maidData = getLoggedMaid();

        Page<Notification> note = profileService.getMaidNotification(maidData.getMid(), "MAID", pageable);
        long notificationCount = profileService.notificationCount(maidData.getMid(), "MAID");

        logger.info("Loaded settings page for MID: {}", maidData.getMid());

        map.put("maidData", maidData);
        map.put("notifications", note);
        map.put("Count", notificationCount);

        return "profiles/maid/maid_profile_settings";
    }

    // update maid password
    @PostMapping("/maid_profile_updatePassword")
    @PreAuthorize("hasAuthority('MAID')")
    public String updateMaidProfilePassword(Integer mid, String curruntPass, String newPass, String confirmPass, RedirectAttributes attr) {

        logger.info("Updating password for MID: {}", mid);

        String message = profileService.updateMaidPassword(mid, curruntPass, newPass, confirmPass);

        if (message.equals("Password Updated Successfully")) {
            logger.info("Password updated successfully for MID: {}", mid);
            attr.addFlashAttribute("successMsg", message);
        } else {
            logger.warn("Password update failed for MID {}: {}", mid, message);
            attr.addFlashAttribute("errorMsg", message);
        }

        return "redirect:/maid_profile_settings";
    }

    @GetMapping("/notification_delete")
    @PreAuthorize("hasAuthority('MAID')")
    public String deleteNotificationById(@RequestParam("id") Integer id, RedirectAttributes attr) {

        logger.info("Deleting notification with ID: {}", id);

        profileService.deleteNotification(id);

        attr.addFlashAttribute("successMsg", "User Data are Deleted.");
        logger.debug("Notification {} deleted successfully", id);

        return "redirect:/maid_profile";
    }

}
