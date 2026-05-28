package it.bieda.hetmanbot;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class HetmanbotApplication {

	public static void main(String[] args) {
		SpringApplication.run(HetmanbotApplication.class, args);
	}

}
