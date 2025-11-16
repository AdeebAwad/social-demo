package com.app.social_demo.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class ModerationActionRequest {
    
    @NotBlank(message = "Rejection reason is required when rejecting a post")
    private String rejectionReason;
}

