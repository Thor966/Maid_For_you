package com.mfu.Service;

import org.springframework.web.multipart.MultipartFile;
import com.mfu.Entity.User;

public interface IUserService
{
	
	// register the User Data
		public String saveUserData(User user, MultipartFile profileImage);
		
		public User getUserById(Integer userid);
		
		

}
