package be.kdg.gc2bbackend.activitymanagement.domain;

import java.time.LocalDateTime;

public class Activity {

    private Integer id;
    private Integer institutionId;
    private String title;
    private String description;
    private String location;
    private Double locationLat;
    private Double locationLng;
    private ActivityType activityType;
    private LocalDateTime startDateTime;
    private LocalDateTime endDateTime;
    private Integer createdBy;
    private LocalDateTime createdAt;
    private boolean active;
    private String customType;
    private String imageUrl;
    private ActivityStatus status;
    private String rejectionReason;
    private LocalDateTime reviewedAt;
    private Integer reviewedBy;

    public Activity(Integer institutionId, String title, String description,
                    String location, ActivityType activityType,
                    LocalDateTime startDateTime, LocalDateTime endDateTime, Integer createdBy) {

        if (title == null || title.isBlank())
            throw new IllegalArgumentException("Title cannot be blank");
        if (activityType == null)
            throw new IllegalArgumentException("Activity type cannot be null");
        if (startDateTime == null) throw new IllegalArgumentException("Start date is required");
        if (endDateTime == null) throw new IllegalArgumentException("End date is required");
        if (endDateTime.isBefore(startDateTime))
            throw new IllegalArgumentException("End date must be after start date");

        this.institutionId = institutionId;
        this.title = title;
        this.description = description;
        this.location = location;
        this.activityType = activityType;
        this.startDateTime = startDateTime;
        this.endDateTime = endDateTime;
        this.createdBy = createdBy;
        this.createdAt = LocalDateTime.now();
        this.active = true;
        this.status = requiresApproval(activityType) ? ActivityStatus.PENDING : ActivityStatus.APPROVED;

    }

    public void updateDetails(String title, String description, String location) {
        if (title == null || title.isBlank())
            throw new IllegalArgumentException("Title cannot be blank");
        this.title = title;
        this.description = description;
        this.location = location;
    }

    public void deactivate() {
        this.active = false;
    }

    public boolean isOwnedBy(Integer userId) {
        return this.createdBy.equals(userId);
    }

    public Integer getId() {
        return id;
    }

    public Integer getInstitutionId() {
        return institutionId;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public String getLocation() {
        return location;
    }

    public Double getLocationLat() {
        return locationLat;
    }

    public Double getLocationLng() {
        return locationLng;
    }

    public ActivityType getActivityType() {
        return activityType;
    }

    public LocalDateTime getStartDateTime() {
        return startDateTime;
    }

    public LocalDateTime getEndDateTime() {
        return endDateTime;
    }

    public Integer getCreatedBy() {
        return createdBy;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public boolean isActive() {
        return active;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    public void setLocationLat(Double locationLat) {
        this.locationLat = locationLat;
    }

    public void setLocationLng(Double locationLng) {
        this.locationLng = locationLng;
    }

    public void setStartDateTime(LocalDateTime startDateTime) {
        this.startDateTime = startDateTime;
    }

    public void setEndDateTime(LocalDateTime endDateTime) {
        this.endDateTime = endDateTime;
    }

    public String getCustomType() {
        return customType;
    }

    public void setCustomType(String customType) {
        this.customType = customType;
    }

    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }

    private static boolean requiresApproval(ActivityType type) {
        return type == ActivityType.EVENT || type == ActivityType.SPORT || type == ActivityType.OTHER;
    }

    public void reactivate(Integer adminId) {
        if (this.status != ActivityStatus.COMPLETED) {
            throw new IllegalStateException("Only completed activities can be reactivated");
        }
        this.status = ActivityStatus.APPROVED;
        this.reviewedAt = LocalDateTime.now();
        this.reviewedBy = adminId;
    }

    public void complete() {
        if (this.status != ActivityStatus.APPROVED) {
            throw new IllegalStateException("Only approved activities can be completed");
        }
        this.status = ActivityStatus.COMPLETED;
    }

    public void approve(Integer adminId) {
        if (this.status != ActivityStatus.PENDING) {
            throw new IllegalStateException("Only pending activities can be approved");
        }
        this.status = ActivityStatus.APPROVED;
        this.reviewedAt = LocalDateTime.now();
        this.reviewedBy = adminId;
    }

    public void reject(Integer adminId, String reason) {
        if (this.status != ActivityStatus.PENDING) {
            throw new IllegalStateException("Only pending activities can be rejected");
        }
        if (reason == null || reason.isBlank()) {
            throw new IllegalArgumentException("Rejection reason is required");
        }
        this.status = ActivityStatus.REJECTED;
        this.rejectionReason = reason;
        this.reviewedAt = LocalDateTime.now();
        this.reviewedBy = adminId;
    }

    public ActivityStatus getStatus() {
        return status;
    }

    public String getRejectionReason() {
        return rejectionReason;
    }

    public LocalDateTime getReviewedAt() {
        return reviewedAt;
    }

    public Integer getReviewedBy() {
        return reviewedBy;
    }

    public void setStatus(ActivityStatus status) {
        this.status = status;
    }

    public void setRejectionReason(String rejectionReason) {
        this.rejectionReason = rejectionReason;
    }

    public void setReviewedAt(LocalDateTime reviewedAt) {
        this.reviewedAt = reviewedAt;
    }

    public void setReviewedBy(Integer reviewedBy) {
        this.reviewedBy = reviewedBy;
    }
}