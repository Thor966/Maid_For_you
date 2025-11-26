package com.mfu;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;

@SpringBootApplication
@EnableCaching
public class MaidForYouApplication {

	public static void main(String[] args) {
		SpringApplication.run(MaidForYouApplication.class, args);
	}
	
	

}
