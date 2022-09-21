package com.modernapi.chpt04.config;

import org.mockito.Mockito;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;

import java.time.Clock;
import java.time.ZoneId;

@TestConfiguration
public class TestAppConfig {
    @Primary
    @Bean
    Clock systemClock() {
        Clock clock = Mockito.mock(Clock.class);
        Mockito.when(clock.getZone()).thenReturn(ZoneId.of("UTC"));
        return clock;
    }
}
