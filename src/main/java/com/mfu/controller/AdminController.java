package com.mfu.controller;

import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.domain.Sort.Direction;
import org.springframework.data.web.PageableDefault;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.mfu.Entity.Admin;
import com.mfu.Entity.Bookings;
import com.mfu.Entity.Maid;
import com.mfu.Entity.Notification;
import com.mfu.Entity.User;
import com.mfu.Service.IAdminService;

@Controller
public class AdminController {

    private static Logger logger = LoggerFactory.getLogger(AdminController.class);

    @Autowired
    private IAdminService service;


    /********* Admin Dashboard ********/
    @GetMapping("/admin_dashboard")
    @PreAuthorize("hasAuthority('ADMIN')")
    public String fetchMAUDetails(Map<String,Object> map,
                                  @PageableDefault(sort="id", direction=Direction.DESC) Pageable pageable,
                                  @RequestParam(value = "adminPage", defaultValue = "0") int adminPage)
    {
        logger.info("Fetching Admin dashboard details...");

        long totalCount = service.getAllMaidCount();
        long totalUsers = service.getAllUserCount();
        long monthlyBookings = service.getMonthlyBooking();
        double monthlyEarning = service.getMonthlyEarnings();

        Pageable adminpageable = PageRequest.of(adminPage, 10, Sort.by("bookingId").ascending());
        Page<Bookings> recentBookings = service.getBookingData(adminpageable);

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        logger.info("Admin '{}' logged in", username);

        Admin adminData = service.getAdminByUsername(username);
        Page<Notification> note = service.getAdminNotification(adminData.getAid(), "ADMIN", pageable);
        long notificationCount = service.notificationCount(adminData.getAid(), "ADMIN");

        map.put("totalCount", totalCount);
        map.put("totalUsers", totalUsers);
        map.put("monthlyBookings", monthlyBookings);
        map.put("monthlyEarning", monthlyEarning);
        map.put("recentBookings", recentBookings);
        map.put("adminData", adminData);
        map.put("notifications", note);
        map.put("Count", notificationCount);

        return "admin/admin_dashboard";
    }


    /********* Maid Operations *******/
    @GetMapping("/manage_maids")
    @PreAuthorize("hasAuthority('ADMIN')")
    public String fetchAllMaidData(Map<String,Object> map,
                                   @RequestParam(value = "mid", required = false) Integer mid,
                                   @RequestParam(value = "action", required = false) String action,
                                   @RequestParam(value = "maidPage", defaultValue = "0") int maidPage,
                                   @PageableDefault(sort="id", direction=Direction.DESC) Pageable notepageable) {

        logger.info("Fetching all maids...");

        map.put("maid", new Maid());
        Pageable pageable = PageRequest.of(maidPage, 10, Sort.by("mid").ascending());
        Page<Maid> maidData = service.getAllMaid(pageable);

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        logger.info("Admin '{}' opened Manage Maids page", username);

        Admin adminData = service.getAdminByUsername(username);
        Page<Notification> note = service.getAdminNotification(adminData.getAid(), "ADMIN", notepageable);
        long notificationCount = service.notificationCount(adminData.getAid(), "ADMIN");

        map.put("maidData", maidData);
        map.put("adminData", adminData);
        map.put("notifications", note);
        map.put("Count", notificationCount);

        if (mid != null) {
            logger.info("Opening modal for maid ID: {} with action: {}", mid, action);
            Maid selectedMaid = service.getMaidBbyId(mid);
            map.put("editMaid", selectedMaid);
            map.put("maidImage", selectedMaid);
            map.put("openEditModal", "edit".equals(action));
            map.put("openViewModal", "view".equals(action));
        } else {
            map.put("editMaid", new Maid());
            map.put("maidImage", new Maid());
            map.put("openEditModal", false);
            map.put("openViewModal", false);
        }

        return "admin/manage_maids";
    }


    @PostMapping("/admin_Maid_add")
    @PreAuthorize("hasAuthority('ADMIN')")
    public String registerMaidData(@ModelAttribute("maid") Maid maid,
                                   @RequestParam("profileImage") MultipartFile profileImage,
                                   @RequestParam("aadharImage") MultipartFile aadhaar,
                                   @RequestParam("nocFile") MultipartFile noc,
                                   @RequestParam("trainingFile") MultipartFile cert,
                                   RedirectAttributes attr)
    {
        logger.info("Adding new maid: {}", maid.getName());

        try {
            service.addMaidData(maid, profileImage, aadhaar, noc, cert);
            attr.addFlashAttribute("successMsg", "Maid Added Successfully!");
        } catch (Exception e) {
            logger.error("Error adding maid: {}", e.getMessage());
            attr.addFlashAttribute("errorMsg", "Something Got Wrong");
        }

        return "redirect:/manage_maids";
    }


