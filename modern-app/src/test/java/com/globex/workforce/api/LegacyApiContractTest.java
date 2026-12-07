package com.globex.workforce.api;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.core.io.ClassPathResource;
import org.springframework.test.web.servlet.MockMvc;

import java.nio.charset.StandardCharsets;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Response bodies captured from the running legacy app must be reproduced exactly (strict JSON compare). */
@SpringBootTest
@AutoConfigureMockMvc
class LegacyApiContractTest {

    @Autowired
    MockMvc mvc;

    @Test
    void employeeList() throws Exception {
        assertGolden("/api/employees", "employees-list");
    }

    @Test
    void pendingLeave() throws Exception {
        assertGolden("/api/leave/pending", "pending-leave");
    }

    @ParameterizedTest
    @ValueSource(ints = {1, 2, 3, 4, 5, 6})
    void employee(int id) throws Exception {
        assertGolden("/api/employees/" + id, "employee-" + id);
    }

    @ParameterizedTest
    @ValueSource(ints = {1, 2, 3, 4, 5, 6})
    void payslip(int id) throws Exception {
        assertGolden("/api/payroll/payslip/" + id, "payslip-" + id);
    }

    @Test
    void unknownAndMalformedIdsKeepLegacyStatusCodes() throws Exception {
        mvc.perform(get("/api/employees/999")).andExpect(status().isNotFound());
        mvc.perform(get("/api/employees/abc")).andExpect(status().isBadRequest());
        mvc.perform(get("/api/payroll/payslip/999")).andExpect(status().isNotFound());
    }

    @ParameterizedTest
    @ValueSource(strings = {"/api/employees/", "/api/employees/1/", "/api/payroll/payslip/1/", "/api/leave/pending/", "/dashboard/"})
    void trailingSlashUrlsStillResolve(String path) throws Exception {
        mvc.perform(get(path)).andExpect(status().isOk());
    }

    private void assertGolden(String path, String golden) throws Exception {
        var expected = new ClassPathResource("golden/api/" + golden + ".json").getContentAsString(StandardCharsets.UTF_8);
        mvc.perform(get(path)).andExpect(status().isOk()).andExpect(content().json(expected, true));
    }
}
