package com.globex.workforce.api;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneOffset;

import static org.hamcrest.Matchers.allOf;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Accrual uses an injected Clock (the legacy code called new Date()), so balances are
 * deterministic. Expected values were observed on the legacy app on 2026-12-07.
 */
@SpringBootTest(properties = "spring.datasource.url=jdbc:h2:mem:accrual-test;DB_CLOSE_DELAY=-1")
@AutoConfigureMockMvc
@DirtiesContext
class LeaveAccrualApiTest {

    @TestConfiguration
    static class FixedClock {
        @Bean
        @Primary
        Clock fixedClock() {
            return Clock.fixed(LocalDate.of(2026, 12, 7).atStartOfDay().toInstant(ZoneOffset.UTC), ZoneOffset.UTC);
        }
    }

    @Autowired
    MockMvc mvc;

    @Test
    void refreshesAndPersistsBalancesLikeLegacy() throws Exception {
        int[] expected = {213, 148, 100, 256, 75, 165};
        for (int i = 0; i < expected.length; i++) {
            mvc.perform(get("/api/leave/balance/" + (i + 1)))
                    .andExpect(status().isOk())
                    .andExpect(content().string(String.valueOf(expected[i])));
        }
        mvc.perform(get("/api/leave/pending")).andExpect(content().string(allOf(
                containsString("\"accruedLeaveDays\":100"), containsString("\"accruedLeaveDays\":148"))));
    }

    /** Intentional fix (WF-MOD-01): legacy dereferenced null and returned HTTP 500. */
    @Test
    void unknownEmployeeIsNotFoundInsteadOfServerError() throws Exception {
        mvc.perform(get("/api/leave/balance/999")).andExpect(status().isNotFound());
    }
}
