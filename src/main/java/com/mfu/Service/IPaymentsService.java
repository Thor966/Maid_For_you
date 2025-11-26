package com.mfu.Service;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.mfu.Entity.Payments;

public interface IPaymentsService {

	
	// save payments details
	public Payments savePayments(Payments pay);
	
	//get the all payments details
	Page<Payments> getAllPaymentsData(Pageable pageable);
	
	public List<Payments> getAllPaymentsData();
	
	// get payment Data by id
	public Payments getPaymentById(Long pid);
	
	// update payments details
	public String updatePayment(Payments payment);
	
	
	/************************ Filter Payments ********************/
	
	public Page<Payments> searchBookings(String keyword, Pageable pageable);
	
}
