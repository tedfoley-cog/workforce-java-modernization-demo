package com.globex.workforce.model;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;
import java.util.Date;

/**
 * A single payroll cycle. Uses {@link java.util.Date} for the period boundaries
 * (modernization target: {@code java.time.LocalDate}).
 */
@Entity
@Table(name = "payroll_runs")
public class PayrollRun {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Temporal(TemporalType.DATE)
    @Column(name = "period_start", nullable = false)
    private Date periodStart;

    @Temporal(TemporalType.DATE)
    @Column(name = "period_end", nullable = false)
    private Date periodEnd;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "run_date")
    private Date runDate;

    @Column(nullable = false)
    private String status;

    public PayrollRun() {
    }

    public PayrollRun(Date periodStart, Date periodEnd, String status) {
        this.periodStart = periodStart;
        this.periodEnd = periodEnd;
        this.status = status;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Date getPeriodStart() {
        return periodStart;
    }

    public void setPeriodStart(Date periodStart) {
        this.periodStart = periodStart;
    }

    public Date getPeriodEnd() {
        return periodEnd;
    }

    public void setPeriodEnd(Date periodEnd) {
        this.periodEnd = periodEnd;
    }

    public Date getRunDate() {
        return runDate;
    }

    public void setRunDate(Date runDate) {
        this.runDate = runDate;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
