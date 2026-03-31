package be.kdg.gc2bbackend.activitymanagement.infrastructure;

import be.kdg.gc2bbackend.activitymanagement.domain.ActivityStatus;
import be.kdg.gc2bbackend.activitymanagement.domain.ActivityType;
import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "activities")
public class ActivityJpaEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "institution_id")
    private Integer institutionId;

    @Column(nullable = false)
    private String title;

    private String description;
    private String location;

    @Column(name = "location_lat")
    private Double locationLat;

    @Column(name = "location_lng")
    private Double locationLng;

    @Enumerated(EnumType.STRING)
    @Column(name = "activity_type", nullable = false)
    private ActivityType activityType;

    @Column(name = "start_date_time", nullable = false)
    private LocalDateTime startDateTime;

    @Column(name = "end_date_time", nullable = false)
    private LocalDateTime endDateTime;

    @Column(name = "created_by", nullable = false)
    private Integer createdBy;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(nullable = false)
    private boolean active;

    @Column(name = "custom_type", length = 100)
    private String customType;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ActivityStatus status;

    @Column(name = "image_url", length = 500)
    private String imageUrl;

    @Column(name = "rejection_reason", length = 500)
    private String rejectionReason;

    @Column(name = "reviewed_at")
    private LocalDateTime reviewedAt;

    @Column(name = "reviewed_by")
    private Integer reviewedBy;

    protected ActivityJpaEntity() {}

    public ActivityJpaEntity(Integer institutionId, String title, String description,
                             String location, ActivityType activityType,
                             LocalDateTime startDateTime, LocalDateTime endDateTime,
                             Integer createdBy, LocalDateTime createdAt, boolean active,ActivityStatus status) {
        this.institutionId = institutionId;
        this.title = title;
        this.description = description;
        this.location = location;
        this.activityType = activityType;
        this.startDateTime = startDateTime;
        this.endDateTime = endDateTime;
        this.createdBy = createdBy;
        this.createdAt = createdAt;
        this.active = active;
        this.status = status;

    }

    public Integer getId() { return id; }
    public Integer getInstitutionId() { return institutionId; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public String getLocation() { return location; }
    public Double getLocationLat() { return locationLat; }
    public Double getLocationLng() { return locationLng; }
    public ActivityType getActivityType() { return activityType; }
    public LocalDateTime getStartDateTime() { return startDateTime; }
    public LocalDateTime getEndDateTime() { return endDateTime; }
    public Integer getCreatedBy() { return createdBy; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public boolean isActive() { return active; }

    public void setTitle(String title) { this.title = title; }
    public void setDescription(String description) { this.description = description; }
    public void setLocation(String location) { this.location = location; }
    public void setLocationLat(Double locationLat) { this.locationLat = locationLat; }
    public void setLocationLng(Double locationLng) { this.locationLng = locationLng; }
    public void setStartDateTime(LocalDateTime startDateTime) { this.startDateTime = startDateTime; }
    public void setEndDateTime(LocalDateTime endDateTime) { this.endDateTime = endDateTime; }
    public void setActive(boolean active) { this.active = active; }
    public String getCustomType() { return customType; }
    public void setCustomType(String customType) { this.customType = customType; }
    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }

    public ActivityStatus getStatus() { return status; }
    public String getRejectionReason() { return rejectionReason; }
    public LocalDateTime getReviewedAt() { return reviewedAt; }
    public Integer getReviewedBy() { return reviewedBy; }

    public void setStatus(ActivityStatus status) { this.status = status; }
    public void setRejectionReason(String rejectionReason) { this.rejectionReason = rejectionReason; }
    public void setReviewedAt(LocalDateTime reviewedAt) { this.reviewedAt = reviewedAt; }
    public void setReviewedBy(Integer reviewedBy) { this.reviewedBy = reviewedBy; }
}