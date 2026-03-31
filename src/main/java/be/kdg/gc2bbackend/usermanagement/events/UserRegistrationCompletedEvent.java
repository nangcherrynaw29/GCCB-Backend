package be.kdg.gc2bbackend.usermanagement.events;

public record UserRegistrationCompletedEvent(Integer userId, Integer institutionId) {}