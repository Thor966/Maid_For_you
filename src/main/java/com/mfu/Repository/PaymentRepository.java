package com.mfu.Repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.mfu.Entity.Payments;

public interface PaymentRepository extends JpaRepository<Payments, Long> {

//	@Query("""
//		       SELECT p FROM Payments p
//		       WHERE LOWER(p.user.name) LIKE LOWER(CONCAT('%', :keyword, '%'))
//		          OR LOWER(p.maid.name) LIKE LOWER(CONCAT('%', :keyword, '%'))
//		       """)
//		List<Payments> searchByKeyword(@Param("keyword") String keyword);
	
	
	
	@Query("""
	       SELECT p FROM Payments p
		       WHERE LOWER(p.user.name) LIKE LOWER(CONCAT('%', :keyword, '%'))	
		       OR LOWER(p.maid.name) LIKE LOWER(CONCAT('%', :keyword, '%'))
		       """)
		Page<Payments> searchByKeyword(@Param("keyword") String keyword, Pageable pageable);
	
	@Query("FROM Payments p WHERE p.user.userid = :id")
	Payments getPaymentByUserId(@Param("id") Integer id);
	
	
	// get monthly earnings of maid
	@Query("SELECT COALESCE(SUM(p.amount), 0)  FROM Payments p WHERE p.maid.mid = :mid  AND MONTH(p.paymentDate) = MONTH(CURRENT_DATE) AND YEAR(p.paymentDate) = YEAR(CURRENT_DATE) AND p.paymentStatus = 'Paid'")
	double getMaidMonthlyEarnings(@Param("mid") Integer mid);

	// get payments by maid id
	@Query("FROM Payments p WHERE p.maid.mid = :mid")
	Payments getPaymentByMaidId(@Param("mid") Integer mid);
	
	// get total monthly payments
	@Query(
			  value = "SELECT IFNULL(SUM(amount), 0) FROM payments " +
			          "WHERE MONTH(payment_date) = MONTH(CURDATE()) " +
			          "AND YEAR(payment_date) = YEAR(CURDATE())",
			  nativeQuery = true)
			double getTotalPaymentsOfMonth();




	
}
