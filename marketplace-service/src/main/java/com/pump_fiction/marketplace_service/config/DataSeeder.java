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
                    "Lightweight, sweat-wicking tank with a breathable mesh back and racerback design for mobility.",
                    new BigDecimal("34.99"),
                    "https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcS-O2PjRSRKwkBocQyjYebeJs6_pmNOyN_S3g&s"));
            
            products.add(createProduct("Adidas Performance T-Shirt", "gym-dresses",
                    "Made with soft, climalite fabric to wick sweat away, keeping you dry and comfortable.",
                    new BigDecimal("29.99"),
                    "https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcS-O2PjRSRKwkBocQyjYebeJs6_pmNOyN_S3g&s"));
            
            products.add(createProduct("Under Armour Tech SS Tee", "gym-dresses",
                    "Quick-drying, ultra-soft UA Tech fabric with anti-odor technology for a natural, loose fit.",
                    new BigDecimal("24.99"),
                    "https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcSSeG2KUlB2yVAOZNv_fSzWexsWJKyGRZuqxA&s"));
            
            products.add(createProduct("Gymshark Training Top", "gym-dresses",
                    "A versatile training shirt with a standard fit and lightweight construction, ideal for layering or solo wear.",
                    new BigDecimal("39.99"),
                    "https://cdn.shopify.com/s/files/1/1367/5207/files/images-A2A1K_BBBB_ArrivalT_Shirt_Black_0029_3840x.jpg?v=1750083780"));
            
            products.add(createProduct("Puma Sports Bra", "gym-dresses",
                    "A comfortable bra offering medium support, featuring dryCELL technology to draw sweat away.",
                    new BigDecimal("44.99"),
                    "https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcQZiPvgviQUfnV9tx5lg3kBJnpFQuIfCWnGpQ&s"));
            
            products.add(createProduct("Reebok CrossFit Shirt", "gym-dresses",
                    "Built with ACTIVCHILL fabric to help you stay cool, tailored for functional fitness movements.",
                    new BigDecimal("32.99"),
                    "https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcQZiPvgviQUfnV9tx5lg3kBJnpFQuIfCWnGpQ&s"));
            
            products.add(createProduct("Lululemon Swiftly Tech", "gym-dresses",
                    "Seamless shirt powered by anti-stink technology, designed for running and training with engineered mesh.",
                    new BigDecimal("68.00"),
                    "https://images.lululemon.com/is/image/lululemon/LW3DFNS_0572_1?size=1200,1200"));
            
            products.add(createProduct("Champion Classic Jersey", "gym-dresses",
                    "A standard, crew-neck cotton tee with the Champion logo, suitable for light gym wear or casual use.",
                    new BigDecimal("19.99"),
                    "https://www.championstore.com/cdn/shop/files/CHPEU_220732_BS501_Full_Crop.jpg?format=pjpg&v=1747295860&width=800"));
            
            products.add(createProduct("New Balance Impact Run Top", "gym-dresses",
                    "Short-sleeve running top featuring NB ICEX technology to help you stay cool and dry.",
                    new BigDecimal("42.99"),
                    "https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcQG_QojGwQBGpTPg_oVC0k_q_O8z-HW2Ogd8g&s"));
            
            products.add(createProduct("Asics Running Singlet", "gym-dresses",
                    "Lightweight running tank with ACTIBREEZE technology for advanced breathability and comfort.",
                    new BigDecimal("27.99"),
                    "https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcQG_QojGwQBGpTPg_oVC0k_q_O8z-HW2Ogd8g&s"));
            
            // PANTS (10 products)
            products.add(createProduct("Nike Training Joggers", "pants",
                    "Made with heat-regulating Nike Therma-FIT fabric, keeping you warm and comfortable before, during, and after a workout.",
                    new BigDecimal("54.99"),
                    "https://images.asos-media.com/products/nike-training-totality-dri-fit-joggers-in-black/204577046-1-black?$n_640w$&wid=513&fit=constrain"));
            
            products.add(createProduct("Adidas Tiro Training Pants", "pants",
                    "Classic soccer-style training pants featuring moisture-absorbing AEROREADY technology and ankle zips.",
                    new BigDecimal("49.99"),
                    "https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcQdS38i88yAGRo8wLrbfxssBWryZLrm4f_Byg&s"));
            
            products.add(createProduct("Under Armour Track Pants", "pants",
                    "Lightweight, breathable knit fabric with a smooth exterior and soft interior for just the right amount of warmth.",
                    new BigDecimal("44.99"),
                    "https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcR4YjQEARxVFl8St2UecE_X5tMJNsYEIw8NBw&s"));
            
            products.add(createProduct("Gymshark Legacy Joggers", "pants",
                    "A classic, comfortable pair of cotton-blend joggers with a tapered fit and an embroidered logo.",
                    new BigDecimal("59.99"),
                    "https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcSKRSjUC9nPI-s9SwUGeIK3qoESKXHH38ceMw&s"));
            
            products.add(createProduct("Puma Fleece Sweatpants", "pants",
                    "Soft, brushed fleece interior provides warmth and comfort, featuring the Puma logo and an inner drawcord.",
                    new BigDecimal("39.99"),
                    "https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcQiWiHtx_MFYa1FZo3euZeVEZvNrqOZAbsuhQ&s"));
            
            products.add(createProduct("Lululemon ABC Pants", "pants",
                    "Versatile, casual pants engineered with Warpstreme™ fabric for four-way stretch, quick drying, and wrinkle resistance.",
                    new BigDecimal("128.00"),
                    "https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcQdWlVXLK3Ru4AZbConeAsz3yaPBJQEBoy5Ng&s"));
            
            products.add(createProduct("Champion Sweatpants", "pants",
                    "Heavyweight fleece sweatpants, legendary for their shrink-resistant fabric and iconic C logo patch.",
                    new BigDecimal("29.99"),
                    "https://www.championstore.com/cdn/shop/files/CHPEU_220732_BS501_Full_Crop.jpg?format=pjpg&v=1747295860&width=800"));
            
            products.add(createProduct("New Balance Athletics Pants", "pants",
                    "Classic cotton French terry pants with a casual, athletic fit, featuring the stacked New Balance logo.",
                    new BigDecimal("47.99"),
                    "https://www.bfgcdn.com/1500_1500_90/008-1124/new-balance-athletics-stretch-woven-pant-tracksuit-trousers-detail-4.jpg"));
            
            products.add(createProduct("Reebok Training Shorts", "pants",
                    "Lightweight shorts with Speedwick technology to keep you dry and comfortable during training.",
                    new BigDecimal("34.99"),
                    "https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcT0T3-JNgpd7mZEO_oJWQHKl0_uvCYMREEUtg&s"));
            
            products.add(createProduct("Asics Running Tights", "pants",
                    "Insulating tights with a soft, brushed interior for warmth, and reflective elements for visibility.",
                    new BigDecimal("52.99"),
                    "https://images.asics.com/is/image/asics/2011B554_002_GM_FT_GLB?$sfcc-product$"));
            
            // PROTEIN POWDER (10 products)
            products.add(createProduct("Optimum Nutrition Gold Standard", "protein-powder",
                    "The world's best-selling whey protein, providing 24g of protein primarily from Whey Protein Isolate (WPI), with low sugar/fat.",
                    new BigDecimal("54.99"),
                    "https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcSCr3VwsHUiQR2pX5VU43mWn2HIQfgS95_Pag&s"));
            
            products.add(createProduct("Vega Sport Premium", "protein-powder",
                    "High-quality, fast-absorbing whey protein concentrate providing 21g of protein per serving at a great value.",
                    new BigDecimal("39.99"),
                    "https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcQJqtKR6RTAzu_eWbOooDLpufUr8vt9GjOdMA&s"));
            
            products.add(createProduct("Dymatize ISO100 Hydrolyzed", "protein-powder",
                    "Fast-digesting, ultra-pure protein powder primarily made from hydrolyzed whey protein isolate (25g per serving).",
                    new BigDecimal("64.99"),
                    "https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcSDkOBsR1X6QF32zyF_B2Ok--TH52JrMORisw&s"));
            
            products.add(createProduct("BSN Syntha-6", "protein-powder",
                    "An ultra-premium protein matrix containing 6 different types of protein for a sustained release and milkshake-like flavor.",
                    new BigDecimal("49.99"),
                    "https://m.media-amazon.com/images/I/71Rjqwy8XLL._AC_SL1500_.jpg"));
            
            products.add(createProduct("MuscleTech Nitro-Tech", "protein-powder",
                    "A blend of whey peptides and isolate, delivering 24g of protein and 5.5g of BCAAs for superior absorption and muscle building.",
                    new BigDecimal("59.99"),
                    "https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcRUtNA0uOLv9SZcUgLLF5xI6V5q6gN00qDlmQ&s"));
            
            products.add(createProduct("Isopure Zero Carb", "protein-powder",
                    "100% Whey Protein Isolate with 25 grams of protein per serving and absolutely no carbohydrates or sugar.",
                    new BigDecimal("69.99"),
                    "https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcREalfB4jV-65MTLTu027d05tt4yv8FTrJbNg&s"));
            
            products.add(createProduct("Cellucor Cor-Performance", "protein-powder",
                    "Fast-acting whey protein blend with a delicious taste, featuring 25g of protein per scoop for muscle growth and recovery.",
                    new BigDecimal("44.99"),
                    "https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcTBFSvYQGW1Ue1YX8Q3wpJ_8_SGN4S5x0HUIg&s"));
            
            products.add(createProduct("Garden of Life Organic", "protein-powder",
                    "Certified USDA Organic and Non-GMO Project Verified plant-based protein with 30g of protein from organic peas, beans, and seeds.",
                    new BigDecimal("42.99"),
                    "https://www.gardenoflife.com/media/catalog/product/6/5/658010114158-1_1.jpg?optimize=medium&fit=bounds&height=625&width=625"));
            
            products.add(createProduct("Vega Sport Premium", "protein-powder",
                    "Plant-based protein with 30g of protein, 5g of BCAAs, and ingredients like tart cherry for recovery.",
                    new BigDecimal("47.99"),
                    "https://cdn.mos.cms.futurecdn.net/GNH5a2wpMZGuGrKrXTEMaa.jpg"));
            
            products.add(createProduct("Quest Nutrition Protein Powder", "protein-powder",
                    "A blend of fast and slow-absorbing proteins, known for its mixability and range of dessert-like flavors.",
                    new BigDecimal("52.99"),
                    "https://m.media-amazon.com/images/I/81cg0XSJx7L._AC_SL1500_.jpg"));
            
            // PRE-WORKOUTS (10 products)
            products.add(createProduct("C4 Original Pre-Workout", "preworkouts",
                    "Explosive energy and performance with key ingredients like CarnoSyn Beta-Alanine and Creatine Nitrate.",
                    new BigDecimal("29.99"),
                    "https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcRhjFVO0l2EhVuzrZ3eraTNC9seno2_aO2ozg&s"));
            
            products.add(createProduct("Optimum Nutrition Gold Standard Pre", "preworkouts",
                    "Provides energy, focus, and endurance with ingredients like caffeine, creatine, and Beta-Alanine.",
                    new BigDecimal("34.99"),
                    "https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcSFZydROMaahbwustg2uB49D3e1BnJBcVE-wg&s"));
            
            products.add(createProduct("Legion Pulse Pre-Workout", "preworkouts",
                    "Naturally sweetened and flavored, scientifically backed formula with L-Citrulline, Beta-Alanine, and Caffeine.",
                    new BigDecimal("39.99"),
                    "https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcQqe30vJG_xXbgEXhbO-fk0KjCULlSoWwphbg&s"));
            
            products.add(createProduct("Pre JYM Pre-Workout", "preworkouts",
                    "Comprehensive pre-workout containing a full dose of 13 ingredients including BCAAs, Creatine HCl, and Citrulline Malate.",
                    new BigDecimal("44.99"),
                    "https://m.media-amazon.com/images/I/81C56xpUr-L._AC_UF1000,1000_QL80_.jpg"));
            
            products.add(createProduct("Transparent Labs BULK", "preworkouts",
                    "Formulated for bulking, featuring a fully disclosed ingredient list including Testo-Support Complex and 200mg of Caffeine.",
                    new BigDecimal("49.99"),
                    "https://images-cdn.ubuy.co.in/66c2fcac5c95ae54cd7aac42-transparent-labs-bulk-pre-workout-powder.jpg"));
            
            products.add(createProduct("Gorilla Mode Pre-Workout", "preworkouts",
                    "Known for high doses of L-Citrulline, GlycerPump, and Creatine, focusing on intense pumps and sustained energy.",
                    new BigDecimal("54.99"),
                    "https://d11qgm9a5k858y.cloudfront.net/jchmhzwg1huci2g1uou58j80ryis"));
            
            products.add(createProduct("Kaged Pre-Kaged", "preworkouts",
                    "Premium pre-workout using patented, individually sourced ingredients, all naturally flavored.",
                    new BigDecimal("42.99"),
                    "https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcQQPLcDVeffBBF3YOWUHpIoQ1U2NKmzPFYl4w&s"));
            
            products.add(createProduct("Ghost Legend Pre-Workout", "preworkouts",
                    "Known for its unique flavor collaborations and a transparent formula with L-Citrulline and NeuroFactor™ for focus and pump.",
                    new BigDecimal("47.99"),
                    "https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcTnOj6_fUSOyeCfHyEV4hehUCzxTHdaMyIl3w&s"));
            
            products.add(createProduct("Nitrosurge Pre-Workout", "preworkouts",
                    "Designed to increase nitric oxide, deliver pumps, and contains fat-burning ingredients like Acetyl L-Carnitine.",
                    new BigDecimal("32.99"),
                    "https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcR9ztWll2zzW_LuOFlXZbweyNpxgihNo-eADg&s"));
            
            products.add(createProduct("Pump Surge Caffeine-Free", "preworkouts",
                    "A stimulant-free pre-workout designed to maximize nitric oxide production and pump, featuring L-Citrulline and Betaine Anhydrous.",
                    new BigDecimal("37.99"),
                    "https://i5.walmartimages.com/asr/77e0222d-24bf-45bd-b1ec-2306947588d0.f25bb82eae7c0b04c234db62c2d4e2a5.jpeg"));
            
            // CREATINE (10 products)
            products.add(createProduct("Optimum Nutrition Micronized Creatine", "creatine",
                    "One of the most popular creatine monohydrate supplements, micronized for better mixing and absorption.",
                    new BigDecimal("19.99"),
                    "https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcSHIHOeVhpAd9dxbEdBMVx9MKrG0P-XqWdcsw&s"));
            
            products.add(createProduct("MuscleTech Platinum Creatine", "creatine",
                    "Delivers 5g of clinically proven creatine monohydrate to enhance muscle performance.",
                    new BigDecimal("17.99"),
                    "https://m.media-amazon.com/images/I/81qb4oZFBML.jpg_BO30,255,255,255_UF900,850_SR1910,1000,0,C_QL100_.jpg"));
            
            products.add(createProduct("Beast Sports Creature Powder", "creatine",
                    "A blend of five advanced forms of creatine for comprehensive muscle support.",
                    new BigDecimal("34.99"),
                    "https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcTAM0i4MATytpRvwuvbB2EVH9WOaUprBkpE0g&s"));
            
            products.add(createProduct("Kaged Creatine HCl", "creatine",
                    "Creatine Hydrochloride (HCl) for enhanced solubility and absorption, requiring a smaller dosage.",
                    new BigDecimal("29.99"),
                    "https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcQZiPvgviQUfnV9tx5lg3kBJnpFQuIfCWnGpQ&s"));
            
            products.add(createProduct("Transparent Labs Creatine HMB", "creatine",
                    "Combines 5g of Creatine Monohydrate with 1.5g of HMB to aid muscle retention and recovery, with zero artificial sweeteners.",
                    new BigDecimal("39.99"),
                    "https://barbend.com/wp-content/uploads/2018/01/Transparent-Labs-Creatine-HMB-Featured-Image.jpg"));
            
            products.add(createProduct("Thorne Creatine", "creatine",
                    "A highly pure, NSF Certified for Sport® creatine monohydrate powder.",
                    new BigDecimal("32.99"),
                    "https://cloudinary.images-iherb.com/image/upload/f_auto,q_auto:eco/images/thr/thr00635/r/61.jpg"));
            
            products.add(createProduct("Bulk Supplements Creatine", "creatine",
                    "Pure, unflavored creatine monohydrate powder available in bulk quantities for a cost-effective approach.",
                    new BigDecimal("14.99"),
                    "https://m.media-amazon.com/images/I/61hRKOFIroL._AC_SL1500_.jpg"));
            
            products.add(createProduct("Nutricost Creatine Monohydrate", "creatine",
                    "High-quality, pure micronized creatine monohydrate to support muscle strength, growth, and recovery.",
                    new BigDecimal("16.99"),
                    "https://nutricost.com/cdn/shop/files/300mgCreatine1bottle_fe8d2ab9-5a5f-436c-b363-40433d44fff8.png?v=1737069089"));
            
            products.add(createProduct("Legion Recharge Creatine", "creatine",
                    "A naturally sweetened post-workout drink containing effective doses of creatine monohydrate, L-Carnitine L-Tartrate, and Corosolic Acid.",
                    new BigDecimal("37.99"),
                    "https://m.media-amazon.com/images/I/71Xaj3fwfKL._AC_UF1000,1000_QL80_.jpg"));
            
            products.add(createProduct("PrimaForce Creatine", "creatine",
                    "Pharmaceutical grade, micronized creatine monohydrate powder designed to support muscle mass and power output.",
                    new BigDecimal("22.99"),
                    "https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcTOSwfnWQ2SxLGb5yzAWBHcHX_4tDyFgxM7mg&s"));
            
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
