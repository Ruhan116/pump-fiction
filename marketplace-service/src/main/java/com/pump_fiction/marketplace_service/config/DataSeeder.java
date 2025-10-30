package com.pump_fiction.marketplace_service.config;

import com.pump_fiction.marketplace_service.entity.Product;
import com.pump_fiction.marketplace_service.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
public class DataSeeder implements CommandLineRunner {
    
    private final ProductRepository productRepository;
    
    @Override
    public void run(String... args) {
        if (productRepository.count() == 0) {
            log.info("Seeding database with products...");
            
            List<Product> products = new ArrayList<>();
            
            // GYM DRESSES (10 products)
            products.add(createProduct("Nike Dri-FIT Training Tank", "gym-dresses",
                    "Lightweight, breathable tank top perfect for intense workouts",
                    new BigDecimal("34.99"),
                    "https://images.unsplash.com/photo-1556821840-3a63f95609a7?w=400"));
            
            products.add(createProduct("Adidas Performance T-Shirt", "gym-dresses",
                    "Classic performance tee with moisture-wicking technology",
                    new BigDecimal("29.99"),
                    "https://images.unsplash.com/photo-1581655353564-df123a1eb820?w=400"));
            
            products.add(createProduct("Under Armour Tech SS Tee", "gym-dresses",
                    "Ultra-soft fabric with anti-odor technology",
                    new BigDecimal("24.99"),
                    "https://images.unsplash.com/photo-1521572163474-6864f9cf17ab?w=400"));
            
            products.add(createProduct("Gymshark Training Top", "gym-dresses",
                    "Premium fit training top for serious athletes",
                    new BigDecimal("39.99"),
                    "https://images.unsplash.com/photo-1562157873-818bc0726f68?w=400"));
            
            products.add(createProduct("Puma Sports Bra", "gym-dresses",
                    "High-support sports bra for maximum comfort",
                    new BigDecimal("44.99"),
                    "https://images.unsplash.com/photo-1615528140708-9b3ab6e8d92c?w=400"));
            
            products.add(createProduct("Reebok CrossFit Shirt", "gym-dresses",
                    "Designed for CrossFit and HIIT training",
                    new BigDecimal("32.99"),
                    "https://images.unsplash.com/photo-1579364046732-c21c2d53e0a4?w=400"));
            
            products.add(createProduct("Lululemon Swiftly Tech", "gym-dresses",
                    "Premium seamless running top",
                    new BigDecimal("68.00"),
                    "https://images.unsplash.com/photo-1614676471928-2ed0ad1061a4?w=400"));
            
            products.add(createProduct("Champion Classic Jersey", "gym-dresses",
                    "Iconic athletic jersey for all sports",
                    new BigDecimal("19.99"),
                    "https://images.unsplash.com/photo-1618354691373-d851c5c3a990?w=400"));
            
            products.add(createProduct("New Balance Impact Run Top", "gym-dresses",
                    "Reflective running shirt for night runs",
                    new BigDecimal("42.99"),
                    "https://images.unsplash.com/photo-1622445275463-afa2ab738c34?w=400"));
            
            products.add(createProduct("Asics Running Singlet", "gym-dresses",
                    "Lightweight singlet for race day",
                    new BigDecimal("27.99"),
                    "https://images.unsplash.com/photo-1618609378039-b572f64c5b42?w=400"));
            
            // PANTS (10 products)
            products.add(createProduct("Nike Training Joggers", "pants",
                    "Comfortable joggers with tapered fit",
                    new BigDecimal("54.99"),
                    "https://images.unsplash.com/photo-1551028719-00167b16eac5?w=400"));
            
            products.add(createProduct("Adidas Tiro Training Pants", "pants",
                    "Classic soccer-style training pants",
                    new BigDecimal("49.99"),
                    "https://images.unsplash.com/photo-1594633312681-425c7b97ccd1?w=400"));
            
            products.add(createProduct("Under Armour Track Pants", "pants",
                    "Stretchy track pants for mobility",
                    new BigDecimal("44.99"),
                    "https://images.unsplash.com/photo-1506629082955-511b1aa562c8?w=400"));
            
            products.add(createProduct("Gymshark Legacy Joggers", "pants",
                    "Premium tapered fit joggers",
                    new BigDecimal("59.99"),
                    "https://images.unsplash.com/photo-1560243563-062bfc001d68?w=400"));
            
            products.add(createProduct("Puma Fleece Sweatpants", "pants",
                    "Warm fleece pants for cold weather",
                    new BigDecimal("39.99"),
                    "https://images.unsplash.com/photo-1579821207-66c89e044d7b?w=400"));
            
            products.add(createProduct("Lululemon ABC Pants", "pants",
                    "Anti-ball crushing pants - comfort redefined",
                    new BigDecimal("128.00"),
                    "https://images.unsplash.com/photo-1624378439575-d8705ad7ae80?w=400"));
            
            products.add(createProduct("Champion Sweatpants", "pants",
                    "Classic comfort sweatpants",
                    new BigDecimal("29.99"),
                    "https://images.unsplash.com/photo-1584370848010-d7fe6bc767ec?w=400"));
            
            products.add(createProduct("New Balance Athletics Pants", "pants",
                    "Lightweight athletic pants",
                    new BigDecimal("47.99"),
                    "https://images.unsplash.com/photo-1622445275992-5de7ff13735e?w=400"));
            
            products.add(createProduct("Reebok Training Shorts", "pants",
                    "Quick-dry training shorts",
                    new BigDecimal("34.99"),
                    "https://images.unsplash.com/photo-1591195853828-11db59a44f6b?w=400"));
            
            products.add(createProduct("Asics Running Tights", "pants",
                    "Compression tights for running",
                    new BigDecimal("52.99"),
                    "https://images.unsplash.com/photo-1577211012138-09e7f617ad5d?w=400"));
            
            // PROTEIN POWDER (10 products)
            products.add(createProduct("Optimum Nutrition Gold Standard", "protein-powder",
                    "100% Whey Protein - 24g protein per serving. Double Rich Chocolate flavor",
                    new BigDecimal("54.99"),
                    "https://images.unsplash.com/photo-1579722821273-0f6c7d44362f?w=400"));
            
            products.add(createProduct("MyProtein Impact Whey", "protein-powder",
                    "High-quality whey protein isolate - Vanilla flavor",
                    new BigDecimal("39.99"),
                    "https://images.unsplash.com/photo-1593095948071-474c5cc2989d?w=400"));
            
            products.add(createProduct("Dymatize ISO100 Hydrolyzed", "protein-powder",
                    "Ultra-fast absorbing protein - Gourmet Chocolate",
                    new BigDecimal("64.99"),
                    "https://images.unsplash.com/photo-1541518763669-27fef04b14ea?w=400"));
            
            products.add(createProduct("BSN Syntha-6", "protein-powder",
                    "Multi-protein blend - Cookies & Cream",
                    new BigDecimal("49.99"),
                    "https://images.unsplash.com/photo-1622484211895-5f4e08b2f6d3?w=400"));
            
            products.add(createProduct("MuscleTech Nitro-Tech", "protein-powder",
                    "Whey isolate and peptides - Milk Chocolate",
                    new BigDecimal("59.99"),
                    "https://images.unsplash.com/photo-1593095948071-474c5cc2989d?w=400"));
            
            products.add(createProduct("Isopure Zero Carb", "protein-powder",
                    "100% Whey protein isolate - Zero carbs",
                    new BigDecimal("69.99"),
                    "https://images.unsplash.com/photo-1594737626072-90dc274bc2bd?w=400"));
            
            products.add(createProduct("Cellucor Cor-Performance", "protein-powder",
                    "Gluten-free whey protein - Cinnamon Swirl",
                    new BigDecimal("44.99"),
                    "https://images.unsplash.com/photo-1563245372-4c7cf9c3fe38?w=400"));
            
            products.add(createProduct("Garden of Life Organic", "protein-powder",
                    "Plant-based vegan protein - Chocolate",
                    new BigDecimal("42.99"),
                    "https://images.unsplash.com/photo-1600335895229-6e75511892c8?w=400"));
            
            products.add(createProduct("Vega Sport Premium", "protein-powder",
                    "Complete plant-based protein - Vanilla",
                    new BigDecimal("47.99"),
                    "https://images.unsplash.com/photo-1591337676887-a217a6970a8a?w=400"));
            
            products.add(createProduct("Quest Nutrition Protein Powder", "protein-powder",
                    "Low carb protein powder - Peanut Butter",
                    new BigDecimal("52.99"),
                    "https://images.unsplash.com/photo-1579722821273-0f6c7d44362f?w=400"));
            
            // PRE-WORKOUTS (10 products)
            products.add(createProduct("C4 Original Pre-Workout", "preworkouts",
                    "Explosive energy and focus - Fruit Punch",
                    new BigDecimal("29.99"),
                    "https://images.unsplash.com/photo-1607962837359-5e7e89f86776?w=400"));
            
            products.add(createProduct("Optimum Nutrition Gold Standard Pre", "preworkouts",
                    "Powerful pre-workout formula - Green Apple",
                    new BigDecimal("34.99"),
                    "https://images.unsplash.com/photo-1585435557343-3b092031a831?w=400"));
            
            products.add(createProduct("Legion Pulse Pre-Workout", "preworkouts",
                    "Natural pre-workout supplement - Blue Raspberry",
                    new BigDecimal("39.99"),
                    "https://images.unsplash.com/photo-1610528420022-bded6dfccde4?w=400"));
            
            products.add(createProduct("Pre JYM Pre-Workout", "preworkouts",
                    "Science-backed ingredients - Refreshing Melon",
                    new BigDecimal("44.99"),
                    "https://images.unsplash.com/photo-1578916171728-46686eac8d58?w=400"));
            
            products.add(createProduct("Transparent Labs BULK", "preworkouts",
                    "Clean pre-workout - Strawberry Lemonade",
                    new BigDecimal("49.99"),
                    "https://images.unsplash.com/photo-1608001482749-52068d6fafb2?w=400"));
            
            products.add(createProduct("Gorilla Mode Pre-Workout", "preworkouts",
                    "High-stim intense energy - Tiger's Blood",
                    new BigDecimal("54.99"),
                    "https://images.unsplash.com/photo-1541625247073-46a96e6e8c8c?w=400"));
            
            products.add(createProduct("Kaged Pre-Kaged", "preworkouts",
                    "Premium pre-workout formula - Berry Blast",
                    new BigDecimal("42.99"),
                    "https://images.unsplash.com/photo-1556909114-f6e7ad7d3136?w=400"));
            
            products.add(createProduct("Ghost Legend Pre-Workout", "preworkouts",
                    "Fully transparent formula - Warheads Sour",
                    new BigDecimal("47.99"),
                    "https://images.unsplash.com/photo-1631464742095-50e5e2eeff46?w=400"));
            
            products.add(createProduct("Nitrosurge Pre-Workout", "preworkouts",
                    "Clean energy and pump - Cherry Limeade",
                    new BigDecimal("32.99"),
                    "https://images.unsplash.com/photo-1580932573340-9044b5bcef9b?w=400"));
            
            products.add(createProduct("Pump Surge Caffeine-Free", "preworkouts",
                    "Stimulant-free pump enhancer - Grape",
                    new BigDecimal("37.99"),
                    "https://images.unsplash.com/photo-1607962837359-5e7e89f86776?w=400"));
            
            // CREATINE (10 products)
            products.add(createProduct("Optimum Nutrition Micronized Creatine", "creatine",
                    "Pure creatine monohydrate - Unflavored",
                    new BigDecimal("19.99"),
                    "https://images.unsplash.com/photo-1607962837359-5e7e89f86776?w=400"));
            
            products.add(createProduct("MuscleTech Platinum Creatine", "creatine",
                    "100% pure micronized creatine",
                    new BigDecimal("17.99"),
                    "https://images.unsplash.com/photo-1608001482749-52068d6fafb2?w=400"));
            
            products.add(createProduct("Beast Sports Creature Powder", "creatine",
                    "5 forms of creatine blend - Cherry Limeade",
                    new BigDecimal("34.99"),
                    "https://images.unsplash.com/photo-1556909114-f6e7ad7d3136?w=400"));
            
            products.add(createProduct("Kaged Creatine HCl", "creatine",
                    "Ultra-soluble creatine hydrochloride",
                    new BigDecimal("29.99"),
                    "https://images.unsplash.com/photo-1541625247073-46a96e6e8c8c?w=400"));
            
            products.add(createProduct("Transparent Labs Creatine HMB", "creatine",
                    "Creatine + HMB for muscle growth",
                    new BigDecimal("39.99"),
                    "https://images.unsplash.com/photo-1578916171728-46686eac8d58?w=400"));
            
            products.add(createProduct("Thorne Creatine", "creatine",
                    "NSF Certified for Sport - Unflavored",
                    new BigDecimal("32.99"),
                    "https://images.unsplash.com/photo-1610528420022-bded6dfccde4?w=400"));
            
            products.add(createProduct("Bulk Supplements Creatine", "creatine",
                    "Pure creatine monohydrate powder",
                    new BigDecimal("14.99"),
                    "https://images.unsplash.com/photo-1585435557343-3b092031a831?w=400"));
            
            products.add(createProduct("Nutricost Creatine Monohydrate", "creatine",
                    "Micronized for better absorption",
                    new BigDecimal("16.99"),
                    "https://images.unsplash.com/photo-1607962837359-5e7e89f86776?w=400"));
            
            products.add(createProduct("Legion Recharge Creatine", "creatine",
                    "Post-workout creatine blend - Fruit Punch",
                    new BigDecimal("37.99"),
                    "https://images.unsplash.com/photo-1580932573340-9044b5bcef9b?w=400"));
            
            products.add(createProduct("PrimaForce Creatine", "creatine",
                    "Pharmaceutical grade purity",
                    new BigDecimal("22.99"),
                    "https://images.unsplash.com/photo-1631464742095-50e5e2eeff46?w=400"));
            
            productRepository.saveAll(products);
            log.info("Successfully seeded {} products", products.size());
        } else {
            log.info("Database already contains products, skipping seeding");
        }
    }
    
    private Product createProduct(String name, String category, String description, 
                                 BigDecimal price, String imageUrl) {
        Product product = new Product();
        product.setName(name);
        product.setCategory(category);
        product.setDescription(description);
        product.setPrice(price);
        product.setImageUrl(imageUrl);
        product.setAvailable(true);
        return product;
    }
}
