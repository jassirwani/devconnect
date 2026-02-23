package com.portal.devconnect.dto.admin;

import jakarta.validation.constraints.NotBlank;

public class AdminDecisionRequest {
    @NotBlank
    private String decision;

    public String getDecision() {
        return decision;
    }

    public void setDecision(String decision) {
        this.decision = decision;
    }
}
