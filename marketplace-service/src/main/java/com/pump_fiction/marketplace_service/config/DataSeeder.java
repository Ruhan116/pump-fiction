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
                    "http://googleusercontent.com/image_collection/image_retrieval/13498395716097077337"));
            
            products.add(createProduct("Adidas Performance T-Shirt", "gym-dresses",
                    "Classic performance tee with moisture-wicking technology",
                    new BigDecimal("29.99"),
                    "http://googleusercontent.com/image_collection/image_retrieval/1778498315130409756"));
            
            products.add(createProduct("Under Armour Tech SS Tee", "gym-dresses",
                    "Ultra-soft fabric with anti-odor technology",
                    new BigDecimal("24.99"),
                    "http://googleusercontent.com/image_collection/image_retrieval/12363763858934275303"));
            
            products.add(createProduct("Gymshark Training Top", "gym-dresses",
                    "Premium fit training top for serious athletes",
                    new BigDecimal("39.99"),
                    "http://googleusercontent.com/image_collection/image_retrieval/13289216937444479502"));
            
            products.add(createProduct("Puma Sports Bra", "gym-dresses",
                    "High-support sports bra for maximum comfort",
                    new BigDecimal("44.99"),
                    "http://googleusercontent.com/image_collection/image_retrieval/1867337157949795354"));
            
            products.add(createProduct("Reebok CrossFit Shirt", "gym-dresses",
                    "Designed for CrossFit and HIIT training",
                    new BigDecimal("32.99"),
                    "http://googleusercontent.com/image_collection/image_retrieval/7372283965174052770"));
            
            products.add(createProduct("Lululemon Swiftly Tech", "gym-dresses",
                    "Premium seamless running top",
                    new BigDecimal("68.00"),
                    "http://googleusercontent.com/image_collection/image_retrieval/7161415976338660869"));
            
            products.add(createProduct("Champion Classic Jersey", "gym-dresses",
                    "Iconic athletic jersey for all sports",
                    new BigDecimal("19.99"),
                    "http://googleusercontent.com/image_collection/image_retrieval/14414833295213837862"));
            
            products.add(createProduct("New Balance Impact Run Top", "gym-dresses",
                    "Reflective running shirt for night runs",
                    new BigDecimal("42.99"),
                    "http://googleusercontent.com/image_collection/image_retrieval/17997374016717248799"));
            
            products.add(createProduct("Asics Running Singlet", "gym-dresses",
                    "Lightweight singlet for race day",
                    new BigDecimal("27.99"),
                    "http://googleusercontent.com/image_collection/image_retrieval/15120579961596931993"));
            
            // PANTS (10 products)
            products.add(createProduct("Nike Training Joggers", "pants",
                    "Comfortable joggers with tapered fit",
                    new BigDecimal("54.99"),
                    "http://googleusercontent.com/image_collection/image_retrieval/8486505921084653381"));
            
            products.add(createProduct("Adidas Tiro Training Pants", "pants",
                    "Classic soccer-style training pants",
                    new BigDecimal("49.99"),
                    "http://googleusercontent.com/image_collection/image_retrieval/10770453203066510915"));
            
            products.add(createProduct("Under Armour Track Pants", "pants",
                    "Stretchy track pants for mobility",
                    new BigDecimal("44.99"),
                    "http://googleusercontent.com/image_collection/image_retrieval/17800578347229970108"));
            
            products.add(createProduct("Gymshark Legacy Joggers", "pants",
                    "Premium tapered fit joggers",
                    new BigDecimal("59.99"),
                    "http://googleusercontent.com/image_collection/image_retrieval/1867337157949793724"));
            
            products.add(createProduct("Puma Fleece Sweatpants", "pants",
                    "Warm fleece pants for cold weather",
                    new BigDecimal("39.99"),
                    "http://googleusercontent.com/image_collection/image_retrieval/7378802116545581979"));
            
            products.add(createProduct("Lululemon ABC Pants", "pants",
                    "Anti-ball crushing pants - comfort redefined",
                    new BigDecimal("128.00"),
                    "http://googleusercontent.com/image_collection/image_retrieval/13787956624102092404"));
            
            products.add(createProduct("Champion Sweatpants", "pants",
                    "Classic comfort sweatpants",
                    new BigDecimal("29.99"),
                    "http://googleusercontent.com/image_collection/image_retrieval/12716163363615346029"));
            
            products.add(createProduct("New Balance Athletics Pants", "pants",
                    "Lightweight athletic pants",
                    new BigDecimal("47.99"),
                    "http://googleusercontent.com/image_collection/image_retrieval/9757947915426141384"));
            
            products.add(createProduct("Reebok Training Shorts", "pants",
                    "Quick-dry training shorts",
                    new BigDecimal("34.99"),
                    "http://googleusercontent.com/image_collection/image_retrieval/1430117898868606425"));
            
            products.add(createProduct("Asics Running Tights", "pants",
                    "Compression tights for running",
                    new BigDecimal("52.99"),
                    "http://googleusercontent.com/image_collection/image_retrieval/10067333177757365425"));
            
            // PROTEIN POWDER (10 products)
            products.add(createProduct("Optimum Nutrition Gold Standard", "protein-powder",
                    "100% Whey Protein - 24g protein per serving. Double Rich Chocolate flavor",
                    new BigDecimal("54.99"),
                    "http://googleusercontent.com/image_collection/image_retrieval/3794371979266756571"));
            
            products.add(createProduct("MyProtein Impact Whey", "protein-powder",
                    "High-quality whey protein isolate - Vanilla flavor",
                    new BigDecimal("39.99"),
                    "http://googleusercontent.com/image_collection/image_retrieval/8099500695263653329"));
            
            products.add(createProduct("Dymatize ISO100 Hydrolyzed", "protein-powder",
                    "Ultra-fast absorbing protein - Gourmet Chocolate",
                    new BigDecimal("64.99"),
                    "http://googleusercontent.com/image_collection/image_retrieval/17265469471735877350"));
            
            products.add(createProduct("BSN Syntha-6", "protein-powder",
                    "Multi-protein blend - Cookies & Cream",
                    new BigDecimal("49.99"),
                    "http://googleusercontent.com/image_collection/image_retrieval/17463579965599307459"));
            
            products.add(createProduct("MuscleTech Nitro-Tech", "protein-powder",
                    "Whey isolate and peptides - Milk Chocolate",
                    new BigDecimal("59.99"),
                    "http://googleusercontent.com/image_collection/image_retrieval/17801754361829954419"));
            
            products.add(createProduct("Isopure Zero Carb", "protein-powder",
                    "100% Whey protein isolate - Zero carbs",
                    new BigDecimal("69.99"),
                    "http://googleusercontent.com/image_collection/image_retrieval/17104531735011780745"));
            
            products.add(createProduct("Cellucor Cor-Performance", "protein-powder",
                    "Gluten-free whey protein - Cinnamon Swirl",
                    new BigDecimal("44.99"),
                    "http://googleusercontent.com/image_collection/image_retrieval/14928587632184244966"));
            
            products.add(createProduct("Garden of Life Organic", "protein-powder",
                    "Plant-based vegan protein - Chocolate",
                    new BigDecimal("42.99"),
                    "http://googleusercontent.com/image_collection/image_retrieval/8486505921084653409"));
            
            products.add(createProduct("Vega Sport Premium", "protein-powder",
                    "Complete plant-based protein - Vanilla",
                    new BigDecimal("47.99"),
                    "http://googleusercontent.com/image_collection/image_retrieval/16253586041565274858"));
            
            products.add(createProduct("Quest Nutrition Protein Powder", "protein-powder",
                    "Low carb protein powder - Peanut Butter",
                    new BigDecimal("52.99"),
                    "http://googleusercontent.com/image_collection/image_retrieval/11977565747367397688"));
            
            // PRE-WORKOUTS (10 products)
            products.add(createProduct("C4 Original Pre-Workout", "preworkouts",
                    "Explosive energy and focus - Fruit Punch",
                    new BigDecimal("29.99"),
                    "http://googleusercontent.com/image_collection/image_retrieval/12939096732475869293"));
            
            products.add(createProduct("Optimum Nutrition Gold Standard Pre", "preworkouts",
                    "Powerful pre-workout formula - Green Apple",
                    new BigDecimal("34.99"),
                    "http://googleusercontent.com/image_collection/image_retrieval/3355614958002313186"));
            
            products.add(createProduct("Legion Pulse Pre-Workout", "preworkouts",
                    "Natural pre-workout supplement - Blue Raspberry",
                    new BigDecimal("39.99"),
                    "http://googleusercontent.com/image_collection/image_retrieval/15120579961596930052"));
            
            products.add(createProduct("Pre JYM Pre-Workout", "preworkouts",
                    "Science-backed ingredients - Refreshing Melon",
                    new BigDecimal("44.99"),
                    "http://googleusercontent.com/image_collection/image_retrieval/9510714544015668413"));
            
            products.add(createProduct("Transparent Labs BULK", "preworkouts",
                    "Clean pre-workout - Strawberry Lemonade",
                    new BigDecimal("49.99"),
                    "http://googleusercontent.com/image_collection/image_retrieval/2112426222626075216"));
            
            products.add(createProduct("Gorilla Mode Pre-Workout", "preworkouts",
                    "High-stim intense energy - Tiger's Blood",
                    new BigDecimal("54.99"),
                    "http://googleusercontent.com/image_collection/image_retrieval/3101810268389326272"));
            
            products.add(createProduct("Kaged Pre-Kaged", "preworkouts",
                    "Premium pre-workout formula - Berry Blast",
                    new BigDecimal("42.99"),
                    "http://googleusercontent.com/image_collection/image_retrieval/1778498315130411845"));
            
            products.add(createProduct("Ghost Legend Pre-Workout", "preworkouts",
                    "Fully transparent formula - Warheads Sour",
                    new BigDecimal("47.99"),
                    "http://googleusercontent.com/image_collection/image_retrieval/13800354283672920831"));
            
            products.add(createProduct("Nitrosurge Pre-Workout", "preworkouts",
                    "Clean energy and pump - Cherry Limeade",
                    new BigDecimal("32.99"),
                    "http://googleusercontent.com/image_collection/image_retrieval/14923927495189504680"));
            
            products.add(createProduct("Pump Surge Caffeine-Free", "preworkouts",
                    "Stimulant-free pump enhancer - Grape",
                    new BigDecimal("37.99"),
                    "http://googleusercontent.com/image_collection/image_retrieval/2109422176844338541"));
            
            // CREATINE (10 products)
            products.add(createProduct("Optimum Nutrition Micronized Creatine", "creatine",
                    "Pure creatine monohydrate - Unflavored",
                    new BigDecimal("19.99"),
                    "http://googleusercontent.com/image_collection/image_retrieval/9070256239658473875"));
            
            products.add(createProduct("MuscleTech Platinum Creatine", "creatine",
                    "100% pure micronized creatine",
                    new BigDecimal("17.99"),
                    "http://googleusercontent.com/image_collection/image_retrieval/10650386355427401191"));
            
            products.add(createProduct("Beast Sports Creature Powder", "creatine",
                    "5 forms of creatine blend - Cherry Limeade",
                    new BigDecimal("34.99"),
                    "http://googleusercontent.com/image_collection/image_retrieval/16300839138957813748"));
            
            products.add(createProduct("Kaged Creatine HCl", "creatine",
                    "Ultra-soluble creatine hydrochloride",
                    new BigDecimal("29.99"),
                    "http://googleusercontent.com/image_collection/image_retrieval/17783288828415804594"));
            
            products.add(createProduct("Transparent Labs Creatine HMB", "creatine",
                    "Creatine + HMB for muscle growth",
                    new BigDecimal("39.99"),
                    "http://googleusercontent.com/image_collection/image_retrieval/9757947915426142059"));
            
            products.add(createProduct("Thorne Creatine", "creatine",
                    "NSF Certified for Sport - Unflavored",
                    new BigDecimal("32.99"),
                    "http://googleusercontent.com/image_collection/image_retrieval/1674989982514722494"));
            
            products.add(createProduct("Bulk Supplements Creatine", "creatine",
                    "Pure creatine monohydrate powder",
                    new BigDecimal("14.99"),
                    "http://googleusercontent.com/image_collection/image_retrieval/9070256239658474013"));
            
            products.add(createProduct("Nutricost Creatine Monohydrate", "creatine",
                    "Micronized for better absorption",
                    new BigDecimal("16.99"),
                    "http://googleusercontent.com/image_collection/image_retrieval/1015180822610622498"));
            
            products.add(createProduct("Legion Recharge Creatine", "creatine",
                    "Post-workout creatine blend - Fruit Punch",
                    new BigDecimal("37.99"),
                    "http://googleusercontent.com/image_collection/image_retrieval/4282235406592018706"));
            
            products.add(createProduct("PrimaForce Creatine", "creatine",
                    "Pharmaceutical grade purity",
                    new BigDecimal("22.99"),
                    "http://googleusercontent.com/image_collection/image_retrieval/817414822480177341"));
            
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
