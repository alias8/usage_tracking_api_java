package org.example.dto;

import jakarta.persistence.Embeddable;

@Embeddable
public class Plan {
    private int apiCallsLimitPerHour;

    // Constructors
    public Plan() {
    }

    public int getApiCallsLimitPerHour() {
        return apiCallsLimitPerHour;
    }
}
