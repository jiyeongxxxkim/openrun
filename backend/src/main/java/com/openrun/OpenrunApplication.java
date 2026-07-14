package com.openrun;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

@EnableJpaAuditing
@SpringBootApplication
public class OpenrunApplication {

	public static void main(String[] args) {
		SpringApplication.run(OpenrunApplication.class, args);
	}

}
