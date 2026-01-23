package com.shop.workerservice.configuration;

import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.transaction.annotation.EnableTransactionManagement;

@Configuration
@EnableJpaRepositories("com.shop.workerservice.repository")
@EntityScan("com.shop.shopcommon.entity")
@EnableTransactionManagement
@EnableJpaAuditing
public class DatabaseConfiguration {
}
