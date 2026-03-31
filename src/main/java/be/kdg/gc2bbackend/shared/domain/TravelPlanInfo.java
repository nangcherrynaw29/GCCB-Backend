package be.kdg.gc2bbackend.shared.domain;

public record TravelPlanInfo(Integer id, Integer activityId, String activityTitle, String transportMode, Integer createdBy) {}