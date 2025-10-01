package com.buildsmart.entity;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "payroll")
public class Payroll {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne(fetch = FetchType.EAGER)  // TO THIS
    @JoinColumn(name = "worker_id", nullable = false)
    private Worker worker;
    
    @Column(nullable = false)
    private Integer month;
    
    @Column(nullable = false)
    private Integer year;
    
    @Column(nullable = false)
    private Double baseSalary;
    
    @Column(nullable = false)
    private Integer workingDays;
    
    @Column(nullable = false)
    private Integer presentDays;
    
    @Column(nullable = false)
    private Integer leaveDays;
    
    @Column(nullable = false)
    private Integer absentDays;
    
    @Column(nullable = false)
    private Double allowances = 0.0;
    
    @Column(nullable = false)
    private Double deductions = 0.0;
    
    @Column(nullable = false)
    private Double overtimePay = 0.0;
    
    @Column(nullable = false)
    private Double netSalary;
    
    @Column(nullable = false, length = 20)
    private String status = "Pending";
    
    @Column(name = "processed_by")
    private String processedBy;
    
    @Column(name = "processed_at")
    private LocalDate processedAt;
    
    @Column(name = "payment_date")
    private LocalDate paymentDate;
    
    @Column(length = 300)
    private String remarks;
    
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDate createdAt;
    
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDate.now();
        calculateNetSalary();
    }
    
    public void calculateNetSalary() {
        double dailyRate = baseSalary / workingDays;
        double earnedSalary = dailyRate * presentDays;
        this.netSalary = earnedSalary + allowances + overtimePay - deductions;
        this.netSalary = Math.round(this.netSalary * 100.0) / 100.0;
    }
    
    public Payroll() {}
    
    public Payroll(Worker worker, Integer month, Integer year, Double baseSalary, 
                   Integer workingDays, Integer presentDays, Integer leaveDays, Integer absentDays) {
        this.worker = worker;
        this.month = month;
        this.year = year;
        this.baseSalary = baseSalary;
        this.workingDays = workingDays;
        this.presentDays = presentDays;
        this.leaveDays = leaveDays;
        this.absentDays = absentDays;
    }
    
    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    
    public Worker getWorker() { return worker; }
    public void setWorker(Worker worker) { this.worker = worker; }
    
    public Integer getMonth() { return month; }
    public void setMonth(Integer month) { this.month = month; }
    
    public Integer getYear() { return year; }
    public void setYear(Integer year) { this.year = year; }
    
    public Double getBaseSalary() { return baseSalary; }
    public void setBaseSalary(Double baseSalary) { 
        this.baseSalary = baseSalary;
        calculateNetSalary();
    }
    
    public Integer getWorkingDays() { return workingDays; }
    public void setWorkingDays(Integer workingDays) { 
        this.workingDays = workingDays;
        calculateNetSalary();
    }
    
    public Integer getPresentDays() { return presentDays; }
    public void setPresentDays(Integer presentDays) { 
        this.presentDays = presentDays;
        calculateNetSalary();
    }
    
    public Integer getLeaveDays() { return leaveDays; }
    public void setLeaveDays(Integer leaveDays) { this.leaveDays = leaveDays; }
    
    public Integer getAbsentDays() { return absentDays; }
    public void setAbsentDays(Integer absentDays) { this.absentDays = absentDays; }
    
    public Double getAllowances() { return allowances; }
    public void setAllowances(Double allowances) { 
        this.allowances = allowances;
        calculateNetSalary();
    }
    
    public Double getDeductions() { return deductions; }
    public void setDeductions(Double deductions) { 
        this.deductions = deductions;
        calculateNetSalary();
    }
    
    public Double getOvertimePay() { return overtimePay; }
    public void setOvertimePay(Double overtimePay) { 
        this.overtimePay = overtimePay;
        calculateNetSalary();
    }
    
    public Double getNetSalary() { return netSalary; }
    public void setNetSalary(Double netSalary) { this.netSalary = netSalary; }
    
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    
    public String getProcessedBy() { return processedBy; }
    public void setProcessedBy(String processedBy) { this.processedBy = processedBy; }
    
    public LocalDate getProcessedAt() { return processedAt; }
    public void setProcessedAt(LocalDate processedAt) { this.processedAt = processedAt; }
    
    public LocalDate getPaymentDate() { return paymentDate; }
    public void setPaymentDate(LocalDate paymentDate) { this.paymentDate = paymentDate; }
    
    public String getRemarks() { return remarks; }
    public void setRemarks(String remarks) { this.remarks = remarks; }
    
    public LocalDate getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDate createdAt) { this.createdAt = createdAt; }
}