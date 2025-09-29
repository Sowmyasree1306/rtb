package com.example.ClickMapAggregator;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class ClickMapAggregatorApplication {

	public static void main(String[] args) {
		SpringApplication.run(ClickMapAggregatorApplication.class, args);
	}

}
