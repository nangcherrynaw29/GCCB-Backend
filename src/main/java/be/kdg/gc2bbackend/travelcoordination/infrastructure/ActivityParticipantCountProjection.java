package be.kdg.gc2bbackend.travelcoordination.infrastructure;

public interface ActivityParticipantCountProjection {
    Integer getActivityId();
    Integer getParticipantCount();
}