package be.kdg.gc2bbackend.activitymanagement.events;

public record ActivityDeletedEvent(Integer activityId, Integer createdBy, String title) {}