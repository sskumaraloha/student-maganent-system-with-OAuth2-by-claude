package com.studentmgmt.config;

import com.github.benmanes.caffeine.cache.Caffeine;
import com.studentmgmt.constant.AppConstants;
import org.springframework.cache.CacheManager;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.cache.caffeine.CaffeineCacheManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.concurrent.TimeUnit;

@Configuration
@EnableCaching
public class CacheConfig {

    @Bean
    public CacheManager cacheManager() {
        CaffeineCacheManager cacheManager = new CaffeineCacheManager(
                AppConstants.CACHE_ROLES,
                AppConstants.CACHE_PERMISSIONS,
                AppConstants.CACHE_SUBJECTS,
                AppConstants.CACHE_STUDENTS,
                AppConstants.CACHE_TEACHERS
        );
        cacheManager.setCaffeine(caffeineCacheBuilder());
        return cacheManager;
    }

    private Caffeine<Object, Object> caffeineCacheBuilder() {
        return Caffeine.newBuilder()
                .maximumSize(500)
                .expireAfterWrite(10, TimeUnit.MINUTES)
                .recordStats();
    }
}
