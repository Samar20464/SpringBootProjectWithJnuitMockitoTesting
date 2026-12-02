package com.example.ecommerce;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

/**
 * Smoke test that starts the full Spring application context.
 *
 * <p>{@code @SpringBootTest} loads every bean, including the JPA layer, so this
 * test needs the MySQL database from {@code application.properties} to be
 * reachable. It fails if any bean cannot be created or the configuration is
 * wrong.
 */
@SpringBootTest
class EcommerceApplicationTests {

	/** Passes when the application context starts without errors. */
	@Test
	void contextLoads() {
	}

}
