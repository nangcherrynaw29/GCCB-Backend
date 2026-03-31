package be.kdg.gc2bbackend.activitymanagement.api;


import jakarta.validation.constraints.NotBlank;

public record RejectEventRequest(
        @NotBlank String reason
) {}
