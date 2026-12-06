package com.sidequest;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class SidequestSApplication {

	public static void main(String[] args) {
		SpringApplication.run(SidequestSApplication.class, args);
	}

}
