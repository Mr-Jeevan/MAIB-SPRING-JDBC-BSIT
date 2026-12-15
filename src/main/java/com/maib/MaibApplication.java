package com.maib;

import java.sql.Connection;

import javax.sql.DataSource;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class MaibApplication {

	public static void main(String[] args) {
		SpringApplication.run(MaibApplication.class, args);
	}

	@Bean
	CommandLineRunner testDataSource(DataSource dataSource) {
		return args -> {
			try (Connection conn = dataSource.getConnection()) {
				System.out.println("✅ Connected to MySQL! Database: " + conn.getCatalog());
				System.out.println("✅ Pool implementation: " + dataSource.getClass().getName());
			}
		};
	}
}