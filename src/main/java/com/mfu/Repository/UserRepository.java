package com.mfu.Repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.mfu.Entity.User;

public interface UserRepository extends JpaRepository<User, Integer> 
{
	Optional<User> findByAuth_Username(String username);
	
	
	@Query("SELECT u FROM User u WHERE u.userPhno = :username")
	Optional<User> findByUsername(String username);


	@Modifying
	@Query("update User u set u.profileImgUrl = :path where u.userid = :id")
	void updateProfileImage(@Param("id") Integer id, @Param("path") String path);

	
	
	
	


}
