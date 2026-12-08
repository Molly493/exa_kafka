package com.examen.sismos_service;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@EnableScheduling
@SpringBootApplication
public class SismosServiceApplication {

	public static void main(String[] args) {
		SpringApplication.run(SismosServiceApplication.class, args);
	}

}
