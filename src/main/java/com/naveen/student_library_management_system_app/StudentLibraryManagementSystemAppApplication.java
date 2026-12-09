package com.naveen.student_library_management_system_app;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.web.client.RestTemplate;

@SpringBootApplication
public class StudentLibraryManagementSystemAppApplication {

	public static void main(String[] args) {
		SpringApplication.run(StudentLibraryManagementSystemAppApplication.class, args);



	}
	@Bean
	public RestTemplate restTemplate() {
		return new RestTemplate();
	}

}
