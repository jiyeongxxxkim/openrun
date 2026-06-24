package com.openrun;

import org.springframework.boot.SpringApplication;

public class TestOpenrunApplication {

	public static void main(String[] args) {
		SpringApplication.from(OpenrunApplication::main).with(TestcontainersConfiguration.class).run(args);
	}

}
