package com.mfu.controller;

import java.time.format.DateTimeFormatter;
import java.util.Date;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import com.mfu.Entity.Bookings;
import com.mfu.Entity.User;
import com.mfu.Repository.UserRepository;
import com.mfu.Service.BookingService;
import com.mfu.Service.IBookingService;
import com.mfu.Service.NotificationService;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;

@Controller
public class BookingController
{
	private static Logger logger = LoggerFactory.getLogger(BookingService.class);
	
	@Autowired
	private IBookingService service;
	
	@Autowired
	private JavaMailSender sender;
	
	@Autowired
	private UserRepository userRepo;
	
	@Autowired
	private NotificationService notificationService;
	
	
	@PostMapping("/create_booking")
	@PreAuthorize("hasAnyAuthority('ADMIN','USER','MAID')")
	public String inserBookingDetails(@ModelAttribute("book") Bookings book, 
									  @RequestParam Integer mid, 
									  Authentication authentication, RedirectAttributes attr)
	{
		logger.info("Entered create_booking with mid={} and user auth={}", mid, authentication.getName());

	    String username = authentication.getName();  
	    logger.debug("Fetching booking save response for user={}", username);
	    
	      service.saveBookingDetails(book, username, mid);
	    logger.info("Booking saved successfully for user={}, bookingId={}", username, book.getBookingId());

	    try {
	    	logger.info("Attempting to send booking confirmation email to user={}", username);
            sendBookingConfirmation(username, book);
            logger.info("Email sent successfully to user={}", username);
        } catch (MessagingException e) {
            logger.error("Email sending failed for user={} error={}", username, e.getMessage());
        }
	       
	    logger.info("Sending admin notification for new booking from user={}", username);
	    notificationService.notifyAdmin("New booking received from user: " + username);

	    logger.info("Sending maid notification for maidId={}", mid);
	    notificationService.notifyMaid(mid, "You have a new booking assigned.");
	    
		logger.info("Redirecting to /booking_success for user={}", username);
		return "redirect:/booking_success";
	}
	
	
	
	public void sendBookingConfirmation(String username, Bookings booking) throws MessagingException
	{
		logger.info("Preparing booking confirmation email for user={}", username);

		User user = userRepo.findByUsername(username)
                 .orElseThrow(() -> new IllegalArgumentException("No user found."));

		logger.debug("Fetched user details: email={}, name={}", user.getEmail(), user.getName());

		String userEmail = user.getEmail();
		String name = user.getName();
		
		logger.debug("Formatting email content for bookingId={}", booking.getBookingId());
		
		String msg = "Dear " + name + ",\n\n" +
                 "Your maid service has been successfully booked!\n\n" +
                 "Booking Details:\n" +
                 "------------------------------\n" +
                 "Booking ID: " + booking.getBookingId() + "\n" +
                 "Service Date: " + booking.getServiceDate().format(DateTimeFormatter.ofPattern("EEEE, dd-MM-yyyy")) + "\n" +
                 "Maid ID: " + booking.getMaid().getMid() + "\n" +
                 "------------------------------\n\n" +
                 "Thank you for booking with Maid For You.\n" +
                 "We will contact you shortly.\n\n" +
                 "Regards,\n" +
                 "Maid For You Team";
		
		 
		 logger.debug("Creating MimeMessage object for sending email to {}", userEmail);
		 MimeMessage message = sender.createMimeMessage();
		 MimeMessageHelper helper = new MimeMessageHelper(message,true);
		 
		 helper.setTo(userEmail);
		 helper.setSubject("Your Maid Service Booking Confirmation");
		 helper.setSentDate(new Date());
		 helper.setText(msg);
		 
		 logger.info("Sending email to {}", userEmail);
		 sender.send(message);
		 logger.info("Email successfully sent to {}", userEmail);
	}

}
