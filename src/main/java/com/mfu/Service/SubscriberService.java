package com.mfu.Service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.mfu.Entity.Subscriber;
import com.mfu.Repository.SubscriberRepository;

@Service
public class SubscriberService implements ISubscriber 
{
	
	private static final Logger logger = LoggerFactory.getLogger(SubscriberService.class);

	@Autowired
	private SubscriberRepository repo;

	@Override
	public String saveUsersEmail(Subscriber subscriber) {

		logger.info("Attempting to save subscriber email: {}", subscriber.getEmail());

		try {
			repo.save(subscriber);
			logger.info("Subscriber email saved successfully: {}", subscriber.getEmail());
			return "Subscribers Email Saved Successfully";
		} 
		catch (Exception e) {
			logger.error("Failed to save subscriber email: {}", subscriber.getEmail(), e);
			return "Failed to Save Subscriber Email";
		}
	}

}
