package com.mfu.Service;

import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import com.mfu.Entity.AuthandAutho;
import com.mfu.Entity.Feedback;
import com.mfu.Entity.Maid;
import com.mfu.Repository.AuthRepository;
import com.mfu.Repository.FeedbackRepository;
import com.mfu.Repository.MaidRepository;

@Service
public class MaidService implements IMaidService 
{
    private static final Logger logger = LoggerFactory.getLogger(MaidService.class);

    @Autowired
    private MaidRepository maidRepo;

    @Autowired
    private AuthRepository authRepo;

    @Autowired
    private FileStorageService fileRepo;

    @Autowired
    private BCryptPasswordEncoder passwordEncoder;
    
    @Autowired
    private FeedbackRepository feedbackRepo;

    
    // insert the maid data
    @Override
    @CacheEvict(value = "maidCache", allEntries = true)
    public Maid saveMaidData(Maid maid, MultipartFile profileImg,
                               MultipartFile aadhaar, MultipartFile noc,
                               MultipartFile cert) 
    {
        logger.info("Starting maid registration process for: {}", maid.getName());

        // save files
        logger.debug("Saving maid documents...");
        String profileImage = fileRepo.saveFile(profileImg);
        String aadharImage = fileRepo.saveFile(aadhaar);
        String nocFile = fileRepo.saveFile(noc);
        String trainingFile = fileRepo.saveFile(cert);

        logger.debug("Files saved successfully for maid: {}", maid.getName());

        // save in maid entity
        maid.setProfileImageUrl(profileImage);
        maid.setAadharImageUrl(aadharImage);
        maid.setNocFileUrl(nocFile);
        maid.setTrainingFileUrl(trainingFile);

        // Encode password
        logger.debug("Encoding password for maid...");
        String encodedPassword = passwordEncoder.encode(maid.getPassword());
        maid.setPassword(encodedPassword);

        // create auth details
        AuthandAutho auth = new AuthandAutho();
        auth.setUsername(String.valueOf(maid.getPhno()));
        auth.setPassword(maid.getPassword());
        auth.setRole("MAID");

        logger.debug("Checking if phone number already exists: {}", auth.getUsername());
        Optional<AuthandAutho> existingAuth = authRepo.findByUsername(auth.getUsername());
        if (existingAuth.isPresent()) {
            logger.error("Registration failed — phone number already exists: {}", auth.getUsername());
            throw new RuntimeException("Phone number already registered!");
        }

        logger.debug("Saving maid authentication details...");
        AuthandAutho savedAuth = authRepo.save(auth);

        maid.setAuth(savedAuth);

        logger.info("Saving maid data to database: {}", maid.getName());
        Maid savedMaid = maidRepo.save(maid);

        logger.info("Maid registration completed: {}", maid.getName());
        return savedMaid;
    }

    

    // get all maid data 
    @Override
    @Cacheable(value = "maidCache", key = "'all_maids'")
    public Iterable<Maid> getAllMaidData() {
        logger.info("Fetching all maids from database");
        return maidRepo.findAll();
    }
    
    
    @Override
    public Page<Maid> getAllMaidData(Pageable pageable) {
        logger.info("Fetching paginated maid list. Page number: {}", pageable.getPageNumber());
        return maidRepo.findAll(pageable);
    }

    
    
    // get maid by id
    @Override
    @Cacheable(value = "maidCache", key = "'maid_id_' + #mid")
    public Maid getMaidById(int mid) {
        logger.info("Fetching maid by ID: {}", mid);

        return maidRepo.findById(mid)
                .orElseThrow(() -> {
                    logger.error("Maid not found with ID: {}", mid);
                    return new IllegalArgumentException("Maid Data is not Found");
                });
    }
    
    
    // find maid by username
    @Override
    @Cacheable(value = "maidCache", key = "'maid_username_' + #username")
    public Maid getMaidByUsername(String username) {
        logger.info("Fetching maid by username: {}", username);

        return maidRepo.findByAuth_Username(username)
                .orElseThrow(() -> {
                    logger.error("Maid not found with username: {}", username);
                    return new IllegalArgumentException("Maid not found with username: " + username);
                });
    }
    
    
    // get all feedback data
    @Override
    public Page<Feedback> getAllMaidFeedback(Pageable feedbackPageable) {
        logger.info("Fetching paginated maid feedback. Page: {}", feedbackPageable.getPageNumber());
        return feedbackRepo.findAll(feedbackPageable);
    }
    
    
    // filter by area + service
    @Override
    public Page<Maid> filterByAreaandService(String area, String service, Pageable combinePageable) {
        logger.info("Filtering maids by area '{}' and service '{}'", area, service);
        return maidRepo.searchByAreaAndService(area, service, combinePageable);
    }
    
    
    // filter by area
    @Override
    public Page<Maid> filterByArea(String area, Pageable pageable) {
        logger.info("Filtering maids by area: {}", area);
        return maidRepo.searchByArea(area, pageable);
    }
    
    
    // filter by service
    @Override
    public Page<Maid> filterByService(String service, Pageable servicePageable) {
        logger.info("Filtering maids by service: {}", service);
        return maidRepo.searchByService(service, servicePageable);
    }
}

