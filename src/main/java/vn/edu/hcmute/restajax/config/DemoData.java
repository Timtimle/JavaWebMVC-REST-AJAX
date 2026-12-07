package vn.edu.hcmute.restajax.config;

import vn.edu.hcmute.restajax.entity.Category;
import vn.edu.hcmute.restajax.entity.Product;
import vn.edu.hcmute.restajax.repository.CategoryRepository;
import vn.edu.hcmute.restajax.repository.ProductRepository;
import java.math.BigDecimal;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class DemoData {
    @Bean
    CommandLineRunner seed(CategoryRepository categories, ProductRepository products) {
        return args -> {
            if (categories.count() > 0) {
                return;
            }

            Category electronics = category("Electronics", "Devices and accessories");
            Category books = category("Books", "Printed and digital books");
            Category stationery = category("Stationery", "Office and school supplies");
            categories.save(electronics);
            categories.save(books);
            categories.save(stationery);

            String[] names = {"Laptop", "Keyboard", "Mouse", "Monitor", "Headphones",
                    "Java Handbook", "Spring Boot Guide", "Notebook", "Pen", "Backpack",
                    "USB Drive", "Desk Lamp"};
            int[] prices = {18500000, 750000, 390000, 4300000, 990000, 280000,
                    320000, 45000, 15000, 680000, 210000, 520000};

            for (int i = 0; i < names.length; i++) {
                Product product = new Product();
                product.setName(names[i]);
                product.setPrice(BigDecimal.valueOf(prices[i]));
                product.setQuantity(5 + i);
                product.setDescription("Sample item " + (i + 1));
                product.setCategory(i < 5 || i >= 10 ? electronics : i < 7 ? books : stationery);
                products.save(product);
            }
        };
    }

    private Category category(String name, String description) {
        Category result = new Category();
        result.setName(name);
        result.setDescription(description);
        return result;
    }
}
