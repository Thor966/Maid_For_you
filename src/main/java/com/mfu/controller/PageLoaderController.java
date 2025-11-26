//package com.mfu.controller;
//
//import java.util.Map;
//
//import org.slf4j.LoggerFactory;
//import org.slf4j.Logger;
//import org.springframework.stereotype.Controller;
//import org.springframework.ui.Model;
//import org.springframework.web.bind.annotation.GetMapping;
//import org.springframework.web.bind.annotation.RequestParam;
//
//import com.mfu.Entity.Maid;
//import com.mfu.Entity.Subscriber;
//import com.mfu.Entity.User;
//
//
//@Controller
//public class PageLoaderController {
//	
//	private static Logger logger = LoggerFactory.getLogger(PageLoaderController.class);
//
//	
//	
//	// index page
//    @GetMapping("/")
//    public String homepage(Model model) 
//    {
//    	logger.debug("Home page method are started...");
//    	
//    	if (!model.containsAttribute("subscriber")) {
//            model.addAttribute("subscriber", new Subscriber());
//        }
//    
//      
//        return "index"; 
//    }
//    
//    
//    // about page
//    @GetMapping("/about")
//    public String aboutpage(Model model) 
//    {
//    	if (!model.containsAttribute("subscriber")) {
//            model.addAttribute("subscriber", new Subscriber());
//        }
//      
//        return "about"; 
//    }
//    
//    // service page
//    @GetMapping("/service")
//    public String servicePage(Model model)
//    {
//    
//    	if (!model.containsAttribute("subscriber")) {
//            model.addAttribute("subscriber", new Subscriber());
//        }
//    	
//    	return "service";
//    }
//    
//    
// // booking page
//    @GetMapping("/booking")
//    public String bookingPage(Model model)
//    {
//    	if (!model.containsAttribute("subscriber")) {
//            model.addAttribute("subscriber", new Subscriber());
//        }
//    
//    	
//    	return "booking";
//    }
//    
// // Booking Success Message page
//    @GetMapping("/booking_success")
//    public String bookingMessageSuccess()
//    {
//    	return "booking_success_message";
//    }
//    
//    
// // contact page
//    @GetMapping("/contact")
//    public String contactPage(Model model)
//    {
//    	
//    	if (!model.containsAttribute("subscriber")) {
//            model.addAttribute("subscriber", new Subscriber());
//        }
//    	
//    	return "contact";
//    }
//    
//    
//
//	 //launch sign up page
//   @GetMapping("/signup")
//   public String signupPage(Model model)
//   {
//   	
//   	model.addAttribute("maid", new Maid()); 
//   	model.addAttribute("user", new User()); 
//   	
//   	return "signup";
//   }
//   
//    
//    
// // login page
//    @GetMapping("/login")
//    public String loginPage(@RequestParam(value = "error", required = false) String error, Map<String,Object> map)
//    {
//    	
//    	if(error !=null)
//    	{
//    		map.put("loginError", "Invalid Username and Password");
//    	}
//    	
//    	return "login";
//    }
//    
// 
//    
//    @GetMapping("/forgot")
//    public String manageForgotPage()
//    {
//    	
//    	return "/forgot";
//    }
//    
//    
//    @GetMapping("/verify_otp")
//    public String manageVerifyPage()
//    {
//    	
//    	return "verify";
//    }
//    
//    
//    @GetMapping("/updatePass")
//    public String managePassPage()
//    {
//    	
//    	return "updatePass";
//    }
//    
//    
//	
//	
//    
//}


package com.mfu.controller;

import java.util.Map;

import org.slf4j.LoggerFactory;
import org.slf4j.Logger;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.mfu.Entity.Maid;
import com.mfu.Entity.Subscriber;
import com.mfu.Entity.User;

@Controller
public class PageLoaderController {

    private static final Logger logger = LoggerFactory.getLogger(PageLoaderController.class);

    // index page
    @GetMapping("/")
    public String homepage(Model model) {
        logger.info("Loading Home Page...");
        logger.debug("Checking subscriber attribute in model");

        if (!model.containsAttribute("subscriber")) {
            logger.debug("Subscriber attribute not found, adding new Subscriber object");
            model.addAttribute("subscriber", new Subscriber());
        }

        logger.info("Home Page loaded successfully");
        return "index";
    }

    // about page
    @GetMapping("/about")
    public String aboutpage(Model model) {
        logger.info("Loading About Page...");

        if (!model.containsAttribute("subscriber")) {
            logger.debug("Adding default Subscriber object to About Page model");
            model.addAttribute("subscriber", new Subscriber());
        }

        return "about";
    }

    // service page
    @GetMapping("/service")
    public String servicePage(Model model) {
        logger.info("Loading Service Page...");

        if (!model.containsAttribute("subscriber")) {
            logger.debug("Adding default Subscriber object to Service Page model");
            model.addAttribute("subscriber", new Subscriber());
        }

        return "service";
    }

    // booking page
    @GetMapping("/booking")
    public String bookingPage(Model model) {
        logger.info("Loading Booking Page...");

        if (!model.containsAttribute("subscriber")) {
            logger.debug("Adding default Subscriber object to Booking Page model");
            model.addAttribute("subscriber", new Subscriber());
        }

        return "booking";
    }

    // Booking Success Message page
    @GetMapping("/booking_success")
    public String bookingMessageSuccess() {
        logger.info("Displaying Booking Success Message Page");
        return "booking_success_message";
    }

    // contact page
    @GetMapping("/contact")
    public String contactPage(Model model) {
        logger.info("Loading Contact Page...");

        if (!model.containsAttribute("subscriber")) {
            logger.debug("Adding default Subscriber object to Contact Page model");
            model.addAttribute("subscriber", new Subscriber());
        }

        return "contact";
    }

    // launch sign up page
    @GetMapping("/signup")
    public String signupPage(Model model) {
        logger.info("Loading Signup Page...");
        logger.debug("Adding new Maid and User objects to signup form");

        model.addAttribute("maid", new Maid());
        model.addAttribute("user", new User());

        return "signup";
    }

    // login page
    @GetMapping("/login")
    public String loginPage(@RequestParam(value = "error", required = false) String error,
                            Map<String, Object> map) {

        logger.info("Loading Login Page...");

        if (error != null) {
            logger.warn("Login failed: Invalid username or password");
            map.put("loginError", "Invalid Username and Password");
        }

        return "login";
    }

    @GetMapping("/forgot")
    public String manageForgotPage() {
        logger.info("Loading Forgot Password Page...");
        return "/forgot";
    }

    @GetMapping("/verify_otp")
    public String manageVerifyPage() {
        logger.info("Loading OTP Verification Page...");
        return "verify";
    }

    @GetMapping("/updatePass")
    public String managePassPage() {
        logger.info("Loading Update Password Page...");
        return "updatePass";
    }

}
