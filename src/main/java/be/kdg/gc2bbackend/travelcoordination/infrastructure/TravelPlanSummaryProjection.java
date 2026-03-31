package be.kdg.gc2bbackend.travelcoordination.infrastructure;

public interface TravelPlanSummaryProjection {
    Integer getId();
    Integer getActivityId();
    String getActivityTitle();
    String getTransportMode();
    Integer getCreatedBy();
}
