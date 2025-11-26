package com.mfu.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.mfu.Entity.User;
import com.mfu.Service.IUserService;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Controller
public class UserRegistrationController {

    private static final Logger log = LoggerFactory.getLogger(UserRegistrationController.class);

    @Autowired
    private IUserService service;

    // register the user
    @PostMapping("/user_register")
    public String registerUser(RedirectAttributes attr, 
                               @ModelAttribute("user") User user, 
                               @RequestParam("profileImage") MultipartFile profileImage) {

        log.info("Received user registration request for phone: {}", user.getUserPhno());

        try {
            service.saveUserData(user, profileImage);
            attr.addFlashAttribute("successMsg", "User Registered Successfully!");
            log.info("User registered successfully with phone: {}", user.getUserPhno());
        } catch (Exception e) {
            log.error("Error occurred during user registration", e);
            attr.addFlashAttribute("errorMsg", "Something Went Wrong, Please try again.");
        }

        return "redirect:/login";
    }

}
