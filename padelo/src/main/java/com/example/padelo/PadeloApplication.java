package com.example.padelo;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class PadeloApplication {

	public static void main(String[] args) {
		SpringApplication.run(PadeloApplication.class, args);
	}

}
