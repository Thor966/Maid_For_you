package com.mfu.controller;

import java.util.Arrays;
import java.util.Date;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import jakarta.mail.internet.MimeMessage;

@Controller
public class ContactController 
{
	
    private static final Logger logger = LoggerFactory.getLogger(ContactController.class);

	@Value("${spring.mail.username}")
	private String fromMail;
	
	@Autowired
	private JavaMailSender sender;
	
	
	@PostMapping("/contactus")
	public String contactByEmail(@RequestParam String name, 
								 @RequestParam String toemail,
								 @RequestParam String[] message, RedirectAttributes attr)
	{
        logger.info("Received contact form submission: Name={}, Email={}", name, toemail);

		try {

            logger.debug("Preparing email content...");

			String msg = "Name: "+name.toString()+ 
						  "\nEmail: "+toemail.toString()+
						  "\nMessage: "+Arrays.toString(message);		

            logger.debug("Email message body prepared: {}", msg);

			MimeMessage emailMessage = sender.createMimeMessage();
			MimeMessageHelper helper = new MimeMessageHelper(emailMessage,true);
			
			helper.setFrom(toemail);
			helper.setCc(fromMail);
			helper.setSubject("Please Open The Mail To Know The Message");
			helper.setSentDate(new Date());
			helper.setText(msg);
			
            logger.info("Sending email to admin CC={}, From={}", fromMail, toemail);

		    sender.send(emailMessage);

            logger.info("Email sent successfully for user: {}", name);

		    attr.addFlashAttribute("successMsg", "Email Send Successfully!");
		}
		catch(Exception e) {

            logger.error("Failed to send contact email. Error: {}", e.getMessage(), e);

			attr.addFlashAttribute("errorMsg", "Failed to Send Email! Please Try Again.");
		}
		
		return "redirect:/contact";
	}
	
}
