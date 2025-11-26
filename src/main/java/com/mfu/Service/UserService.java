package com.mfu.Service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import com.mfu.Entity.AuthandAutho;
import com.mfu.Entity.User;
import com.mfu.Repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Service
public class UserService implements IUserService {

    private static final Logger log = LoggerFactory.getLogger(UserService.class);

    @Autowired
    private UserRepository repo;


    @Autowired
    private FileStorageService fileRepo;

    @Autowired
    private BCryptPasswordEncoder passwordEncoder;

    @Override
    @CacheEvict(value = "userCache", allEntries = true)
    public String saveUserData(User user, MultipartFile profileImage) {

        log.info("Starting user registration process for phone: {}", user.getUserPhno());

        // save files
        String userprofilePath = fileRepo.saveFile(profileImage);
        log.debug("Profile image saved at path: {}", userprofilePath);

        // save path in user entity
        user.setProfileImgUrl(userprofilePath);
        log.debug("Profile image path set in user entity");

        // Encode password
        user.setUserPassword(passwordEncoder.encode(user.getUserPassword()));
        log.debug("User password encoded successfully");

        // create auth object and set the data
        AuthandAutho auth = new AuthandAutho();
        auth.setUsername(String.valueOf(user.getUserPhno()));
        auth.setPassword(user.getUserPassword());
        auth.setRole("USER");

        // Link user → auth
        user.setAuth(auth);
        log.debug("Auth linked to user entity");

        // save the user details
        repo.save(user);
        log.info("User data saved successfully for user: {}", user.getUserPhno());

        return "User Registered Successfully!";
    }

    @Override
    public User getUserById(Integer userid) {

        log.info("Fetching user with ID: {}", userid);

        return repo.findById(userid).orElseThrow(() -> {
            log.error("No user found with ID: {}", userid);
            return new IllegalAccessError("no user found");
        });
    }

}
