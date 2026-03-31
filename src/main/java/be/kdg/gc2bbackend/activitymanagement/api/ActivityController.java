package be.kdg.gc2bbackend.activitymanagement.api;

import be.kdg.gc2bbackend.activitymanagement.application.ActivityService;
import be.kdg.gc2bbackend.activitymanagement.domain.Activity;
import be.kdg.gc2bbackend.shared.application.TravelPlanQueryService;
import be.kdg.gc2bbackend.shared.application.StorageService;
import jakarta.validation.Valid;
import net.coobird.thumbnailator.Thumbnails;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;

import java.time.ZoneOffset;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/activities")
public class ActivityController {

    private static final Set<String> ALLOWED_TYPES = Set.of("image/jpeg", "image/png", "image/webp");

    private final ActivityService activityService;
    private final TravelPlanQueryService travelPlanQueryService;
    private final StorageService storageService;

    public ActivityController(ActivityService activityService,
                              TravelPlanQueryService travelPlanQueryService,
                              StorageService storageService) {
        this.activityService = activityService;
        this.travelPlanQueryService = travelPlanQueryService;
        this.storageService = storageService;
    }

    @GetMapping
    public List<ActivityResponse> getAll() {
        return toResponseListWithCounts(activityService.findAll());
    }

    @GetMapping("/my")
    public List<ActivityResponse> getMyActivities() {
        return toResponseList(activityService.findMyActivities());
    }

    @GetMapping("/my-participated")
    public List<ActivityResponse> getMyParticipatedActivities() {
        return toResponseList(activityService.findMyParticipatedActivities());
    }

    @GetMapping("/{id}")
    public ActivityResponse getById(@PathVariable Integer id) {
        Activity activity = activityService.findById(id);
        return ActivityResponse.from(activity,
                activityService.resolveCreatorName(activity.getCreatedBy()), 0);
    }

    @PostMapping
    public ResponseEntity<ActivityResponse> create(@Valid @RequestBody CreateActivityRequest request) {
        Activity activity = activityService.create(
                request.title(),
                request.description(),
                request.location(),
                request.locationLat(),
                request.locationLng(),
                request.activityType(),
                request.customType(),
                request.startDateTime().atOffset(ZoneOffset.UTC).toLocalDateTime(),
                request.endDateTime().atOffset(ZoneOffset.UTC).toLocalDateTime()
        );
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ActivityResponse.from(activity,
                        activityService.resolveCreatorName(activity.getCreatedBy()), 0));
    }

    @PutMapping("/{id}")
    public ActivityResponse update(@PathVariable Integer id,
                                   @Valid @RequestBody UpdateActivityRequest request) {
        Activity activity = activityService.update(id, request.title(), request.description(),
                request.location(), request.locationLat(), request.locationLng(),
                request.startDateTime().atOffset(ZoneOffset.UTC).toLocalDateTime(), request.endDateTime().atOffset(ZoneOffset.UTC).toLocalDateTime());
        return ActivityResponse.from(activity,
                activityService.resolveCreatorName(activity.getCreatedBy()), 0);
    }

    @PostMapping("/{id}/reactivate")
    public ActivityResponse reactivate(@PathVariable Integer id,
                                       @Valid @RequestBody UpdateActivityRequest request) {
        Activity activity = activityService.reactivate(
                id, request.title(), request.description(), request.location(),
                request.locationLat(), request.locationLng(),
                request.startDateTime().atOffset(ZoneOffset.UTC).toLocalDateTime(), request.endDateTime().atOffset(ZoneOffset.UTC).toLocalDateTime());
        return ActivityResponse.from(activity, activityService.resolveCreatorName(activity.getCreatedBy()), 0);
    }

    @PostMapping(value = "/{id}/image", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ActivityResponse uploadImage(@PathVariable Integer id,
                                        @RequestParam("file") MultipartFile file) {
        if (file.isEmpty())
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "File is empty");
        if (file.getSize() > 5 * 1024 * 1024)
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "File size must not exceed 5MB");
        if (!ALLOWED_TYPES.contains(file.getContentType()))
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Only JPEG, PNG and WebP images are allowed");

        try {
            ByteArrayOutputStream output = new ByteArrayOutputStream();
            Thumbnails.of(file.getInputStream())
                    .size(800, 600)
                    .keepAspectRatio(true)
                    .outputFormat("JPEG")
                    .outputQuality(0.85)
                    .toOutputStream(output);
            byte[] processed = output.toByteArray();
            String url = storageService.upload(
                    "activity-images/" + id + ".jpg",
                    new ByteArrayInputStream(processed),
                    processed.length,
                    "image/jpeg"
            );
            Activity activity = activityService.setImageUrl(id, url);
            return ActivityResponse.from(activity, activityService.resolveCreatorName(activity.getCreatedBy()), 0);
        } catch (IOException e) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Failed to upload image");
        }
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Integer id) {
        activityService.delete(id);
    }

    private List<ActivityResponse> toResponseList(List<Activity> activities) {
        Map<Integer, String> names = activityService.resolveNames(
                activities.stream().map(Activity::getCreatedBy).collect(Collectors.toSet()));
        return activities.stream()
                .map(a -> ActivityResponse.from(a, names.getOrDefault(a.getCreatedBy(), "Unknown"), 0))
                .toList();
    }

    private List<ActivityResponse> toResponseListWithCounts(List<Activity> activities) {
        Map<Integer, String> names = activityService.resolveNames(
                activities.stream().map(Activity::getCreatedBy).collect(Collectors.toSet()));
        Set<Integer> activityIds = activities.stream()
                .map(Activity::getId).collect(Collectors.toSet());
        Map<Integer, Integer> counts = travelPlanQueryService
                .countParticipantsByActivityIds(activityIds);
        return activities.stream()
                .map(a -> ActivityResponse.from(a,
                        names.getOrDefault(a.getCreatedBy(), "Unknown"),
                        counts.getOrDefault(a.getId(), 0)))
                .toList();
    }
}