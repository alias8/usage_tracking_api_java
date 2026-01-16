package org.example.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;

import java.util.UUID;

@Entity
@Table(name = "plans")
public class Plan {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(updatable = false)
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private UUID planId;

    private String planName;
    private int apiCallsLimitPerHour;

    public UUID getPlanId() {
        return planId;
    }

    public void setPlanId(UUID planId) {
        this.planId = planId;
    }

    public String getPlanName() {
        return planName;
    }

    public void setPlanName(String planName) {
        this.planName = planName;
    }

    public int getApiCallsLimitPerHour() {
        return apiCallsLimitPerHour;
    }

    public void setApiCallsLimitPerHour(int apiCallsLimitPerHour) {
        this.apiCallsLimitPerHour = apiCallsLimitPerHour;
    }
}
