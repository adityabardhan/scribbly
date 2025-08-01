package com.example.scribbly.Scribbly;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class ScribblyApplication {

	public static void main(String[] args) {
		SpringApplication.run(ScribblyApplication.class, args);
		System.err.println("Scribbly Application Started Successfully!");
	}

}
