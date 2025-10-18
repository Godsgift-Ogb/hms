package com.enovission.hms;

import io.swagger.v3.oas.annotations.ExternalDocumentation;
import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Contact;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.info.License;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@OpenAPIDefinition(
		info = @Info(
				title = "Hospital Management System ",
				description = "BackEnd Rest Apis For Hospital Management Application",
				version = "v1.0",
				contact = @Contact(
						name = "Viva Hospital",
						email = "godsgiftgee78@gmail.com",
						url = "https://github.com/Godsgift-Ogb/hms"
				),
				license = @License(
						name = "Hospital Management App",
						url = "https://github.com/Godsgift-Ogb/hms"
				)
		),
		externalDocs = @ExternalDocumentation(
				description = " Hospital Management App Documentation",
				url = "https://github.com/Godsgift-Ogb/bank_app"

		)
)
public class HmsApplication {

	public static void main(String[] args) {
		SpringApplication.run(HmsApplication.class, args);
	}

}
