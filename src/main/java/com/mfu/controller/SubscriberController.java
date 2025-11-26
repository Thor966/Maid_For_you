package com.mfu.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.mfu.Entity.Subscriber;
import com.mfu.Service.ISubscriber;

@Controller
public class SubscriberController {

	private static final Logger logger = LoggerFactory.getLogger(SubscriberController.class);

	@Autowired
	private ISubscriber service;
	
	
	@PostMapping("/subscribe")
	public String saveSubscriberEmails(@ModelAttribute("subscriber") Subscriber subscriber, RedirectAttributes attr)
	{
		logger.info("Received subscription request for email: {}", subscriber.getEmail());

		if (subscriber.getEmail() == null || subscriber.getEmail().trim().isEmpty()) {
			logger.warn("Subscription failed: Email is empty");
	        attr.addFlashAttribute("errorMsg", "Email cannot be empty!");
	        return "redirect:/";
	    }

	    if (!subscriber.getEmail().matches("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")) {
			logger.warn("Subscription failed: Invalid email format -> {}", subscriber.getEmail());
	        attr.addFlashAttribute("errorMsg", "Please enter a valid email!");
	        return "redirect:/";
	    }
		
		// get the service class method
	    logger.info("Saving subscriber email: {}", subscriber.getEmail());
		service.saveUsersEmail(subscriber);
		
		logger.info("Subscription successful for email: {}", subscriber.getEmail());
		attr.addFlashAttribute("successMsg", "Thanks for subscribing!");
		
		return "redirect:/";
	}
	
}
