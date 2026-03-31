package be.kdg.gc2bbackend;

import be.kdg.gc2bbackend.activitymanagement.domain.ActivityStatus;
import be.kdg.gc2bbackend.activitymanagement.domain.ActivityType;
import be.kdg.gc2bbackend.activitymanagement.infrastructure.ActivityJpaEntity;
import be.kdg.gc2bbackend.activitymanagement.infrastructure.ActivityJpaRepository;
import be.kdg.gc2bbackend.shared.application.StorageService;
import be.kdg.gc2bbackend.shared.domain.CurrentUser;
import be.kdg.gc2bbackend.shared.domain.Role;
import be.kdg.gc2bbackend.shared.domain.UserStatus;
import be.kdg.gc2bbackend.usermanagement.infrastructure.UserJpaEntity;
import be.kdg.gc2bbackend.usermanagement.infrastructure.UserJpaRepository;
import org.junit.jupiter.api.BeforeEach;
import tools.jackson.databind.ObjectMapper;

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

import java.time.LocalDateTime;
import java.util.Map;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class ActivityControllerIntegrationTest {

    @Autowired
    private WebApplicationContext context;
    @Autowired
    private ObjectMapper objectMapper;
    @Autowired
    private ActivityJpaRepository activityJpaRepository;
    @Autowired
    private UserJpaRepository userJpaRepository;
    @Autowired
    private CurrentUser currentUser;
    private MockMvc mockMvc;
    private UserJpaEntity student;
    private UserJpaEntity admin;
    private ActivityJpaEntity approvedActivity;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.webAppContextSetup(context).apply(springSecurity()).build();

        student = new UserJpaEntity("student@test.com", "John", "Doe", Role.STUDENT, 1, null, null, LocalDateTime.now(), true);
        student.setStatus(UserStatus.APPROVED);
        student = userJpaRepository.save(student);

        admin = new UserJpaEntity("admin@test.com", "Admin", "User", Role.ADMIN, 1, null, null, LocalDateTime.now(), true);
        admin.setStatus(UserStatus.APPROVED);
        admin = userJpaRepository.save(admin);

        approvedActivity = new ActivityJpaEntity(1, "Test Activity", "Description", "KDG Campus", ActivityType.EVENT, LocalDateTime.now().plusDays(1), LocalDateTime.now().plusDays(2), student.getId(), LocalDateTime.now(), true, ActivityStatus.APPROVED);
        approvedActivity = activityJpaRepository.save(approvedActivity);

        when(currentUser.getId()).thenReturn(student.getId());
        when(currentUser.getRole()).thenReturn(Role.STUDENT);
        when(currentUser.getEmail()).thenReturn("student@test.com");
        when(currentUser.isAuthenticated()).thenReturn(true);
    }

    @Test
    @WithMockUser(username = "student@test.com", roles = "STUDENT")
    void getActivities_authenticated_shouldReturn200() throws Exception {
        mockMvc.perform(get("/api/activities")).andExpect(status().isOk()).andExpect(jsonPath("$").isArray());
    }

    @Test
    void getActivities_unauthenticated_shouldReturn401() throws Exception {
        mockMvc.perform(get("/api/activities")).andExpect(status().isUnauthorized());
    }

    @Test
    @WithMockUser(username = "student@test.com", roles = "STUDENT")
    void createActivity_asStudent_shouldReturn201() throws Exception {
        Map<String, Object> request = Map.of("title", "New Activity", "description", "Description", "location", "KDG Campus", "activityType", "EVENT", "startDateTime", LocalDateTime.now().plusDays(1).atZone(java.time.ZoneOffset.UTC).toInstant().toString(), "endDateTime", LocalDateTime.now().plusDays(2).atZone(java.time.ZoneOffset.UTC).toInstant().toString());

        mockMvc.perform(post("/api/activities").contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(request))).andExpect(status().isCreated());
    }

    @Test
    @WithMockUser(username = "student@test.com", roles = "STUDENT")
    void getActivityById_exists_shouldReturn200() throws Exception {
        mockMvc.perform(get("/api/activities/" + approvedActivity.getId())).andExpect(status().isOk()).andExpect(jsonPath("$.title").value("Test Activity"));
    }

    @Test
    @WithMockUser(username = "student@test.com", roles = "STUDENT")
    void getActivityById_notExists_shouldReturn404() throws Exception {
        mockMvc.perform(get("/api/activities/99999")).andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser(username = "admin@test.com", roles = "ADMIN")
    void approveActivity_asAdmin_shouldReturn200() throws Exception {
        when(currentUser.getId()).thenReturn(admin.getId());
        when(currentUser.getRole()).thenReturn(Role.ADMIN);
        when(currentUser.getEmail()).thenReturn("admin@test.com");

        ActivityJpaEntity pendingActivity = new ActivityJpaEntity(1, "Pending Activity", "Description", "KDG Campus", ActivityType.EVENT, LocalDateTime.now().plusDays(1), LocalDateTime.now().plusDays(2), student.getId(), LocalDateTime.now(), true, ActivityStatus.PENDING);
        pendingActivity = activityJpaRepository.save(pendingActivity);

        mockMvc.perform(post("/api/admin/activity/" + pendingActivity.getId() + "/approve")).andExpect(status().isOk());
    }

    @Test
    @WithMockUser(username = "student@test.com", roles = "STUDENT")
    void approveActivity_asStudent_shouldReturn403() throws Exception {
        mockMvc.perform(post("/api/admin/activity/" + approvedActivity.getId() + "/approve")).andExpect(status().isForbidden());
    }

    @TestConfiguration
    static class TestConfig {
        @Bean
        @Primary
        CurrentUser currentUser() {
            return mock(CurrentUser.class);
        }

        @Bean
        @Primary
        StorageService storageService() {
            return mock(StorageService.class);
        }
    }
}