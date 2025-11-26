package com.mfu.Service;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.Random;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import com.mfu.Config.TwilioConfig;
import com.mfu.Entity.AuthandAutho;
import com.mfu.Repository.AuthRepository;
import com.twilio.Twilio;
import com.twilio.rest.api.v2010.account.Message;
import com.twilio.type.PhoneNumber;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Service
public class OtpService {

    private static final Logger logger = LogManager.getLogger(OtpService.class);

    @Autowired
    private TwilioConfig twilioConfig;
    
    
    @Autowired
    private AuthRepository authRepo;
    
    @Autowired
    private BCryptPasswordEncoder encoder;
    

    private final Map<String, String> otpMap = new HashMap<>();

    // generate otp
    public String generateOtp(String phoneNumber) {
        logger.info("Generating OTP for phone number: {}", phoneNumber);

        String otp = String.valueOf(100000 + new Random().nextInt(900000));
        otpMap.put(phoneNumber, otp);

        logger.debug("OTP generated: {}", otp);
        return otp;
    }

    public void sendOtp(String phoneNumber, String otp) {
        logger.info("Sending OTP to phone number: {}", phoneNumber);

        Twilio.init(twilioConfig.getAccountSid(), twilioConfig.getAuthToken());
        
        if (!phoneNumber.startsWith("+")) {
            phoneNumber = "+91" + phoneNumber;
            logger.debug("Phone number normalized to: {}", phoneNumber);
        }

        try {
            Message.creator(
                    new PhoneNumber(phoneNumber),
                    new PhoneNumber(twilioConfig.getFromNumber()),
                    "Your Maid For You Verification OTP is: " + otp + ". It is valid for 5 minutes."+" Please Do Not Share OTP Anywere."
            ).create();

            logger.info("OTP sent successfully to {}", phoneNumber);
        } catch (Exception e) {
            logger.error("Failed to send OTP to {} - Error: {}", phoneNumber, e.getMessage());
        }
    }
    
     
    // Validate the Otp
    public boolean validateOtp(String phoneNumber, String userOtp) {
        logger.info("Validating OTP for phone number: {}", phoneNumber);

        String storedOtp = otpMap.get(phoneNumber);

        if (storedOtp != null && storedOtp.equals(userOtp)) {
            otpMap.remove(phoneNumber);
            logger.info("OTP validation successful for phone: {}", phoneNumber);
            return true;
        }

        logger.warn("OTP validation failed for phone: {}", phoneNumber);
        return false;
    }
    
 
    // update password
    public String updatePassword(String userPhno, String newPass, String confirmPass)
    {
        logger.info("Attempt to update password for user: {}", userPhno);

        // validate new pass and confirm pass
        if(!newPass.equals(confirmPass))
        {
            logger.warn("Password mismatch for user: {}", userPhno);
            return "New Password and Confirm Password are Not Matched";
        }
        
    	Optional<AuthandAutho> opt = authRepo.findByUsername(userPhno);

    	if(opt.isEmpty())
    	{
            logger.error("User not found for phone number: {}", userPhno);
    		return "No User can found with these phone number";
    	}
    	
    	try {
            String encodedPass = encoder.encode(newPass);
            AuthandAutho auth = opt.get();
            auth.setPassword(encodedPass);
            authRepo.save(auth);

            logger.info("Password updated successfully for user: {}", userPhno);
    	}
        catch (Exception e)
        {
            logger.error("Error while updating password for {} - {}", userPhno, e.getMessage());
            return "Something went wrong while updating password";
        }

    	return "Password Updated Successfully";
    }
}
