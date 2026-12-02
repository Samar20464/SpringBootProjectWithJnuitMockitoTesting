package com.example.ecommerce;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Entry point of the e-commerce Spring Boot application.
 *
 * <p>{@code @SpringBootApplication} combines three annotations:
 * <ul>
 *   <li>{@code @Configuration} - this class can declare Spring beans.</li>
 *   <li>{@code @EnableAutoConfiguration} - Spring Boot configures Spring MVC,
 *       JPA/Hibernate and the MySQL DataSource from the dependencies on the
 *       classpath and the values in {@code application.properties}.</li>
 *   <li>{@code @ComponentScan} - every {@code @Component}, {@code @Service},
 *       {@code @Repository} and {@code @RestController} in this package and its
 *       sub-packages ({@code controller}, {@code service}, {@code repository},
 *       {@code entity}) is detected and registered as a bean.</li>
 * </ul>
 */
@SpringBootApplication
public class EcommerceApplication {

	/**
	 * Boots the Spring application context and starts the embedded Tomcat
	 * server (port 8080 by default).
	 *
	 * @param args command-line arguments, which can override any property
	 *             from {@code application.properties}
	 *             (for example {@code --server.port=9090})
	 */
	public static void main(String[] args) {
		SpringApplication.run(EcommerceApplication.class, args);
	}

}
