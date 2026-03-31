package be.kdg.gc2bbackend.travelcoordination.api;

import be.kdg.gc2bbackend.shared.domain.ActivityLocationInfo;
import be.kdg.gc2bbackend.shared.domain.UserInfo;
import be.kdg.gc2bbackend.travelcoordination.application.TravelPlanService;
import be.kdg.gc2bbackend.travelcoordination.domain.TravelPlan;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.ZoneOffset;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

@RestController
@RequestMapping("/api/travel-plans")
public class TravelPlanController {

    private final TravelPlanService travelPlanService;

    public TravelPlanController(TravelPlanService travelPlanService) {
        this.travelPlanService = travelPlanService;
    }

    @GetMapping
    public List<TravelPlanResponse> getAll() {
        List<TravelPlan> plans = travelPlanService.findAll();
        return toResponseList(plans);
    }

    @GetMapping("/{id}")
    public TravelPlanResponse getById(@PathVariable Integer id) {
        TravelPlan plan = travelPlanService.findById(id);
        return toResponse(plan);
    }

    @GetMapping("/activity/{activityId}")
    public List<TravelPlanResponse> getByActivity(@PathVariable Integer activityId) {
        List<TravelPlan> plans = travelPlanService.findByActivity(activityId);
        return toResponseList(plans);
    }


    private List<TravelPlanResponse> toResponseList(List<TravelPlan> plans) {
        Set<Integer> userIds = new HashSet<>();
        Set<Integer> activityIds = new HashSet<>();
        plans.forEach(p -> {
            userIds.add(p.getCreatedBy());
            p.getMembers().forEach(m -> userIds.add(m.getUserId()));
            activityIds.add(p.getActivityId());
        });

        Map<Integer, UserInfo> userInfos = travelPlanService.resolveUserInfos(userIds);
        Map<Integer, ActivityLocationInfo> locationInfos = travelPlanService.resolveActivityLocationInfos(activityIds);

        return plans.stream()
                .map(plan -> {
                    List<TravelPlanMemberResponse> memberResponses = plan.getMembers().stream()
                            .map(m -> {
                                UserInfo info = userInfos.get(m.getUserId());
                                return TravelPlanMemberResponse.from(m,
                                        info != null ? info.name() : "Unknown",
                                        info != null ? info.profilePictureUrl() : null);
                            })
                            .toList();
                    ActivityLocationInfo info = locationInfos.get(plan.getActivityId());
                    String activityName = info != null ? info.name() : null;
                    String address = info != null ? info.address() : null;
                    Double lat = info != null ? info.lat() : null;
                    Double lng = info != null ? info.lng() : null;
                    UserInfo creator = userInfos.get(plan.getCreatedBy());
                    return TravelPlanResponse.from(plan,
                            creator != null ? creator.name() : "Unknown",
                            creator != null ? creator.profilePictureUrl() : null,
                            activityName, address, lat, lng, memberResponses);
                })
                .toList();
    }

    private TravelPlanResponse toResponse(TravelPlan plan) {
        Set<Integer> userIds = new HashSet<>();
        userIds.add(plan.getCreatedBy());
        plan.getMembers().forEach(m -> userIds.add(m.getUserId()));
        Map<Integer, UserInfo> userInfos = travelPlanService.resolveUserInfos(userIds);
        List<TravelPlanMemberResponse> memberResponses = plan.getMembers().stream()
                .map(m -> {
                    UserInfo info = userInfos.get(m.getUserId());
                    return TravelPlanMemberResponse.from(m,
                            info != null ? info.name() : "Unknown",
                            info != null ? info.profilePictureUrl() : null);
                })
                .toList();
        ActivityLocationInfo info = travelPlanService.resolveActivityLocationInfos(Set.of(plan.getActivityId())).get(plan.getActivityId());
        String activityName = info != null ? info.name() : null;
        String address = info != null ? info.address() : null;
        Double lat = info != null ? info.lat() : null;
        Double lng = info != null ? info.lng() : null;
        UserInfo creator = userInfos.get(plan.getCreatedBy());
        return TravelPlanResponse.from(plan,
                creator != null ? creator.name() : "Unknown",
                creator != null ? creator.profilePictureUrl() : null,
                activityName, address, lat, lng, memberResponses);
    }

    @PostMapping
    public ResponseEntity<TravelPlanResponse> create(@Valid @RequestBody CreateTravelPlanRequest request) {
        TravelPlan plan = travelPlanService.create(
                request.activityId(),
                request.transportMode(),
                request.departureLocation(),
                request.departureLat(),
                request.departureLng(),
                request.departureTime().atOffset(ZoneOffset.UTC).toLocalDateTime(),
                request.maxGroupSize(),
                request.notes(),
                request.costSharingEnabled()
        );
        return ResponseEntity.status(HttpStatus.CREATED).body(toResponse(plan));
    }

    @PutMapping("/{id}")
    public TravelPlanResponse update(@PathVariable Integer id,
                                     @Valid @RequestBody UpdateTravelPlanRequest request) {
        return toResponse(travelPlanService.update(
                id,
                request.departureLocation(),
                request.departureLat(),
                request.departureLng(),
                request.departureTime().atOffset(ZoneOffset.UTC).toLocalDateTime(),
                request.maxGroupSize(),
                request.notes()
        ));
    }

    @PostMapping("/{id}/join")
    public TravelPlanResponse join(@PathVariable Integer id) {
        return toResponse(travelPlanService.join(id));
    }

    @PostMapping("/{id}/leave")
    public TravelPlanResponse leave(@PathVariable Integer id) {
        return toResponse(travelPlanService.leave(id));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Integer id) {
        travelPlanService.delete(id);
    }

    @GetMapping("/my-joined")
    public List<TravelPlanResponse> getMyJoined() {
        List<TravelPlan> plans = travelPlanService.findJoinedByCurrentUser();
        return toResponseList(plans);

    }
}