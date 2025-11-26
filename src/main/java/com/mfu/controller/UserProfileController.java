package com.mfu.controller;

import java.util.List;
import java.util.Map;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import com.mfu.Entity.Bookings;
import com.mfu.Entity.Feedback;
import com.mfu.Entity.Payments;
import com.mfu.Entity.User;
import com.mfu.Service.IUserProfileService;

@Controller
public class UserProfileController {

    @Autowired
    private IUserProfileService profileService;

    // ----------------- Get Logged-in User ------------------
    private User getLoggedUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        return profileService.getUserByUsername(username);
    }

    // ------------------ User Profile -----------------------
    @GetMapping("/user_profile")
    @PreAuthorize("hasAuthority('USER')")
    public String manageUserProfile(Map<String, Object> map) {

        User user = getLoggedUser();

        long bookCount = profileService.getbookingCount(user.getUserid());
        List<Bookings> bookData = profileService.getAllUserBookingById(user.getUserid());
        List<Feedback> feedbackData = profileService.getMaidFeedbackById(user.getUserid());

        map.put("userData", user);
        map.put("bookData", bookData);
        map.put("bookCount", bookCount);
        map.put("feedbackData", feedbackData);

        return "profiles/user/user_profile";
    }

    // ----------------- Update Profile Image -----------------
    @PostMapping("/userEditImage")
    @PreAuthorize("hasAuthority('USER')")
    public String updateUserProfileImage(MultipartFile profileImgUrl, Integer userid, RedirectAttributes attr) {

        try {
            profileService.updateUserImage(profileImgUrl, userid);
            attr.addFlashAttribute("successMsg", "User Profile Image Updated Successfully!");
        } catch (Exception e) {
            attr.addFlashAttribute("errorMsg", "Something went wrong. Please try again.");
        }

        return "redirect:/user_profile";
    }

    // ----------------- User Bookings -----------------------
    @GetMapping("/user_bookings")
    @PreAuthorize("hasAuthority('USER')")
    public String manageUserProfileBookings(Map<String, Object> map) {

        User user = getLoggedUser();
        List<Bookings> bookData = profileService.getAllUserBookingById(user.getUserid());

        map.put("userData", user);
        map.put("bookData", bookData);

        return "profiles/user/my_bookings";
    }

    // ----------------- User Invoice ------------------------
    @GetMapping("/user_invoice")
    @PreAuthorize("hasAuthority('USER')")
    public String getInvoiceData(Map<String, Object> map) {

        User user = getLoggedUser();

        Bookings bookData = profileService.getUserBookings(user.getUserid());
        Payments payData = profileService.getPaymentsDetails(user.getUserid());

        map.put("userData", user);
        map.put("bookData", bookData);
        map.put("payData", payData);

        return "profiles/user/invoice";
    }

    // ----------------- User Feedback Page ------------------
    @GetMapping("/user_feedback")
    @PreAuthorize("hasAuthority('USER')")
    public String manageUserProfileFeedback(Map<String, Object> map) {

        User user = getLoggedUser();
        List<Bookings> bookData = profileService.getAllUserBookingById(user.getUserid());

        map.put("userData", user);
        map.put("bookData", bookData);
        map.put("feedback", new Feedback());

        return "profiles/user/user_feedback";
    }

    // ----------------- Save User Feedback ------------------
    @PostMapping("/feedback")
    @PreAuthorize("hasAuthority('USER')")
    public String saveUserFeedback(@ModelAttribute("feedback") Feedback feedback, RedirectAttributes attr) {

        User user = getLoggedUser();
        feedback.setUser(user);

        String message = profileService.saveUserFeedback(feedback);

        if (message.equals("Reviews Saved Successfully")) {
            attr.addFlashAttribute("successMsg", message);
        } else {
            attr.addFlashAttribute("errorMsg", "Something went wrong. Please try again.");
        }

        return "redirect:/user_feedback";
    }

    // ----------------- User Settings Page ------------------
    @GetMapping("/user_settings")
    @PreAuthorize("hasAuthority('USER')")
    public String manageUserProfileSettings(Map<String, Object> map) {

        User user = getLoggedUser();
        map.put("userData", user);

        return "profiles/user/user_settings";
    }

    // ----------------- Update Password ---------------------
    @PostMapping("/updateUserPass")
    @PreAuthorize("hasAuthority('USER')")
    public String updateUserPassword(RedirectAttributes attr, Integer userid, String currentPass, String newPass,
            String confirmPass) {

        String message = profileService.updateUserPassword(userid, currentPass, newPass, confirmPass);

        if (message.equals("Password Updated Successfully")) {
            attr.addFlashAttribute("successMsg", message);
        } else {
            attr.addFlashAttribute("errorMsg", message);
        }

        return "redirect:/user_settings";
    }

}
