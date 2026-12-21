package com.example.fish_care.zip.config;

import org.springframework.context.annotation.Configuration;

import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    private final com.example.fish_care.zip.interceptor.AuthInterceptor authInterceptor;
    public WebConfig(com.example.fish_care.zip.interceptor.AuthInterceptor authInterceptor) {
        this.authInterceptor = authInterceptor;
    }

    // pages that need a logged-in user
    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(authInterceptor)
                .addPathPatterns("/owner", "/owner/**", "/aquarist", "/aquarist/**", "/fish/**");
    }
}
