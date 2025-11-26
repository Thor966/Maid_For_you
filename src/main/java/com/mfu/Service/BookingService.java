package com.mfu.Service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CachePut;
import org.springframework.stereotype.Service;

import com.mfu.Entity.Bookings;
import com.mfu.Entity.Maid;
import com.mfu.Entity.User;
import com.mfu.Repository.BookingRepository;
import com.mfu.Repository.MaidRepository;
import com.mfu.Repository.UserRepository;

@Service
public class BookingService implements IBookingService 
{
    private static Logger logger = LoggerFactory.getLogger(BookingService.class);
    
    @Autowired
    private BookingRepository bookingRepo;
    
    @Autowired
    private MaidRepository maidRepo;

    @Autowired
    private UserRepository userRepo;
    
    
    // save the booking details
    @Override
    @CachePut(value="bookingCache",key="#book.bookingId")
    public String saveBookingDetails(Bookings book,String username, Integer mid)
    {
        logger.info("Starting booking creation... Username: {}, Maid ID: {}", username, mid);

        Maid maid = maidRepo.findById(mid)
                .orElseThrow(() -> {
                    logger.error("Maid not found with ID: {}", mid);
                    return new IllegalArgumentException("Maid  not Found");
                });

        logger.info("Maid found: {}", maid.getName());

        User user = userRepo.findByAuth_Username(username)
                .orElseThrow(() -> {
                    logger.error("User not found with username: {}", username);
                    return new IllegalArgumentException("user Not Found");
                });

        logger.info("User found: {}", user.getName());

        book.setMaid(maid);
        book.setUser(user);

        bookingRepo.save(book);

        logger.info("Booking saved successfully. Booking ID: {}", book.getBookingId());

        return "Booked Successfully";
    }
    
    
    @Override
    public Bookings getBookingById(Integer bid) {
        
        logger.info("Fetching booking by ID: {}", bid);

        Bookings booking = bookingRepo.findById(bid)
                .orElseThrow(() -> {
                    logger.error("No booking found with ID: {}", bid);
                    return new IllegalAccessError("no Data found");
                });

        logger.info("Booking found successfully: {}", booking.getBookingId());

        return booking;
    }
    
}
