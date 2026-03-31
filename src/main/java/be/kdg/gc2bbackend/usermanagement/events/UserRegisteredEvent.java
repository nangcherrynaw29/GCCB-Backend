package be.kdg.gc2bbackend.usermanagement.events;

public record UserRegisteredEvent(Integer userId, Integer institutionId) {}