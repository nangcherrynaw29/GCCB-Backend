package be.kdg.gc2bbackend.activitymanagement.api;


import be.kdg.gc2bbackend.activitymanagement.application.ActivityService;
import be.kdg.gc2bbackend.activitymanagement.application.AdminActivityService;
import be.kdg.gc2bbackend.activitymanagement.domain.Activity;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/admin/activity")
@PreAuthorize("hasRole('ADMIN') or hasRole('SUPERADMIN')")
public class AdminActivityController {

    private final AdminActivityService adminActivityService;
    private final ActivityService activityService;

    public AdminActivityController(AdminActivityService adminActivityService,
                                   ActivityService activityService) {
        this.adminActivityService = adminActivityService;
        this.activityService = activityService;
    }

    @GetMapping
    public List<ActivityResponse> getAllActivities() {
        return toResponseList(adminActivityService.getAllActivities());
    }

    @GetMapping("/pending")
    public List<ActivityResponse> getPendingActivities() {
        return toResponseList(adminActivityService.getPendingActivity());
    }

    @GetMapping("/completed")
    public List<ActivityResponse> getCompletedActivities() {
        return toResponseList(adminActivityService.getCompletedActivities());
    }

    @PostMapping("/{id}/approve")
    public ActivityResponse approveActivity(@PathVariable Integer id) {
        Activity activity = adminActivityService.approveActivity(id);
        return ActivityResponse.from(activity, activityService.resolveCreatorName(activity.getCreatedBy()), 0);
    }

    @PostMapping("/{id}/reject")
    public ActivityResponse rejectActivity(@PathVariable Integer id,
                                           @Valid @RequestBody RejectEventRequest request) {
        Activity activity = adminActivityService.rejectEvent(id, request.reason());
        return ActivityResponse.from(activity, activityService.resolveCreatorName(activity.getCreatedBy()), 0);
    }

    private List<ActivityResponse> toResponseList(List<Activity> activities) {
        Map<Integer, String> names = activityService.resolveNames(
                activities.stream().map(Activity::getCreatedBy).collect(Collectors.toSet()));
        return activities.stream()
                .map(a -> ActivityResponse.from(a, names.getOrDefault(a.getCreatedBy(), "Unknown"), 0))
                .toList();
    }
}
