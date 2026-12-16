package com.orderflow;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class InventoryServiceApplication {

	public static void main(String[] args) {

		System.out.println("Application started ........!");
		SpringApplication.run(InventoryServiceApplication.class, args);
	}

}
