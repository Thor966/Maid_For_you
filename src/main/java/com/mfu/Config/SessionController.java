package com.mfu.Config;

import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

import com.mfu.Entity.Admin;
import com.mfu.Entity.Maid;
import com.mfu.Entity.User;
import com.mfu.Repository.AdminRepository;
import com.mfu.Repository.MaidRepository;
import com.mfu.Repository.UserRepository;

import jakarta.servlet.http.HttpSession;

@Controller
public class SessionController {

    private static final Logger logger = LoggerFactory.getLogger(SessionController.class);

    @Autowired
    private AdminRepository adminRepo;
    
    @Autowired
    private UserRepository userRepo;

    @Autowired
    private MaidRepository maidRepo;

    @GetMapping("/postLogin")
    public String postLogin(HttpSession session, Authentication authentication) {

        String username = authentication.getName();
        logger.info("Processing postLogin for username: {}", username);
        
        
     // check if username belongs to a admin
        logger.debug("Checking Admin table for username: {}", username);
        Optional<Admin> admin = adminRepo.findByAuth_Username(username);

        if (admin.isPresent()) {
            logger.info("Login successful as Admin: {}", username);
            session.setAttribute("admin", admin.get());
            logger.debug("admin object stored in session.");
            return "redirect:/";
        }
        

        // check if username belongs to a user
        logger.debug("Checking User table for username: {}", username);
        Optional<User> user = userRepo.findByAuth_Username(username);

        if (user.isPresent()) {
            logger.info("Login successful as USER: {}", username);
            session.setAttribute("user", user.get());
            logger.debug("User object stored in session.");
            return "redirect:/";
        }

        // check if username belongs to a maid
        logger.debug("Checking Maid table for username: {}", username);
        Optional<Maid> maid = maidRepo.findByAuth_Username(username);

        if (maid.isPresent()) {
            logger.info("Login successful as MAID: {}", username);
            session.setAttribute("maid", maid.get());
            logger.debug("Maid object stored in session.");
            return "redirect:/";
        }

        logger.warn("No User or Maid found for username: {}", username);
        return "redirect:/";
    }
}
