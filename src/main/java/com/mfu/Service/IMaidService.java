package com.mfu.Service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.multipart.MultipartFile;

import com.mfu.Entity.Feedback;
import com.mfu.Entity.Maid;

public interface IMaidService 
{

	// register the maid Data
	public Maid saveMaidData(Maid maid, MultipartFile profileImageUrl,
										  MultipartFile aadharImageUrl,
										  MultipartFile nocFileUrl,
										  MultipartFile trainingFileUrl);
	
	// get all maid data
	public Iterable<Maid> getAllMaidData();
	
	// get all maid by pagination
	public Page<Maid> getAllMaidData(Pageable pageable);
	
	// get maid data by ID
	public Maid getMaidById(int mid);
	
	// find maid by username
	public Maid getMaidByUsername(String username);
	
	// get all maid feedback data
	public Page<Feedback> getAllMaidFeedback(Pageable feedbackPageable);

	
	// filter by both
	public Page<Maid> filterByAreaandService(String area, String service, Pageable combinePageable);
	
	// filter by area
	public Page<Maid> filterByArea(String area, Pageable pageable);	
	
	// filter by service
	public Page<Maid> filterByService(String service, Pageable servicePageable);
	
	
	
	
	
	
	
	
	
}
