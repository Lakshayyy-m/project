package com.example.project.config;

import java.math.BigDecimal;

import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import com.example.project.entity.CategoryEntity;
import com.example.project.entity.ProductEntity;
import com.example.project.entity.Role;
import com.example.project.entity.UserEntity;
import com.example.project.repository.CategoryRepository;
import com.example.project.repository.ProductRepository;
import com.example.project.repository.UserRepository;

@Component
public class DataSeeder implements CommandLineRunner {

    private final UserRepository userRepository;
    private final CategoryRepository categoryRepository;
    private final ProductRepository productRepository;
    private final PasswordEncoder passwordEncoder;

    public DataSeeder(UserRepository userRepository, CategoryRepository categoryRepository,
                      ProductRepository productRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.categoryRepository = categoryRepository;
        this.productRepository = productRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        // Only seed if DB is empty
        if (!userRepository.findAll().isEmpty()) {
            return;
        }

        // Create admin user
        UserEntity admin = new UserEntity("Admin", "admin@store.com",
                passwordEncoder.encode("admin123"), Role.ADMIN);
        userRepository.save(admin);

        // Create customer user
        UserEntity customer = new UserEntity("Lakshay", "lakshay@store.com",
                passwordEncoder.encode("password123"), Role.CUSTOMER);
        userRepository.save(customer);

        // Create categories
        CategoryEntity electronics = new CategoryEntity("Electronics");
        categoryRepository.save(electronics);

        CategoryEntity books = new CategoryEntity("Books");
        categoryRepository.save(books);

        CategoryEntity clothing = new CategoryEntity("Clothing");
        categoryRepository.save(clothing);

        // Create 8 active products (ensures pagination with size=5 shows page 0 and page 1)
        productRepository.save(new ProductEntity("Laptop", "High performance laptop",
                new BigDecimal("999.99"), 10, true, electronics));
        productRepository.save(new ProductEntity("Wireless Mouse", "Ergonomic wireless mouse",
                new BigDecimal("29.99"), 50, true, electronics));
        productRepository.save(new ProductEntity("USB-C Hub", "7-in-1 USB-C hub",
                new BigDecimal("49.99"), 25, true, electronics));
        productRepository.save(new ProductEntity("Mechanical Keyboard", "RGB mechanical keyboard",
                new BigDecimal("89.99"), 15, true, electronics));

        productRepository.save(new ProductEntity("Java Programming", "Learn Java from scratch",
                new BigDecimal("39.99"), 30, true, books));
        productRepository.save(new ProductEntity("Spring Boot in Action", "Master Spring Boot",
                new BigDecimal("44.99"), 20, true, books));

        productRepository.save(new ProductEntity("T-Shirt", "Cotton crew neck t-shirt",
                new BigDecimal("19.99"), 100, true, clothing));
        productRepository.save(new ProductEntity("Hoodie", "Warm fleece hoodie",
                new BigDecimal("49.99"), 40, true, clothing));
    }
}