    @PostMapping("/updateMaid")
    @PreAuthorize("hasAuthority('ADMIN')")
    public String updateMaidData(@ModelAttribute("editMaid") Maid editMaid, RedirectAttributes attr)
    {
        logger.info("Updating maid with ID: {}", editMaid.getMid());

        try {
            Maid existing = service.getMaidBbyId(editMaid.getMid());
            if (existing == null) {
                throw new RuntimeException("Maid not found with id " + editMaid.getMid());
            }

            existing.setName(editMaid.getName());
            existing.setPhno(editMaid.getPhno());
            existing.setAddrs(editMaid.getAddrs());
            existing.setService(editMaid.getService());
            existing.setArea(editMaid.getArea());
            existing.setGender(editMaid.getGender());
            existing.setAuth(existing.getAuth());

            service.updateMaidData(existing);
            attr.addFlashAttribute("successMsg", "Maid Data are Updated Successfully!");
        } catch (Exception e) {
            logger.error("Error updating maid: {}", e.getMessage());
            attr.addFlashAttribute("errorMsg", "Something went wrong: " + e.getMessage());
        }

        return "redirect:/manage_maids";
    }


    @GetMapping("/delete_maid")
    @PreAuthorize("hasAuthority('ADMIN')")
    public String deleteMaidById(@RequestParam("mid") int mid, RedirectAttributes attr)
    {
        logger.warn("Deleting maid with ID: {}", mid);

        try {
            service.deleteMaidData(mid);
            attr.addFlashAttribute("successMsg", "Maid Data are Deleted");
        } catch (Exception e) {
            logger.error("Error deleting maid: {}", e.getMessage());
            attr.addFlashAttribute("errorMsg", "Something Went Wrong."+ e.getMessage());
        }
        return "redirect:/manage_maids";
    }


    /*********** Users Operations **********/
    @GetMapping("/manage_users")
    @PreAuthorize("hasAuthority('ADMIN')")
    public String fetchAllUserData(Map<String, Object> map,
                                   @RequestParam(value="id", required = false) Integer id,
                                   @RequestParam(value = "userPage", defaultValue = "0") int userPage,
                                   @PageableDefault(sort="id", direction=Direction.DESC) Pageable notepageable)
    {
        logger.info("Fetching all users...");

        map.put("user", new User());
        Pageable pageable = PageRequest.of(userPage, 10, Sort.by("userid").ascending());

        Iterable<User> userData = service.getAllUsers(pageable);

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        logger.info("Admin '{}' opened Manage Users page", username);

        Admin adminData = service.getAdminByUsername(username);
        Page<Notification> note = service.getAdminNotification(adminData.getAid(), "ADMIN", notepageable);
        long notificationCount = service.notificationCount(adminData.getAid(), "ADMIN");

        map.put("userData", userData);
        map.put("adminData", adminData);
        map.put("notifications", note);
        map.put("Count", notificationCount);

        if (id != null) {
            logger.info("Opening edit modal for user ID: {}", id);
            User editUser = service.getUserDataById(id);
            map.put("editUser", editUser);
            map.put("openEditModal", true);
        } else {
            map.put("editUser", new User());
            map.put("openEditModal", false);
        }

        return "admin/manage_users";
    }


    @PostMapping("/admin_users_add")
    @PreAuthorize("hasAuthority('ADMIN')")
    public String addUserData(RedirectAttributes attr, @RequestParam("profileImage") MultipartFile profileImage , @ModelAttribute("user") User user)
    {
        logger.info("Adding new user: {}", user.getName());

        try {
            service.addUserData(user, profileImage);
            attr.addFlashAttribute("successMsg", "User Data Added Successfully!");
        } catch (Exception e) {
            logger.error("Error adding user: {}", e.getMessage());
            attr.addFlashAttribute("errorMsg", "Something Went Wrong! Please try again.");
        }
        return "redirect:/manage_users";
    }


