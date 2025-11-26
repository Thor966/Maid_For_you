package com.mfu.Repository;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.mfu.Entity.Bookings;

public interface BookingRepository extends JpaRepository<Bookings, Integer> {

	long countByServiceDateBetween(LocalDate start, LocalDate end);
	
	@Query("SELECT b FROM Bookings b " +
	           "WHERE LOWER(b.user.name) LIKE LOWER(CONCAT('%', :keyword, '%')) " +
	           "   OR LOWER(b.maid.name) LIKE LOWER(CONCAT('%', :keyword, '%')) " +
	           "   OR STR(b.serviceDate) LIKE CONCAT('%', :keyword, '%')")
	    Page<Bookings> searchByKeyword(@Param("keyword") String keyword, Pageable pageable);
	
	long countByMaid_Mid(int mid);
	
	List<Bookings> findAllByMaid_MidOrderByBookingDateDesc(Integer mid);
	List<Bookings>  findAllByUser_UseridOrderByBookingDateDesc(Integer userid);
	
	long countByUser_Userid(int userid);
	
	
    Bookings findTopByUserUseridOrderByBookingIdDesc(Integer userId);
	

}
