package com.mfu.Config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.mfu.Service.AdminService;

@Component
public class DataInitializer implements CommandLineRunner
{
    private static final Logger logger = LoggerFactory.getLogger(DataInitializer.class);

    @Autowired
    private AdminService service;

    @Override
    public void run(String... args) throws Exception {
        logger.info("DataInitializer started: Saving admin data...");
        
        service.saveAdminData();
        
        logger.info("Admin data saved successfully.");
    }
}
