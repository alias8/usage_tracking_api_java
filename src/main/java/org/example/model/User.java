package org.example.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;

import java.time.Instant;
import java.util.Date;
import java.util.UUID;

@Entity
@Table(name = "users")
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(updatable = false)
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private UUID userId;

    @ManyToOne
    @JoinColumn(name = "plan_id")
    private Plan plan;

    private int currentApiCalls;
    private Instant rateLimitWindowStart;

    // Token bucket fields
    private Double availableTokens;
    private Instant lastTokenRefillTime;

    private BillingCycle billingCycle;
    private Date planStartDate;
    private Date planExpiryDate;

    // Constructors
    public User() {
    }

    public UUID getUserId() {
        return userId;
    }

    public void setUserId(UUID userId) {
        this.userId = userId;
    }

    public Plan getPlan() {
        return plan;
    }

    public void setPlan(Plan plan) {
        this.plan = plan;
    }

    public int getCurrentApiCalls() {
        return currentApiCalls;
    }

    public void setCurrentApiCalls(int currentApiCalls) {
        this.currentApiCalls = currentApiCalls;
    }

    public Instant getRateLimitWindowStart() {
        return rateLimitWindowStart;
    }

    public void setRateLimitWindowStart(Instant rateLimitWindowStart) {
        this.rateLimitWindowStart = rateLimitWindowStart;
    }

    public BillingCycle getBillingCycle() {
        return billingCycle;
    }

    public void setBillingCycle(BillingCycle billingCycle) {
        this.billingCycle = billingCycle;
    }

    public Date getPlanStartDate() {
        return planStartDate;
    }

    public void setPlanStartDate(Date planStartDate) {
        this.planStartDate = planStartDate;
    }

    public Date getPlanExpiryDate() {
        return planExpiryDate;
    }

    public void setPlanExpiryDate(Date planExpiryDate) {
        this.planExpiryDate = planExpiryDate;
    }

    public Double getAvailableTokens() {
        return availableTokens;
    }

    public void setAvailableTokens(Double availableTokens) {
        this.availableTokens = availableTokens;
    }

    public Instant getLastTokenRefillTime() {
        return lastTokenRefillTime;
    }

    public void setLastTokenRefillTime(Instant lastTokenRefillTime) {
        this.lastTokenRefillTime = lastTokenRefillTime;
    }
}
