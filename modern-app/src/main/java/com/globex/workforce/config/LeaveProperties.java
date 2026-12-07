package com.globex.workforce.config;

import jakarta.validation.constraints.PositiveOrZero;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

@Validated
@ConfigurationProperties(prefix = "workforce.leave")
public record LeaveProperties(@PositiveOrZero int annualVacationDays, @PositiveOrZero int accrualWaitingMonths) {
}
