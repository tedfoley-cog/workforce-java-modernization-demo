package com.globex.workforce.support;

import com.globex.workforce.config.LeaveProperties;
import com.globex.workforce.config.PayrollProperties;
import org.springframework.boot.context.properties.bind.Binder;
import org.springframework.boot.env.YamlPropertySourceLoader;
import org.springframework.core.env.StandardEnvironment;
import org.springframework.core.io.ClassPathResource;

import java.io.IOException;
import java.io.UncheckedIOException;

/** Binds the shipped application.yml so unit tests exercise the exact rules production runs with. */
public final class ShippedConfig {

    private ShippedConfig() {
    }

    public static PayrollProperties payroll() {
        return bind("workforce.payroll", PayrollProperties.class);
    }

    public static LeaveProperties leave() {
        return bind("workforce.leave", LeaveProperties.class);
    }

    private static <T> T bind(String prefix, Class<T> type) {
        try {
            var env = new StandardEnvironment();
            new YamlPropertySourceLoader().load("application.yml", new ClassPathResource("application.yml"))
                    .forEach(env.getPropertySources()::addLast);
            return Binder.get(env).bind(prefix, type).get();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
