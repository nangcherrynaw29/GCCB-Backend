package be.kdg.gc2bbackend.usermanagement.events;

public record UserDeletedEvent(Integer userId, Integer deletedBy) {}