package com.mfu.Repository;


import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import com.mfu.Entity.Maid;

import io.lettuce.core.dynamic.annotation.Param;

public interface MaidRepository extends JpaRepository<Maid, Integer> 
{
	
	Optional<Maid> findByAuth_Username(String username);
	
	
	// filter both service and area
	
	@Query("""
			SELECT m FROM Maid m 
			WHERE (:area IS NULL OR LOWER(m.area) LIKE LOWER(CONCAT('%', :area, '%')))
			AND (:service IS NULL OR LOWER(m.service) LIKE LOWER(CONCAT('%', :service, '%')))
			""")
			Page<Maid> searchByAreaAndService(@Param("area") String area,
			                                  @Param("service") String service,
			                                  Pageable pageable);


	
	// filter only area
	
	@Query("SELECT a FROM Maid a WHERE LOWER(a.area) LIKE LOWER(CONCAT('%', :area, '%'))")
	Page<Maid> searchByArea(@Param("area") String area, Pageable pageable);
	
	
	// filter only service
	
	@Query("SELECT a FROM Maid a WHERE LOWER(a.service) LIKE LOWER(CONCAT('%', :service, '%'))")
	Page<Maid> searchByService(@Param("service") String service, Pageable servicePageable);
}
