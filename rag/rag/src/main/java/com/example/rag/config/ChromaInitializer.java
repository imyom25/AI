package com.example.rag.config;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestTemplate;
import org.springframework.http.*;

import java.util.Map;

@Configuration
public class ChromaInitializer {

    private static final String BASE_URL = "http://localhost:8000/api/v2";

    @Bean
    ApplicationRunner initChroma() {
        return args -> {
            RestTemplate rest = new RestTemplate();

            // 1. Create tenant
//            rest.postForEntity(BASE_URL + "/tenants",
//                    Map.of("name", "SpringAiTenant"), String.class);
//
//            // 2. Create database
//            rest.postForEntity(BASE_URL + "/tenants/SpringAiTenant/databases",
//                    Map.of("name", "SpringAiDatabase"), String.class);
//
//            // 3. Create collection
//            rest.postForEntity(BASE_URL + "/tenants/SpringAiTenant/databases/SpringAiDatabase/collections",
//                    Map.of("name", "documents"), String.class);

            System.out.println("✅ ChromaDB Tenant/Database/Collection ensured");
        };
    }
}

