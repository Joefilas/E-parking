package com.example.eparking;
import io.github.cdimascio.dotenv.Dotenv;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class EParkingApplication {

	public static void main(String[] args) {

		Dotenv dotenv = Dotenv.load();

		// Bridge all .env values into system properties
		dotenv.entries().forEach(entry ->
				System.setProperty(entry.getKey(), entry.getValue())
		);

		SpringApplication.run(EParkingApplication.class, args);
	}

}
