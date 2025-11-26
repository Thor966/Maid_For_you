package com.mfu.Repository;


import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import com.mfu.Entity.Admin;

public interface AdminRepository extends JpaRepository<Admin, Integer> {
	Optional<Admin> findByUsername(String username);
	
	Optional<Admin> findByAuth_Username(String username);

	
	

}
