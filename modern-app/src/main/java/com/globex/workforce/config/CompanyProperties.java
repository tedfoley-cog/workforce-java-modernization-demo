package com.globex.workforce.config;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

/** Replaces the {@code payrollProperties} XML bean from the legacy {@code applicationContext.xml}. */
@Validated
@ConfigurationProperties(prefix = "workforce.company")
public record CompanyProperties(@NotBlank String name, @Email @NotBlank String payrollAdminEmail) {
}
