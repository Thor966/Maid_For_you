package com.mfu.Service;

import com.mfu.Entity.Bookings;

public interface IBookingService 
{
	
	// save booking details
	public String saveBookingDetails(Bookings book,String username, Integer mid);

	
	public Bookings  getBookingById(Integer bid);
	
	
}
