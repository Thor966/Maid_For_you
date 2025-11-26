package com.mfu.controller;

import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.ui.Model;

import com.mfu.Service.OtpService;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Controller
public class OtpController {

    private static final Logger logger = LogManager.getLogger(OtpController.class);

    @Autowired
    private OtpService otpService;


    @PostMapping("/send-otp")
    public String sendOtp(@RequestParam("phone") String phone, Map<String,Object> map) {

        logger.info("Request received to send OTP to phone: {}", phone);

        String otp = otpService.generateOtp(phone);

        logger.debug("Generated OTP for {}: {}", phone, otp);

        otpService.sendOtp(phone, otp);

        logger.info("OTP sent successfully to {}", phone);

        map.put("phone", phone);
        map.put("message", "OTP sent successfully to " + phone);

        return "verify";
    }

    @PostMapping("/verify-otp")
    public String verifyOtp(@RequestParam("phone") String phone,
                            @RequestParam("otp") String otp,
                            Model model) {

        logger.info("Verifying OTP for phone: {}", phone);

        boolean isValid = otpService.validateOtp(phone, otp);

        if (isValid) {
            logger.info("OTP verified successfully for phone: {}", phone);

            model.addAttribute("message", "OTP Verified Successfully!");
            model.addAttribute("phone", phone);
            return "updatePass";
        } else {
            logger.warn("OTP verification failed for phone: {}", phone);

            model.addAttribute("error", "Invalid OTP! Try again.");
            model.addAttribute("phone", phone);
            return "verify"; 
        }
    }
    
    
    @PostMapping("/update_password")
    public String updatePassword(Map<String,Object> map,
                                 @RequestParam("userPhno") String userPhno,
                                 @RequestParam("newPass") String newPass, 
                                 @RequestParam("confirmPass") String confirmPass)
    {
        logger.info("Password update request for user: {}", userPhno);

        String msg = otpService.updatePassword(userPhno, newPass, confirmPass);

        logger.info("Password update result for {}: {}", userPhno, msg);

        if(msg.equals("Password Updated Successfully")) {
            map.put("successMsg", msg);
        } else {
            map.put("errorMsg", msg);
        }
        
        return "/updatePass";
    }

}
