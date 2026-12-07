package com.globex.workforce.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.LocalDate;
import java.time.LocalDateTime;

/** Replaces the legacy {@code String} status and {@code DRAFT}/{@code FINALIZED} constants with an enum. */
@Entity
@Table(name = "payroll_runs")
public class PayrollRun {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "period_start", nullable = false)
    private LocalDate periodStart;

    @Column(name = "period_end", nullable = false)
    private LocalDate periodEnd;

    @Column(name = "run_date")
    private LocalDateTime runDate;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private PayrollRunStatus status;

    protected PayrollRun() {
    }

    public PayrollRun(LocalDate periodStart, LocalDate periodEnd, PayrollRunStatus status) {
        this.periodStart = periodStart;
        this.periodEnd = periodEnd;
        this.status = status;
    }

    public Long getId() {
        return id;
    }

    public LocalDate getPeriodStart() {
        return periodStart;
    }

    public LocalDate getPeriodEnd() {
        return periodEnd;
    }

    public LocalDateTime getRunDate() {
        return runDate;
    }

    public PayrollRunStatus getStatus() {
        return status;
    }
}
