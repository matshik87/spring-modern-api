package com.modernapi.chpt04.config;

import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.transaction.annotation.EnableTransactionManagement;

@Configuration
@ComponentScan(basePackages = {"com.modern.chpt04"})
@EnableTransactionManagement
public class AppConfig {

}
