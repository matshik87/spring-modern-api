package com.modernapi.chpt04.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.transaction.annotation.EnableTransactionManagement;

import java.time.Clock;

@Configuration
@ComponentScan(basePackages = {"com.modern.chpt04"})
@EnableTransactionManagement
public class AppConfig {
    @Bean
    Clock systemClock() {
        return Clock.systemDefaultZone();
    }
}
