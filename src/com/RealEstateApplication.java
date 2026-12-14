package com;

import com.security.BackOfficeAccessFilter;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.boot.web.servlet.support.SpringBootServletInitializer;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
@MapperScan("com.dao")
public class RealEstateApplication extends SpringBootServletInitializer {
    public static void main(String[] args) {
        SpringApplication.run(RealEstateApplication.class, args);
    }

    @Override
    protected SpringApplicationBuilder configure(SpringApplicationBuilder builder) {
        return builder.sources(RealEstateApplication.class);
    }

    @Bean
    FilterRegistrationBean<BackOfficeAccessFilter> backOfficeAccessFilter() {
        FilterRegistrationBean<BackOfficeAccessFilter> registration = new FilterRegistrationBean<>();
        registration.setFilter(new BackOfficeAccessFilter());
        registration.addUrlPatterns("/back/*");
        registration.setName("backOfficeAccess");
        return registration;
    }
}
