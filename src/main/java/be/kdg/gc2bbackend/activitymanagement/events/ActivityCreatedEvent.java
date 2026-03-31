package be.kdg.gc2bbackend.activitymanagement.events;

public record ActivityCreatedEvent(Integer activityId, Integer institutionId) {}