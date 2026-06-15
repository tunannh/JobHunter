package com.atuan.JobHunter;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

// @SpringBootApplication(exclude = {
// 		SecurityAutoConfiguration.class,
// 		UserDetailsServiceAutoConfiguration.class
// })
// @SpringBootApplication(exclude = org.springframework.boot.autoconfigure.security.servlet.SecurityAutoConfiguration.class)
// @SpringBootApplication(exclude = {
// 		SecurityAutoConfiguration.class,
// 		UserDetailsServiceAutoConfiguration.class,
// 		ManagementWebSecurityAutoConfiguration.class // <-- Thêm dòng này để tắt security của Actuator
// })

@SpringBootApplication
public class JobHunterApplication {

	public static void main(String[] args) {
		SpringApplication.run(JobHunterApplication.class, args);
	}

}
