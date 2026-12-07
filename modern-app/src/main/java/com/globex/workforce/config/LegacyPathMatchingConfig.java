package com.globex.workforce.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.PathMatchConfigurer;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Spring MVC 6 stopped matching a trailing slash by default; the legacy app served
 * {@code /api/employees/} and {@code /dashboard/}, so existing clients keep working.
 */
@Configuration
public class LegacyPathMatchingConfig implements WebMvcConfigurer {

    @Override
    @SuppressWarnings("deprecation")
    public void configurePathMatch(PathMatchConfigurer configurer) {
        configurer.setUseTrailingSlashMatch(true);
    }
}
