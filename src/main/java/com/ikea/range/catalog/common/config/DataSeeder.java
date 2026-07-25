package com.ikea.range.catalog.common.config;

import com.ikea.range.catalog.product.model.Product;
import com.ikea.range.catalog.product.repository.ProductRepository;
import org.jspecify.annotations.NonNull;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

// Loads a few IKEA food products on startup so the API has data to serve.
@Component
public class DataSeeder implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataSeeder.class);

    private final ProductRepository repository;

    public DataSeeder(ProductRepository repository) {
        this.repository = repository;
    }

    @Override
    public void run(String @NonNull ... args) {

        List<Product> products = List.of(
                product("00000000-0000-0000-0000-000000000001", "Swedish Meatballs",
                        "Classic Meatballs, 10 pieces with cream sauce and lingonberry jam.",
                        "34.90", "https://ikea.com/food/Meatballs.jpg"),
                product("00000000-0000-0000-0000-000000000003", "Salmon Fillet",
                        "Cold-smoked salmon fillet, MSC/ASC certified.",
                        "49.00", "https://ikea.com/food/salmon.jpg"),
                product("00000000-0000-0000-0000-000000000004", "Lingonberry Jam",
                        "Sylt Lingon made from wild lingonberries.",
                        "19.90", "https://ikea.com/food/lingonberry-jam.jpg"),
                product("00000000-0000-0000-0000-000000000005", "Cinnamon Bun",
                        "Kanelbulle, a soft cinnamon roll with pearl sugar.",
                        "9.90", "https://ikea.com/food/kanelbulle.jpg"),
                product("00000000-0000-0000-0000-000000000006", "Almondy Daim Cake",
                        "Frozen almond cake with Daim chocolate crunch.",
                        "39.00", "https://ikea.com/food/almondy-daim.jpg")
        );

        products.forEach(repository::save);

        log.info("Seeded {} IKEA food products:", products.size());
        products.forEach(p -> log.info("  {} | {} | {} | {}",
                p.id(), p.name(), p.category(), p.price()));
    }

    private Product product(String id, String name,
                            String description, String price, String imageUrl) {
        return new Product(UUID.fromString(id), name, "Food", description,
                new BigDecimal(price), imageUrl);
    }
}