    @PostMapping("/editUser")
    @PreAuthorize("hasAuthority('ADMIN')")
    public String updateUserData(RedirectAttributes attr, @ModelAttribute("editUser") User EditUser)
    {
        logger.info("Updating user with ID: {}", EditUser.getUserid());

        try {
            User existing = service.getUserDataById(EditUser.getUserid());
            if (existing == null) {
                throw new RuntimeException("User not found with id " + EditUser.getUserid());
            }

            existing.setName(EditUser.getName());
            existing.setUserPhno(EditUser.getUserPhno());
            existing.setEmail(EditUser.getEmail());
            existing.setAddress(EditUser.getAddress());
            existing.setAuth(existing.getAuth());

            service.updateUserDetails(existing);
            attr.addFlashAttribute("successMsg","User Data are Updated Successfully.");
        }
        catch(Exception e)
        {
            logger.error("Error updating user: {}", e.getMessage());
            attr.addFlashAttribute("errorMsg", "Something Went Wrong, Please try again.");
        }
        return"redirect:/manage_users";
    }


    @GetMapping("/delete_user")
    @PreAuthorize("hasAuthority('ADMIN')")
    public String deleteUserDetails(@RequestParam("id") Integer id, RedirectAttributes attr)
    {
        logger.warn("Deleting user ID: {}", id);

        try {
            service.deleteUserDetails(id);
            attr.addFlashAttribute("successMsg", "User Data are Deleted.");
        }
        catch(Exception e)
        {
            logger.error("Error deleting user: {}", e.getMessage());
            attr.addFlashAttribute("errorMsg", "Something Went Wrong.");
        }
        return "redirect:/manage_users";
    }


    /*********** Booking Operations ***********/
    @GetMapping("/manage_bookings")
    @PreAuthorize("hasAuthority('ADMIN')")
    public String ferchAllBookingData(@ModelAttribute("book") Bookings book, Map<String,Object> map,
                                      @RequestParam(value="bid",required = false) Integer bid,
                                      @RequestParam(value = "bookingPage", defaultValue = "0") int bookingPage,
                                      @PageableDefault(sort="id", direction=Direction.DESC) Pageable notepageable)
    {
        logger.info("Fetching all booking data...");

        Pageable pageable = PageRequest.of(bookingPage, 10, Sort.by("bookingId").ascending());
        Page<Bookings> bookData = service.getAllBookingData(pageable);

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        logger.info("Admin '{}' opened Manage Bookings page", username);

        Admin adminData = service.getAdminByUsername(username);
        Page<Notification> note = service.getAdminNotification(adminData.getAid(), "ADMIN", notepageable);
        long notificationCount = service.notificationCount(adminData.getAid(), "ADMIN");

        map.put("bookings", bookData);
        map.put("adminBook", new Bookings());
        map.put("adminData", adminData);
        map.put("notifications", note);
        map.put("Count", notificationCount);

        if (bid != null) {
            logger.info("Opening edit modal for booking ID: {}", bid);
            Bookings adminEdit = service.getBookingDataById(bid);
            map.put("adminEdit", adminEdit);
            map.put("openEditModal", true);
        } else {
            map.put("adminEdit", new Bookings());
            map.put("openEditModal", false);
        }

        return"admin/manage_bookings";
    }


    @PostMapping("/admin_add_bookings")
    @PreAuthorize("hasAuthority('ADMIN')")
    public String addBookings(@ModelAttribute("adminBook") Bookings adminBook, RedirectAttributes attr)
    {
        logger.info("Adding new booking...");

        try {
            service.addBookings(adminBook);
            attr.addFlashAttribute("successMsg", "New Booking Are Added Successfully");
        } catch (Exception e) {
            logger.error("Error adding booking: {}", e.getMessage());
            attr.addFlashAttribute("errorMsg", "Something Went Wrong, Please try again.");
        }
        return "redirect:/manage_bookings";
    }


    @PostMapping("/adminEdit")
    @PreAuthorize("hasAuthority('ADMIN')")
    public String updateBooking(RedirectAttributes attr, @ModelAttribute("adminEdit") Bookings adminEdit)
    {
        logger.info("Updating booking with ID: {}", adminEdit.getBookingId());

        try {
            Bookings existing = service.getBookingDataById(adminEdit.getBookingId());
            if(existing==null)
            {
                throw new RuntimeException("Bookings Data are Not Found With id " + adminEdit.getBookingId());
            }

            existing.setServiceDate(adminEdit.getServiceDate());
            existing.setAmt(adminEdit.getAmt());
            existing.setStatus(adminEdit.getStatus());

            service.updateBookingsData(existing);
            attr.addFlashAttribute("successMsg", "Booking Data are Updated Successfully!.");
        }
        catch(Exception e)
        {
            logger.error("Error updating booking: {}", e.getMessage());
            attr.addFlashAttribute("errorMsg", "Something Went Wrong, Please try again.");
        }

        return"redirect:/manage_bookings";
    }


