package edu.itc.shop;

import edu.itc.shop.domain.Product;
import edu.itc.shop.domain.Role;
import edu.itc.shop.repository.ProductRepository;
import edu.itc.shop.repository.UserAccountRepository;
import edu.itc.shop.service.AccountService;
import edu.itc.shop.config.SeedProps;
import java.math.BigDecimal;
import java.util.Set;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class ShopApplication {

	public static void main(String[] args) {
		SpringApplication.run(ShopApplication.class, args);
	}

	@Bean
	CommandLineRunner seedProducts(ProductRepository repository) {
		return args -> {
			if (repository.count() == 0) {
				repository.saveAll(java.util.List.of(
						new Product("USB-C cable", new BigDecimal("7.90"), 25),
						new Product("Wireless mouse", new BigDecimal("19.90"), 12),
						new Product("Mechanical keyboard", new BigDecimal("69.00"), 8)));
			}
		};
	}

	@Bean
	CommandLineRunner seedUsers(UserAccountRepository users, AccountService accounts, SeedProps props) {
		return args -> {
			if (!users.existsByUsername("admin")) {
				accounts.register("admin", props.adminPassword(), Set.of(Role.ADMIN, Role.CUSTOMER));
			}
			if (!users.existsByUsername("alice")) {
				accounts.register("alice", props.customerPassword(), Set.of(Role.CUSTOMER));
			}
		};
	}

}
