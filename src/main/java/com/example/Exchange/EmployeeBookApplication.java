package com.example.Exchange;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.PropertySource;
import org.springframework.core.env.SystemEnvironmentPropertySource;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
@SpringBootApplication
@OpenAPIDefinition
@PropertySource("${swagger.file.path}")
public class EmployeeBookApplication {

	public static void main(String[] args) {
		SpringApplication.run(EmployeeBookApplication.class, args);
		System.out.println("MAA");
	}

}
