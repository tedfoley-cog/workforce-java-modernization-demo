package com.globex.workforce.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.ImportResource;

/**
 * Bootstraps the legacy XML bean definitions.
 *
 * <p>The payroll tax configuration is still defined in {@code applicationContext.xml}
 * (a holdover from the pre-annotation era). Modernization target: delete the XML and
 * replace it with {@code @Configuration} / {@code @Bean} Java config or
 * {@code @ConfigurationProperties}.
 */
@Configuration
@ImportResource("classpath:applicationContext.xml")
public class AppConfig {
}
