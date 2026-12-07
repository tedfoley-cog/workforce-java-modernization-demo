package com.globex.workforce.config;

import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.context.ConfigurationPropertiesAutoConfiguration;
import org.springframework.boot.autoconfigure.validation.ValidationAutoConfiguration;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;

import static org.assertj.core.api.Assertions.assertThat;

class PayrollPropertiesBindingTest {

    @EnableConfigurationProperties(PayrollProperties.class)
    static class Config {
    }

    private final ApplicationContextRunner runner = new ApplicationContextRunner()
            .withConfiguration(AutoConfigurations.of(ConfigurationPropertiesAutoConfiguration.class, ValidationAutoConfiguration.class))
            .withUserConfiguration(Config.class)
            .withPropertyValues(
                    "workforce.payroll.periods-per-year=24",
                    "workforce.payroll.overtime-multiplier=1.5",
                    "workforce.payroll.income-tax-brackets[0].up-to=11000",
                    "workforce.payroll.income-tax-brackets[0].rate=0.10",
                    "workforce.payroll.top-income-tax-rate=0.32");

    @Test
    void acceptsFractionalRates() {
        runner.withPropertyValues("workforce.payroll.social-contribution-rate=0.0765")
                .run(context -> assertThat(context).hasNotFailed());
    }

    @Test
    void rejectsPercentageEnteredAsWholeNumber() {
        runner.withPropertyValues("workforce.payroll.social-contribution-rate=7.65")
                .run(context -> assertThat(context).hasFailed());
    }
}
