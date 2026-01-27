package com.shop.apiservice.controller.seeder;

import com.shop.apiservice.service.seeder.ProductDataSeeder;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/internal/seed")
@Profile("dev")
@RequiredArgsConstructor
public class ProductSeedController {
    private final ProductDataSeeder productDataSeeder;

    @PostMapping("/products")
    public String doSeed() {
        productDataSeeder.seed();
        return "Seeding process started. Check Kafka and Elasticsearch for results!";
    }
}
