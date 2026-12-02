package com.cyberrange.backend.practice.challenge.eduvault.config;

import com.cyberrange.backend.practice.challenge.eduvault.service.EduVaultDatabaseExplorer;
import com.cyberrange.backend.practice.challenge.eduvault.service.EduVaultFlagService;
import com.cyberrange.backend.practice.challenge.eduvault.service.EduVaultScoringEngine;
import com.cyberrange.backend.practice.challenge.eduvault.service.EduVaultSessionEngine;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Lazy;

@Configuration
public class EduVaultConfiguration {

    // =========================================================
    // SESSION ENGINE
    // =========================================================

    @Bean
    public EduVaultSessionEngine eduVaultSessionEngine() {

        return new EduVaultSessionEngine();
    }

    // =========================================================
    // SCORING ENGINE
    // =========================================================

    @Bean
    public EduVaultScoringEngine eduVaultScoringEngine() {

        return new EduVaultScoringEngine();
    }

    // =========================================================
    // DATABASE EXPLORER
    // =========================================================

    @Bean
    public EduVaultDatabaseExplorer eduVaultDatabaseExplorer() {

        return new EduVaultDatabaseExplorer();
    }

    // =========================================================
    // FLAG SERVICE
    // =========================================================

    @Bean
    @Lazy
    public EduVaultFlagService eduVaultFlagService(

            @Value("${cyber-range.practice.eduvault.flag-secret:}")
            String secret

    ) {

        return new EduVaultFlagService(secret);
    }
}