    @GetMapping("/delete_bookings")
    @PreAuthorize("hasAuthority('ADMIN')")
    public String deleteBookingData(@RequestParam("bid") Integer bid, RedirectAttributes attr)
    {
        logger.warn("Deleting booking ID: {}", bid);

        try {
            service.deleteBookings(bid);
            attr.addFlashAttribute("successMsg", "Booking Data are Deleted.");
        }
        catch(Exception e)
        {
            logger.error("Error deleting booking: {}", e.getMessage());
            attr.addFlashAttribute("errorMsg", "Something Went Wrong.");
        }

        return"redirect:/manage_bookings";
    }


    /************************ Filter Bookings ********************/
    @GetMapping("/filter_bookings")
    @PreAuthorize("hasAuthority('ADMIN')")
    public String seachBookings(@RequestParam("keyword") String keyword, Map<String,Object> map,
                                @RequestParam(value = "bookingPage", defaultValue = "0") int bookingPage)
    {
        logger.info("Filtering bookings with keyword: {}", keyword);

        Pageable pageable = PageRequest.of(bookingPage, 10, Sort.by("bookingId").ascending());
        Page<Bookings> filterBookings;

        if(keyword==null || keyword.trim().isEmpty())
        {
            filterBookings = service.getAllBookingData(pageable);
        }
        else
        {
            filterBookings = service.searchBookings(keyword, pageable);
        }

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        logger.info("Admin '{}' searched bookings", username);

        Admin adminData = service.getAdminByUsername(username);
        map.put("adminData", adminData);

        map.put("adminBook", new Bookings());
        map.put("adminEdit", new Bookings());
        map.put("bookings", filterBookings);
        map.put("keyword", keyword);

        return "admin/manage_bookings";
    }


    @GetMapping("/admin_notification_delete")
    @PreAuthorize("hasAuthority('ADMIN')")
    public String deleteAdminNotificatiosById(@RequestParam("id") Integer id)
    {
        logger.warn("Deleting admin notification ID: {}", id);

        service.deleteAdminNotifications(id);
        return"redirect:admin_dashboard";
    }


    /**************** Admin Settings Operations **************/
    @GetMapping("/settings")
    @PreAuthorize("hasAuthority('ADMIN')")
    public String settingsPage(Map<String,Object> map,@PageableDefault(sort="id", direction=Direction.DESC) Pageable notepageable)
    {
        logger.info("Opening Admin Settings...");

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        Admin adminData = service.getAdminByUsername(username);

        Page<Notification> note = service.getAdminNotification(adminData.getAid(), "ADMIN", notepageable);
        long notificationCount = service.notificationCount(adminData.getAid(), "ADMIN");

        map.put("updateAdminProfile", adminData);
        map.put("adminData", adminData);
        map.put("notifications", note);
        map.put("Count", notificationCount);

        return "admin/settings";
    }


    @PostMapping("/updateAdminProfile")
    @PreAuthorize("hasAuthority('ADMIN')")
    public String updateAdminProfileDetails(RedirectAttributes attr, @ModelAttribute("updateAdminProfile") Admin admin)
    {
        logger.info("Updating profile for Admin ID: {}", admin.getAid());

        try {
            Admin existing = service.getAdminDetailsById(admin.getAid());
            if(existing == null)
            {
                throw new RuntimeException("Admin Data are Not Found...");
            }

            existing.setName(admin.getName());
            existing.setEmail(admin.getEmail());
            existing.setAuth(existing.getAuth());

            service.updateAdminDetails(existing);
            attr.addFlashAttribute("successMsg", "Admin Details are Updated Successfully!");
        }
        catch(Exception e)
        {
            logger.error("Error updating admin profile: {}", e.getMessage());
            attr.addFlashAttribute("errorMsg", "Something Went Wrong, Please try again.");
        }

        return "redirect:/settings";
    }


    @PostMapping("/updateAdminPassword")
    @PreAuthorize("hasAuthority('ADMIN')")
    public String updateAdminPassword(@RequestParam("aid") Integer aid,
                                      @RequestParam("password") String currentPassword,
                                      @RequestParam("newPassword") String newPassword,
                                      @RequestParam("confirmPassword") String confirmPassword,
                                      RedirectAttributes redirectAttributes) {

        logger.info("Updating password for Admin ID: {}", aid);

        String message = service.updateAdminPassword(aid, currentPassword, newPassword, confirmPassword);

        if (message.equals("Password updated successfully!")) {
            redirectAttributes.addFlashAttribute("successMsg", message);
        } else {
            logger.warn("Failed password update attempt for Admin ID: {} Reason: {}", aid, message);
            redirectAttributes.addFlashAttribute("errorMsg", message);
        }

        return "redirect:/settings";
    }

}
