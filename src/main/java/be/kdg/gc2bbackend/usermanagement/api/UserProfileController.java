package be.kdg.gc2bbackend.usermanagement.api;

import be.kdg.gc2bbackend.shared.domain.CurrentUser;
import be.kdg.gc2bbackend.shared.application.StorageService;
import be.kdg.gc2bbackend.usermanagement.infrastructure.UserJpaEntity;
import be.kdg.gc2bbackend.usermanagement.infrastructure.UserJpaRepository;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.server.ResponseStatusException;

import net.coobird.thumbnailator.Thumbnails;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.Set;

@RestController
@RequestMapping("/api/users/profile")
public class UserProfileController {

    private static final Set<String> ALLOWED_TYPES = Set.of("image/jpeg", "image/png", "image/webp");

    private final UserJpaRepository userJpaRepository;
    private final CurrentUser currentUser;
    private final StorageService storageService;

    public UserProfileController(UserJpaRepository userJpaRepository, CurrentUser currentUser,
                                 StorageService storageService) {
        this.userJpaRepository = userJpaRepository;
        this.currentUser = currentUser;
        this.storageService = storageService;
    }

    @GetMapping
    public UserProfileResponse getMyProfile() {
        UserJpaEntity user = getAuthenticatedUser();
        return UserProfileResponse.from(user);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('SUPERADMIN')")
    public UserProfileResponse getUserById(@PathVariable Integer id) {
        return UserProfileResponse.from(
                userJpaRepository.findById(id)
                        .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"))
        );
    }

    @PutMapping
    public UserProfileResponse updateMyProfile(@Valid @RequestBody UpdateProfileRequest request) {
        UserJpaEntity user = getAuthenticatedUser();

        user.setPhoneNumber(request.phoneNumber());
        user.setAddress(request.address());
        user.setMajor(request.major());
        user.setYear(request.year());
        user.setBirthdate(request.birthdate());

        userJpaRepository.save(user);
        return UserProfileResponse.from(user);
    }

    @PostMapping(value = "/picture", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public UserProfileResponse uploadProfilePicture(@RequestParam("file") MultipartFile file) {
        if (file.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "File is empty");
        }
        if (file.getSize() > 5 * 1024 * 1024) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "File size must not exceed 5MB");
        }
        if (!ALLOWED_TYPES.contains(file.getContentType())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Only JPEG, PNG and WebP images are allowed");
        }

        UserJpaEntity user = getAuthenticatedUser();
        String blobName = "profile-pictures/" + user.getId() + ".jpg";

        try {
            ByteArrayOutputStream output = new ByteArrayOutputStream();
            Thumbnails.of(file.getInputStream())
                    .size(256, 256)
                    .keepAspectRatio(true)
                    .outputFormat("JPEG")
                    .outputQuality(0.8)
                    .toOutputStream(output);

            byte[] processed = output.toByteArray();
            String url = storageService.upload(blobName, new ByteArrayInputStream(processed), processed.length, "image/jpeg");
            user.setProfilePictureUrl(url);
            userJpaRepository.save(user);
            return UserProfileResponse.from(user);
        } catch (IOException e) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Failed to upload image");
        }
    }

    private UserJpaEntity getAuthenticatedUser() {
        Integer userId = currentUser.getId();
        if (userId == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Not authenticated");
        }
        return userJpaRepository.findById(userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));
    }

}