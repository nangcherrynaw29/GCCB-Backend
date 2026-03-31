package be.kdg.gc2bbackend;

import be.kdg.gc2bbackend.activitymanagement.domain.ActivityStatus;
import be.kdg.gc2bbackend.activitymanagement.domain.ActivityType;
import be.kdg.gc2bbackend.activitymanagement.infrastructure.ActivityJpaEntity;
import be.kdg.gc2bbackend.activitymanagement.infrastructure.ActivityJpaRepository;
import be.kdg.gc2bbackend.shared.application.StorageService;
import be.kdg.gc2bbackend.shared.domain.CurrentUser;
import be.kdg.gc2bbackend.shared.domain.Role;
import be.kdg.gc2bbackend.travelcoordination.application.TravelPlanService;
import be.kdg.gc2bbackend.travelcoordination.domain.TransportMode;
import be.kdg.gc2bbackend.travelcoordination.domain.TravelPlan;
import be.kdg.gc2bbackend.travelcoordination.domain.TravelPlanStatus;
import be.kdg.gc2bbackend.travelcoordination.infrastructure.TravelPlanJpaEntity;
import be.kdg.gc2bbackend.travelcoordination.infrastructure.TravelPlanJpaRepository;
import be.kdg.gc2bbackend.usermanagement.infrastructure.UserJpaEntity;
import be.kdg.gc2bbackend.usermanagement.infrastructure.UserJpaRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.WebApplicationContext;

import java.time.Instant;
import java.time.LocalDateTime;
import java.util.Map;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class TravelPlanControllerIntegrationTest {

    @TestConfiguration
    static class TestConfig {
        @Bean @Primary
        CurrentUser currentUser() { return mock(CurrentUser.class); }

        @Bean @Primary
        StorageService storageService() { return mock(StorageService.class); }
    }

    @Autowired private WebApplicationContext context;
    @Autowired private TravelPlanJpaRepository travelPlanJpaRepository;
    @Autowired private UserJpaRepository userJpaRepository;
    @Autowired private ActivityJpaRepository activityJpaRepository;
    @Autowired private CurrentUser currentUser;
    @Autowired private TravelPlanService travelPlanService;

    private MockMvc mockMvc;
    private UserJpaEntity student;
    private ActivityJpaEntity activity;
    private TravelPlanJpaEntity travelPlan;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.webAppContextSetup(context).apply(springSecurity()).build();

        student = userJpaRepository.save(new UserJpaEntity(
                "student@test.com", "Student", "User", Role.STUDENT,
                1, null, null, LocalDateTime.now(), true
        ));

        activity = activityJpaRepository.save(new ActivityJpaEntity(
                1, "Test Activity", "Description", "Location",
                ActivityType.EVENT,
                LocalDateTime.now().plusDays(1), LocalDateTime.now().plusDays(2),
                student.getId(), LocalDateTime.now(), true, ActivityStatus.APPROVED
        ));

        travelPlan = travelPlanJpaRepository.save(new TravelPlanJpaEntity(
                activity.getId(), student.getId(), TransportMode.CAR,
                "KDG Campus", LocalDateTime.now().plusDays(1),
                4, "Test notes", TravelPlanStatus.OPEN,
                LocalDateTime.now(), false
        ));

        when(currentUser.getId()).thenReturn(student.getId());
    }

    @Test
    @WithMockUser(username = "student@test.com", roles = "STUDENT")
    void getAll_authenticated_shouldReturn200() throws Exception {
        mockMvc.perform(get("/api/travel-plans"))
                .andExpect(status().isOk());
    }

    @Test
    void getAll_unauthenticated_shouldReturn401() throws Exception {
        mockMvc.perform(get("/api/travel-plans"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @WithMockUser(username = "student@test.com", roles = "STUDENT")
    void getById_exists_shouldReturn200() throws Exception {
        mockMvc.perform(get("/api/travel-plans/" + travelPlan.getId()))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser(username = "student@test.com", roles = "STUDENT")
    void getById_notExists_shouldReturn404() throws Exception {
        mockMvc.perform(get("/api/travel-plans/99999"))
                .andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser(username = "student@test.com", roles = "STUDENT")
    void create_authenticated_shouldReturn201() throws Exception {
        Map<String, Object> request = Map.of(
                "activityId", activity.getId(),
                "transportMode", "CAR",
                "departureLocation", "Central Station",
                "departureLat", 51.2194,
                "departureLng", 4.4025,
                "departureTime", Instant.now().plusSeconds(86400).toString(),
                "maxGroupSize", 3,
                "notes", "Pick up at station",
                "costSharingEnabled", false
        );

        mockMvc.perform(post("/api/travel-plans")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(new tools.jackson.databind.ObjectMapper().writeValueAsString(request)))
                .andExpect(status().isCreated());
    }
    @Test
    @WithMockUser(username = "student@test.com", roles = "STUDENT")
    void join_shouldReturn200() throws Exception {
        UserJpaEntity other = userJpaRepository.save(new UserJpaEntity(
                "other@test.com", "Other", "User", Role.STUDENT,
                1, null, null, LocalDateTime.now(), true
        ));

        // Create plan via service as other
        when(currentUser.getId()).thenReturn(other.getId());
        when(currentUser.getRole()).thenReturn(Role.STUDENT);
        TravelPlan otherPlan = travelPlanService.create(
                activity.getId(), TransportMode.CAR, "Other Location",
                null, null,
                LocalDateTime.now().plusDays(1).minusHours(1),
                4, null, false
        );

        // Switch back to student for the join
        when(currentUser.getId()).thenReturn(student.getId());
        when(currentUser.getRole()).thenReturn(Role.STUDENT);

        mockMvc.perform(post("/api/travel-plans/" + otherPlan.getId() + "/join"))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser(username = "student@test.com", roles = "STUDENT")
    void leave_shouldReturn200() throws Exception {
        UserJpaEntity other = userJpaRepository.save(new UserJpaEntity(
                "other@test.com", "Other", "User", Role.STUDENT,
                1, null, null, LocalDateTime.now(), true
        ));

        // Create plan as other
        when(currentUser.getId()).thenReturn(other.getId());
        when(currentUser.getRole()).thenReturn(Role.STUDENT);
        TravelPlan otherPlan = travelPlanService.create(
                activity.getId(), TransportMode.CAR, "Other Location",
                null, null,
                LocalDateTime.now().plusDays(1).minusHours(1),
                4, null, false
        );

        // Join as student
        when(currentUser.getId()).thenReturn(student.getId());
        when(currentUser.getRole()).thenReturn(Role.STUDENT);
        travelPlanService.join(otherPlan.getId());

        // Now leave
        mockMvc.perform(post("/api/travel-plans/" + otherPlan.getId() + "/leave"))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser(username = "student@test.com", roles = "STUDENT")
    void delete_asCreator_shouldReturn204() throws Exception {
        mockMvc.perform(delete("/api/travel-plans/" + travelPlan.getId()))
                .andExpect(status().isNoContent());
    }
}