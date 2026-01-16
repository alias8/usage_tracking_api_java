package org.example.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;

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

    // Constructors
    public User() {
    }

    public UUID getUserId() {
        return userId;
    }

    public Plan getPlan() {
        return plan;
    }

    public int getCurrentApiCalls() {
        return currentApiCalls;
    }
}
