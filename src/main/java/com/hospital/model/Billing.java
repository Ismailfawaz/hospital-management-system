package com.hospital.model;

import java.math.BigDecimal;
import java.time.LocalDate;

public class Billing {
    private int id;
    private int patientId;
    private int appointmentId;
    private BigDecimal amount;
    private String paymentStatus; // PENDING, PAID, PARTIAL
    private LocalDate billingDate;
    private String description;
    
    public Billing() {}
    
    public Billing(int patientId, int appointmentId, BigDecimal amount, String description) {
        this.patientId = patientId;
        this.appointmentId = appointmentId;
        this.amount = amount;
        this.description = description;
        this.billingDate = LocalDate.now();
        this.paymentStatus = "PENDING";
    }
    
    public int getId() {
        return id;
    }
    
    public void setId(int id) {
        this.id = id;
    }
    
    public int getPatientId() {
        return patientId;
    }
    
    public void setPatientId(int patientId) {
        this.patientId = patientId;
    }
    
    public int getAppointmentId() {
        return appointmentId;
    }
    
    public void setAppointmentId(int appointmentId) {
        this.appointmentId = appointmentId;
    }
    
    public BigDecimal getAmount() {
        return amount;
    }
    
    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }
    
    public String getPaymentStatus() {
        return paymentStatus;
    }
    
    public void setPaymentStatus(String paymentStatus) {
        this.paymentStatus = paymentStatus;
    }
    
    public LocalDate getBillingDate() {
        return billingDate;
    }
    
    public void setBillingDate(LocalDate billingDate) {
        this.billingDate = billingDate;
    }
    
    public String getDescription() {
        return description;
    }
    
    public void setDescription(String description) {
        this.description = description;
    }
}
