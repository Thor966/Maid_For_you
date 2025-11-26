package com.mfu.Config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import com.mfu.Entity.AuthandAutho;
import com.mfu.Repository.AuthRepository;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Service
public class CustomUserDetailsService implements UserDetailsService {

    private static final Logger logger = LoggerFactory.getLogger(CustomUserDetailsService.class);

    @Autowired
    private AuthRepository authRepo;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {

        logger.info("Attempting to load user by username: {}", username);

        AuthandAutho auth = authRepo.findByUsername(username)
            .orElseThrow(() -> {
                logger.error("User not found: {}", username);
                return new UsernameNotFoundException("User not found");
            });

        logger.info("User found: {}", auth.getUsername());
        logger.debug("User role: {}", auth.getRole());

        return org.springframework.security.core.userdetails.User
                .withUsername(auth.getUsername())
                .password(auth.getPassword())
                .authorities(auth.getRole())
                .build();
    }
}
