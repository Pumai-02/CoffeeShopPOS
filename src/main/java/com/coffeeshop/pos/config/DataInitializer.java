package com.coffeeshop.pos.config;

import com.coffeeshop.pos.entity.Category;
import com.coffeeshop.pos.entity.Product;
import com.coffeeshop.pos.entity.Role;
import com.coffeeshop.pos.entity.User;
import com.coffeeshop.pos.repository.CategoryRepository;
import com.coffeeshop.pos.repository.ProductRepository;
import com.coffeeshop.pos.repository.UserRepository;
import java.math.BigDecimal;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final CategoryRepository categoryRepository;
    private final ProductRepository productRepository;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(UserRepository userRepository,
                           CategoryRepository categoryRepository,
                           ProductRepository productRepository,
                           PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.categoryRepository = categoryRepository;
        this.productRepository = productRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        createUser("Administrator", "admin", "admin123", Role.ADMIN);
        createUser("Cashier", "cashier", "cashier123", Role.CASHIER);

        if (categoryRepository.count() == 0) {
            Category coffee = category("Coffee", "Espresso, latte, cappuccino and brewed coffee");
            Category tea = category("Tea", "Hot and iced teas");
            Category pastry = category("Pastry", "Fresh bakery items");

            product("Espresso", "Rich single shot espresso", new BigDecimal("2.50"), coffee);
            product("Cappuccino", "Espresso with steamed milk foam", new BigDecimal("4.25"), coffee);
            product("Iced Latte", "Chilled espresso with milk", new BigDecimal("4.75"), coffee);
            product("Matcha Latte", "Ceremonial matcha with milk", new BigDecimal("4.95"), tea);
            product("Croissant", "Butter croissant", new BigDecimal("3.25"), pastry);
        }
    }

    private void createUser(String fullName, String username, String password, Role role) {
        userRepository.findByUsername(username).orElseGet(() -> {
            User user = new User();
            user.setFullName(fullName);
            user.setUsername(username);
            user.setPassword(passwordEncoder.encode(password));
            user.setRole(role);
            return userRepository.save(user);
        });
    }

    private Category category(String name, String description) {
        Category category = new Category();
        category.setName(name);
        category.setDescription(description);
        return categoryRepository.save(category);
    }

    private void product(String name, String description, BigDecimal price, Category category) {
        Product product = new Product();
        product.setName(name);
        product.setDescription(description);
        product.setPrice(price);
        product.setStockQuantity(100);
        product.setCategory(category);
        product.setImageUrl("/uploads/default-coffee.svg");
        productRepository.save(product);
    }
}
